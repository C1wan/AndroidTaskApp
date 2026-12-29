
package com.example.myapplication.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.TaskDatabase
import com.example.myapplication.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.util.Log
import androidx.glance.appwidget.updateAll
import com.example.myapplication.widget.TaskCycleWidget
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collect
import android.net.Uri
import android.widget.Toast
import com.example.myapplication.data.repository.TaskMediaRepository
import com.example.myapplication.data.repository.BackupRepository

class TaskViewModel(application: Application) :
    AndroidViewModel(application) {

    private val backupRepository = BackupRepository(application)

    private val mediaRepository =
        TaskMediaRepository(application)
    init {

        viewModelScope.launch {

            try {

                mediaRepository.cleanupOrphanFiles()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Log.w(
                    "TaskMedia",
                    "Medienordner konnte nicht bereinigt werden",
                    e
                )
            }
        }
    }

    fun observeMedia(taskId: Long) =
        mediaRepository.observeMedia(taskId)

    suspend fun importTaskMedia(
        taskId: Long,
        uri: Uri
    ) {

        mediaRepository.importMedia(
            taskId,
            uri
        )
    }

    suspend fun removeTaskMedia(
        taskId: Long,
        mediaId: Long
    ) {

        mediaRepository.removeMedia(
            taskId,
            mediaId
        )
    }
    private val preferences = application.getSharedPreferences(
        "taskcycle_settings",
        Context.MODE_PRIVATE
    )
    private val _focusedCycleId = MutableStateFlow<Long?>(
        preferences.getLong("focused_cycle_id", 0L)
            .takeIf { it > 0L }
    )

    val focusedCycleId = _focusedCycleId.asStateFlow()

    fun startFocus(cycleId: Long) {

        preferences.edit()
            .putLong("focused_cycle_id", cycleId)
            .apply()

        _focusedCycleId.value = cycleId
    }

    fun exitFocus() {

        preferences.edit()
            .remove("focused_cycle_id")
            .apply()

        _focusedCycleId.value = null
    }
    private val repository = TaskRepository(
        TaskDatabase.getDatabase(application)
    )



    private val _themeMode = MutableStateFlow(
        preferences.getString("theme_mode", "system") ?: "system"
    )

    val themeMode = _themeMode.asStateFlow()

    fun setThemeMode(mode: String) {

        if (mode !in listOf("system", "light", "dark")) return

        _themeMode.value = mode

        preferences.edit()
            .putString("theme_mode", mode)
            .apply()
    }
    val cycles = repository.cycles

    private val _selectedCycleId = MutableStateFlow(
        preferences.getLong("selected_cycle_id", 0L)
    )

    val selectedCycleId = _selectedCycleId.asStateFlow()

    fun selectCycle(id: Long) {

        _selectedCycleId.value = id

        preferences.edit()
            .putLong("selected_cycle_id", id)
            .apply()
    }

    private val _widgetHomeRequested = MutableStateFlow(false)
    val widgetHomeRequested = _widgetHomeRequested.asStateFlow()

    fun openFromWidget(cycleId: Long) {
        if (cycleId > 0L) selectCycle(cycleId)
        exitFocus()
        _widgetHomeRequested.value = true
    }

    fun consumeWidgetHomeRequest() {
        _widgetHomeRequested.value = false
    }

    fun addCycle(title: String) {
        viewModelScope.launch {
            repository.addCycle(title)?.let {
                selectCycle(it)
            }
        }
    }

    fun renameCycle(id: Long, title: String) {
        viewModelScope.launch {
            repository.renameCycle(id, title)
        }
    }

    fun deleteCycle(id: Long) {
        viewModelScope.launch {
            repository.deleteCycle(id)
            mediaRepository.cleanupOrphanFiles()
            if (_selectedCycleId.value == id) {
                selectCycle(0L)
            }
        }
    }

    fun addTask(
        cycleId: Long,
        title: String,
        details: String,
        onCreated: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.addTask(cycleId, title, details)?.let(onCreated)
        }
    }

    // Speichern läuft im ViewModel weiter, auch wenn Compose neu aufgebaut wird.
    private val _savingTask = MutableStateFlow(false)
    val savingTask = _savingTask.asStateFlow()
    private val _taskSaveResult = MutableStateFlow<Boolean?>(null)
    val taskSaveResult = _taskSaveResult.asStateFlow()

    fun consumeTaskSaveResult() {
        _taskSaveResult.value = null
    }

    fun saveTaskWithMedia(
        cycleId: Long,
        taskId: Long?,
        title: String,
        details: String,
        uris: List<Uri>
    ) {
        if (_savingTask.value) return
        _taskSaveResult.value = null
        _savingTask.value = true
        viewModelScope.launch {
            var taskSaved = false
            try {
                val id = if (taskId == null) {
                    repository.addTask(cycleId, title, details)
                } else {
                    if (repository.editTask(cycleId, taskId, title, details)) taskId else null
                }
                if (id == null) {
                    Toast.makeText(getApplication<Application>(), "Aufgabe konnte nicht gespeichert werden", Toast.LENGTH_LONG).show()
                    return@launch
                }
                taskSaved = true
                var failed = 0
                for (uri in uris) {
                    try {
                        mediaRepository.importMedia(id, uri)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        failed++
                        Log.w("TaskMedia", "Import fehlgeschlagen", e)
                    }
                }
                val message = if (failed == 0) {
                    if (uris.isEmpty()) "Aufgabe gespeichert" else "Aufgabe und ${uris.size} Medien gespeichert"
                } else {
                    "Aufgabe gespeichert. $failed von ${uris.size} Medien konnten nicht importiert werden."
                }
                Toast.makeText(getApplication<Application>(), message, Toast.LENGTH_LONG).show()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("TaskCycle", "Speichern fehlgeschlagen", e)
                Toast.makeText(getApplication<Application>(), "Speichern fehlgeschlagen", Toast.LENGTH_LONG).show()
            } finally {
                _savingTask.value = false
                _taskSaveResult.value = taskSaved
            }
        }
    }

    suspend fun exportBackup(uri: Uri) =
        backupRepository.exportBackup(uri)

    suspend fun importBackup(uri: Uri): com.example.myapplication.data.repository.BackupCounts {
        val result = backupRepository.importBackup(uri)

        // Einstellungen nur bei einer bisher leeren Datenbank übernehmen.
        if (result.restoreSettings) {
            setThemeMode(result.themeMode)
            selectCycle(result.selectedCycleId ?: 0L)
            val focusId = result.focusedCycleId
            if (focusId != null) {
                startFocus(focusId)
            } else {
                exitFocus()
            }
        }

        return result.counts
    }

    fun editTask(
        cycleId: Long,
        id: Long,
        title: String,
        details: String
    ) {
        viewModelScope.launch {
            repository.editTask(cycleId, id, title, details)
        }
    }

    fun nextTask(cycleId: Long, expectedTaskId: Long? = null, expectedVersion: Long? = null) {
        viewModelScope.launch {
            repository.nextTask(cycleId, expectedTaskId, expectedVersion)
        }
    }

    fun setPointChecked(cycleId: Long, taskId: Long, index: Int, checked: Boolean, version: Long) {
        viewModelScope.launch {
            repository.setPointChecked(cycleId, taskId, index, checked, version)
        }
    }

    fun undoLast(cycleId: Long, version: Long) {
        viewModelScope.launch { repository.undoLast(cycleId, version) }
    }

    fun reorderCycles(previousOrder: List<Long>, newOrder: List<Long>) {
        viewModelScope.launch {
            if (!repository.reorderCycles(previousOrder, newOrder)) {
                Toast.makeText(getApplication<Application>(), "Reihenfolge konnte nicht gespeichert werden. Bitte erneut versuchen.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun deleteTask(cycleId: Long, id: Long) {
        viewModelScope.launch {
            repository.deleteTask(cycleId, id)
            mediaRepository.cleanupOrphanFiles()
        }
    }

    fun moveTask(
        cycleId: Long,
        id: Long,
        offset: Int
    ) {
        viewModelScope.launch {
            repository.moveTask(cycleId, id, offset)
        }
    }
    init {

        viewModelScope.launch {

            cycles.collect {

                try {

                    TaskCycleWidget().updateAll(
                        getApplication<Application>()
                    )

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    Log.w(
                        "TaskCycleWidget",
                        "Widget konnte nicht aktualisiert werden",
                        e
                    )
                }
            }
        }
    }
}
