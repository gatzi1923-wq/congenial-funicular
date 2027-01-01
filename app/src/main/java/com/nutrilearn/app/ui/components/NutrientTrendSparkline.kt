package com.nutrilearn.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutrilearn.app.domain.model.DailyNutrientPoint
import com.nutrilearn.app.domain.model.DeficiencyRiskLevel
import com.nutrilearn.app.ui.i18n.tr
import com.nutrilearn.app.ui.theme.LocalExperimentalUiV2
import com.nutrilearn.app.ui.theme.LocalNutriV2Colors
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

@Composable
fun DeficiencyRiskLevel.v2Color(): Color {
    val v2 = LocalNutriV2Colors.current
    return when (this) {
        DeficiencyRiskLevel.HIGH_RISK -> v2.deficit
        DeficiencyRiskLevel.PERSISTENT_DEFICIT -> v2.watch
        DeficiencyRiskLevel.WATCH -> v2.watch
        DeficiencyRiskLevel.HEALTHY -> v2.optimal
        DeficiencyRiskLevel.INSUFFICIENT_DATA -> v2.calmNeutral
    }
}

/**
 * Draws a compact multi-day bar sparkline showing each day's % RDA intake
 * against a 70% adequacy reference line. Skipped/incomplete days render as subtle
 * muted dots at the baseline so they never look like zero-intake alarms.
 *
 * In V2, bars cascade upward left-to-right (~25ms stagger, total settle < 400ms)
 * whenever entering Trends or switching timeframe windows (instant under reduced motion).
 */
@Composable
fun NutrientTrendSparkline(
    points: List<DailyNutrientPoint>,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp,
    windowDays: Int = points.size
) {
    val isV2 = LocalExperimentalUiV2.current
    val v2 = LocalNutriV2Colors.current
    val reducedMotion = rememberReducedMotionEnabled()
    val trackColor = if (isV2) v2.chartTrack else MaterialTheme.colorScheme.surfaceVariant
    val referenceLineColor = if (isV2) {
        v2.chartThresholdLine.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    }
    val skippedColor = MaterialTheme.colorScheme.outline.copy(alpha = if (isV2) 0.36f else 0.30f)
    val optimalBarColor = if (isV2) v2.optimal else StatusOptimalColor
    val lowBarColor = if (isV2) v2.watch else StatusLowColor
    val deficitBarColor = if (isV2) v2.deficit else StatusHighColor

    val waveProgress = remember(windowDays, points.size) { Animatable(if (isV2 && !reducedMotion) 0f else 1f) }
    LaunchedEffect(windowDays, points.size, isV2, reducedMotion) {
        if (!isV2 || reducedMotion) {
            waveProgress.snapTo(1f)
        } else {
            waveProgress.snapTo(0f)
            waveProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 390, easing = FastOutSlowInEasing)
            )
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isV2) height + 6.dp else height)
            ) {
                if (points.isEmpty()) return@Canvas

                val maxDisplayPct = 120f
                val barCount = points.size
                val gap = if (barCount > 20) 2.dp.toPx() else 4.dp.toPx()
                val totalGap = gap * (barCount - 1).coerceAtLeast(0)
                val barWidth = ((size.width - totalGap) / barCount).coerceAtLeast(3f)
                val corner = CornerRadius(barWidth / 2f, barWidth / 2f)
                val totalWaveMs = 390f
                val currentWaveMs = waveProgress.value * totalWaveMs

                points.forEachIndexed { idx, point ->
                    val left = idx * (barWidth + gap)
                    if (!point.isQualifiedDay) {
                        val dotHeight = 4.dp.toPx()
                        drawRoundRect(
                            color = skippedColor,
                            topLeft = Offset(left, size.height - dotHeight),
                            size = Size(barWidth, dotHeight),
                            cornerRadius = corner
                        )
                    } else {
                        drawRoundRect(
                            color = trackColor.copy(alpha = if (isV2) 0.7f else 0.5f),
                            topLeft = Offset(left, 0f),
                            size = Size(barWidth, size.height),
                            cornerRadius = corner
                        )

                        // Left-to-right staggered cascade (~25ms per bar, capped so total settles < 400ms)
                        val staggerStepMs = if (barCount <= 1) 0f else (220f / (barCount - 1)).coerceAtMost(25f)
                        val startMs = idx * staggerStepMs
                        val barDurationMs = 170f
                        val barFraction = if (!isV2 || reducedMotion) {
                            1f
                        } else {
                            ((currentWaveMs - startMs) / barDurationMs).coerceIn(0f, 1f)
                        }

                        val clampedPct = point.percentOfRda.coerceIn(0f, maxDisplayPct)
                        val targetBarHeight = ((clampedPct / maxDisplayPct) * size.height)
                            .coerceAtLeast(4.dp.toPx())
                        val animatedBarHeight = (targetBarHeight * barFraction).coerceAtLeast(2.dp.toPx())
                        val barColor = when {
                            point.percentOfRda >= 70f -> optimalBarColor
                            point.percentOfRda >= 45f -> lowBarColor
                            else -> deficitBarColor
                        }
                        if (barFraction > 0.01f) {
                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(left, size.height - animatedBarHeight),
                                size = Size(barWidth, animatedBarHeight),
                                cornerRadius = corner
                            )
                        }
                    }
                }

                // Draw 70% adequacy threshold reference line on top for crisp legibility in V2
                val thresholdY = size.height * (1f - (70f / maxDisplayPct))
                drawLine(
                    color = referenceLineColor,
                    start = Offset(0f, thresholdY),
                    end = Offset(size.width, thresholdY),
                    strokeWidth = if (isV2) 1.35.dp.toPx() else 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(if (isV2) floatArrayOf(8f, 5f) else floatArrayOf(6f, 6f))
                )
            }

            if (isV2 && points.isNotEmpty()) {
                Text(
                    text = "70%",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp).tabularNumbers(),
                    fontWeight = FontWeight.Bold,
                    color = v2.chartAxisText,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 1.dp, end = 2.dp)
                )
            }
        }

        if (isV2 && points.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr("${windowDays}d ago", "Vor $windowDays T."),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = v2.chartAxisText
                )
                Text(
                    text = tr("Today", "Heute"),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = v2.chartAxisText
                )
            }
        }
    }
}
