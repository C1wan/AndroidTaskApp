package com.example.myapplication.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class CycleWithTasks(

    @Embedded
    val cycle: CycleEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "cycleId"
    )
    val tasks: List<TaskEntity>
)