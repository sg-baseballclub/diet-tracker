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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.diettracker.ui.DietViewModel
import com.example.diettracker.ui.components.DateNavigator

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MealScreen(viewModel: DietViewModel) {
    val meals by viewModel.meals.collectAsStateWithLifecycle()
    val date by viewModel.selectedDate.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var showManageDialog by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            DateNavigator(
                date = date,
                onPrev = { viewModel.selectDate(date.minusDays(1)) },
                onNext = { viewModel.selectDate(date.plusDays(1)) }
            )

            Text(
                "合計 %d kcal".format(meals.sumOf { it.kcal }),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            if (meals.isEmpty()) {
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
                    items(meals, key = { it.id }) { meal ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                meal.name,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                "%d kcal".format(meal.kcal),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            IconButton(onClick = { viewModel.deleteMeal(meal.id) }) {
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
            Icon(Icons.Filled.Add, contentDescription = "食事を追加")
        }
    }

    if (showAddDialog) {
        AddMealDialog(
            viewModel = viewModel,
            onDismiss = { showAddDialog = false },
            onOpenManage = { showAddDialog = false; showManageDialog = true }
        )
    }

    if (showManageDialog) {
        ManageFoodDialog(
            viewModel = viewModel,
            onDismiss = { showManageDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddMealDialog(
    viewModel: DietViewModel,
    onDismiss: () -> Unit,
    onOpenManage: () -> Unit
) {
    val foodPresets by viewModel.foodPresets.collectAsStateWithLifecycle()
    val estimate by viewModel.estimate.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf("") }
    var kcalText by remember { mutableStateOf("") }
    val kcal = kcalText.toIntOrNull()

    LaunchedEffect(Unit) { viewModel.resetEstimate() }
    LaunchedEffect(estimate.kcal) {
        estimate.kcal?.let { kcalText = it.toString() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("食事を追加") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "タップで入力(プリセット)",
                    style = MaterialTheme.typography.labelSmall
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    foodPresets.forEach { preset ->
                        AssistChip(
                            onClick = {
                                name = preset.name
                                kcalText = preset.kcal.toString()
                            },
                            label = {
                                Text(
                                    "%s %dkcal".format(preset.name, preset.kcal),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }
                }
                TextButton(onClick = onOpenManage) {
                    Text("プリセット編集(追加・削除)", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("品目") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = kcalText,
                    onValueChange = { kcalText = it },
                    label = { Text("カロリー (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                // --- Gemini によるカロリー自動見積もり(使いたい時だけ) ---
                TextButton(
                    enabled = name.isNotBlank() && !estimate.loading,
                    onClick = { viewModel.estimateKcal(name.trim()) }
                ) {
                    Text(
                        if (estimate.loading) "✨ Geminiで推定中…"
                        else "✨ 品目からカロリーを自動推定"
                    )
                }
                estimate.error?.let { err ->
                    Text(
                        err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
                if (estimate.kcal != null) {
                    Text(
                        "Geminiの推定値を入力しました。必要なら修正してください",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && kcal != null,
                onClick = {
                    viewModel.addMeal(name.trim(), kcal!!)
                    onDismiss()
                }
            ) { Text("追加") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("キャンセル") }
        }
    )
}

/** 食事プリセットの追加・削除 */
@Composable
private fun ManageFoodDialog(viewModel: DietViewModel, onDismiss: () -> Unit) {
    val presets by viewModel.foodPresets.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }
    var kcalText by remember { mutableStateOf("") }
    val kcal = kcalText.toIntOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("食事プリセット編集") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("品目名") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = kcalText,
                    onValueChange = { kcalText = it },
                    label = { Text("カロリー (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                TextButton(
                    enabled = name.isNotBlank() && kcal != null,
                    onClick = {
                        viewModel.addFoodPreset(name.trim(), kcal!!)
                        name = ""
                        kcalText = ""
                    }
                ) { Text("追加する") }

                Text(
                    "登録済みプリセット(×で削除)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                presets.forEach { preset ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "%s %dkcal".format(preset.name, preset.kcal),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { viewModel.deleteFoodPreset(preset.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "削除")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("閉じる") }
        }
    )
}
