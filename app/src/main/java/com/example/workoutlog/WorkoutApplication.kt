package com.example.workoutlog

import android.app.Application
import com.example.workoutlog.Database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class WorkoutApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob())
    private val database by lazy { AppDatabase.getDatabase(this, applicationScope) }

    val repository by lazy { WorkoutRepository(database.workoutDao()) }
}