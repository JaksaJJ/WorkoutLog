package com.example.workoutlog.Database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow


@Dao
interface WorkoutDAO {

    @Query("SELECT * FROM workout ORDER BY date DESC")
    fun getAllWorkouts(): Flow<List<Workout>>

    @Query("SELECT * FROM workout_sets WHERE workoutId = :id ORDER BY id")
    fun getAllSetsForWorkout(id : Long): Flow<List<WorkoutSet>>

    // One-shot read (not a Flow), used when copying a workout
    @Query("SELECT * FROM workout_sets WHERE workoutId = :id ORDER BY id")
    suspend fun getSetsOnce(id: Long): List<WorkoutSet>

    @Insert
    suspend fun insertSets(sets: List<WorkoutSet>)

    @Update
    suspend fun updateSet(set: WorkoutSet)

    @Insert
    suspend fun insertWorkout(workout: Workout): Long   // vraća novi id

    @Query("DELETE FROM workout WHERE workoutId = :id")
    suspend fun deleteWorkoutById(id: Long)

    @Insert
    suspend fun insertExercise(exercise: Exercise): Long

    @Insert
    suspend fun insertSet(set: WorkoutSet)

    @Transaction
    @Query("SELECT * FROM workout ORDER BY date DESC")
    fun getWorkoutsWithSets(): Flow<List<WorkoutWithSets>>

    @Query("SELECT * FROM exercise ORDER BY name")
    fun getAllExercises(): Flow<List<Exercise>>

    @Delete
    suspend fun deleteWorkout(workout : Workout)

    @Query("""
    SELECT ws.workoutId AS workoutId, ws.reps AS reps, ws.weight AS weight, w.date AS date
    FROM workout_sets ws
    INNER JOIN workout w ON w.workoutId = ws.workoutId
    WHERE ws.exerciseId = :exerciseId
      AND ws.workoutId != :currentWorkoutId
      AND w.date >= :since
    ORDER BY w.date DESC, ws.id ASC
""")
    fun getPreviousSets(exerciseId: Long, currentWorkoutId: Long, since: Long): Flow<List<PreviousSet>>


    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: UserProfile)

    @Query("UPDATE exercise SET isFavorite = :favorite WHERE exerciseId = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("""
    SELECT e.exerciseId AS exerciseId, e.name AS name, MAX(ws.weight) AS maxWeight
    FROM exercise e
    LEFT JOIN workout_sets ws ON ws.exerciseId = e.exerciseId
    WHERE e.isFavorite = 1
    GROUP BY e.exerciseId
""")
    fun getFavoriteMaxes(): Flow<List<ExerciseMax>>
}

data class ExerciseMax(val exerciseId: Long, val name: String, val maxWeight: Int?)