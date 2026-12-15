package com.example.workoutlog.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.workoutlog.AddWorkoutDestination
import com.example.workoutlog.AllDestinations
import com.example.workoutlog.ProfileDestination
import com.example.workoutlog.StartDestination
import com.example.workoutlog.WorkoutDetailDestination
import com.example.workoutlog.WorkoutViewModel
import com.example.workoutlog.WorkoutsDestination
import com.example.workoutlog.ui.active.StartWorkoutScreen
import com.example.workoutlog.ui.profile.ProfileScreen
import com.example.workoutlog.ui.workouts.AddWorkout
import com.example.workoutlog.ui.workouts.WorkoutDetailScreen
import com.example.workoutlog.ui.workouts.WorkoutScreen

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
