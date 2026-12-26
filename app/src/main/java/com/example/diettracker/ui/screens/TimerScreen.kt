package com.example.diettracker.ui.screens

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** タイマーのフェーズ */
enum class TimerPhase { PREPARE, TRAIN, REST }

data class TimerStep(val phase: TimerPhase, val seconds: Int, val round: Int)

data class TimerSession(val steps: List<TimerStep>)

object TimerSessionBuilder {

    /** 準備 → (トレーニング → レスト)×ラウ数(最終ラウンドのレストは省略) のステップ列を組む */
    fun build(prepareSec: Int, trainSec: Int, restSec: Int, rounds: Int): TimerSession {
        val steps = mutableListOf<TimerStep>()
        if (prepareSec > 0) steps.add(TimerStep(TimerPhase.PREPARE, prepareSec, 1))
        for (r in 1..rounds) {
            steps.add(TimerStep(TimerPhase.TRAIN, trainSec, r))
            if (restSec > 0 && r < rounds) steps.add(TimerStep(TimerPhase.REST, restSec, r))
        }
        return TimerSession(steps)
    }
}

data class TimerPreset(val label: String, val prepare: Int, val train: Int, val rest: Int, val rounds: Int)

private val timerPresets = listOf(
    TimerPreset("Tabata 10/20 ×8", 10, 20, 10, 8),
    TimerPreset("HIIT 15/45 ×6", 15, 45, 15, 6),
    TimerPreset("筋トレ 20/40/60 ×5", 20, 40, 60, 5),
    TimerPreset("自重 30/30 ×10", 5, 30, 30, 10)
)

/** フェーズ切替時の通知音(ビープ)とバイブレーション */
class TimerSignals(private val context: Context) {
    private val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 90)

    private fun vibrate(ms: Long) {
        val vibrator = if (Build.VERSION.SDK_INT >= 31) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    fun phaseChange() {
        tone.startTone(ToneGenerator.TONE_PROP_BEEP, 400)
        vibrate(300)
    }

    fun finished() {
        tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 800)
        vibrate(800)
    }

    fun release() {
        tone.release()
    }
}

private fun phaseColor(phase: TimerPhase): Color = when (phase) {
    TimerPhase.PREPARE -> Color(0xFF42A5F5)
    TimerPhase.TRAIN -> Color(0xFFFFD600)
    TimerPhase.REST -> Color(0xFF00E676)
}

private fun phaseLabel(phase: TimerPhase): String = when (phase) {
    TimerPhase.PREPARE -> "準備"
    TimerPhase.TRAIN -> "トレーニング"
    TimerPhase.REST -> "レスト"
}

@Composable
fun TimerScreen() {
    var prepareText by rememberSaveable { mutableStateOf("10") }
    var trainText by rememberSaveable { mutableStateOf("30") }
    var restText by rememberSaveable { mutableStateOf("15") }
    var roundsText by rememberSaveable { mutableStateOf("5") }

    var session by remember { mutableStateOf<TimerSession?>(null) }
    var stepIndex by remember { mutableStateOf(0) }
    var remaining by remember { mutableStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val signals = remember { TimerSignals(context) }
    DisposableEffect(Unit) {
        onDispose { signals.release() }
    }

    fun advance() {
        val s = session ?: return
        if (stepIndex + 1 < s.steps.size) {
            stepIndex += 1
            remaining = s.steps[stepIndex].seconds
            signals.phaseChange()
        } else {
            finished = true
            running = false
            signals.finished()
        }
    }

    androidx.compose.runtime.LaunchedEffect(session, running) {
        val s = session ?: return@LaunchedEffect
        while (running && !finished) {
            delay(1000)
            if (remaining > 1) {
                remaining -= 1
            } else {
                advance()
            }
        }
    }

    if (session == null || finished) {
        if (finished) {
            FinishedView(onReset = {
                session = null
                finished = false
                running = false
                stepIndex = 0
                remaining = 0
            })
        } else {
            ConfigView(
                prepareText = prepareText,
                trainText = trainText,
                restText = restText,
                roundsText = roundsText,
                onPrepareChange = { prepareText = it },
                onTrainChange = { trainText = it },
                onRestChange = { restText = it },
                onRoundsChange = { roundsText = it },
                onStart = {
                    val prepare = prepareText.toIntOrNull() ?: 0
                    val train = trainText.toIntOrNull() ?: 0
                    val rest = restText.toIntOrNull() ?: 0
                    val rounds = roundsText.toIntOrNull() ?: 0
                    val s = TimerSessionBuilder.build(
                        prepareSec = prepare.coerceAtLeast(0),
                        trainSec = train,
                        restSec = rest.coerceAtLeast(0),
                        rounds = rounds
                    )
                    if (s.steps.isNotEmpty()) {
                        session = s
                        stepIndex = 0
                        remaining = s.steps[0].seconds
                        finished = false
                        running = true
                    }
                }
            )
        }
    } else {
        val s = session!!
        val step = s.steps[stepIndex.coerceIn(0, s.steps.lastIndex)]
        RunningView(
            step = step,
            totalRounds = s.steps.last().round,
            remainingSec = remaining,
            running = running,
            isLast = stepIndex == s.steps.lastIndex,
            nextLabel = s.steps.getOrNull(stepIndex + 1)?.let { "${phaseLabel(it.phase)}(${it.seconds}秒)" },
            onPauseResume = { running = !running },
            onSkip = { advance() },
            onReset = {
                session = null
                finished = false
                running = false
                stepIndex = 0
                remaining = 0
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConfigView(
    prepareText: String,
    trainText: String,
    restText: String,
    roundsText: String,
    onPrepareChange: (String) -> Unit,
    onTrainChange: (String) -> Unit,
    onRestChange: (String) -> Unit,
    onRoundsChange: (String) -> Unit,
    onStart: () -> Unit
) {
    val prepare = prepareText.toIntOrNull()?.coerceAtLeast(0)
    val train = trainText.toIntOrNull()?.takeIf { it > 0 }
    val rest = restText.toIntOrNull()?.coerceAtLeast(0)
    val rounds = roundsText.toIntOrNull()?.takeIf { it > 0 }
    val valid = train != null && rounds != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("トレーニングタイマー", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Text("プリセットから一括設定", style = MaterialTheme.typography.labelMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            timerPresets.forEach { preset ->
                AssistChip(
                    onClick = {
                        onPrepareChange(preset.prepare.toString())
                        onTrainChange(preset.train.toString())
                        onRestChange(preset.rest.toString())
                        onRoundsChange(preset.rounds.toString())
                    },
                    label = { Text(preset.label, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        OutlinedTextField(
            value = prepareText,
            onValueChange = onPrepareChange,
            label = { Text("準備時間 (秒)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )
        OutlinedTextField(
            value = trainText,
            onValueChange = onTrainChange,
            label = { Text("トレーニング時間 (秒)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )
        OutlinedTextField(
            value = restText,
            onValueChange = onRestChange,
            label = { Text("レスト時間 (秒・0で休憩なし)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )
        OutlinedTextField(
            value = roundsText,
            onValueChange = onRoundsChange,
            label = { Text("ラウンド数") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        if (valid) {
            Text(
                "構成: 準備${prepare ?: 0}秒 → (トレーニング${train}秒 → レスト${rest ?: 0}秒) × ${rounds}ラウンド",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Button(onClick = onStart, enabled = valid, modifier = Modifier.fillMaxWidth()) {
            Text("スタート")
        }
    }
}

@Composable
private fun RunningView(
    step: TimerStep,
    totalRounds: Int,
    remainingSec: Int,
    running: Boolean,
    isLast: Boolean,
    nextLabel: String?,
    onPauseResume: () -> Unit,
    onSkip: () -> Unit,
    onReset: () -> Unit
) {
    val color = phaseColor(step.phase)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        Text(
            phaseLabel(step.phase),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            "ラウンド ${step.round} / $totalRounds",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            "%d".format(remainingSec),
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
        LinearProgressIndicator(
            progress = { if (step.seconds > 0) remainingSec.toFloat() / step.seconds else 0f },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            nextLabel?.let { "次: $it" } ?: "最終ラウンド",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onPauseResume) {
                Text(if (running) "一時停止" else "再開")
            }
            OutlinedButton(onClick = onSkip) {
                Text("スキップ")
            }
            OutlinedButton(onClick = onReset) {
                Text("リセット")
            }
        }
    }
}

@Composable
private fun FinishedView(onReset: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        Text(
            "お疲れさまでした!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "トレーニングを記録タブから保存すると、消費カロリーと週間分析に反映されます",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = onReset) {
            Text("設定画面へ戻る")
        }
    }
}
