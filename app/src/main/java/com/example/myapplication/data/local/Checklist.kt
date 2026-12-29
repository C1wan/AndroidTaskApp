package com.example.myapplication.data.local

fun TaskEntity.checklistPoints(): List<String> =
    details.lines().map { it.trim() }.filter { it.isNotBlank() }

fun TaskEntity.checkedIndices(): Set<Int> {
    val size = checklistPoints().size
    return checkedPoints.split(',')
        .mapNotNull { it.toIntOrNull() }
        .filter { it in 0 until size }
        .toSet()
}

fun encodeCheckedPoints(indices: Set<Int>): String =
    indices.sorted().joinToString(",")
