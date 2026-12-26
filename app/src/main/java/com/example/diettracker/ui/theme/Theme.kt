package com.example.diettracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * ダークベース × イエロー強調のテーマ(常時ダーク)。
 * 主要アクセント: #FFD600(イエロー)/ サブ: グリーン(成功・rest 用)。
 */
private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFD600),          // イエロー(強調色)
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF3B3700),
    onPrimaryContainer = Color(0xFFFFF9C4),
    secondary = Color(0xFFFFC107),        // 琥珀
    onSecondary = Color.Black,
    tertiary = Color(0xFF00E676),         // グリーン(rest/成功)
    background = Color(0xFF121212),
    onBackground = Color(0xFFEDEDED),
    surface = Color(0xFF1C1C1E),
    onSurface = Color(0xFFEDEDED),
    surfaceVariant = Color(0xFF2A2A2C),
    onSurfaceVariant = Color(0xFFB9B9BD)
)

@Composable
fun DietTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
