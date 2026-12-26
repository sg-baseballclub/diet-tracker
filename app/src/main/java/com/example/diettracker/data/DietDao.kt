package com.example.diettracker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface DietDao {

    // ---- プロフィール ----
    @Query("SELECT * FROM user_profile LIMIT 1")
    fun profile(): Flow<UserProfile?>

    @Upsert
    suspend fun upsertProfile(profile: UserProfile)

    // ---- 体重 ----
    @Query("SELECT * FROM weight_records WHERE userId = :userId ORDER BY date ASC, id ASC")
    fun weights(userId: String): Flow<List<WeightRecord>>

    @Insert
    suspend fun insert(record: WeightRecord): Long

    @Query("DELETE FROM weight_records WHERE id = :id")
    suspend fun deleteWeight(id: Long)

    // ---- 食事 ----
    @Query("SELECT * FROM meal_records WHERE userId = :userId AND date = :date ORDER BY createdAtMillis ASC")
    fun mealsOn(userId: String, date: String): Flow<List<MealRecord>>

    @Insert
    suspend fun insert(record: MealRecord): Long

    @Query("DELETE FROM meal_records WHERE id = :id")
    suspend fun deleteMeal(id: Long)

    @Query("SELECT * FROM meal_records WHERE userId = :userId AND date BETWEEN :from AND :to ORDER BY date ASC, createdAtMillis ASC")
    fun mealsBetween(userId: String, from: String, to: String): Flow<List<MealRecord>>

    @Query("SELECT * FROM exercise_records WHERE userId = :userId AND date BETWEEN :from AND :to ORDER BY date ASC, id ASC")
    fun exercisesBetween(userId: String, from: String, to: String): Flow<List<ExerciseRecord>>

    // ---- 運動 ----
    @Query("SELECT * FROM exercise_records WHERE userId = :userId AND date = :date ORDER BY id ASC")
    fun exercisesOn(userId: String, date: String): Flow<List<ExerciseRecord>>

    @Insert
    suspend fun insert(record: ExerciseRecord): Long

    @Query("DELETE FROM exercise_records WHERE id = :id")
    suspend fun deleteExercise(id: Long)

    // ---- 食事プリセット ----
    @Query("SELECT * FROM food_presets ORDER BY id")
    fun foodPresets(): Flow<List<FoodPresetEntity>>

    @Query("SELECT COUNT(*) FROM food_presets")
    suspend fun foodPresetCount(): Int

    @Insert
    suspend fun insertFoodPreset(preset: FoodPresetEntity): Long

    @Query("DELETE FROM food_presets WHERE id = :id")
    suspend fun deleteFoodPreset(id: Long)

    // ---- タイマープリセット ----
    @Query("SELECT * FROM timer_presets ORDER BY id")
    fun timerPresets(): Flow<List<TimerPresetEntity>>

    @Query("SELECT COUNT(*) FROM timer_presets")
    suspend fun timerPresetCount(): Int

    @Insert
    suspend fun insertTimerPreset(preset: TimerPresetEntity): Long

    @Query("DELETE FROM timer_presets WHERE id = :id")
    suspend fun deleteTimerPreset(id: Long)
}
