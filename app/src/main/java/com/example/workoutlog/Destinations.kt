package com.example.workoutlog

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Details
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotStarted
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlusOne
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppDestination{
    val icon : ImageVector
    val name : String
}

@Serializable
object WorkoutsDestination : AppDestination{
    override val icon: ImageVector get() = Icons.Default.FitnessCenter
    override val name: String get() = "Workouts"
}

@Serializable
object StartDestination : AppDestination{
    override val icon: ImageVector get() = Icons.Default.NotStarted
    override val name: String get() = "Start"

}

@Serializable
object ProfileDestination : AppDestination {
    override val icon: ImageVector get() = Icons.Default.Person
    override val name: String get() = "Profile"
}

@Serializable
object AddWorkoutDestination : AppDestination{
    override val icon: ImageVector get() = Icons.Default.PlusOne
    override val name: String get() = "Add workout"

}

@Serializable
data class WorkoutDetailDestination(val workoutId: Long) {

}

val AllDestinations = listOf(WorkoutsDestination, StartDestination, ProfileDestination,)