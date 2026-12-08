package com.nutrilearn.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nutrilearn.app.domain.model.DailyNutrientPoint
import com.nutrilearn.app.domain.model.DeficiencyRiskLevel
import com.nutrilearn.app.ui.theme.StatusHighColor
import com.nutrilearn.app.ui.theme.StatusLowColor
import com.nutrilearn.app.ui.theme.StatusOptimalColor

fun DeficiencyRiskLevel.color(): Color = when (this) {
    DeficiencyRiskLevel.HIGH_RISK -> StatusHighColor
    DeficiencyRiskLevel.PERSISTENT_DEFICIT -> StatusLowColor
    DeficiencyRiskLevel.WATCH -> Color(0xFFB45309)
    DeficiencyRiskLevel.HEALTHY -> StatusOptimalColor
    DeficiencyRiskLevel.INSUFFICIENT_DATA -> Color(0xFF6B7280)
}

/**
 * Draws a compact multi-day bar sparkline showing each day's % RDA intake
 * against a 70% adequacy reference line. Skipped/incomplete days render as subtle
 * muted dots at the baseline so they never look like zero-intake alarms.
 */
@Composable
fun NutrientTrendSparkline(
    points: List<DailyNutrientPoint>,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val referenceLineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val skippedColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        if (points.isEmpty()) return@Canvas

        val maxDisplayPct = 120f
        val barCount = points.size
        val gap = if (barCount > 20) 2.dp.toPx() else 4.dp.toPx()
        val totalGap = gap * (barCount - 1).coerceAtLeast(0)
        val barWidth = ((size.width - totalGap) / barCount).coerceAtLeast(3f)
        val corner = CornerRadius(barWidth / 2f, barWidth / 2f)

        // Draw 70% adequacy threshold reference line
        val thresholdY = size.height * (1f - (70f / maxDisplayPct))
        drawLine(
            color = referenceLineColor,
            start = Offset(0f, thresholdY),
            end = Offset(size.width, thresholdY),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
        )

        points.forEachIndexed { idx, point ->
            val left = idx * (barWidth + gap)
            if (!point.isQualifiedDay) {
                // Skipped / incomplete day -> small muted indicator at bottom
                val dotHeight = 4.dp.toPx()
                drawRoundRect(
                    color = skippedColor,
                    topLeft = Offset(left, size.height - dotHeight),
                    size = Size(barWidth, dotHeight),
                    cornerRadius = corner
                )
            } else {
                // Subtle background track for qualified day
                drawRoundRect(
                    color = trackColor.copy(alpha = 0.5f),
                    topLeft = Offset(left, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = corner
                )

                val clampedPct = point.percentOfRda.coerceIn(0f, maxDisplayPct)
                val barHeight = ((clampedPct / maxDisplayPct) * size.height)
                    .coerceAtLeast(4.dp.toPx())
                val barColor = when {
                    point.percentOfRda >= 70f -> StatusOptimalColor
                    point.percentOfRda >= 45f -> StatusLowColor
                    else -> StatusHighColor
                }
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(left, size.height - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = corner
                )
            }
        }
    }
}
