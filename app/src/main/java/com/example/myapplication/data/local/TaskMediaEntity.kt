package com.example.myapplication.data.local

import androidx.room.*

@Entity(
    tableName = "task_media",

    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],

    indices = [
        Index(value = ["taskId"])
    ]
)
data class TaskMediaEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val taskId: Long,

    val fileName: String,

    val mimeType: String,

    val displayName: String
)