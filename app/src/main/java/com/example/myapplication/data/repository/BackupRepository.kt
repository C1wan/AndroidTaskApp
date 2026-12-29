package com.example.myapplication.data.repository

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.myapplication.data.local.*
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.io.*
import java.util.UUID
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class BackupCounts(
    val cycles: Int,
    val tasks: Int,
    val media: Int
)

data class BackupImportResult(
    val counts: BackupCounts,
    val restoreSettings: Boolean,
    val themeMode: String,
    val selectedCycleId: Long?,
    val focusedCycleId: Long?
)

class BackupRepository(context: Context) {

    private val app = context.applicationContext
    private val database = TaskDatabase.getDatabase(app)
    private val cycleDao = database.cycleDao()
    private val taskDao = database.taskDao()
    private val mediaDao = database.taskMediaDao()
    private val preferences =
        app.getSharedPreferences("taskcycle_settings", Context.MODE_PRIVATE)

    private val mediaDir = File(app.filesDir, "media")

    companion object {
        private const val FORMAT_VERSION = 2
        private const val MAX_BYTES = 8L * 1024 * 1024 * 1024
        private const val MAX_MANIFEST = 8L * 1024 * 1024
        private const val MAX_ENTRIES = 10_000

        // Nur die von TaskMediaRepository erzeugten Dateinamen zulassen.
        private val SAFE_NAME = Regex(
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-" +
                "[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\\.[A-Za-z0-9]{1,32}"
        )
    }

    private data class Snapshot(
        val cycles: List<CycleEntity>,
        val tasks: List<TaskEntity>,
        val media: List<TaskMediaEntity>,
        val theme: String,
        val selectedId: Long,
        val focusId: Long
    ) {
        val counts get() = BackupCounts(cycles.size, tasks.size, media.size)
    }

    suspend fun exportBackup(uri: Uri): BackupCounts =
        TaskMediaRepository.mutex.withLock {
            withContext(Dispatchers.IO) {
                val snapshot = database.withTransaction {
                    Snapshot(
                        cycleDao.getAll(),
                        taskDao.getAllTasks(),
                        mediaDao.getAll(),
                        preferences.getString("theme_mode", "system") ?: "system",
                        preferences.getLong("selected_cycle_id", 0L),
                        preferences.getLong("focused_cycle_id", 0L)
                    )
                }

                validate(snapshot)
                val manifest = encode(snapshot).toString().toByteArray(Charsets.UTF_8)
                require(manifest.size.toLong() <= MAX_MANIFEST) {
                    "Zu viele Aufgabendaten für dieses Backup."
                }

                val files = snapshot.media.map { item ->
                    File(mediaDir, item.fileName).also { file ->
                        require(file.isFile && file.length() > 0) {
                            "Mediendatei fehlt: ${item.displayName}. Bitte prüfe die Aufgabe."
                        }
                    }
                }

                require(files.size + 1 <= MAX_ENTRIES) { "Zu viele Mediendateien." }
                require(files.sumOf { it.length() } + manifest.size <= MAX_BYTES) {
                    "Das Backup ist größer als 8 GiB."
                }

                val output = app.contentResolver.openOutputStream(uri, "wt")
                    ?: throw IOException("Backup-Datei konnte nicht geöffnet werden.")

                ZipOutputStream(BufferedOutputStream(output)).use { zip ->
                    zip.setLevel(Deflater.BEST_SPEED)

                    zip.putNextEntry(ZipEntry("manifest.json"))
                    zip.write(manifest)
                    zip.closeEntry()

                    files.forEach { file ->
                        currentCoroutineContext().ensureActive()
                        zip.putNextEntry(ZipEntry("media/${file.name}"))
                        file.inputStream().use { input ->
                            copyLimited(input, zip, MAX_BYTES)
                        }
                        zip.closeEntry()
                    }
                }

                snapshot.counts
            }
        }

    suspend fun importBackup(uri: Uri): BackupImportResult =
        TaskMediaRepository.mutex.withLock {
            withContext(Dispatchers.IO) {
                val stage = File(app.cacheDir, "taskcycle_import_${UUID.randomUUID()}")
                check(stage.mkdirs()) { "Temporärer Ordner konnte nicht erstellt werden." }

                val createdFiles = mutableListOf<File>()

                try {
                    // Archiv zunächst vollständig prüfen, noch keine Zyklen schreiben.
                    val snapshot = readArchive(uri, stage)
                    validate(snapshot)

                    val expectedNames = snapshot.media.map { it.fileName }.toSet()
                    val actualNames = stage.listFiles()?.map { it.name }?.toSet()
                        ?: emptySet()

                    require(expectedNames == actualNames) {
                        "Backup ist unvollständig oder enthält unbekannte Dateien."
                    }

                    if (snapshot.media.isNotEmpty()) {
                        check(mediaDir.isDirectory || mediaDir.mkdirs()) {
                            "Medienordner konnte nicht erstellt werden."
                        }
                    }

                    // Neue Dateinamen: bestehende Medien niemals überschreiben.
                    val importedNames = mutableMapOf<String, String>()

                    for (item in snapshot.media) {

                        currentCoroutineContext().ensureActive()

                        val source = File(stage, item.fileName)
                        require(source.isFile && source.length() > 0) {
                            "Eine Mediendatei ist leer."
                        }

                        val extension = item.fileName.substringAfterLast('.')
                        var destination: File
                        do {
                            destination = File(mediaDir, "${UUID.randomUUID()}.$extension")
                        } while (destination.exists())

                        createdFiles.add(destination)

                        if (!source.renameTo(destination)) {
                            source.inputStream().use { input ->
                                destination.outputStream().use { output ->
                                    copyLimited(input, output, MAX_BYTES)
                                }
                            }
                            source.delete()
                        }

                        importedNames[item.fileName] = destination.name
                    }

                    // Alles zusammen importieren. Vorhandene Zyklen bleiben erhalten.
                    database.withTransaction {
                        val oldCycles = cycleDao.getAll()
                        val wasEmpty = oldCycles.isEmpty()
                        val startPosition = (oldCycles.maxOfOrNull { it.position } ?: -1) + 1

                        val cycleIds = mutableMapOf<Long, Long>()
                        snapshot.cycles.sortedWith(
                            compareBy<CycleEntity> { it.position }.thenBy { it.id }
                        ).forEachIndexed { index, cycle ->
                            cycleIds[cycle.id] = cycleDao.insert(
                                cycle.copy(id = 0L, position = startPosition + index,
                                    actionVersion = 0L, undoTaskId = null, undoCheckedPoints = "")
                            )
                        }

                        val taskIds = mutableMapOf<Long, Long>()

                        // Auch alte Sicherungen ohne explizite aktuelle Aufgabe normalisieren.
                        snapshot.tasks.groupBy { it.cycleId }.forEach { (oldCycleId, group) ->
                            val ordered = group.sortedWith(
                                compareBy<TaskEntity> { it.position }.thenBy { it.id }
                            )
                            val active = ordered.firstOrNull { it.isCurrent } ?: ordered.first()
                            ordered.forEachIndexed { index, task ->
                                taskIds[task.id] = taskDao.insert(
                                    task.copy(
                                        id = 0L,
                                        cycleId = cycleIds.getValue(oldCycleId),
                                        position = index,
                                        isCurrent = task.id == active.id,
                                        checkedPoints = if (task.id == active.id)
                                            encodeCheckedPoints(task.checkedIndices()) else ""
                                    )
                                )
                            }
                        }

                        snapshot.media.sortedBy { it.id }.forEach { item ->
                            mediaDao.insert(
                                item.copy(
                                    id = 0L,
                                    taskId = taskIds.getValue(item.taskId),
                                    fileName = importedNames.getValue(item.fileName)
                                )
                            )
                        }

                        BackupImportResult(
                            counts = snapshot.counts,
                            restoreSettings = wasEmpty,
                            themeMode = snapshot.theme,
                            selectedCycleId = cycleIds[snapshot.selectedId]
                                ?: cycleIds.values.firstOrNull(),
                            focusedCycleId = cycleIds[snapshot.focusId]
                        )
                    }

                } finally {
                    // Auch bei Abbruch keine bereits referenzierten Medien löschen.
                    withContext(NonCancellable) {
                        runCatching {
                            val referenced = mediaDao.getFileNames().toSet()
                            createdFiles.forEach { file ->
                                if (file.name !in referenced) file.delete()
                            }
                        }
                        stage.deleteRecursively()
                    }
                }
            }
        }

    private suspend fun readArchive(uri: Uri, stage: File): Snapshot {

        val input = app.contentResolver.openInputStream(uri)
            ?: throw IOException("Backup konnte nicht geöffnet werden.")

        var manifest: ByteArray? = null
        var entries = 0
        var totalBytes = 0L

        ZipInputStream(BufferedInputStream(input)).use { zip ->
            while (true) {
                currentCoroutineContext().ensureActive()
                val entry = zip.nextEntry ?: break

                entries++
                require(entries <= MAX_ENTRIES) { "Zu viele ZIP-Einträge." }
                require(!entry.isDirectory) { "Unbekannter ZIP-Eintrag." }

                val remaining = MAX_BYTES - totalBytes

                if (entry.name == "manifest.json") {
                    require(manifest == null) { "Doppelte Manifest-Datei." }

                    val buffer = ByteArrayOutputStream()

                    totalBytes += copyLimited(
                        zip, buffer, minOf(MAX_MANIFEST, remaining)
                    )

                    manifest = buffer.toByteArray()

                } else {

                    require(entry.name.startsWith("media/")) {
                        "Unbekannter Eintrag im Backup."
                    }

                    val name = entry.name.removePrefix("media/")
                    require(SAFE_NAME.matches(name)) {
                        "Ungültiger Medienpfad."
                    }

                    val target = File(stage, name)
                    require(!target.exists()) { "Doppelte Mediendatei." }

                    target.outputStream().use { output ->
                        totalBytes += copyLimited(zip, output, remaining)
                    }
                }

                zip.closeEntry()
            }
        }

        val data = manifest ?: throw IOException("Kein TaskCycle-Backup gefunden.")
        return decode(JSONObject(data.toString(Charsets.UTF_8)))
    }

    private fun validate(s: Snapshot) {

        val cycleIds = s.cycles.map { it.id }.toSet()
        val taskIds = s.tasks.map { it.id }.toSet()

        require(cycleIds.size == s.cycles.size && cycleIds.all { it > 0 })
        require(taskIds.size == s.tasks.size && taskIds.all { it > 0 })
        require(s.cycles.all { it.title.isNotBlank() && it.position >= 0 })
        require(s.tasks.all {
            it.cycleId in cycleIds && it.position >= 0 && it.title.isNotBlank()
        })

        val mediaIds = s.media.map { it.id }.toSet()
        require(mediaIds.size == s.media.size && mediaIds.all { it > 0 })
        require(s.media.map { it.fileName }.toSet().size == s.media.size)

        require(s.media.all {
            it.taskId in taskIds &&
                SAFE_NAME.matches(it.fileName) &&
                (it.mimeType.startsWith("image/") || it.mimeType.startsWith("video/"))
        })

        require(s.theme in listOf("system", "light", "dark"))
    }

    private fun encode(s: Snapshot): JSONObject = JSONObject().apply {
        put("format", "TaskCycle")
        put("version", FORMAT_VERSION)
        put("theme", s.theme)
        put("selectedCycleId", s.selectedId)
        put("focusedCycleId", s.focusId)

        put("cycles", JSONArray().apply {
            s.cycles.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("title", c.title)
                    put("position", c.position)
                })
            }
        })

        put("tasks", JSONArray().apply {
            s.tasks.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("cycleId", t.cycleId)
                    put("title", t.title)
                    put("details", t.details)
                    put("position", t.position)
                    put("isCurrent", t.isCurrent)
                    put("checkedPoints", JSONArray().apply {
                        t.checkedIndices().sorted().forEach { put(it) }
                    })
                })
            }
        })

        put("media", JSONArray().apply {
            s.media.forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id)
                    put("taskId", m.taskId)
                    put("fileName", m.fileName)
                    put("mimeType", m.mimeType)
                    put("displayName", m.displayName)
                })
            }
        })
    }

    private fun decode(json: JSONObject): Snapshot {
        require(json.getString("format") == "TaskCycle") {
            "Keine gültige TaskCycle-Sicherung."
        }
        val version = json.getInt("version")
        require(version in 1..FORMAT_VERSION) {
            "Dieses Backup-Format wird nicht unterstützt."
        }

        val cycles = json.getJSONArray("cycles").objects { c ->
            CycleEntity(
                id = c.getLong("id"), title = c.getString("title"),
                position = c.optInt("position", 0)
            )
        }.let { items ->
            if (version == 1) items.mapIndexed { index, cycle -> cycle.copy(position = index) }
            else items
        }

        val tasks = json.getJSONArray("tasks").objects { t ->
            TaskEntity(
                id = t.getLong("id"),
                cycleId = t.getLong("cycleId"),
                title = t.getString("title"),
                details = t.getString("details"),
                position = t.getInt("position"),
                isCurrent = t.getBoolean("isCurrent"),
                checkedPoints = t.optJSONArray("checkedPoints")?.let { checked ->
                    encodeCheckedPoints(List(checked.length()) { checked.getInt(it) }.toSet())
                } ?: ""
            ).let { task ->
                // Nur existierende Punkte übernehmen (z.B. nach manueller JSON-Bearbeitung).
                task.copy(checkedPoints = encodeCheckedPoints(task.checkedIndices()))
            }
        }

        val media = json.getJSONArray("media").objects { m ->
            TaskMediaEntity(
                id = m.getLong("id"),
                taskId = m.getLong("taskId"),
                fileName = m.getString("fileName"),
                mimeType = m.getString("mimeType"),
                displayName = m.getString("displayName")
            )
        }

        return Snapshot(
            cycles, tasks, media,
            json.optString("theme", "system"),
            json.optLong("selectedCycleId"),
            json.optLong("focusedCycleId")
        )
    }

    private fun <T> JSONArray.objects(read: (JSONObject) -> T): List<T> =
        List(length()) { index -> read(getJSONObject(index)) }

    private suspend fun copyLimited(
        input: InputStream,
        output: OutputStream,
        limit: Long
    ): Long {
        val buffer = ByteArray(64 * 1024)
        var copied = 0L

        while (true) {
            currentCoroutineContext().ensureActive()
            val n = input.read(buffer)
            if (n == -1) break

            require(copied + n <= limit) { "Backup überschreitet das Größenlimit." }
            output.write(buffer, 0, n)
            copied += n
        }

        return copied
    }
}
