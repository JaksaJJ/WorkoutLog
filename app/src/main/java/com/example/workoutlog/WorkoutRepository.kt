package com.example.workoutlog

import com.example.workoutlog.Database.Exercise
import com.example.workoutlog.Database.UserProfile
import com.example.workoutlog.Database.Workout
import com.example.workoutlog.Database.WorkoutDAO
import com.example.workoutlog.Database.WorkoutSet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WorkoutRepository(private val workoutDAO: WorkoutDAO) {

    val allWorkoutsWithSets = workoutDAO.getWorkoutsWithSets()

    // The repository is a singleton (created in Application), so the active workout
    // is shared between all ViewModel instances (each screen has its own)
    private val _activeWorkoutId = MutableStateFlow<Long?>(null)
    val activeWorkoutId: StateFlow<Long?> = _activeWorkoutId.asStateFlow()
    fun setActiveWorkout(id: Long?) { _activeWorkoutId.value = id }

    suspend fun updateSet(set: WorkoutSet) = workoutDAO.updateSet(set)

    // Creates a new workout with a copy of all sets of the source workout
    suspend fun copyWorkout(sourceId: Long, name: String, date: Long): Long {
        val sourceSets = workoutDAO.getSetsOnce(sourceId)
        val newId = workoutDAO.insertWorkout(Workout(name = name, date = date))
        workoutDAO.insertSets(sourceSets.map { it.copy(id = 0, workoutId = newId) })
        return newId
    }

    fun getSetsForWorkout(id: Long) = workoutDAO.getAllSetsForWorkout(id)

    val allExercises = workoutDAO.getAllExercises()

    suspend fun insertExercise(exercise: Exercise): Long = workoutDAO.insertExercise(exercise)

    // WorkoutRepository
    suspend fun deleteWorkoutById(id: Long) = workoutDAO.deleteWorkoutById(id)
    fun getPreviousSets(exerciseId: Long, currentWorkoutId: Long, since: Long) =
        workoutDAO.getPreviousSets(exerciseId, currentWorkoutId, since)

    suspend fun insertSet(set: WorkoutSet) = workoutDAO.insertSet(set)

    suspend fun insertWorkout(workout: Workout): Long = workoutDAO.insertWorkout(workout)

    suspend fun deleteWorkout(workout: Workout) = workoutDAO.deleteWorkout(workout)

    val profile = workoutDAO.getProfile()
    val favoriteMaxes = workoutDAO.getFavoriteMaxes()
    suspend fun saveProfile(profile: UserProfile) = workoutDAO.saveProfile(profile)
    suspend fun setFavorite(id: Long, favorite: Boolean) = workoutDAO.setFavorite(id, favorite)

}