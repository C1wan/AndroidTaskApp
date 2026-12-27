
package com.example.myapplication.data.repository

import androidx.room.withTransaction
import com.example.myapplication.data.local.TaskDatabase
import com.example.myapplication.data.local.TaskEntity

class TaskRepository(private val database: TaskDatabase) {

    private val dao = database.taskDao()

    val tasks = dao.observeTasks()

    suspend fun addTask(title: String, details: String) {

        if (title.isBlank()) return

        database.withTransaction {

            val tasks = dao.getAll()

            dao.insert(
                TaskEntity(
                    title = title.trim(),
                    details = details.trim(),
                    position = tasks.size,
                    isCurrent = tasks.isEmpty()
                )
            )
        }
    }

    suspend fun editTask(id: Long, title: String, details: String) {

        if (title.isBlank()) return

        database.withTransaction {

            val task = dao.getAll().firstOrNull {
                it.id == id
            } ?: return@withTransaction

            dao.updateAll(
                listOf(
                    task.copy(
                        title = title.trim(),
                        details = details.trim()
                    )
                )
            )
        }
    }

    suspend fun nextTask() {

        database.withTransaction {

            val tasks = dao.getAll()

            if (tasks.isEmpty()) return@withTransaction

            val currentIndex = tasks.indexOfFirst {
                it.isCurrent
            }

            val nextIndex =
                (currentIndex + 1) % tasks.size

            dao.updateAll(
                tasks.mapIndexed { index, task ->
                    task.copy(isCurrent = index == nextIndex)
                }
            )
        }
    }

    suspend fun deleteTask(id: Long) {

        database.withTransaction {

            val tasks = dao.getAll()

            val index = tasks.indexOfFirst { it.id == id }

            if (index == -1) return@withTransaction

            val removed = tasks[index]
            val remaining = tasks.filter { it.id != id }

            dao.delete(removed)

            if (remaining.isEmpty()) return@withTransaction

            val currentId = if (removed.isCurrent) {
                remaining[index % remaining.size].id
            } else {
                remaining.firstOrNull { it.isCurrent }?.id
                    ?: remaining.first().id
            }

            dao.updateAll(
                remaining.mapIndexed { position, task ->
                    task.copy(
                        position = position,
                        isCurrent = task.id == currentId
                    )
                }
            )
        }
    }

    suspend fun moveTask(id: Long, offset: Int) {

        database.withTransaction {

            val tasks = dao.getAll().toMutableList()

            val from = tasks.indexOfFirst { it.id == id }

            if (from == -1) return@withTransaction

            val to = from + offset

            if (to !in tasks.indices) return@withTransaction

            val movedTask = tasks.removeAt(from)
            tasks.add(to, movedTask)

            dao.updateAll(
                tasks.mapIndexed { index, task ->
                    task.copy(position = index)
                }
            )
        }
    }
}
