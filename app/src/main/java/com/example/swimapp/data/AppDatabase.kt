package com.example.swimapp.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        SwimExerciseEntity::class,
        SwimGuideEntity::class,
        UserProfileEntity::class,
        PlannedWorkoutEntity::class,
        WorkoutLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun swimExerciseDao(): SwimExerciseDao
    abstract fun swimTrackerDao(): SwimTrackerDao
}