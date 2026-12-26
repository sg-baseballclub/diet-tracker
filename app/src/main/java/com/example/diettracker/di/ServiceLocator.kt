package com.example.diettracker.di

import android.content.Context
import androidx.room.Room
import com.example.diettracker.data.DietDatabase
import com.example.diettracker.data.DietRepository
import com.example.diettracker.data.Presets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 軽量な依存関係の束ね役。
 * Hilt などの DI フレームワークに置き換え可能な構成にしてあります。
 */
object ServiceLocator {

    @Volatile
    private var database: DietDatabase? = null

    fun database(context: Context): DietDatabase =
        database ?: synchronized(this) {
            database ?: Room.databaseBuilder(
                context.applicationContext,
                DietDatabase::class.java,
                "diet_tracker.db"
            )
                .addMigrations(DietDatabase.MIGRATION_1_2)
                .build()
                .also { db -> seedDefaults(db); database = db }
        }

    /** プリセットが空のときだけデフォルトを投入(2回目以降の起動では何もしない) */
    private fun seedDefaults(db: DietDatabase) {
        CoroutineScope(Dispatchers.IO).launch {
            val dao = db.dietDao()
            if (dao.foodPresetCount() == 0) {
                Presets.foods.forEach { dao.insertFoodPreset(it) }
            }
            if (dao.timerPresetCount() == 0) {
                Presets.timerDefaults.forEach { dao.insertTimerPreset(it) }
            }
        }
    }

    fun repository(context: Context): DietRepository =
        DietRepository(database(context).dietDao())
}
