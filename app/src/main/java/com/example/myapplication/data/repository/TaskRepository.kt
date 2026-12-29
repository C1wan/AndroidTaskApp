package com.example.myapplication.data.repository

import androidx.room.withTransaction
import com.example.myapplication.data.local.*

class TaskRepository(private val database: TaskDatabase) {
    private val dao = database.taskDao()
    private val cycleDao = database.cycleDao()

    val cycles = cycleDao.observeCycles()

    suspend fun addCycle(title: String): Long? {
        if (title.isBlank()) return null
        return database.withTransaction {
            val existing = cycleDao.getAll()
            val position = (existing.maxOfOrNull { it.position } ?: -1) + 1
            cycleDao.insert(CycleEntity(title = title.trim(), position = position))
        }
    }

    suspend fun renameCycle(id: Long, title: String) {
        if (title.isNotBlank()) cycleDao.rename(id, title.trim())
    }

    suspend fun deleteCycle(id: Long) {
        cycleDao.delete(id)
    }

    // Reihenfolge nur übernehmen, wenn sich die Liste seit Drag-Start nicht verändert hat.
    suspend fun reorderCycles(previousOrder: List<Long>, newOrder: List<Long>): Boolean =
        database.withTransaction {
            val currentOrder = cycleDao.getAll().map { it.id }
            if (currentOrder != previousOrder ||
                newOrder.size != currentOrder.size ||
                newOrder.toSet() != currentOrder.toSet()
            ) return@withTransaction false

            newOrder.forEachIndexed { index, id ->
                cycleDao.updatePosition(id, index)
            }
            true
        }

    private fun CycleEntity.invalidateUndo() = copy(
        actionVersion = actionVersion + 1,
        undoTaskId = null,
        undoCheckedPoints = ""
    )

    private fun CycleEntity.rememberAction(task: TaskEntity) = copy(
        actionVersion = actionVersion + 1,
        undoTaskId = task.id,
        undoCheckedPoints = encodeCheckedPoints(task.checkedIndices())
    )

    suspend fun addTask(cycleId: Long, title: String, details: String): Long? {
        if (title.isBlank()) return null
        return database.withTransaction {
            val cycle = cycleDao.getById(cycleId) ?: return@withTransaction null
            val tasks = dao.getAll(cycleId)
            val id = dao.insert(
                TaskEntity(
                    title = title.trim(),
                    details = details.trim(),
                    position = tasks.size,
                    isCurrent = tasks.isEmpty(),
                    cycleId = cycleId
                )
            )
            cycleDao.update(cycle.invalidateUndo())
            id
        }
    }

    suspend fun editTask(cycleId: Long, id: Long, title: String, details: String): Boolean {
        if (title.isBlank()) return false
        return database.withTransaction {
            val cycle = cycleDao.getById(cycleId) ?: return@withTransaction false
            val task = dao.getAll(cycleId).firstOrNull { it.id == id }
                ?: return@withTransaction false
            val changed = task.copy(title = title.trim(), details = details.trim())

            // Wenn Unterpunkte geändert/umgeordnet werden, keine alten Indizes zuordnen.
            val keepChecks = task.checklistPoints() == changed.checklistPoints()
            dao.updateAll(listOf(changed.copy(
                checkedPoints = if (keepChecks) task.checkedPoints else ""
            )))
            cycleDao.update(cycle.invalidateUndo())
            true
        }
    }

    private fun currentIndex(tasks: List<TaskEntity>): Int =
        tasks.indexOfFirst { it.isCurrent }.coerceAtLeast(0)

    // Beim Eintritt in die nächste Aufgabe startet deren Checkliste von vorne.
    private suspend fun advance(tasks: List<TaskEntity>, index: Int) {
        val next = (index + 1) % tasks.size
        dao.updateAll(tasks.mapIndexed { i, task ->
            task.copy(isCurrent = i == next, checkedPoints = "")
        })
    }

    suspend fun nextTask(
        cycleId: Long,
        expectedTaskId: Long? = null,
        expectedVersion: Long? = null
    ) {
        database.withTransaction {
            val cycle = cycleDao.getById(cycleId) ?: return@withTransaction
            if (expectedVersion != null && cycle.actionVersion != expectedVersion)
                return@withTransaction
            val tasks = dao.getAll(cycleId)
            if (tasks.isEmpty()) return@withTransaction
            val index = currentIndex(tasks)
            val current = tasks[index]
            if (expectedTaskId != null && current.id != expectedTaskId)
                return@withTransaction

            advance(tasks, index)
            cycleDao.update(cycle.rememberAction(current))
        }
    }

    suspend fun setPointChecked(
        cycleId: Long,
        taskId: Long,
        pointIndex: Int,
        checked: Boolean,
        expectedVersion: Long,
        advanceWhenDone: Boolean = false
    ) {
        database.withTransaction {
            val cycle = cycleDao.getById(cycleId) ?: return@withTransaction
            if (cycle.actionVersion != expectedVersion) return@withTransaction
            val tasks = dao.getAll(cycleId)
            if (tasks.isEmpty()) return@withTransaction
            val index = currentIndex(tasks)
            val current = tasks[index]
            if (current.id != taskId) return@withTransaction

            val points = current.checklistPoints()
            if (pointIndex !in points.indices) return@withTransaction
            val before = current.checkedIndices()
            if ((pointIndex in before) == checked) return@withTransaction
            if (advanceWhenDone && (!checked || points.indices.firstOrNull { it !in before } != pointIndex))
                return@withTransaction

            val after = if (checked) before + pointIndex else before - pointIndex
            if (advanceWhenDone && after.size == points.size) {
                // Undo stellt auch beim letzten Haken den Zustand davor wieder her.
                advance(tasks, index)
            } else {
                dao.updateAll(listOf(current.copy(
                    checkedPoints = encodeCheckedPoints(after)
                )))
            }
            cycleDao.update(cycle.rememberAction(current))
        }
    }

    suspend fun undoLast(cycleId: Long, expectedVersion: Long) {
        database.withTransaction {
            val cycle = cycleDao.getById(cycleId) ?: return@withTransaction
            if (cycle.actionVersion != expectedVersion) return@withTransaction
            val undoId = cycle.undoTaskId ?: return@withTransaction
            val tasks = dao.getAll(cycleId)
            val previous = tasks.firstOrNull { it.id == undoId }
                ?: return@withTransaction

            val restored = previous.copy(checkedPoints = cycle.undoCheckedPoints)
            dao.updateAll(tasks.map { task ->
                task.copy(
                    isCurrent = task.id == undoId,
                    checkedPoints = if (task.id == undoId)
                        encodeCheckedPoints(restored.checkedIndices()) else ""
                )
            })
            // Einmal rückgängig pro letzter Aktion, kein Redo.
            cycleDao.update(cycle.invalidateUndo())
        }
    }

    suspend fun deleteTask(cycleId: Long, id: Long) {
        database.withTransaction {
            val cycle = cycleDao.getById(cycleId) ?: return@withTransaction
            val tasks = dao.getAll(cycleId)
            val index = tasks.indexOfFirst { it.id == id }
            if (index == -1) return@withTransaction
            val removed = tasks[index]
            val remaining = tasks.filter { it.id != id }
            dao.delete(removed)
            if (remaining.isNotEmpty()) {
                val currentId = if (removed.isCurrent) {
                    remaining[index % remaining.size].id
                } else {
                    remaining.firstOrNull { it.isCurrent }?.id ?: remaining.first().id
                }
                dao.updateAll(remaining.mapIndexed { position, task ->
                    task.copy(
                        position = position,
                        isCurrent = task.id == currentId,
                        checkedPoints = if (task.id == currentId && !removed.isCurrent)
                            task.checkedPoints else ""
                    )
                })
            }
            cycleDao.update(cycle.invalidateUndo())
        }
    }

    suspend fun moveTask(cycleId: Long, id: Long, offset: Int) {
        database.withTransaction {
            val cycle = cycleDao.getById(cycleId) ?: return@withTransaction
            val tasks = dao.getAll(cycleId).toMutableList()
            val from = tasks.indexOfFirst { it.id == id }
            if (from == -1) return@withTransaction
            val to = from + offset
            if (to !in tasks.indices || to == from) return@withTransaction
            tasks.add(to, tasks.removeAt(from))
            dao.updateAll(tasks.mapIndexed { index, task -> task.copy(position = index) })
            cycleDao.update(cycle.invalidateUndo())
        }
    }
}
