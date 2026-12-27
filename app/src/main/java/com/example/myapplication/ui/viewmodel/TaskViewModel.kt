
package com.example.myapplication.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.TaskDatabase
import com.example.myapplication.data.repository.TaskRepository
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = TaskRepository(
        TaskDatabase.getDatabase(application)
    )

    val tasks = repository.tasks

    fun addTask(title: String, details: String) {
        viewModelScope.launch {
            repository.addTask(title, details)
        }
    }

    fun editTask(id: Long, title: String, details: String) {
        viewModelScope.launch {
            repository.editTask(id, title, details)
        }
    }

    fun nextTask() {
        viewModelScope.launch {
            repository.nextTask()
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch {
            repository.deleteTask(id)
        }
    }

    fun moveTask(id: Long, offset: Int) {
        viewModelScope.launch {
            repository.moveTask(id, offset)
        }
    }
}
