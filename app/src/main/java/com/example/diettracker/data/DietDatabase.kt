package com.example.diettracker.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [UserProfile::class, WeightRecord::class, MealRecord::class, ExerciseRecord::class],
    version = 1,
    exportSchema = false
)
abstract class DietDatabase : RoomDatabase() {
    abstract fun dietDao(): DietDao
}
