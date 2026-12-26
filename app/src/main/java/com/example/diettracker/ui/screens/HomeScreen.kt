package com.example.diettracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.diettracker.analysis.WeeklyAnalyzer
import com.example.diettracker.ui.DietViewModel
import com.example.diettracker.util.CalorieCalculator
import com.example.diettracker.util.dbString
import java.time.LocalDate

@Composable
fun HomeScreen(viewModel: DietViewModel) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val weights by viewModel.weights.collectAsStateWithLifecycle()
    val todayMeals by viewModel.todayMeals.collectAsStateWithLifecycle()
    val todayExercises by viewModel.todayExercises.collectAsStateWithLifecycle()
    val weekMeals by viewModel.weekMeals.collectAsStateWithLifecycle()
    val weekExercises by viewModel.weekExercises.collectAsStateWithLifecycle()
    val aiAdvice by viewModel.aiAdvice.collectAsStateWithLifecycle()
    val settingsVersion by viewModel.settingsVersion.collectAsStateWithLifecycle()

    val current = weights.lastOrNull()?.weightKg
    val start = weights.firstOrNull()?.weightKg
    val goal = profile?.goalWeightKg?.takeIf { it > 0f }
    val heightCm = profile?.heightCm ?: 0f

    val bmi: Float? = current?.let { w ->
        if (heightCm > 0f) CalorieCalculator.bmi(w, heightCm) else null
    }
    val progress: Int? = if (start != null && goal != null && current != null) {
        CalorieCalculator.progressPercent(start, current, goal)
    } else null

    val intake = todayMeals.sumOf { it.kcal }
    val burned = todayExercises.sumOf { it.burnedKcal }
    val balance = intake - burned

    val analysis = remember(weights, weekMeals, weekExercises, goal) {
        WeeklyAnalyzer.analyze(
            weights = weights,
            weekMeals = weekMeals,
            weekExercises = weekExercises,
            goalKg = goal,
            weekFromDb = LocalDate.now().minusDays(6).dbString()
        )
    }

    // 記録やAI設定が変わったら週間AI分析を再依頼(GeminiキーがあればAPI呼び出し)
    LaunchedEffect(weights, weekMeals, weekExercises, profile, settingsVersion) {
        viewModel.requestAiAdvice()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // --- 体重と進捗 ---
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("体重と目標", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricLabel("現在", current?.let { "%.1f kg".format(it) } ?: "未記録")
                    MetricLabel("開始", start?.let { "%.1f kg".format(it) } ?: "-")
                    MetricLabel("目標", goal?.let { "%.1f kg".format(it) } ?: "未設定")
                }
                if (progress != null) {
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "目標達成率 %d%%".format(progress),
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    Text(
                        "体重を記録し、右上の設定から目標体重を入力すると達成率が表示されます",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // --- 今週のAI分析 ---
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("今週のAI分析", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (aiAdvice.usedGemini) {
                        AssistChip(
                            onClick = {},
                            label = { Text("Gemini", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricLabel(
                        "体重変化",
                        analysis.weightChangeKg?.let { "%+.1f kg".format(it) } ?: "-"
                    )
                    MetricLabel("平均収支", "%+d kcal".format(analysis.avgBalanceKcal))
                    MetricLabel("運動日数", "%d 日".format(analysis.exerciseDays))
                    MetricLabel("連続記録", "%d 日".format(analysis.streakDays))
                }
                when {
                    aiAdvice.loading -> Text(
                        "Geminiがアドバイスを生成中…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    else -> {
                        aiAdvice.text?.let { text ->
                            text.lines().filter { it.isNotBlank() }.forEach { line ->
                                Text(line, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        aiAdvice.error?.let { err ->
                            Text(
                                "Gemini APIの呼び出しに失敗したため、端末内の分析を表示しています($err)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
                Text(
                    if (aiAdvice.usedGemini) "※ Geminiによる分析(直近7日間の記録から生成)"
                    else "※ 直近7日間の記録を端末内で分析。設定でGemini APIキーを保存するとGeminiによる分析に切り替わります",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // --- BMI ---
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("BMI", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    bmi?.let { "%.1f".format(it) } ?: "-",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    bmiLabel(bmi),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // --- 本日のカロリー ---
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("本日のカロリー", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricLabel("摂取", "%d kcal".format(intake))
                    MetricLabel("消費", "%d kcal".format(burned))
                    MetricLabel("差引", "%+d kcal".format(balance))
                }
                Text(
                    if (balance > 0) "摂取が消費を%d kcal上回っています".format(balance)
                    else "消費が摂取を%d kcal上回っています".format(-balance),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun MetricLabel(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
    }
}

private fun bmiLabel(bmi: Float?): String = when {
    bmi == null -> "身長を設定すると表示されます"
    bmi < 18.5f -> "低体重(やせ)の範囲です"
    bmi < 25f -> "普通体重の範囲です"
    bmi < 30f -> "肥満(1度)の範囲です"
    else -> "肥満(2度以上)の範囲です"
}
