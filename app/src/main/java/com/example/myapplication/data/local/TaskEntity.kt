package com.example.myapplication.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val title: String,

    val position: Int,

    val isCurrent: Boolean = false,

    @ColumnInfo(defaultValue = "''")
    val details: String = ""
)