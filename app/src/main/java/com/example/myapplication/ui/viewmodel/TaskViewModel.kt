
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
import com.example.myapplication.data.repository.TaskMediaRepository

class TaskViewModel(application: Application) :
    AndroidViewModel(application) {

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
        details: String
    ) {
        viewModelScope.launch {
            repository.addTask(cycleId, title, details)
        }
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

    fun nextTask(cycleId: Long) {
        viewModelScope.launch {
            repository.nextTask(cycleId)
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
