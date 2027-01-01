package com.nutrilearn.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nutrilearn.app.ui.i18n.tr
import com.nutrilearn.app.ui.theme.LocalExperimentalUiV2
import com.nutrilearn.app.ui.theme.LocalNutriV2Colors
import com.nutrilearn.app.ui.theme.StatusHighColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

data class CalorieRingLaps(
    val baseLap: Float,
    val overflowLap: Float
)

object CalorieRingGeometry {
    /**
     * Splits a consumed/target ratio into the primary 0..100% sweep and a second
     * 100..200% overflow lap so exceeding the daily calorie target wraps cleanly
     * instead of clipping flat at full circle.
     */
    fun computeLaps(consumedKcal: Double, targetKcal: Double): CalorieRingLaps {
        val safeTarget = targetKcal.coerceAtLeast(1.0)
        val raw = (consumedKcal / safeTarget).toFloat().coerceAtLeast(0f)
        val base = raw.coerceIn(0f, 1f)
        val overflow = (raw - 1f).coerceIn(0f, 1f)
        return CalorieRingLaps(baseLap = base, overflowLap = overflow)
    }
}

@Composable
fun CalorieProgressRing(
    consumedKcal: Double,
    targetKcal: Double,
    modifier: Modifier = Modifier,
    size: Dp = 152.dp,
    strokeWidth: Dp = 14.dp,
    calmEmptyState: Boolean = false
) {
    val isV2 = LocalExperimentalUiV2.current
    val v2 = LocalNutriV2Colors.current
    val reducedMotion = rememberReducedMotionEnabled()
    val safeTarget = targetKcal.coerceAtLeast(1.0)
    val rawRatio = (consumedKcal / safeTarget).toFloat().coerceAtLeast(0f)
    val laps = CalorieRingGeometry.computeLaps(consumedKcal, targetKcal)

    val animatedProgress by animateFloatAsState(
        targetValue = if (isV2) rawRatio.coerceIn(0f, 2f) else laps.baseLap,
        animationSpec = when {
            isV2 && reducedMotion -> snap()
            isV2 -> V2Springs.criticallyDampedFloat
            else -> tween(durationMillis = 650, easing = FastOutSlowInEasing)
        },
        label = "calorie_ring_progress"
    )

    val baseSweep = (animatedProgress.coerceIn(0f, 1f)) * 360f
    val overflowSweep = if (isV2) ((animatedProgress - 1f).coerceIn(0f, 1f)) * 360f else 0f

    val trackColor = if (isV2) v2.chartTrack else MaterialTheme.colorScheme.surfaceVariant
    val primaryColor = when {
        !isV2 && rawRatio > 1.08f -> StatusHighColor
        isV2 -> v2.brandForest
        else -> MaterialTheme.colorScheme.primary
    }
    val accentColor = when {
        !isV2 && rawRatio > 1.08f -> primaryColor.copy(alpha = 0.78f)
        isV2 -> v2.proteinAccent
        else -> MaterialTheme.colorScheme.tertiary
    }
    val remaining = (targetKcal - consumedKcal).roundToInt()

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(inset, inset)
            val radius = arcSize.width / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            // Background track
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Primary progress sweep (0..100%)
            if (baseSweep > 0.3f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(primaryColor, accentColor, primaryColor)
                    ),
                    startAngle = -90f,
                    sweepAngle = baseSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                // Faint trailing glow dot at arc tip in V2 (when under 100%)
                if (isV2 && overflowSweep <= 0.3f && baseSweep < 358f) {
                    val angleRad = ((-90f + baseSweep) * PI / 180.0)
                    val tipOffset = Offset(
                        x = center.x + (radius * cos(angleRad)).toFloat(),
                        y = center.y + (radius * sin(angleRad)).toFloat()
                    )
                    drawCircle(
                        color = v2.ringGlowTip.copy(alpha = 0.28f),
                        radius = strokePx * 0.78f,
                        center = tipOffset
                    )
                    drawCircle(
                        color = v2.ringGlowTip,
                        radius = strokePx * 0.34f,
                        center = tipOffset
                    )
                }
            }

            // V2 Overflow lap (> 100%): wraps a warmer/darker shade smoothly around the ring
            if (isV2 && overflowSweep > 0.3f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(v2.ringOverflowStart, v2.ringOverflowEnd, v2.ringOverflowStart)
                    ),
                    startAngle = -90f,
                    sweepAngle = overflowSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                val angleRad = ((-90f + overflowSweep) * PI / 180.0)
                val tipOffset = Offset(
                    x = center.x + (radius * cos(angleRad)).toFloat(),
                    y = center.y + (radius * sin(angleRad)).toFloat()
                )
                drawCircle(
                    color = v2.ringOverflowEnd.copy(alpha = 0.32f),
                    radius = strokePx * 0.74f,
                    center = tipOffset
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isV2) {
                V2RollingNumberText(
                    value = consumedKcal.roundToInt(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                Text(
                    text = "${consumedKcal.roundToInt()}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "/ ${targetKcal.roundToInt()} kcal",
                style = if (isV2) MaterialTheme.typography.labelMedium.tabularNumbers() else MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = when {
                    isV2 && calmEmptyState -> tr("Still open", "Noch offen")
                    remaining >= 0 -> tr("$remaining left", "$remaining übrig")
                    else -> tr("${-remaining} over", "${-remaining} drüber")
                },
                style = if (isV2) MaterialTheme.typography.labelSmall.tabularNumbers() else MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = when {
                    isV2 && calmEmptyState -> v2.calmNeutral
                    remaining >= 0 -> if (isV2) v2.brandForest else MaterialTheme.colorScheme.primary
                    else -> if (isV2) v2.deficit else StatusHighColor
                }
            )
        }
    }
}
