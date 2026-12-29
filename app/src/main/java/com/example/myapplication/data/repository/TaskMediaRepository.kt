package com.example.myapplication.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import com.example.myapplication.data.local.TaskDatabase
import com.example.myapplication.data.local.TaskMediaEntity
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.io.IOException
import java.util.UUID

class TaskMediaRepository(context: Context) {

    private val appContext = context.applicationContext

    private val database =
        TaskDatabase.getDatabase(appContext)

    private val dao = database.taskMediaDao()

    private val mediaDirectory =
        File(appContext.filesDir, "media")

    companion object {
        internal val mutex = Mutex()
    }

    fun observeMedia(taskId: Long) =
        dao.observeMedia(taskId)

    // Bild oder Video importieren
    suspend fun importMedia(
        taskId: Long,
        uri: Uri
    ) {

        mutex.withLock {

            withContext(Dispatchers.IO) {

                val resolver = appContext.contentResolver

                val mimeType = resolver.getType(uri)
                    ?: throw IOException("Unbekannter Dateityp")

                if (
                    !mimeType.startsWith("image/") &&
                    !mimeType.startsWith("video/")
                ) {
                    throw IOException("Dateityp nicht unterstützt")
                }

                val extension = MimeTypeMap
                    .getSingleton()
                    .getExtensionFromMimeType(mimeType)
                    ?.takeIf {
                        it.matches(Regex("[A-Za-z0-9]+"))
                    }
                    ?: "bin"

                val fileName =
                    "${UUID.randomUUID()}.$extension"

                if (
                    !mediaDirectory.exists() &&
                    !mediaDirectory.mkdirs()
                ) {
                    throw IOException("Medienordner konnte nicht erstellt werden")
                }

                val destination =
                    File(mediaDirectory, fileName)

                try {

                    val input = resolver.openInputStream(uri)
                        ?: throw IOException("Datei konnte nicht geöffnet werden")

                    input.use { source ->

                        destination.outputStream().use { output ->

                            val buffer = ByteArray(64 * 1024)

                            while (true) {

                                currentCoroutineContext().ensureActive()

                                val count = source.read(buffer)

                                if (count == -1) break

                                output.write(buffer, 0, count)
                            }
                        }
                    }

                    if (destination.length() == 0L) {
                        throw IOException("Datei ist leer")
                    }

                    dao.insert(

                        TaskMediaEntity(

                            taskId = taskId,

                            fileName = fileName,

                            mimeType = mimeType,

                            displayName = getDisplayName(uri)
                                ?: fileName
                        )
                    )

                } catch (e: Exception) {

                    withContext(NonCancellable) {

                        runCatching {

                            if (!dao.fileExists(fileName)) {
                                destination.delete()
                            }
                        }
                    }

                    throw e
                }
            }
        }
    }

    // Einzelnes Medium entfernen
    suspend fun removeMedia(
        taskId: Long,
        mediaId: Long
    ) {

        mutex.withLock {

            withContext(Dispatchers.IO) {

                val media = dao.getById(mediaId)
                    ?: return@withContext

                if (media.taskId != taskId) {
                    return@withContext
                }

                dao.delete(media)

                File(
                    mediaDirectory,
                    media.fileName
                ).delete()
            }
        }
    }

    // Nicht mehr zugeordnete Dateien entfernen
    suspend fun cleanupOrphanFiles() {

        mutex.withLock {

            withContext(Dispatchers.IO) {

                val referencedFiles =
                    dao.getFileNames().toSet()

                mediaDirectory.listFiles()?.forEach { file ->

                    if (
                        file.isFile &&
                        file.name !in referencedFiles
                    ) {
                        file.delete()
                    }
                }
            }
        }
    }

    private fun getDisplayName(uri: Uri): String? {

        return runCatching {

            appContext.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->

                if (cursor.moveToFirst()) {
                    cursor.getString(0)
                } else {
                    null
                }
            }

        }.getOrNull()
    }
}