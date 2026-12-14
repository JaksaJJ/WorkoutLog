package com.example.workoutlog.Database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val heightCm: Int? = null,
    val weightKg: Double? = null,
    val age: Int? = null,
    val sex: String? = null
)
