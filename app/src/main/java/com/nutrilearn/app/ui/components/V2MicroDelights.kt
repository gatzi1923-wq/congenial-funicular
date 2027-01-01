package com.nutrilearn.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nutrilearn.app.ui.theme.LocalNutriV2Colors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure, testable multi-tap burst detector with session cooldown for silent visual micro-animations
 * (7 rapid taps on the streak flame pill or NutriLearn leaf logo).
 */
class RapidTapCounter(
    private val targetTaps: Int = 7,
    private val windowMs: Long = 2_400L,
    private val cooldownMs: Long = 30_000L
) {
    private val tapTimestamps = ArrayDeque<Long>()
    private var lastTriggerMs: Long = Long.MIN_VALUE

    fun registerTap(nowMs: Long): Boolean {
        if (lastTriggerMs != Long.MIN_VALUE && (nowMs - lastTriggerMs) < cooldownMs) {
            return false
        }
        while (tapTimestamps.isNotEmpty() && (nowMs - tapTimestamps.first()) > windowMs) {
            tapTimestamps.removeFirst()
        }
        tapTimestamps.addLast(nowMs)
        if (tapTimestamps.size >= targetTaps) {
            tapTimestamps.clear()
            lastTriggerMs = nowMs
            return true
        }
        return false
    }
}

/**
 * Animated golden foil gradient brush for the 24/24 pill and the permanent "Labor-Wunder" collectible sticker.
 * Respects OS reduced-motion by falling back to a calm static gold gradient.
 */
@Composable
fun rememberV2GoldFoilBrush(): Brush {
    val v2 = LocalNutriV2Colors.current
    val reducedMotion = rememberReducedMotionEnabled()
    if (reducedMotion) {
        return Brush.linearGradient(
            colors = listOf(v2.goldFoilStart, v2.goldFoilMid, v2.goldFoilEnd)
        )
    }
    val transition = rememberInfiniteTransition(label = "v2_gold_foil_sweep")
    val shift by transition.animateFloat(
        initialValue = -160f,
        targetValue = 480f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "v2_gold_foil_shift"
    )
    return Brush.linearGradient(
        colors = listOf(v2.goldFoilStart, v2.goldFoilMid, v2.goldFoilEnd, v2.goldFoilMid, v2.goldFoilStart),
        start = Offset(shift - 180f, 0f),
        end = Offset(shift, 120f)
    )
}

/**
 * Hidden collectible "Labor-Wunder" golden foil sticker badge inside Wissens-Hub,
 * permanently unlocked upon hitting 24/24 optimal micronutrients in a single day.
 * Purely visual — zero snarky text or toasts.
 */
@Composable
fun V2LaborWunderStickerBadge(
    modifier: Modifier = Modifier
) {
    val v2 = LocalNutriV2Colors.current
    val reducedMotion = rememberReducedMotionEnabled()
    val goldBrush = rememberV2GoldFoilBrush()
    val entryScale = remember { Animatable(if (reducedMotion) 1f else 0.86f) }

    LaunchedEffect(Unit) {
        if (!reducedMotion) {
            entryScale.animateTo(1f, animationSpec = V2Springs.criticallyDampedFloat)
        }
    }

    Surface(
        modifier = modifier.graphicsLayer {
            scaleX = entryScale.value
            scaleY = entryScale.value
        },
        shape = RoundedCornerShape(999.dp),
        color = Color.Transparent,
        border = BorderStroke(1.25.dp, v2.goldFoilMid),
        shadowElevation = if (v2.isDark) 2.dp else 4.dp
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(goldBrush)
                .padding(horizontal = 11.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = v2.goldFoilOnBg,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Labor-Wunder",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = v2.goldFoilOnBg
            )
        }
    }
}

/**
 * Silent drifting leaves micro-animation triggered by 7 rapid taps on the NutriLearn leaf logo.
 * Emits 7 tiny botanical leaves drifting softly down the header (disabled under reduced motion).
 */
@Composable
fun V2DriftingLeavesOverlay(
    burstTrigger: Int,
    modifier: Modifier = Modifier
) {
    val v2 = LocalNutriV2Colors.current
    val reducedMotion = rememberReducedMotionEnabled()
    if (burstTrigger <= 0 || reducedMotion) return

    val progress = remember(burstTrigger) { Animatable(0f) }
    LaunchedEffect(burstTrigger) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1350, easing = FastOutSlowInEasing))
    }

    val t = progress.value
    if (t >= 0.999f) return

    val leafColors = remember(v2) {
        listOf(v2.brandForest, v2.optimal, v2.proteinAccent, v2.brandForest, v2.optimal, v2.proteinAccent, v2.brandForest)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val count = 7
        for (i in 0 until count) {
            val stagger = i * 0.055f
            val localT = ((t - stagger) / (1f - stagger)).coerceIn(0f, 1f)
            if (localT <= 0f) continue
            val startX = size.width * (0.14f + i * 0.065f)
            val swayX = sin(localT * PI * 2.2 + i * 0.9).toFloat() * 18.dp.toPx()
            val x = startX + swayX
            val y = 12.dp.toPx() + localT * (size.height * 0.34f + (i % 3) * 26.dp.toPx())
            val alpha = (1f - localT * localT).coerceIn(0f, 0.9f)
            val leafLen = (7f + (i % 3) * 2f).dp.toPx()
            val angle = -25f + localT * 140f * if (i % 2 == 0) 1f else -1f

            rotate(degrees = angle, pivot = Offset(x, y)) {
                val path = Path().apply {
                    moveTo(x, y - leafLen * 0.6f)
                    quadraticTo(x + leafLen * 0.55f, y, x, y + leafLen * 0.6f)
                    quadraticTo(x - leafLen * 0.55f, y, x, y - leafLen * 0.6f)
                    close()
                }
                drawPath(path = path, color = leafColors[i % leafColors.size].copy(alpha = alpha))
            }
        }
    }
}

/**
 * Brief subtle gold confetti burst triggered strictly on exact calorie target (0 kcal übrig after logging food),
 * capped at max once per day. Purely visual — zero text or toasts.
 */
@Composable
fun V2GoldConfettiBurstOverlay(
    burstTrigger: Int,
    modifier: Modifier = Modifier
) {
    val v2 = LocalNutriV2Colors.current
    val reducedMotion = rememberReducedMotionEnabled()
    if (burstTrigger <= 0 || reducedMotion) return

    val progress = remember(burstTrigger) { Animatable(0f) }
    LaunchedEffect(burstTrigger) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1250, easing = FastOutSlowInEasing))
    }

    val t = progress.value
    if (t >= 0.999f) return

    val palette = remember(v2) {
        listOf(v2.goldFoilMid, v2.goldFoilStart, v2.goldFoilEnd, v2.brandForest, v2.proteinAccent)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val originX = size.width * 0.28f
        val originY = size.height * 0.24f
        val particleCount = 18
        for (i in 0 until particleCount) {
            val angleDeg = -155.0 + (i * (130.0 / (particleCount - 1)))
            val angleRad = angleDeg * PI / 180.0
            val speed = (82f + (i % 4) * 28f).dp.toPx()
            val gravity = 145.dp.toPx()
            val px = originX + (cos(angleRad) * speed * t).toFloat()
            val py = originY + (sin(angleRad) * speed * t).toFloat() + (0.5f * gravity * t * t)
            val alpha = (1f - t * t).coerceIn(0f, 0.92f)
            val w = (4.5f + (i % 3) * 1.5f).dp.toPx()
            val h = (2.8f + (i % 2) * 1.4f).dp.toPx()
            val rot = i * 24f + t * 220f * if (i % 2 == 0) 1f else -1f

            rotate(degrees = rot, pivot = Offset(px, py)) {
                drawRect(
                    color = palette[i % palette.size].copy(alpha = alpha),
                    topLeft = Offset(px - w / 2f, py - h / 2f),
                    size = Size(w, h)
                )
            }
        }
    }
}
