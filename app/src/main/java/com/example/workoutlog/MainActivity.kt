package com.example.workoutlog

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import java.text.SimpleDateFormat
import java.util.Date
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import androidx.navigation.toRoute
import com.example.workoutlog.Database.Exercise
import com.example.workoutlog.Database.PreviousSet
import com.example.workoutlog.Database.UserProfile
import com.example.workoutlog.Database.Workout
import com.example.workoutlog.Database.WorkoutSet
import com.example.workoutlog.ui.theme.WorkoutLogTheme
import kotlinx.coroutines.flow.flowOf
import java.util.concurrent.TimeUnit
import kotlin.collections.emptyList
import kotlin.collections.listOf


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            WorkoutLogTheme {
                WorkoutLogApp()
            }
        }
    }
}

@Composable
fun WorkoutLogApp(){

    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()

    val viewModel: WorkoutViewModel = viewModel(factory = WorkoutViewModel.Factory)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar() {
                AllDestinations.forEach {destination ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                destination.icon,
                                contentDescription = destination.name
                            )
                        },
                        label = { Text(text = destination.name ?: "No") },
                        selected = currentBackStackEntry?.destination?.hasRoute(
                            destination::class
                        ) ?: false,
                        onClick = {
                            navController.navigate(route = destination) {
                                launchSingleTop = true
                                restoreState = true
                                popUpTo(route = WorkoutsDestination) {
                                    saveState = true
                                }
                            }
                        },

                    )
                }
            }
        },
        floatingActionButton = {
            if(currentBackStackEntry?.destination?.hasRoute(WorkoutsDestination::class) == true){
                FloatingActionButton(onClick = { navController.navigate(AddWorkoutDestination) }) {
                    Icon(Icons.Default.Add, contentDescription = "Add workout")
                }
            }
        }
    ) { innerPadding ->
        WorkoutLogNavHost(navController, Modifier.padding(innerPadding))
    }
}

@Composable
fun WorkoutLogNavHost(
    navController: NavHostController,
    modifier : Modifier
){
    NavHost(
        navController = navController,
        startDestination = StartDestination,
        modifier = modifier
    ){
        composable<WorkoutsDestination>{
            WorkoutScreen(navController = navController)
        }
        composable<StartDestination>{
            StartWorkoutScreen(
                onDiscarded = {
                    navController.navigate(WorkoutsDestination) {
                        launchSingleTop = true
                        restoreState = true
                        popUpTo(route = WorkoutsDestination) { saveState = true }
                    }
                }
            )
        }
        composable<ProfileDestination>{
            ProfileScreen()
        }
        composable<AddWorkoutDestination>{
            AddWorkout(onSaved = { navController.popBackStack() })
        }
        composable<WorkoutDetailDestination> { backStackEntry ->
            val args = backStackEntry.toRoute<WorkoutDetailDestination>()
            // args.workoutId
            WorkoutDetailScreen(args.workoutId, onClickArrowBack =  {navController.navigate(WorkoutsDestination)})
        }
    }
}

@Composable
fun StartWorkoutScreen(
    viewModel: WorkoutViewModel = viewModel(factory = WorkoutViewModel.Factory,),
    onDiscarded: () -> Unit
){
    val activeId by viewModel.activeWorkoutId.collectAsState()
    val id = activeId

    if(activeId == null){

        var name by rememberSaveable { mutableStateOf("") }

        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Workout name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { viewModel.startWorkout(name.trim()) },
                enabled = name.isNotBlank()
            ) { Text("Start workout") }
        }
    }else{
        ActiveWorkoutContent(workoutId = id?.toLong() ?: -1, viewModel = viewModel, onDiscarded)
    }

}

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

    val stopTimer = { context.stopService(Intent(context, RestTimerService::class.java)) }


    Column(Modifier.fillMaxSize().padding(16.dp)) {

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

        SetsList(sets, exercises, modifier = Modifier.weight(1f))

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


@Composable
fun SetsList(sets: List<WorkoutSet>, exercises: List<Exercise>, modifier: Modifier = Modifier) {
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
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Set ${index + 1}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${set.reps} × ${set.weight} kg", color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkoutScreen(
    viewModel : WorkoutViewModel = viewModel(factory = WorkoutViewModel.Factory),
    navController : NavHostController
){
    val workouts by viewModel.allWorkoutsWithSets.collectAsState(initial = listOf())
    var workoutToDelete by remember { mutableStateOf<Workout?>(null) }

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
                    IconButton(onClick = { workoutToDelete = item.workout }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete workout")
                    }
                }

            }
        }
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
fun AddWorkout(
    onSaved: () -> Unit,
    viewModel: WorkoutViewModel = viewModel(factory = WorkoutViewModel.Factory)
) {
    // remember čuva vrednost između recomposition-a, mutableStateOf kaže Compose-u
    // da iscrta ponovo kad se vrednost promeni
    var name by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Add workout", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Workout name") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )

        Button(
            onClick = {
                viewModel.insert(
                    Workout(name = name.trim(), date = System.currentTimeMillis())
                )
                onSaved()
            },
            enabled = name.isNotBlank()
        ) {
            Text("Save")
        }
    }
}

@Composable
fun AddExerciseDialog(
    initialName: String,
    existingNames: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    val trimmed = name.trim()
    val duplicate = existingNames.any { it.equals(trimmed, ignoreCase = true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New exercise") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Exercise name") },
                singleLine = true,
                isError = duplicate,
                supportingText = { if (duplicate) Text("Exercise already exists") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                    focusedLabelColor = MaterialTheme.colorScheme.secondary,
                    cursorColor = MaterialTheme.colorScheme.secondary
                )
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(trimmed) },
                enabled = trimmed.isNotEmpty() && !duplicate,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun formatDate(millis: Long): String =
    SimpleDateFormat("dd.MM.yyyy", LocalLocale.current.platformLocale).format(Date(millis))

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ProfileScreen(
    viewModel: WorkoutViewModel = viewModel(factory = WorkoutViewModel.Factory)
) {
    val profile by viewModel.profile.collectAsState(initial = null)
    val favorites by viewModel.favoriteMaxes.collectAsState(initial = listOf())
    val exercises by viewModel.allExcercises.collectAsState(initial = listOf())

    // ključ = profile: kad podaci stignu iz baze, polja se popune sačuvanim vrednostima
    var height by rememberSaveable(profile) { mutableStateOf(profile?.heightCm?.toString() ?: "") }
    var weight by rememberSaveable(profile) { mutableStateOf(profile?.weightKg?.toString() ?: "") }
    var age by rememberSaveable(profile) { mutableStateOf(profile?.age?.toString() ?: "") }
    var sex by rememberSaveable(profile) { mutableStateOf<String?>(profile?.sex) }
    var showAddFavorite by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Profile", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        }

        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = height,
                            onValueChange = { height = it },
                            label = { Text("Height (cm)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = weight,
                            onValueChange = { weight = it },
                            label = { Text("Weight (kg)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it },
                        label = { Text("Age") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Male", "Female", "Other").forEach { option ->
                            FilterChip(
                                selected = sex == option,
                                onClick = { sex = option },
                                label = { Text(option) }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            viewModel.saveProfile(
                                UserProfile(
                                    heightCm = height.toIntOrNull(),
                                    weightKg = weight.replace(',', '.').toDoubleOrNull(),
                                    age = age.toIntOrNull(),
                                    sex = sex
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save") }
                }
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Favorite exercises", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                IconButton(onClick = { showAddFavorite = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add favorite exercise", tint = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        if (favorites.isEmpty()) {
            item {
                Text("No favorite exercises yet. Add some with +.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        items(favorites, key = { it.exerciseId }) { fav ->
            Card(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(start = 16.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(fav.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            fav.maxWeight?.let { "Record: $it kg" } ?: "No sets yet",
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(onClick = { viewModel.setFavorite(fav.exerciseId, false) }) {
                        Icon(Icons.Default.Star, contentDescription = "Remove from favorites", tint = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
    }

    if (showAddFavorite) {
        AddFavoriteDialog(
            candidates = exercises.filter { !it.isFavorite },
            onDismiss = { showAddFavorite = false },
            onPick = {
                viewModel.setFavorite(it.exerciseId, true)
                showAddFavorite = false
            }
        )
    }
}

@Composable
fun AddFavoriteDialog(
    candidates: List<Exercise>,
    onDismiss: () -> Unit,
    onPick: (Exercise) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val matches = candidates.filter { it.name.contains(query.trim(), ignoreCase = true) }

    val accent = MaterialTheme.colorScheme.secondary

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add favorite exercise") },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        focusedLabelColor = accent,
                        focusedLeadingIconColor = accent,
                        cursorColor = accent
                    )
                )
                LazyColumn(Modifier.heightIn(max = 240.dp).padding(top = 8.dp)) {
                    items(matches, key = { it.exerciseId }) { exercise ->
                        Text(
                            exercise.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPick(exercise) }
                                .padding(vertical = 12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = accent)
            ) { Text("Close") }
        }
    )
}

