
package com.example.myapplication.data.repository

import androidx.room.withTransaction
import com.example.myapplication.data.local.*

class TaskRepository(private val database: TaskDatabase) {

    private val dao = database.taskDao()
    private val cycleDao = database.cycleDao()

    val cycles = cycleDao.observeCycles()

    suspend fun addCycle(title: String): Long? {

        if (title.isBlank()) return null

        return cycleDao.insert(
            CycleEntity(title = title.trim())
        )
    }

    suspend fun renameCycle(id: Long, title: String) {
        if (title.isNotBlank()) {
            cycleDao.rename(id, title.trim())
        }
    }

    suspend fun deleteCycle(id: Long) {
        cycleDao.delete(id)
    }

    suspend fun addTask(
        cycleId: Long,
        title: String,
        details: String
    ): Long? {

        if (title.isBlank()) return null

        return database.withTransaction {

            if (!cycleDao.exists(cycleId)) {
                return@withTransaction null
            }

            val tasks = dao.getAll(cycleId)

            dao.insert(
                TaskEntity(
                    title = title.trim(),
                    details = details.trim(),
                    position = tasks.size,
                    isCurrent = tasks.isEmpty(),
                    cycleId = cycleId
                )
            )
        }
    }

    suspend fun editTask(
        cycleId: Long,
        id: Long,
        title: String,
        details: String
    ): Boolean {

        if (title.isBlank()) return false

        return database.withTransaction {

            val task = dao.getAll(cycleId).firstOrNull {
                it.id == id
            } ?: return@withTransaction false

            dao.updateAll(
                listOf(
                    task.copy(
                        title = title.trim(),
                        details = details.trim()
                    )
                )
            )
            true
        }
    }

    suspend fun nextTask(
        cycleId: Long,
        expectedTaskId: Long? = null
    ) {

        database.withTransaction {

            val tasks = dao.getAll(cycleId)

            if (tasks.isEmpty()) return@withTransaction

            val currentIndex = tasks.indexOfFirst {
                it.isCurrent
            }.coerceAtLeast(0)

            val currentTask = tasks[currentIndex]

            if (
                expectedTaskId != null &&
                currentTask.id != expectedTaskId
            ) {
                return@withTransaction
            }

            val nextIndex =
                (currentIndex + 1) % tasks.size

            dao.updateAll(

                tasks.mapIndexed { index, task ->

                    task.copy(
                        isCurrent = index == nextIndex
                    )
                }
            )
        }
    }

    suspend fun deleteTask(cycleId: Long, id: Long) {

        database.withTransaction {

            val tasks = dao.getAll(cycleId)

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

    suspend fun moveTask(
        cycleId: Long,
        id: Long,
        offset: Int
    ) {

        database.withTransaction {

            val tasks = dao.getAll(cycleId).toMutableList()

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
