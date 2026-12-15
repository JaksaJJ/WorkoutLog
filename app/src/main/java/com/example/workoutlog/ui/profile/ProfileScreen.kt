package com.example.workoutlog.ui.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.workoutlog.Database.Exercise
import com.example.workoutlog.Database.UserProfile
import com.example.workoutlog.WorkoutViewModel
import kotlin.collections.listOf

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
