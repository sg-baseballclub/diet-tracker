package com.example.diettracker.util

import kotlin.math.roundToInt

/** カロリー・BMI・目標達成率の計算をまとめたユーティリティ(単体テスト対象) */
object CalorieCalculator {

    /**
     * MET法による消費カロリー(kcal)。
     * 消費カロリー[kcal] = MET × 体重[kg] × 時間[h]
     */
    fun burnedKcal(met: Float, weightKg: Float, minutes: Int): Int =
        (met * weightKg * (minutes / 60f)).roundToInt()

    /** BMI = 体重[kg] ÷ 身長[m]²(身長が不正なら 0) */
    fun bmi(weightKg: Float, heightCm: Float): Float {
        if (heightCm <= 0f) return 0f
        val h = heightCm / 100f
        return weightKg / (h * h)
    }

    /**
     * 開始体重から目標体重までの到達率(%)。
     * 計算できない場合(開始=目標)は null。
     */
    fun progressPercent(startKg: Float, currentKg: Float, goalKg: Float): Int? {
        val total = startKg - goalKg
        if (total == 0f) return null
        return (((startKg - currentKg) / total) * 100f).toInt().coerceIn(0, 100)
    }
}
