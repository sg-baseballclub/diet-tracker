package com.example.diettracker.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.diettracker.analysis.GeminiAnalyzer

/**
 * プロフィール(名前・身長・目標体重)と Gemini API 連携の設定ダイアログ。
 * APIキーが空なら端末内のルールベース分析で動作します。
 */
@Composable
fun ProfileDialog(viewModel: DietViewModel, onDismiss: () -> Unit) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf(profile?.name ?: "") }
    var heightText by remember {
        mutableStateOf(profile?.heightCm?.takeIf { it > 0f }?.toString() ?: "")
    }
    var goalText by remember {
        mutableStateOf(profile?.goalWeightKg?.takeIf { it > 0f }?.toString() ?: "")
    }
    var apiKey by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }

    val height = heightText.toFloatOrNull()
    val goal = goalText.toFloatOrNull()
    val valid = height != null && height!! > 0f && goal != null && goal!! > 0f

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("設定") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("名前(任意)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = heightText,
                    onValueChange = { heightText = it },
                    label = { Text("身長 (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { goalText = it },
                    label = { Text("目標体重 (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                Text(
                    "身長はBMIの計算に、目標体重は達成率の計算に使われます。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("Gemini APIキー(任意・空欄なら端末内分析)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("GeminiモデルID(空欄なら ${GeminiAnalyzer.DEFAULT_MODEL})") },
                    singleLine = true
                )
                Text(
                    "APIキーは端末内にのみ保存され、Gemini APIの呼び出しだけに使われます。Google AI Studio (aistudio.google.com) で取得できます。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = {
                    viewModel.saveProfile(name.trim(), height!!, goal!!, apiKey, model)
                    onDismiss()
                }
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("キャンセル") }
        }
    )
}
