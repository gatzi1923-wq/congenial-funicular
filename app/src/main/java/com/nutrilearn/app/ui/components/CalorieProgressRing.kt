package com.nutrilearn.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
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
import kotlin.math.roundToInt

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
    val rawRatio = (consumedKcal / safeTarget).toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = rawRatio.coerceIn(0f, 1f),
        animationSpec = when {
            isV2 && reducedMotion -> snap()
            isV2 -> spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow)
            else -> tween(durationMillis = 650, easing = FastOutSlowInEasing)
        },
        label = "calorie_ring_progress"
    )

    val trackColor = if (isV2) v2.chartTrack else MaterialTheme.colorScheme.surfaceVariant
    val primaryColor = when {
        rawRatio > 1.08f -> if (isV2) v2.deficit else StatusHighColor
        isV2 -> v2.brandForest
        else -> MaterialTheme.colorScheme.primary
    }
    val accentColor = when {
        rawRatio > 1.08f -> primaryColor.copy(alpha = 0.78f)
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

            // Foreground progress sweep
            if (animatedProgress > 0.001f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(primaryColor, accentColor, primaryColor)
                    ),
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${consumedKcal.roundToInt()}",
                style = if (isV2) MaterialTheme.typography.headlineMedium.tabularNumbers() else MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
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
