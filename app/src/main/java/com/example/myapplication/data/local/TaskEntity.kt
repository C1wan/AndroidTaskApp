package com.example.myapplication.data.local

import androidx.room.*

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = CycleEntity::class,
            parentColumns = ["id"],
            childColumns = ["cycleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("cycleId")]
)
data class TaskEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val title: String,

    val position: Int,

    val isCurrent: Boolean = false,

    @ColumnInfo(defaultValue = "''")
    val details: String = "",

    val cycleId: Long,

    // Indizes der abgehakten, nicht-leeren Unterpunkte, z.B. "0,2".
    @ColumnInfo(defaultValue = "''")
    val checkedPoints: String = ""
)