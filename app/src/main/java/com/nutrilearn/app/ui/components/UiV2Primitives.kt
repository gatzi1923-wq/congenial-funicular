package com.nutrilearn.app.ui.components

import android.provider.Settings
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nutrilearn.app.domain.model.NutrientCategory
import com.nutrilearn.app.ui.theme.LocalNutriV2Colors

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
    shape: Shape = RoundedCornerShape(20.dp),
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
 * Restrained 0.98x spring press-scale feedback for interactive V2 tiles and pills
 * (automatically disabled when OS reduced-motion is enabled).
 */
fun Modifier.v2PressScale(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true
): Modifier = composed {
    val reducedMotion = rememberReducedMotionEnabled()
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && enabled && pressed) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "v2_press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
