package com.example.myapplication.data.local

import androidx.room.*

@Dao
interface TaskDao {

    @Query("""
        SELECT * FROM tasks
        WHERE cycleId = :cycleId
        ORDER BY position ASC, id ASC
    """)
    suspend fun getAll(cycleId: Long): List<TaskEntity>

    @Query("SELECT * FROM tasks ORDER BY cycleId, position, id")
    suspend fun getAllTasks(): List<TaskEntity>

    @Insert
    suspend fun insert(task: TaskEntity): Long

    @Update
    suspend fun updateAll(tasks: List<TaskEntity>)

    @Delete
    suspend fun delete(task: TaskEntity)
}