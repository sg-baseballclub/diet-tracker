package com.example.diettracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.diettracker.data.Presets
import com.example.diettracker.ui.DietViewModel
import com.example.diettracker.ui.components.DateNavigator
import com.example.diettracker.util.CalorieCalculator
import java.util.Locale

@Composable
fun ExerciseScreen(viewModel: DietViewModel) {
    val exercises by viewModel.exercises.collectAsStateWithLifecycle()
    val date by viewModel.selectedDate.collectAsStateWithLifecycle()
    val bodyWeight = viewModel.weights.collectAsStateWithLifecycle().value
        .lastOrNull()?.weightKg ?: 60f
    var showAddDialog by remember { mutableStateOf(false) }
    var showOneRmDialog by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            DateNavigator(
                date = date,
                onPrev = { viewModel.selectDate(date.minusDays(1)) },
                onNext = { viewModel.selectDate(date.plusDays(1)) }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "合計 %d kcal 消費".format(exercises.sumOf { it.burnedKcal }),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                AssistChip(
                    onClick = { showOneRmDialog = true },
                    label = { Text("1RM計算", style = MaterialTheme.typography.labelSmall) }
                )
            }

            if (exercises.isEmpty()) {
                Box(
                    Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "この日の記録はありません",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(Modifier.weight(1f)) {
                    items(exercises, key = { it.id }) { ex ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    ex.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "%d分 · MET %.1f".format(ex.minutes, ex.met),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "%d kcal".format(ex.burnedKcal),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            IconButton(onClick = { viewModel.deleteExercise(ex.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "削除")
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "運動を追加")
        }
    }

    if (showAddDialog) {
        AddExerciseDialog(
            bodyWeightKg = bodyWeight,
            onDismiss = { showAddDialog = false },
            onAdd = { name, met, minutes ->
                viewModel.addExercise(name, met, minutes)
                showAddDialog = false
            }
        )
    }

    if (showOneRmDialog) {
        OneRmDialog(onDismiss = { showOneRmDialog = false })
    }
}

/** エプリー式: 1RM = 挙上重量 × (1 + 回数 ÷ 30) */
object OneRmCalculator {
    fun epley(weightKg: Float, reps: Int): Float =
        if (reps <= 1) weightKg else weightKg * (1f + reps / 30f)
}

@Composable
private fun OneRmDialog(onDismiss: () -> Unit) {
    var weightText by remember { mutableStateOf("") }
    var repsText by remember { mutableStateOf("") }

    val w = weightText.toFloatOrNull()?.takeIf { it > 0f }
    val reps = repsText.toIntOrNull()?.takeIf { it > 0 }
    val oneRm = if (w != null && reps != null) OneRmCalculator.epley(w, reps) else null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("1RM(挙上最大重量)計算") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("重量 (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = repsText,
                    onValueChange = { repsText = it },
                    label = { Text("持ち上げた回数") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                if (oneRm != null) {
                    Text(
                        "推定 1RM: %.1f kg".format(oneRm),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    listOf(
                        "90%" to 0.9f, "80%" to 0.8f, "70%" to 0.7f
                    ).forEach { (label, ratio) ->
                        Text(
                            "$label: %.1f kg(セット重量の目安)".format(oneRm * ratio),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        "※ エプリー式の推定値です。高回数ほど誤差が大きくなります",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("閉じる") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddExerciseDialog(
    bodyWeightKg: Float,
    onDismiss: () -> Unit,
    onAdd: (String, Float, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var metText by remember { mutableStateOf("") }
    var minutesText by remember { mutableStateOf("") }

    val met = metText.toFloatOrNull()
    val minutes = minutesText.toIntOrNull()
    val valid = name.isNotBlank() && met != null && met > 0f && minutes != null && minutes > 0
    val previewKcal = if (met != null && minutes != null) {
        CalorieCalculator.burnedKcal(met, bodyWeightKg, minutes)
    } else null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("運動を追加") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("タップで入力(プリセット)", style = MaterialTheme.typography.labelSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Presets.exercises.forEach { preset ->
                        AssistChip(
                            onClick = {
                                name = preset.name
                                metText = String.format(Locale.US, "%.1f", preset.met)
                            },
                            label = {
                                Text("%s (MET %.1f)".format(preset.name, preset.met),
                                    style = MaterialTheme.typography.labelSmall)
                            }
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("運動名") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = metText,
                    onValueChange = { metText = it },
                    label = { Text("MET値") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = minutesText,
                    onValueChange = { minutesText = it },
                    label = { Text("時間 (分)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Text(
                    previewKcal?.let {
                        "消費カロリー見込み: 約 %d kcal(体重 %.1f kg)".format(it, bodyWeightKg)
                    } ?: "MET値と時間を入力すると消費カロリーを自動計算します",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = { onAdd(name.trim(), met!!, minutes!!) }
            ) { Text("追加") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("キャンセル") }
        }
    )
}
