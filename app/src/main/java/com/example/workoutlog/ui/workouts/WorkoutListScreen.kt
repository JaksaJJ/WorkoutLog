package com.example.workoutlog.ui.workouts

import com.example.workoutlog.WorkoutsDestination
import com.example.workoutlog.StartDestination
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.workoutlog.Database.Workout
import com.example.workoutlog.WorkoutDetailDestination
import com.example.workoutlog.WorkoutViewModel
import com.example.workoutlog.ui.components.formatDate
import kotlin.collections.listOf

@Composable
fun WorkoutScreen(
    viewModel : WorkoutViewModel = viewModel(factory = WorkoutViewModel.Factory),
    navController : NavHostController
){
    val workouts by viewModel.allWorkoutsWithSets.collectAsState(initial = listOf())
    var workoutToDelete by remember { mutableStateOf<Workout?>(null) }
    var showActiveWarning by remember { mutableStateOf(false) }
    val activeId by viewModel.activeWorkoutId.collectAsState()

    LazyColumn() {
        items(workouts){ item ->
            Card(
                modifier = Modifier.padding(8.dp).fillMaxWidth(),
                onClick = {
                    navController.navigate(WorkoutDetailDestination(item.workout.workoutId))
                }
            ) {
                Column(
                    Modifier.padding(24.dp)
                ) {
                    Text(item.workout.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text("${item.sets.size} ${if (item.sets.size == 1) "set" else "sets"}", color = MaterialTheme.colorScheme.secondary)
                    Text(formatDate(item.workout.date), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row {
                        IconButton(onClick = {
                            if (activeId != null) {
                                showActiveWarning = true
                            } else {
                                viewModel.copyWorkout(item.workout.workoutId, item.workout.name)
                                // jump to the Start tab, where the copied workout is now active
                                navController.navigate(StartDestination) {
                                    launchSingleTop = true
                                    restoreState = true
                                    popUpTo(route = WorkoutsDestination) { saveState = true }
                                }
                            }
                        }) {
                            Icon(
                                Icons.Default.ContentCopy,
                                contentDescription = "Copy workout",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                        IconButton(onClick = { workoutToDelete = item.workout }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete workout")
                        }
                    }
                }

            }
        }
    }

    if (showActiveWarning) {
        AlertDialog(
            onDismissRequest = { showActiveWarning = false },
            title = { Text("Workout in progress") },
            text = { Text("Finish or discard your current workout on the Start tab before copying another one.") },
            confirmButton = {
                TextButton(onClick = { showActiveWarning = false }) { Text("OK") }
            }
        )
    }

    workoutToDelete?.let { workout ->
        AlertDialog(
            onDismissRequest = { workoutToDelete = null },
            title = { Text("Delete workout?") },
            text = { Text("Workout \"${workout.name}\" and all its sets will be deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteWorkout(workout)
                    workoutToDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { workoutToDelete = null }) { Text("Cancel") }
            }
        )
    }

    //Text(viewModel.allExcercises.collectAsState(initial = listOf()).value.toString())
}
