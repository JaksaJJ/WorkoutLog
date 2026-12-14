package com.example.workoutlog.Database

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "workout"
)
data class Workout(
    @PrimaryKey(autoGenerate = true) val workoutId : Long = 0,
    val name : String,
    val date : Long
)


data class WorkoutWithSets(
    @Embedded val workout: Workout,
    @Relation(
        parentColumn = "workoutId",   // kolona u Workout
        entityColumn = "workoutId"    // kolona u WorkoutSet
    )
    val sets: List<WorkoutSet>
)