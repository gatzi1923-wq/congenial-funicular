package com.nutrilearn.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

/**
 * Rolling mechanical odometer digit counter paired with `tnum` tabular lining numerals.
 * Each digit slot animates vertically with subtle right-to-left stagger when [value] changes,
 * and falls back cleanly to static text under OS reduced-motion.
 */
@Composable
fun V2RollingNumberText(
    value: Int,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    prefix: String = "",
    suffix: String = "",
    fontWeight: FontWeight? = null
) {
    val reducedMotion = rememberReducedMotionEnabled()
    val tabularStyle = remember(style, fontWeight) {
        style.tabularNumbers().let { s -> if (fontWeight != null) s.copy(fontWeight = fontWeight) else s }
    }

    if (reducedMotion) {
        Text(
            text = "$prefix$value$suffix",
            style = tabularStyle,
            color = color,
            maxLines = 1,
            softWrap = false,
            modifier = modifier
        )
        return
    }

    var previousValue by remember { mutableIntStateOf(value) }
    val increasing = value >= previousValue
    SideEffect {
        previousValue = value
    }

    val digits = value.toString()

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (prefix.isNotEmpty()) {
            Text(
                text = prefix,
                style = tabularStyle,
                color = color,
                maxLines = 1,
                softWrap = false
            )
        }

        digits.forEachIndexed { index, digitChar ->
            val distanceFromRight = (digits.length - 1 - index).coerceAtLeast(0)
            val durationMs = (210 + distanceFromRight * 35).coerceAtMost(340)
            AnimatedContent(
                targetState = digitChar,
                transitionSpec = {
                    val enter = if (increasing) {
                        slideInVertically(tween(durationMs)) { it } + fadeIn(tween(durationMs / 2))
                    } else {
                        slideInVertically(tween(durationMs)) { -it } + fadeIn(tween(durationMs / 2))
                    }
                    val exit = if (increasing) {
                        slideOutVertically(tween(durationMs)) { -it } + fadeOut(tween(durationMs / 2))
                    } else {
                        slideOutVertically(tween(durationMs)) { it } + fadeOut(tween(durationMs / 2))
                    }
                    ContentTransform(
                        targetContentEnter = enter,
                        initialContentExit = exit,
                        sizeTransform = SizeTransform(clip = false)
                    )
                },
                label = "v2_odometer_slot_$index"
            ) { ch ->
                Text(
                    text = ch.toString(),
                    style = tabularStyle,
                    color = color,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        if (suffix.isNotEmpty()) {
            Text(
                text = suffix,
                style = tabularStyle,
                color = color,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
