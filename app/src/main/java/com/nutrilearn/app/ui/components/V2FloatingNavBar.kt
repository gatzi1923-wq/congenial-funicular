package com.nutrilearn.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutrilearn.app.ui.theme.LocalNutriV2Colors
import kotlin.math.abs
import kotlin.math.roundToInt

data class V2FloatingNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

/**
 * Floating translucent glass Bottom Navigation Bar for V2:
 * - Floats cleanly above the system gesture nav pill with calibrated Light/Dark frosted surface.
 * - Crisp 1px top-edge light specular rim.
 * - Single sliding glass indicator pill that stretches subtly while gliding between tabs.
 * - Gently scales down (~0.88x) on downward finger scroll (ignoring fling momentum) and restores on upward scroll.
 */
@Composable
fun V2FloatingNavBar(
    items: List<V2FloatingNavItem>,
    selectedIndex: Int,
    minimized: Boolean,
    onSelect: (V2FloatingNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val v2 = LocalNutriV2Colors.current
    val reducedMotion = rememberReducedMotionEnabled()
    val haptic = LocalHapticFeedback.current
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)

    val barScale by animateFloatAsState(
        targetValue = if (minimized && !reducedMotion) 0.88f else 1f,
        animationSpec = if (reducedMotion) snap() else V2Springs.criticallyDampedFloat,
        label = "v2_floating_nav_scale"
    )
    val barTranslationY by animateFloatAsState(
        targetValue = if (minimized && !reducedMotion) 10f else 0f,
        animationSpec = if (reducedMotion) snap() else V2Springs.criticallyDampedFloat,
        label = "v2_floating_nav_ty"
    )

    val pillPosition = remember { Animatable(safeIndex.toFloat()) }
    LaunchedEffect(safeIndex, reducedMotion) {
        if (reducedMotion) {
            pillPosition.snapTo(safeIndex.toFloat())
        } else {
            pillPosition.animateTo(
                targetValue = safeIndex.toFloat(),
                animationSpec = V2Springs.criticallyDampedFloat
            )
        }
    }

    val shape = RoundedCornerShape(28.dp)
    val rimColor = v2.glassNavRim

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .graphicsLayer {
                    scaleX = barScale
                    scaleY = barScale
                    translationY = barTranslationY
                }
                .clip(shape)
                .drawWithContent {
                    drawContent()
                    // Subtle 1px top-edge specular light rim calibrated for Light & Dark mode
                    val rimBrush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            rimColor.copy(alpha = if (v2.isDark) 0.55f else 0.92f),
                            rimColor.copy(alpha = if (v2.isDark) 0.72f else 1.0f),
                            rimColor.copy(alpha = if (v2.isDark) 0.55f else 0.92f),
                            Color.Transparent
                        )
                    )
                    drawLine(
                        brush = rimBrush,
                        start = Offset(24.dp.toPx(), 0.75.dp.toPx()),
                        end = Offset(size.width - 24.dp.toPx(), 0.75.dp.toPx()),
                        strokeWidth = 1.25.dp.toPx()
                    )
                },
            shape = shape,
            color = v2.glassNavSurface,
            border = BorderStroke(1.dp, v2.hairlineBorder.copy(alpha = if (v2.isDark) 0.85f else 0.95f)),
            shadowElevation = if (v2.isDark) 6.dp else 10.dp
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val slotWidth = maxWidth / items.size
                val slotWidthPx = constraints.maxWidth.toFloat() / items.size
                val currentPos = pillPosition.value
                // Subtle horizontal stretch while pill glides between tabs
                val distanceToTarget = abs(currentPos - safeIndex.toFloat())
                val stretchFactor = if (reducedMotion) 1f else (1f + (distanceToTarget.coerceAtMost(1f) * 0.16f))
                val pillWidth = (slotWidth - 4.dp) * stretchFactor
                val extraWidthPx = ((stretchFactor - 1f) * slotWidthPx) / 2f
                val pillOffsetX = (currentPos * slotWidthPx - extraWidthPx)
                    .coerceIn(0f, (constraints.maxWidth.toFloat() - slotWidthPx * stretchFactor).coerceAtLeast(0f))

                // Single sliding glass pill behind active tab
                Box(
                    modifier = Modifier
                        .offset { IntOffset(pillOffsetX.roundToInt(), 0) }
                        .width(pillWidth.coerceAtMost(maxWidth))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(22.dp))
                        .background(v2.glassNavPill)
                        .border(1.dp, v2.glassNavPillBorder, RoundedCornerShape(22.dp))
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { index, item ->
                        val isSelected = index == safeIndex
                        val interaction = remember { MutableInteractionSource() }
                        val tint by animateColorAsState(
                            targetValue = if (isSelected) v2.brandForest else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = tween(durationMillis = if (reducedMotion) 1 else 180),
                            label = "v2_nav_tint_$index"
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .v2PressScale(interaction)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable(
                                    interactionSource = interaction,
                                    indication = null,
                                    onClick = {
                                        if (!isSelected) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        onSelect(item)
                                    }
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = tint,
                                modifier = Modifier.size(21.dp)
                            )
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
