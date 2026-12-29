package com.example.myapplication.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskMediaDao {

    @Query("""
        SELECT * FROM task_media
        WHERE taskId = :taskId
        ORDER BY id ASC
    """)
    fun observeMedia(
        taskId: Long
    ): Flow<List<TaskMediaEntity>>

    @Query("SELECT * FROM task_media ORDER BY id")
    suspend fun getAll(): List<TaskMediaEntity>

    @Insert
    suspend fun insert(
        media: TaskMediaEntity
    ): Long

    @Delete
    suspend fun delete(
        media: TaskMediaEntity
    )

    @Query("SELECT * FROM task_media WHERE id = :id")
    suspend fun getById(
        id: Long
    ): TaskMediaEntity?

    @Query("SELECT fileName FROM task_media")
    suspend fun getFileNames(): List<String>

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM task_media
            WHERE fileName = :fileName
        )
    """)
    suspend fun fileExists(fileName: String): Boolean
}