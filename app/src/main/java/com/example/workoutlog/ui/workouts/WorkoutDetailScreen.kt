package com.example.workoutlog.ui.workouts

import androidx.compose.material.icons.filled.Edit
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.workoutlog.Database.Exercise
import com.example.workoutlog.Database.WorkoutSet
import com.example.workoutlog.WorkoutViewModel
import com.example.workoutlog.ui.components.StatCard
import com.example.workoutlog.ui.components.formatDate
import kotlin.collections.listOf

@Composable
fun WorkoutDetailScreen(
    workoutId: Long,
    viewModel: WorkoutViewModel = viewModel(factory = WorkoutViewModel.Factory),
    onClickArrowBack: () -> Unit
) {
    val workouts by viewModel.allWorkoutsWithSets.collectAsState(initial = listOf())
    val sets by remember(workoutId) { viewModel.getSetsForWorkout(workoutId) }
        .collectAsState(initial = listOf())
    val exercises by viewModel.allExcercises.collectAsState(initial = listOf())

    val workout = workouts.find { it.workout.workoutId == workoutId }?.workout
    val totalVolume = sets.sumOf { it.reps * it.weight }
    val exerciseCount = sets.map { it.exerciseId }.distinct().size

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        if (workout != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                IconButton(
                    onClick = onClickArrowBack,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }

                Text(
                    workout.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 96.dp)
                )

                Text(
                    formatDate(workout.date),
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard("Sets", sets.size.toString(), Modifier.weight(1f))
            StatCard("Exercises", exerciseCount.toString(), Modifier.weight(1f))
            StatCard("Volume", "$totalVolume kg", Modifier.weight(1f))
        }

        if (sets.isEmpty()) {
            Text("No sets in this workout.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            SetsList(sets, exercises, Modifier.weight(1f))
        }
    }
}


@Composable
fun SetsList(
    sets: List<WorkoutSet>,
    exercises: List<Exercise>,
    modifier: Modifier = Modifier,
    onEditSet: ((WorkoutSet) -> Unit)? = null
) {
    val grouped = sets.groupBy { it.exerciseId }

    LazyColumn(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(grouped.entries.toList(), key = { it.key }) { (exerciseId, exerciseSets) ->
            val name = exercises.find { it.exerciseId == exerciseId }?.name ?: "?"

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

                    exerciseSets.forEachIndexed { index, set ->
                        Row(
                            Modifier.fillMaxWidth().padding(top = 8.dp, start = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Set ${index + 1}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Text("${set.reps} × ${set.weight} kg", color = MaterialTheme.colorScheme.secondary)
                            if (onEditSet != null) {
                                IconButton(
                                    onClick = { onEditSet(set) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Edit set",
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
