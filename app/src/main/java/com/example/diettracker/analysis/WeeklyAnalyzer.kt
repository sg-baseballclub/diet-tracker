package com.example.diettracker.analysis

import com.example.diettracker.data.ExerciseRecord
import com.example.diettracker.data.MealRecord
import com.example.diettracker.data.WeightRecord
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

/** 1週間の記録を集計した分析結果 */
data class WeeklyAnalysis(
    /** 週内の体重変化(マイナス=減量)。判定不能なら null */
    val weightChangeKg: Float?,
    val currentWeightKg: Float?,
    val goalKg: Float?,
    /** 1日平均の摂取カロリー(7日で割った値) */
    val avgIntakeKcal: Int,
    /** 1日平均の消費カロリー */
    val avgBurnedKcal: Int,
    /** 1日平均のカロリー収支(摂取−消費) */
    val avgBalanceKcal: Int,
    /** 運動を記録した日数 */
    val exerciseDays: Int,
    /** 何らかの記録があった日数 */
    val recordedDays: Int,
    /** 今日(または昨日)から連続で記録している日数 */
    val streakDays: Int,
    /** 次週へのアドバイス一覧 */
    val advices: List<String>
)

/**
 * 1週間の食事・運動・体重の記録をルールベースで分析し、
 * 次週へのアドバイスを生成するローカルAIエンジン(端末内で完結・オフライン)。
 */
object WeeklyAnalyzer {

    fun analyze(
        weights: List<WeightRecord>,
        weekMeals: List<MealRecord>,
        weekExercises: List<ExerciseRecord>,
        goalKg: Float?,
        weekFromDb: String,
        today: LocalDate = LocalDate.now()
    ): WeeklyAnalysis {
        val current = weights.lastOrNull()?.weightKg
        val inWeek = weights.any { it.date >= weekFromDb }
        val baseline = weights.lastOrNull { it.date < weekFromDb }?.weightKg
            ?: weights.firstOrNull { it.date >= weekFromDb }?.weightKg
        val change = if (inWeek && weights.size >= 2 && current != null && baseline != null) {
            current - baseline
        } else null

        val avgIntake = (weekMeals.sumOf { it.kcal } / 7.0).roundToInt()
        val avgBurned = (weekExercises.sumOf { it.burnedKcal } / 7.0).roundToInt()
        val avgBalance = avgIntake - avgBurned

        val allDates = (weights.map { it.date } +
            weekMeals.map { it.date } +
            weekExercises.map { it.date }).toSet()
        val recordedDays = allDates.count { it >= weekFromDb }
        val exerciseDays = weekExercises.map { it.date }.distinct().size

        // 連続記録日数(今日が未記録なら昨日起点)
        var day = today
        if (day.dbString() !in allDates) day = today.minusDays(1)
        var streak = 0
        while (day.dbString() in allDates) {
            streak++
            day = day.minusDays(1)
        }

        return WeeklyAnalysis(
            weightChangeKg = change,
            currentWeightKg = current,
            goalKg = goalKg,
            avgIntakeKcal = avgIntake,
            avgBurnedKcal = avgBurned,
            avgBalanceKcal = avgBalance,
            exerciseDays = exerciseDays,
            recordedDays = recordedDays,
            streakDays = streak,
            advices = buildAdvices(change, current, goalKg, avgBalance, exerciseDays, recordedDays, streak)
        )
    }

    private fun buildAdvices(
        change: Float?,
        current: Float?,
        goalKg: Float?,
        avgBalance: Int,
        exerciseDays: Int,
        recordedDays: Int,
        streak: Int
    ): List<String> {
        if (recordedDays == 0 && current == null) {
            return listOf("まずは体重・食事・運動のいずれかを1件記録してみましょう。1週間たつと分析できるようになります")
        }

        val advices = mutableListOf<String>()

        if (recordedDays < 4) {
            advices.add("記録は${recordedDays}日分です。毎日1つでも記録すると分析の精度が上がります(連続記録: ${streak}日)")
        } else {
            advices.add("${recordedDays}日間しっかり記録できています(連続記録: ${streak}日)。継続が最大のコストパフォーマンスです")
        }

        if (current != null && goalKg != null && current > goalKg) {
            when {
                change != null && change <= -0.1f ->
                    advices.add("今週は${fmt(change)}kgの減量中。目標まであと${fmt2(current - goalKg)}kgです。この調子で続けましょう")
                change != null && change >= 0.1f ->
                    advices.add("今週は${fmt(change)}kg増加しています。間食や飲み物のカロリーを見直すか、運動を1回増やすのがおすすめです")
                else ->
                    advices.add("体重はほぼ横ばいです。カロリー収支を${"-100〜200kcal"}だけ意識すると変化が出てきます")
            }
        } else if (current != null && goalKg != null) {
            advices.add("目標体重(${fmt2(goalKg)}kg)を達成しています。増量しないよう、週1回の体重チェックを続けましょう")
        }

        when {
            exerciseDays >= 4 ->
                advices.add("運動習慣がしっかり定着しています(週${exerciseDays}日)。強度を少し上げると消費カロリーが伸びます")
            exerciseDays >= 2 ->
                advices.add("運動は週${exerciseDays}日。あと1回増やすと脂肪燃焼の効果がより出やすくなります")
            else ->
                advices.add("運動記録が少なめです(週${exerciseDays}日)。まずは週2回のウォーキング30分から始めるのがおすすめです")
        }

        when {
            avgBalance >= 300 ->
                advices.add("1日の平均カロリー収支が+${avgBalance}kcalです。プリセットで飲み物・調味料のカロリーを確認してみましょう")
            avgBalance <= -600 ->
                advices.add("消費が摂取を大きく上回っています(${avgBalance}kcal/日)。疲れや筋力低下を防ぐため、休息日とタンパク質を確保しましょう")
            else ->
                advices.add("カロリー収支は1日${if (avgBalance > 0) "+" else ""}${avgBalance}kcalと安定しています")
        }

        return advices
    }

    private fun fmt(v: Float): String = String.format(Locale.US, "%+.1f", v)
    private fun fmt2(v: Float): String = String.format(Locale.US, "%.1f", v)
}

private fun LocalDate.dbString(): String = toString()
