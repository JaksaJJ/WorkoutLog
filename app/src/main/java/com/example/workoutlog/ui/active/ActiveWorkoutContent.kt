package com.example.workoutlog.ui.active

import androidx.compose.ui.text.style.TextOverflow
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.workoutlog.Database.Exercise
import com.example.workoutlog.Database.PreviousSet
import com.example.workoutlog.Database.WorkoutSet
import com.example.workoutlog.RestTimerService
import com.example.workoutlog.WorkoutViewModel
import com.example.workoutlog.ui.workouts.SetsList
import java.util.concurrent.TimeUnit
import kotlin.collections.emptyList
import kotlin.collections.listOf
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutContent(workoutId: Long, viewModel: WorkoutViewModel, onDiscarded: () -> Unit) {
    val exercises by viewModel.allExcercises.collectAsState(initial = listOf())
    val sets by viewModel.activeSets.collectAsState(initial = listOf())

    var expanded by remember { mutableStateOf(false) }
    // čuvamo id, a ne ceo Exercise, jer rememberSaveable ne zna da sačuva tvoju klasu
    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
    var reps by rememberSaveable { mutableStateOf("") }
    var weight by rememberSaveable { mutableStateOf("") }

    val selected = exercises.find { it.exerciseId == selectedId }
    val repsValue = reps.toIntOrNull()
    val weightValue = weight.toIntOrNull()

    val context = LocalContext.current

    // Timer settings are remembered between app launches
    val prefs = remember { context.getSharedPreferences("workout_prefs", Context.MODE_PRIVATE) }
    var timerEnabled by remember { mutableStateOf(prefs.getBoolean("rest_timer_enabled", true)) }
    var restSecondsText by remember {
        mutableStateOf(prefs.getInt("rest_timer_seconds", RestTimerService.DEFAULT_REST_SECONDS).toString())
    }

    val startTimer = {
        // shortService notifications are limited to ~3 minutes, so cap at 180 s
        val seconds = (restSecondsText.toIntOrNull() ?: RestTimerService.DEFAULT_REST_SECONDS).coerceIn(1, 180)
        context.startService(
            Intent(context, RestTimerService::class.java)
                .putExtra(RestTimerService.EXTRA_SECONDS, seconds)
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) startTimer() }

    val onSetAdded = {
        if (timerEnabled) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                startTimer()
            }
        }
    }


    val focusManager = LocalFocusManager.current
    var query by rememberSaveable { mutableStateOf("") }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    val suggestions = if (query.isBlank() || selected != null) emptyList()
    else exercises.filter { it.name.contains(query.trim(), ignoreCase = true) }.take(5)


    val previousSets by remember(selectedId, workoutId) {
        val id = selectedId
        if (id == null) flowOf(emptyList<PreviousSet>())
        else viewModel.getPreviousSets(
            exerciseId = id,
            currentWorkoutId = workoutId,
            since = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
        )
    }.collectAsState(initial = listOf())

    val lastSession = previousSets.filter { it.workoutId == previousSets.firstOrNull()?.workoutId }


    val todaySets = sets.filter { it.exerciseId == selectedId }
    val todayMax = todaySets.maxOfOrNull { it.weight }
    val lastMax = lastSession.maxOfOrNull { it.weight }
    val delta = if (todayMax != null && lastMax != null) todayMax - lastMax else null

    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }
    var setToEdit by remember { mutableStateOf<WorkoutSet?>(null) }

    // name of the workout that is currently active, shown at the top of the screen
    val allWorkouts by viewModel.allWorkoutsWithSets.collectAsState(initial = listOf())
    val workoutName = allWorkouts.find { it.workout.workoutId == workoutId }?.workout?.name ?: ""

    val stopTimer = { context.stopService(Intent(context, RestTimerService::class.java)) }


    Column(Modifier.fillMaxSize().padding(16.dp)) {

        Text(
            workoutName,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it; selectedId = null },
                label = { Text("Search exercise") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { showAddDialog = true }) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add new exercise",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }

        if (selected != null) {
            if (lastSession.isEmpty()) {
                Text(
                    "No sets of this exercise in the last 7 days",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            } else {
                val daysAgo = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - lastSession.first().date)
                Card(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            "Last time (${if (daysAgo == 0L) "earlier today" else "$daysAgo d ago"})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            lastSession.joinToString("  ·  ") { "${it.reps} × ${it.weight} kg" },
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    delta?.let {
                        val (label, color) = when {
                            it > 0 -> "▲ +$it kg" to MaterialTheme.colorScheme.secondary
                            it < 0 -> "▼ $it kg" to MaterialTheme.colorScheme.onSurfaceVariant
                            else -> "= same" to MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Text(label, color = color, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        suggestions.forEach { exercise ->
            Card(
                onClick = {
                    selectedId = exercise.exerciseId
                    query = exercise.name
                    focusManager.clearFocus()
                },
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            ) {
                Text(exercise.name, modifier = Modifier.padding(12.dp))
            }
        }

        if (query.isNotBlank() && selected == null && suggestions.isEmpty()) {
            Text(
                "No results. Add \"${query.trim()}\" with +",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (showAddDialog) {
            AddExerciseDialog(
                initialName = query.trim(),
                existingNames = exercises.map { it.name },
                onDismiss = { showAddDialog = false },
                onConfirm = { name ->
                    viewModel.addExercise(name) { newId ->
                        selectedId = newId
                        query = name
                    }
                    showAddDialog = false
                }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = reps,
                onValueChange = { reps = it },
                label = { Text("Reps") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it },
                label = { Text("Weight (kg)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Switch(
                checked = timerEnabled,
                onCheckedChange = { enabled ->
                    timerEnabled = enabled
                    prefs.edit().putBoolean("rest_timer_enabled", enabled).apply()
                    // turning the timer off also cancels one that is already running
                    if (!enabled) context.stopService(Intent(context, RestTimerService::class.java))
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onSecondary,
                    checkedTrackColor = MaterialTheme.colorScheme.secondary
                )
            )
            Text(
                "Rest timer",
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedTextField(
                value = restSecondsText,
                onValueChange = { input ->
                    val digits = input.filter { it.isDigit() }.take(3)
                    restSecondsText = digits
                    digits.toIntOrNull()?.let {
                        prefs.edit().putInt("rest_timer_seconds", it.coerceIn(1, 180)).apply()
                    }
                },
                enabled = timerEnabled,
                label = { Text("Seconds") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.width(120.dp)
            )
        }

        Button(
            onClick = {
                if (selected != null && repsValue != null && weightValue != null) {
                    viewModel.insertSet(
                        WorkoutSet(
                            workoutId = workoutId,
                            exerciseId = selected.exerciseId,
                            reps = repsValue,
                            weight = weightValue
                        )
                    )
                    reps = ""   // težinu ostavljamo, jer se često ponavlja
                }
                onSetAdded()
            },
            enabled = selected != null && repsValue != null && weightValue != null,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Add set") }

        Spacer(Modifier.height(16.dp))

        SetsList(
            sets, exercises,
            modifier = Modifier.weight(1f),
            onEditSet = { setToEdit = it }
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { showDiscardDialog = true },
                modifier = Modifier.weight(1f)
            ) { Text("Discard") }

            Button(
                onClick = {
                    stopTimer()
                    if (sets.isEmpty()) {
                        viewModel.discardWorkout()   // prazan trening nema smisla čuvati
                        onDiscarded()
                    } else {
                        viewModel.finishWorkout()
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("Finish") }
        }

        setToEdit?.let { current ->
            EditSetDialog(
                set = current,
                onDismiss = { setToEdit = null },
                onConfirm = { newReps, newWeight ->
                    viewModel.updateSet(current.copy(reps = newReps, weight = newWeight))
                    setToEdit = null
                }
            )
        }

        if (showDiscardDialog) {
            AlertDialog(
                onDismissRequest = { showDiscardDialog = false },
                title = { Text("Discard workout?") },
                text = { Text("The workout and all logged sets will be deleted.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDiscardDialog = false
                            stopTimer()
                            viewModel.discardWorkout()
                            onDiscarded()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) { Text("Discard") }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showDiscardDialog = false },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)
                    ) { Text("Continue workout") }
                }
            )
        }
    }
}
