package com.example.workoutlog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.workoutlog.Database.Exercise
import com.example.workoutlog.Database.UserProfile
import com.example.workoutlog.Database.Workout
import com.example.workoutlog.Database.WorkoutSet
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

data class UiState(
    val currWorkoutOverview : Workout = Workout(name = "", date = -1)
)

class WorkoutViewModel(private val workoutRepository: WorkoutRepository) : ViewModel() {

    val allWorkoutsWithSets = workoutRepository.allWorkoutsWithSets

    val allExcercises = workoutRepository.allExercises

    fun addExercise(name: String, onAdded: (Long) -> Unit) = viewModelScope.launch {
        val id = workoutRepository.insertExercise(Exercise(name = name))
        onAdded(id)
    }

    fun insert(workout: Workout) = viewModelScope.launch {
        workoutRepository.insertWorkout(workout)
    }

    fun insertSet(set: WorkoutSet) = viewModelScope.launch {
        workoutRepository.insertSet(set)
    }

    fun discardWorkout() = viewModelScope.launch {
        val id = activeWorkoutId.value ?: return@launch
        workoutRepository.setActiveWorkout(null)   // prvo ekran prelazi u "nema aktivnog treninga"
        workoutRepository.deleteWorkoutById(id)
    }

    fun getSetsForWorkout(id: Long) = workoutRepository.getSetsForWorkout(id)


    val activeWorkoutId = workoutRepository.activeWorkoutId

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeSets: Flow<List<WorkoutSet>> = activeWorkoutId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else workoutRepository.getSetsForWorkout(id)
    }

    fun startWorkout(name: String) = viewModelScope.launch {
        val id = workoutRepository.insertWorkout(
            Workout(name = name, date = System.currentTimeMillis())
        )
        workoutRepository.setActiveWorkout(id)
    }

    fun finishWorkout() { workoutRepository.setActiveWorkout(null) }

    // Starts a new active workout that contains copies of all sets of an existing one
    fun copyWorkout(sourceId: Long, name: String) = viewModelScope.launch {
        val newId = workoutRepository.copyWorkout(sourceId, name, System.currentTimeMillis())
        workoutRepository.setActiveWorkout(newId)
    }

    fun updateSet(set: WorkoutSet) = viewModelScope.launch {
        workoutRepository.updateSet(set)
    }

    fun deleteWorkout(workout: Workout) = viewModelScope.launch {
        workoutRepository.deleteWorkout(workout)
        if (activeWorkoutId.value == workout.workoutId) workoutRepository.setActiveWorkout(null)

    }

    fun getPreviousSets(exerciseId: Long, currentWorkoutId: Long, since: Long) =
        workoutRepository.getPreviousSets(exerciseId, currentWorkoutId, since)

    val profile = workoutRepository.profile
    val favoriteMaxes = workoutRepository.favoriteMaxes

    fun saveProfile(profile: UserProfile) = viewModelScope.launch {
        workoutRepository.saveProfile(profile)
    }
    fun setFavorite(id: Long, favorite: Boolean) = viewModelScope.launch {
        workoutRepository.setFavorite(id, favorite)
    }



    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = (this[APPLICATION_KEY] as WorkoutApplication).repository
                return@initializer WorkoutViewModel(repository)
            }
        }
    }
}