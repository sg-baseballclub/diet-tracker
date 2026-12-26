package com.example.diettracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * プロフィール(身長・目標体重)。現在は単一ユーザーなので id=1 の1行のみ。
 * 将来の複数ユーザー拡張時は userId を持つテーブルに発展させます。
 */
@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val heightCm: Float = 0f,
    val goalWeightKg: Float = 0f
)

/** 体重記録 */
@Entity(tableName = "weight_records")
data class WeightRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String = CURRENT_USER_ID,
    /** yyyy-MM-dd */
    val date: String,
    val weightKg: Float,
    val memo: String = ""
)

/** 食事記録 */
@Entity(tableName = "meal_records")
data class MealRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String = CURRENT_USER_ID,
    /** yyyy-MM-dd */
    val date: String,
    val name: String,
    val kcal: Int,
    val createdAtMillis: Long = System.currentTimeMillis()
)

/** 運動記録(消費カロリーは MET法で計算済みの値を保存) */
@Entity(tableName = "exercise_records")
data class ExerciseRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String = CURRENT_USER_ID,
    /** yyyy-MM-dd */
    val date: String,
    val name: String,
    val met: Float,
    val minutes: Int,
    val burnedKcal: Int
)

/** 将来の複数ユーザー拡張用。現在はすべて "me" に固定。 */
const val CURRENT_USER_ID = "me"

/** 食事プリセット(ユーザーが追加・削除できる) */
@Entity(tableName = "food_presets")
data class FoodPresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val kcal: Int
)

/** タイマープリセット(ユーザーが追加・削除できる) */
@Entity(tableName = "timer_presets")
data class TimerPresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val prepareSec: Int,
    val trainSec: Int,
    val restSec: Int,
    val rounds: Int
)
