package com.example.workoutlog.Database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Database(entities = [Workout::class, Exercise::class, WorkoutSet::class, UserProfile::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun workoutDao(): WorkoutDAO

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "workout_database"
                ).addCallback(WorkoutDatabaseCallback(scope)).build()

                INSTANCE = instance
                // return instance
                return@synchronized instance
            }
        }
    }

    private class WorkoutDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch { populateDatabase(database.workoutDao()) }
            }
        }

        suspend fun populateDatabase(workoutDao: WorkoutDAO) {
            listOf("Bench Press", "Squat", "Deadlift", "Overhead Press", "Barbell Row", "Pull Up")
                .forEach { workoutDao.insertExercise(Exercise(name = it)) }
        }
    }
}
