package com.example.myapplication.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleDao {

    @Transaction
    @Query("SELECT * FROM cycles ORDER BY id")
    fun observeCycles(): Flow<List<CycleWithTasks>>

    @Query("SELECT * FROM cycles ORDER BY id")
    suspend fun getAll(): List<CycleEntity>

    @Insert
    suspend fun insert(cycle: CycleEntity): Long

    @Query("UPDATE cycles SET title = :title WHERE id = :id")
    suspend fun rename(id: Long, title: String)

    @Query("DELETE FROM cycles WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM cycles WHERE id = :id)")
    suspend fun exists(id: Long): Boolean
}