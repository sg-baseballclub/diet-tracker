package com.example.diettracker

import com.example.diettracker.analysis.GeminiAnalyzer
import com.example.diettracker.analysis.WeeklyAnalysis
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiAnalyzerTest {

    private val analysis = WeeklyAnalysis(
        weightChangeKg = -0.8f,
        currentWeightKg = 69.2f,
        goalKg = 65f,
        avgIntakeKcal = 1850,
        avgBurnedKcal = 220,
        avgBalanceKcal = 1630,
        exerciseDays = 3,
        recordedDays = 6,
        streakDays = 4,
        advices = emptyList()
    )

    @Test
    fun promptContainsWeeklyFigures() {
        val prompt = GeminiAnalyzer.buildPrompt(analysis)
        assertTrue(prompt.contains("-0.8kg"))
        assertTrue(prompt.contains("1850kcal"))
        assertTrue(prompt.contains("3日/週"))
        assertTrue(prompt.contains("69.2kg"))
    }

    @Test
    fun promptHandlesMissingValues() {
        val prompt = GeminiAnalyzer.buildPrompt(
            analysis.copy(weightChangeKg = null, currentWeightKg = null, goalKg = null)
        )
        assertTrue(prompt.contains("判定不能"))
        assertTrue(prompt.contains("未記録"))
        assertTrue(prompt.contains("未設定"))
    }

    @Test
    fun promptAsksBulletedJapaneseOutput() {
        val prompt = GeminiAnalyzer.buildPrompt(analysis)
        assertTrue(prompt.contains("「・」"))
        assertTrue(prompt.contains("コーチ"))
    }

    @Test
    fun estimatePromptContainsMealName() {
        val prompt = GeminiAnalyzer.estimatePrompt("ラーメン")
        assertTrue(prompt.contains("ラーメン"))
        assertTrue(prompt.contains("整数"))
    }

    @Test
    fun parseEstimatedKcal_readsFirstInteger() {
        assertEquals(486, GeminiAnalyzer.parseEstimatedKcal("約 486 kcal です"))
        assertEquals(120, GeminiAnalyzer.parseEstimatedKcal("120"))
        assertNull(GeminiAnalyzer.parseEstimatedKcal("わかりません"))
        assertNull(GeminiAnalyzer.parseEstimatedKcal(""))
    }
}
