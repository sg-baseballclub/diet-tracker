package com.example.diettracker.di

import android.content.Context
import androidx.room.Room
import com.example.diettracker.data.DietDatabase
import com.example.diettracker.data.DietRepository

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
            ).build().also { database = it }
        }

    fun repository(context: Context): DietRepository =
        DietRepository(database(context).dietDao())
}
