package com.example.myapplication.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleDao {

    @Transaction
    @Query("SELECT * FROM cycles ORDER BY position, id")
    fun observeCycles(): Flow<List<CycleWithTasks>>

    @Query("SELECT * FROM cycles ORDER BY position, id")
    suspend fun getAll(): List<CycleEntity>

    @Query("SELECT * FROM cycles WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CycleEntity?

    @Update
    suspend fun update(cycle: CycleEntity)

    @Query("UPDATE cycles SET position = :position WHERE id = :id")
    suspend fun updatePosition(id: Long, position: Int)

    @Insert
    suspend fun insert(cycle: CycleEntity): Long

    @Query("UPDATE cycles SET title = :title WHERE id = :id")
    suspend fun rename(id: Long, title: String)

    @Query("DELETE FROM cycles WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM cycles WHERE id = :id)")
    suspend fun exists(id: Long): Boolean
}