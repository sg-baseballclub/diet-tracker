package com.example.diettracker.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserProfile::class,
        WeightRecord::class,
        MealRecord::class,
        ExerciseRecord::class,
        FoodPresetEntity::class,
        TimerPresetEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class DietDatabase : RoomDatabase() {
    abstract fun dietDao(): DietDao

    companion object {
        /** v2: 食事・タイマーのカスタムプリセットテーブルを追加(既存データは保持) */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS food_presets (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "name TEXT NOT NULL, " +
                        "kcal INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS timer_presets (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "label TEXT NOT NULL, " +
                        "prepareSec INTEGER NOT NULL, " +
                        "trainSec INTEGER NOT NULL, " +
                        "restSec INTEGER NOT NULL, " +
                        "rounds INTEGER NOT NULL)"
                )
            }
        }
    }
}
