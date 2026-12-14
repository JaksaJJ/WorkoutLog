package com.example.workoutlog

import com.example.workoutlog.Database.Exercise
import com.example.workoutlog.Database.UserProfile
import com.example.workoutlog.Database.Workout
import com.example.workoutlog.Database.WorkoutDAO
import com.example.workoutlog.Database.WorkoutSet

class WorkoutRepository(private val workoutDAO: WorkoutDAO) {

    val allWorkoutsWithSets = workoutDAO.getWorkoutsWithSets()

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