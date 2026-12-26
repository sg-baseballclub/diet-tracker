package com.example.diettracker.data

import com.example.diettracker.util.CalorieCalculator
import kotlinx.coroutines.flow.Flow

/**
 * UI とデータ層の仲介。
 * 複数ユーザー対応やバックエンド同期に拡張する際は、
 * このクラスをインターフェース化して実装を差し替えます。
 */
class DietRepository(private val dao: DietDao) {

    fun profile(): Flow<UserProfile?> = dao.profile()

    suspend fun saveProfile(profile: UserProfile) = dao.upsertProfile(profile)

    fun weights(userId: String = CURRENT_USER_ID): Flow<List<WeightRecord>> =
        dao.weights(userId)

    fun mealsOn(date: String, userId: String = CURRENT_USER_ID): Flow<List<MealRecord>> =
        dao.mealsOn(userId, date)

    fun exercisesOn(date: String, userId: String = CURRENT_USER_ID): Flow<List<ExerciseRecord>> =
        dao.exercisesOn(userId, date)

    fun mealsBetween(from: String, to: String, userId: String = CURRENT_USER_ID): Flow<List<MealRecord>> =
        dao.mealsBetween(userId, from, to)

    fun exercisesBetween(from: String, to: String, userId: String = CURRENT_USER_ID): Flow<List<ExerciseRecord>> =
        dao.exercisesBetween(userId, from, to)

    suspend fun addWeight(date: String, weightKg: Float, memo: String = "") {
        dao.insert(WeightRecord(date = date, weightKg = weightKg, memo = memo))
    }

    suspend fun deleteWeight(id: Long) = dao.deleteWeight(id)

    suspend fun addMeal(date: String, name: String, kcal: Int) {
        dao.insert(MealRecord(date = date, name = name, kcal = kcal))
    }

    suspend fun deleteMeal(id: Long) = dao.deleteMeal(id)

    suspend fun addExercise(date: String, name: String, met: Float, minutes: Int, bodyWeightKg: Float) {
        dao.insert(
            ExerciseRecord(
                date = date,
                name = name,
                met = met,
                minutes = minutes,
                burnedKcal = CalorieCalculator.burnedKcal(met, bodyWeightKg, minutes)
            )
        )
    }

    suspend fun deleteExercise(id: Long) = dao.deleteExercise(id)

    // ---- 食事プリセット ----
    fun foodPresets(): Flow<List<FoodPresetEntity>> = dao.foodPresets()

    suspend fun addFoodPreset(name: String, kcal: Int) {
        dao.insertFoodPreset(FoodPresetEntity(name = name, kcal = kcal))
    }

    suspend fun deleteFoodPreset(id: Long) = dao.deleteFoodPreset(id)

    // ---- タイマープリセット ----
    fun timerPresets(): Flow<List<TimerPresetEntity>> = dao.timerPresets()

    suspend fun addTimerPreset(label: String, prepareSec: Int, trainSec: Int, restSec: Int, rounds: Int) {
        dao.insertTimerPreset(
            TimerPresetEntity(
                label = label,
                prepareSec = prepareSec,
                trainSec = trainSec,
                restSec = restSec,
                rounds = rounds
            )
        )
    }

    suspend fun deleteTimerPreset(id: Long) = dao.deleteTimerPreset(id)
}
