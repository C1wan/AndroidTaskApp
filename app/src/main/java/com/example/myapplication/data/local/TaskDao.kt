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

    @Insert
    suspend fun insert(task: TaskEntity)

    @Update
    suspend fun updateAll(tasks: List<TaskEntity>)

    @Delete
    suspend fun delete(task: TaskEntity)
}