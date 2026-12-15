package com.example.workoutlog.ui.active

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.workoutlog.Database.Workout
import com.example.workoutlog.WorkoutViewModel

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
