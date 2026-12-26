package com.example.diettracker

import com.example.diettracker.util.CalorieCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class CalorieCalculatorTest {

    @Test
    fun burnedKcal_walk30min_60kg() {
        // MET 3.5 × 60kg × 0.5h = 105 kcal
        assertEquals(105, CalorieCalculator.burnedKcal(3.5f, 60f, 30))
    }

    @Test
    fun burnedKcal_jog20min_70kg() {
        // MET 7.0 × 70kg × 1/3h = 163.33... → 163
        assertEquals(163, CalorieCalculator.burnedKcal(7.0f, 70f, 20))
    }

    @Test
    fun bmi_60kg_170cm() {
        // 60 / 1.7^2 = 20.758...
        val bmi = CalorieCalculator.bmi(60f, 170f)
        assertEquals(20.76f, bmi, 0.01f)
    }

    @Test
    fun bmi_invalidHeight_returnsZero() {
        assertEquals(0f, CalorieCalculator.bmi(60f, 0f), 0.001f)
    }

    @Test
    fun progress_70to68_goal65() {
        // (70-68)/(70-65) = 40%
        assertEquals(40, CalorieCalculator.progressPercent(70f, 68f, 65f))
    }

    @Test
    fun progress_atGoal_is100() {
        assertEquals(100, CalorieCalculator.progressPercent(70f, 65f, 65f))
    }

    @Test
    fun progress_startEqualsGoal_isNull() {
        assertEquals(null, CalorieCalculator.progressPercent(65f, 65f, 65f))
    }
}
