package com.example.diettracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.diettracker.ui.DietViewModel
import com.example.diettracker.ui.components.WeightChart
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun WeightScreen(viewModel: DietViewModel) {
    val weights by viewModel.weights.collectAsStateWithLifecycle()
    val goal = viewModel.profile.collectAsStateWithLifecycle().value?.goalWeightKg?.takeIf { it > 0f }
    var showAddDialog by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            WeightChart(
                records = weights,
                goalKg = goal,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )

            Text(
                "記録一覧",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            LazyColumn(Modifier.fillMaxSize()) {
                items(weights.asReversed(), key = { it.id }) { record ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                record.date,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (record.memo.isNotBlank()) {
                                Text(record.memo, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Text(
                            "%.1f kg".format(record.weightKg),
                            style = MaterialTheme.typography.titleMedium
                        )
                        IconButton(onClick = { viewModel.deleteWeight(record.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "削除")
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
            Icon(Icons.Filled.Add, contentDescription = "体重を追加")
        }
    }

    if (showAddDialog) {
        AddWeightDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { weight, memo ->
                viewModel.addWeight(weight, memo)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddWeightDialog(onDismiss: () -> Unit, onAdd: (Float, String) -> Unit) {
    var weightText by remember { mutableStateOf("") }
    var memo by remember { mutableStateOf("") }
    val weight = weightText.toFloatOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("体重を記録") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("日付: %s".format(LocalDate.now().format(DateTimeFormatter.ofPattern("M/d"))),
                    style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("体重 (kg)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = memo,
                    onValueChange = { memo = it },
                    label = { Text("メモ(任意)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = weight != null && weight!! > 0f,
                onClick = { onAdd(weight!!, memo.trim()) }
            ) { Text("追加") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("キャンセル") }
        }
    )
}
