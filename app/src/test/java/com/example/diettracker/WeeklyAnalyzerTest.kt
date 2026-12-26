package com.example.diettracker

import com.example.diettracker.analysis.WeeklyAnalyzer
import com.example.diettracker.data.ExerciseRecord
import com.example.diettracker.data.MealRecord
import com.example.diettracker.data.WeightRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WeeklyAnalyzerTest {

    private val today: LocalDate = LocalDate.of(2026, 12, 26)
    private val weekFrom = "2026-12-20"

    @Test
    fun weightChange_usesBaselineBeforeWeek() {
        val weights = listOf(
            WeightRecord(date = "2026-12-19", weightKg = 70.0f),
            WeightRecord(date = "2026-12-23", weightKg = 69.0f),
            WeightRecord(date = "2026-12-26", weightKg = 68.0f)
        )
        val result = WeeklyAnalyzer.analyze(weights, emptyList(), emptyList(), 65f, weekFrom, today)
        assertEquals(-2.0f, result.weightChangeKg!!, 0.001f)
        assertEquals(68.0f, result.currentWeightKg!!, 0.001f)
    }

    @Test
    fun exerciseAndRecordDaysAreCounted() {
        val weights = listOf(
            WeightRecord(date = "2026-12-22", weightKg = 70f),
            WeightRecord(date = "2026-12-26", weightKg = 69f)
        )
        val meals = listOf(
            MealRecord(date = "2026-12-25", name = "朝食", kcal = 400),
            MealRecord(date = "2026-12-26", name = "昼食", kcal = 700)
        )
        val exercises = listOf(
            ExerciseRecord(date = "2026-12-25", name = "ウォーキング", met = 3.5f, minutes = 30, burnedKcal = 105),
            ExerciseRecord(date = "2026-12-26", name = "ジョギング", met = 7f, minutes = 20, burnedKcal = 163),
            ExerciseRecord(date = "2026-12-26", name = "ストレッチ", met = 2.3f, minutes = 10, burnedKcal = 8)
        )
        val result = WeeklyAnalyzer.analyze(weights, meals, exercises, 65f, weekFrom, today)

        assertEquals(2, result.exerciseDays)          // 25日と26日
        assertEquals(3, result.recordedDays)          // 22, 25, 26日
        assertEquals(2, result.streakDays)            // 25→26日
        // 平均摂取 = (400+700)/7 = 157 (切り捨て)
        assertEquals(157, result.avgIntakeKcal)
        // 平均消費 = (105+163+8)/7 = 39.4... → 39
        assertEquals(39, result.avgBurnedKcal)
    }

    @Test
    fun losingAdviceIsGenerated() {
        val weights = listOf(
            WeightRecord(date = "2026-12-19", weightKg = 70.0f),
            WeightRecord(date = "2026-12-26", weightKg = 69.0f)
        )
        val result = WeeklyAnalyzer.analyze(weights, emptyList(), emptyList(), 65f, weekFrom, today)
        assertTrue(result.advices.any { it.contains("減量中") })
    }

    @Test
    fun goalAchievedAdviceIsGenerated() {
        val weights = listOf(WeightRecord(date = "2026-12-26", weightKg = 64.0f))
        val result = WeeklyAnalyzer.analyze(weights, emptyList(), emptyList(), 65f, weekFrom, today)
        assertTrue(result.advices.any { it.contains("達成") })
    }

    @Test
    fun noDataReturnsSingleAdvice() {
        val result = WeeklyAnalyzer.analyze(emptyList(), emptyList(), emptyList(), null, weekFrom, today)
        assertEquals(1, result.advices.size)
        assertEquals(0, result.recordedDays)
        assertEquals(0, result.streakDays)
    }
}
