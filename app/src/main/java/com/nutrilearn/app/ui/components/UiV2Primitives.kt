package com.nutrilearn.app.ui.components

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.nutrilearn.app.domain.model.NutrientCategory
import com.nutrilearn.app.ui.theme.LocalNutriV2Colors
import kotlinx.coroutines.delay

/**
 * Checks Android's system reduced-motion setting (`ANIMATOR_DURATION_SCALE == 0f`)
 * so all V2 spring animations and micro-interactions stay respectful of accessibility settings.
 */
@Composable
fun rememberReducedMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
}

/**
 * Enables tabular lining figures (`tnum`) so dynamic counters and list columns never jitter horizontally.
 */
fun TextStyle.tabularNumbers(): TextStyle = copy(fontFeatureSettings = "tnum")

/**
 * Applies balanced heading line-wrapping to avoid orphan single words on the last line.
 */
fun TextStyle.balancedHeadline(): TextStyle = copy(lineBreak = LineBreak.Heading)

/**
 * Consistent nested corner geometry (`innerRadius = (outerRadius - padding).coerceAtLeast(8.dp)`).
 */
fun v2ContinuousCornerShape(radius: Dp): Shape = RoundedCornerShape(radius)

fun v2NestedCornerShape(outerRadius: Dp, padding: Dp): Shape =
    RoundedCornerShape((outerRadius - padding).coerceAtLeast(8.dp))

/**
 * Ensures compact interactive controls meet Material's 48x48dp minimum touch target ergonomically.
 */
fun Modifier.v2MinTouchTarget(): Modifier = this.sizeIn(minWidth = 48.dp, minHeight = 48.dp)

/**
 * Horizontal LazyRow with theme-matched edge gradient fades so filter chips never hard-clip mid-word
 * on narrow screens in either Light or Dark mode.
 */
@Composable
fun FadingHorizontalChipRow(
    modifier: Modifier = Modifier,
    fadeColor: Color = MaterialTheme.colorScheme.background,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(8.dp),
    listState: LazyListState = rememberLazyListState(),
    edgeFadeWidth: Dp = 28.dp,
    content: LazyListScope.() -> Unit
) {
    val canScrollForward by remember(listState) {
        derivedStateOf { listState.canScrollForward }
    }
    val canScrollBackward by remember(listState) {
        derivedStateOf { listState.canScrollBackward }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        LazyRow(
            state = listState,
            contentPadding = contentPadding,
            horizontalArrangement = horizontalArrangement,
            content = content
        )

        if (canScrollBackward) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(edgeFadeWidth)
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(fadeColor, fadeColor.copy(alpha = 0f))
                        )
                    )
            )
        }

        if (canScrollForward) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(edgeFadeWidth)
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(fadeColor.copy(alpha = 0f), fadeColor)
                        )
                    )
            )
        }
    }
}

/**
 * Three-tier V2 card: pure white + subtle hairline & soft elevation in Light mode;
 * elevated charcoal-sage + crisp 1dp hairline border (no muddy shadows) in Dark mode.
 */
@Composable
fun V2Card(
    modifier: Modifier = Modifier,
    shape: Shape = v2ContinuousCornerShape(20.dp),
    containerColor: Color = LocalNutriV2Colors.current.cardSurface,
    borderColor: Color = LocalNutriV2Colors.current.hairlineBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    val v2 = LocalNutriV2Colors.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (v2.isDark) 0.dp else 1.5.dp
        ),
        content = content
    )
}

/**
 * Subtle micronutrient category badge pill calibrated for both Light & Dark modes.
 */
@Composable
fun V2CategoryCodeBadge(
    shortCode: String,
    category: NutrientCategory,
    modifier: Modifier = Modifier
) {
    val v2 = LocalNutriV2Colors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(v2.categoryTintBg(category))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = shortCode,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = v2.categoryTintFg(category)
        )
    }
}

/**
 * Global V2 Spring Physics rules:
 * - Critically damped defaults (dampingFraction ≈ 1.0, ~0.3–0.4s) for menus, toggles, expands.
 * - Momentum bounce (dampingFraction ≈ 0.80) strictly for physical flicks/drags.
 * - Interactive drag velocity handoff (dampingFraction ≈ 0.86, snappy stiffness) for direct drags.
 */
object V2Springs {
    val criticallyDampedFloat = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 400f
    )
    val criticallyDampedSize = spring<IntSize>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 380f
    )
    val momentumBounceFloat = spring<Float>(
        dampingRatio = 0.80f,
        stiffness = 340f
    )
    val interactiveDragFloat = spring<Float>(
        dampingRatio = 0.86f,
        stiffness = 850f
    )
}

/**
 * Shared nested scroll connection allowing V2 tab lists to report downward finger scrolls
 * (ignoring fling momentum) to the floating glass bottom navigation bar.
 */
val LocalV2NavScrollConnection = compositionLocalOf<NestedScrollConnection?> { null }

/**
 * Bottom clearance padding for V2 scrolling screens so the final item clears the floating glass nav bar.
 */
val V2FloatingNavBottomClearance = 104.dp

/**
 * Restrained 0.97x pointer-down spring press-scale feedback for interactive V2 cards, tiles, and pills.
 * Triggers immediately on pointer-down (not touch-up) and disables cleanly under OS reduced-motion.
 */
fun Modifier.v2PressScale(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true
): Modifier = composed {
    val reducedMotion = rememberReducedMotionEnabled()
    val interactionPressed by interactionSource.collectIsPressedAsState()
    var pointerPressed by remember { mutableStateOf(false) }
    val isPressed = enabled && (interactionPressed || pointerPressed)
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && isPressed) 0.97f else 1f,
        animationSpec = V2Springs.criticallyDampedFloat,
        label = "v2_press_scale"
    )
    this
        .pointerInput(enabled, reducedMotion) {
            if (!enabled || reducedMotion) return@pointerInput
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                pointerPressed = true
                try {
                    waitForUpOrCancellation()
                } finally {
                    pointerPressed = false
                }
            }
        }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
}

/**
 * Standalone pointer-down 0.97x press-scale modifier for cards or pills that don't share an interactionSource.
 */
fun Modifier.v2PointerDownScale(enabled: Boolean = true): Modifier = composed {
    val reducedMotion = rememberReducedMotionEnabled()
    var pointerPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && enabled && pointerPressed) 0.97f else 1f,
        animationSpec = V2Springs.criticallyDampedFloat,
        label = "v2_pointer_down_scale"
    )
    this
        .pointerInput(enabled, reducedMotion) {
            if (!enabled || reducedMotion) return@pointerInput
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                pointerPressed = true
                try {
                    waitForUpOrCancellation()
                } finally {
                    pointerPressed = false
                }
            }
        }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
}

/**
 * Theme-matched shimmering skeleton brush respecting OS reduced-motion settings.
 */
@Composable
fun rememberV2ShimmerBrush(): Brush {
    val v2 = LocalNutriV2Colors.current
    val reducedMotion = rememberReducedMotionEnabled()
    val base = v2.cardSubtleSurface
    val highlight = v2.shimmerHighlight

    if (reducedMotion) {
        return Brush.linearGradient(colors = listOf(base, base))
    }

    val transition = rememberInfiniteTransition(label = "v2_shimmer")
    val shift by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "v2_shimmer_shift"
    )
    return Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(shift - 220f, 0f),
        end = Offset(shift, 180f)
    )
}

@Composable
fun V2SkeletonBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(10.dp)
) {
    val brush = rememberV2ShimmerBrush()
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

/**
 * Shimmering skeleton card mirroring a Gemini AI recipe or deep-dive breakdown card.
 */
@Composable
fun V2ContentSkeletonCard(
    modifier: Modifier = Modifier,
    lines: Int = 3
) {
    V2Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                V2SkeletonBox(modifier = Modifier.size(34.dp), shape = RoundedCornerShape(10.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    V2SkeletonBox(modifier = Modifier.fillMaxWidth(0.62f).height(14.dp))
                    V2SkeletonBox(modifier = Modifier.fillMaxWidth(0.40f).height(10.dp))
                }
            }
            repeat(lines) { idx ->
                val widthFraction = when (idx % 3) {
                    0 -> 0.94f
                    1 -> 0.82f
                    else -> 0.68f
                }
                V2SkeletonBox(
                    modifier = Modifier
                        .fillMaxWidth(widthFraction)
                        .height(11.dp)
                )
            }
        }
    }
}

/**
 * Smooth ambient gradient placeholder transitioning cleanly into sharp meal/product photos
 * via Coil crossfade (never a hard white/grey pop-in).
 */
@Composable
fun V2AmbientPhotoThumbnail(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 10.dp
) {
    val context = LocalContext.current
    val v2 = LocalNutriV2Colors.current
    val reducedMotion = rememberReducedMotionEnabled()
    val ambientBrush = remember(v2.isDark) {
        Brush.linearGradient(
            colors = listOf(v2.heroSoftContainer, v2.cardSubtleSurface)
        )
    }
    val request = remember(model, reducedMotion) {
        ImageRequest.Builder(context)
            .data(model)
            .crossfade(if (reducedMotion) 0 else 240)
            .build()
    }
    SubcomposeAsyncImage(
        model = request,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(cornerRadius)),
        loading = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ambientBrush)
            )
        },
        error = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ambientBrush)
            )
        }
    )
}

/**
 * Sleek bottom Undo toast with a live 5-second countdown bar and generous 48dp Undo target.
 */
@Composable
fun V2UndoToastBanner(
    message: String,
    undoLabel: String,
    durationMillis: Long = 5_000L,
    key: Any,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val v2 = LocalNutriV2Colors.current
    var progress by remember(key) { mutableFloatStateOf(1f) }
    val secondsLeft = ((progress * durationMillis) / 1000f).toInt().coerceAtLeast(1)

    LaunchedEffect(key) {
        val steps = 50
        val stepDelay = (durationMillis / steps).coerceAtLeast(16L)
        for (i in steps downTo 0) {
            progress = i.toFloat() / steps.toFloat()
            if (i > 0) delay(stepDelay)
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = v2.toastSurface,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, v2.brandForest.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = v2.toastText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${secondsLeft}s",
                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                        color = v2.toastSubtext
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                TextButton(
                    onClick = onUndo,
                    modifier = Modifier.v2MinTouchTarget()
                ) {
                    Text(
                        text = undoLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = v2.toastAccent
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = v2.toastAccent,
                trackColor = v2.toastText.copy(alpha = 0.12f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
            )
        }
    }
}

