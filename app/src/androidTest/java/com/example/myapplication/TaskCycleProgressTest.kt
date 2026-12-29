package com.example.myapplication

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.data.local.TaskDatabase
import com.example.myapplication.data.local.checkedIndices
import com.example.myapplication.data.repository.TaskRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskCycleProgressTest {
    private lateinit var db: TaskDatabase
    private lateinit var repository: TaskRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, TaskDatabase::class.java).build()
        repository = TaskRepository(db)
    }

    @After
    fun teardown() {
        db.close()
    }

    private suspend fun version(cycle: Long): Long =
        requireNotNull(db.cycleDao().getById(cycle)).actionVersion

    @Test
    fun widgetLastPointAdvancesAndUndoRestoresPreviousChecklist() = runBlocking {
        val cycle = requireNotNull(repository.addCycle("Test"))
        val first = requireNotNull(repository.addTask(cycle, "A", "A1\nA2"))
        val second = requireNotNull(repository.addTask(cycle, "B", "B1"))

        val before = version(cycle)
        repository.setPointChecked(cycle, first, 0, true, before, advanceWhenDone = true)
        assertEquals(setOf(0), db.taskDao().getAll(cycle).first { it.id == first }.checkedIndices())

        // Der gleiche veraltete Klick darf keine weitere Aktion auslösen.
        repository.setPointChecked(cycle, first, 0, true, before, advanceWhenDone = true)
        assertEquals(before + 1, version(cycle))

        repository.setPointChecked(cycle, first, 1, true, version(cycle), advanceWhenDone = true)
        assertEquals(second, db.taskDao().getAll(cycle).single { it.isCurrent }.id)

        repository.undoLast(cycle, version(cycle))
        val current = db.taskDao().getAll(cycle).single { it.isCurrent }
        assertEquals(first, current.id)
        assertEquals(setOf(0), current.checkedIndices())
        assertNull(db.cycleDao().getById(cycle)?.undoTaskId)
    }

    @Test
    fun appChecksStayOnSameTaskAndManualAdvanceResetsChecklist() = runBlocking {
        val cycle = requireNotNull(repository.addCycle("Test"))
        val id = requireNotNull(repository.addTask(cycle, "A", "Gleich\nGleich"))
        repository.setPointChecked(cycle, id, 1, true, version(cycle))
        repository.setPointChecked(cycle, id, 0, true, version(cycle))

        assertEquals(setOf(0, 1), db.taskDao().getAll(cycle).single().checkedIndices())
        repository.nextTask(cycle, id, version(cycle))
        assertTrue(db.taskDao().getAll(cycle).single().checkedIndices().isEmpty())

        repository.undoLast(cycle, version(cycle))
        assertEquals(setOf(0, 1), db.taskDao().getAll(cycle).single().checkedIndices())
    }

    @Test
    fun cycleOrderIsStoredAndStaleOrderIsRejected() = runBlocking {
        val a = requireNotNull(repository.addCycle("A"))
        val b = requireNotNull(repository.addCycle("B"))
        val c = requireNotNull(repository.addCycle("C"))
        assertTrue(repository.reorderCycles(listOf(a, b, c), listOf(c, a, b)))
        assertEquals(listOf(c, a, b), db.cycleDao().getAll().map { it.id })
        assertFalse(repository.reorderCycles(listOf(a, b, c), listOf(b, c, a)))
    }
}
