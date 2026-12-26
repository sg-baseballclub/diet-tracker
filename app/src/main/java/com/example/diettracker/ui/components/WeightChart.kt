package com.example.diettracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.diettracker.data.WeightRecord
import com.example.diettracker.util.displayString
import java.time.LocalDate

/** 日付を前後に移動するナビゲーター(食事・運動タブで使用) */
@Composable
fun DateNavigator(date: LocalDate, onPrev: () -> Unit, onNext: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPrev) {
            Icon(Icons.Filled.ChevronLeft, contentDescription = "前の日")
        }
        Text(
            date.displayString(),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        IconButton(onClick = onNext) {
            Icon(Icons.Filled.ChevronRight, contentDescription = "次の日")
        }
    }
}

/**
 * 体重の折れ線グラフ(Canvas 描画)。目標体重があれば破線で表示します。
 */
@Composable
fun WeightChart(records: List<WeightRecord>, goalKg: Float?, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    ) {
        Column {
            if (records.size < 2) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "記録が2件以上になるとグラフが表示されます",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                val textMeasurer = rememberTextMeasurer()
                val lineColor = MaterialTheme.colorScheme.primary
                val goalColor = MaterialTheme.colorScheme.tertiary
                val labelColor = Color.Gray

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(12.dp)
                ) {
                    val values = records.map { it.weightKg }
                    val lo = minOf(values.min(), goalKg ?: values.min())
                    val hi = maxOf(values.max(), goalKg ?: values.max())
                    val range = (hi - lo).coerceAtLeast(0.5f)
                    val leftPad = 46f
                    val width = size.width - leftPad

                    fun y(v: Float): Float =
                        size.height - ((v - lo) / range) * (size.height - 20f) - 10f

                    fun x(i: Int): Float =
                        leftPad + (i / (records.size - 1).toFloat()) * width

                    val path = Path()
                    records.forEachIndexed { i, r ->
                        if (i == 0) path.moveTo(x(0), y(r.weightKg))
                        else path.lineTo(x(i), y(r.weightKg))
                    }
                    drawPath(path, color = lineColor, style = Stroke(width = 5f))
                    records.forEachIndexed { i, r ->
                        drawCircle(lineColor, radius = 6f, center = Offset(x(i), y(r.weightKg)))
                    }

                    if (goalKg != null) {
                        drawLine(
                            goalColor,
                            start = Offset(leftPad, y(goalKg)),
                            end = Offset(size.width, y(goalKg)),
                            strokeWidth = 3f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                        )
                    }

                    drawText(
                        textMeasurer = textMeasurer,
                        text = String.format(java.util.Locale.US, "%.1f", hi),
                        topLeft = Offset(0f, y(hi) - 14f),
                        style = TextStyle(fontSize = 9.sp, color = labelColor)
                    )
                    drawText(
                        textMeasurer = textMeasurer,
                        text = String.format(java.util.Locale.US, "%.1f", lo),
                        topLeft = Offset(0f, y(lo) - 14f),
                        style = TextStyle(fontSize = 9.sp, color = labelColor)
                    )
                }
            }

            Text(
                "目標体重: %s".format(goalKg?.let { "%.1f kg".format(it) } ?: "未設定"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
            )
        }
    }
}
