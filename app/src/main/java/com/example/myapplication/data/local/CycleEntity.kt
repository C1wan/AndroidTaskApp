package com.example.myapplication.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cycles")
data class CycleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,

    @ColumnInfo(defaultValue = "0")
    val position: Int = 0,

    // Schützt vor mehrfachen Klicks auf eine bereits veraltete Widget-Ansicht.
    @ColumnInfo(defaultValue = "0")
    val actionVersion: Long = 0,

    // Letzte reversible Aktion in diesem Zyklus (eine Stufe).
    val undoTaskId: Long? = null,

    @ColumnInfo(defaultValue = "''")
    val undoCheckedPoints: String = ""
)
