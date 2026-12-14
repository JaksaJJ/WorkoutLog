package com.example.workoutlog.Database

data class PreviousSet(
    val workoutId: Long,
    val reps: Int,
    val weight: Int,
    val date: Long
)