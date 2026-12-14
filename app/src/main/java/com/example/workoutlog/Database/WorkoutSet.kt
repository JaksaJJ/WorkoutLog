package com.example.workoutlog.Database

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey


@Entity(
    tableName = "workout_sets",
        foreignKeys = [
            ForeignKey(
                entity = Workout::class,
                parentColumns = ["workoutId"],
                childColumns = ["workoutId"],
                onDelete = ForeignKey.CASCADE
            ),
            ForeignKey(
                entity = Exercise::class,
                parentColumns = ["exerciseId"],
                childColumns = ["exerciseId"],
                onDelete = ForeignKey.NO_ACTION
            )
        // drugi ForeignKey ka Exercise: ti ga napiši
    ],
    indices = [Index("workoutId"), Index("exerciseId")]
)
data class WorkoutSet(
    @PrimaryKey(autoGenerate = true) val id : Long = 0,

    val workoutId : Long,
    val exerciseId : Long,

    val reps : Int,
    val weight: Int
)