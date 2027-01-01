package com.nutrilearn.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr
import com.nutrilearn.app.ui.theme.LocalExperimentalUiV2
import com.nutrilearn.app.ui.theme.LocalNutriV2Colors
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object DateStripMomentum {
    /**
     * Projects finger release velocity forward to compute natural magnetic landing offset:
     * `current + (velocity / 1000) * d / (1 - d)` with `d = 0.998`.
     */
    fun projectOffset(
        currentPx: Float,
        velocityPxPerSecond: Float,
        decelerationRate: Float = 0.998f
    ): Float {
        val d = decelerationRate.coerceIn(0.90f, 0.9995f)
        return currentPx + (velocityPxPerSecond / 1000f) * (d / (1f - d))
    }
}

@Composable
fun DateStripSelector(
    selectedEpochDay: Long,
    onSelectEpochDay: (Long) -> Unit,
    modifier: Modifier = Modifier,
    dayCompletionByEpochDay: Map<Long, Float> = emptyMap(),
    frozenEpochDays: Set<Long> = emptySet()
) {
    val isV2 = LocalExperimentalUiV2.current
    val v2 = LocalNutriV2Colors.current
    val reducedMotion = rememberReducedMotionEnabled()
    val haptic = LocalHapticFeedback.current
    val today = remember { LocalDate.now() }
    val days = remember(today) { (-10L..3L).map { offset -> today.plusDays(offset) } }
    val selectedDate = LocalDate.ofEpochDay(selectedEpochDay)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = 7)
    val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val defaultFlingBehavior = ScrollableDefaults.flingBehavior()

    LaunchedEffect(selectedEpochDay) {
        val index = days.indexOfFirst { it.toEpochDay() == selectedEpochDay }
        if (index >= 0) {
            if (reducedMotion) {
                listState.scrollToItem((index - 2).coerceAtLeast(0))
            } else {
                listState.animateScrollToItem((index - 2).coerceAtLeast(0))
            }
        }
    }

    // Subtle detent haptic ticks as date tiles cross center while actively scrolling in V2
    LaunchedEffect(listState, isV2) {
        if (!isV2) return@LaunchedEffect
        snapshotFlow {
            val layout = listState.layoutInfo
            val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2
            val centerItem = layout.visibleItemsInfo.minByOrNull { item ->
                kotlin.math.abs((item.offset + item.size / 2) - viewportCenter)
            }
            (centerItem?.index ?: -1) to listState.isScrollInProgress
        }
            .distinctUntilChanged()
            .drop(1)
            .collect { (centerIdx, scrolling) ->
                if (scrolling && centerIdx >= 0) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
    }

    val lang = LocalAppLanguage.current
    val locale = if (lang == AppLanguage.GERMAN) Locale.GERMAN else Locale.ENGLISH
    val headerFormatter = remember(lang) {
        val pattern = if (lang == AppLanguage.GERMAN) "EEEE, d. MMM" else "EEEE, MMM d"
        DateTimeFormatter.ofPattern(pattern, locale)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (selectedDate == today) "${tr("Today", "Heute")} • ${selectedDate.format(headerFormatter)}"
                else selectedDate.format(headerFormatter),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (selectedDate != today) {
                TextButton(onClick = { onSelectEpochDay(today.toEpochDay()) }) {
                    Text(tr("Jump to Today", "Zu Heute"))
                }
            }
        }

        LazyRow(
            state = listState,
            flingBehavior = if (isV2 && !reducedMotion) snapFlingBehavior else defaultFlingBehavior,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(days, key = { it.toEpochDay() }) { date ->
                val epochDay = date.toEpochDay()
                val isSelected = epochDay == selectedEpochDay
                val isToday = date == today
                val completion = dayCompletionByEpochDay[epochDay] ?: 0f
                val isFrozen = epochDay in frozenEpochDays
                val interactionSource = remember { MutableInteractionSource() }

                Surface(
                    modifier = Modifier
                        .width(54.dp)
                        .then(if (isV2) Modifier.v2PressScale(interactionSource) else Modifier)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = {
                                if (isV2 && !isSelected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onSelectEpochDay(epochDay)
                            }
                        ),
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        isSelected -> MaterialTheme.colorScheme.primary
                        isV2 -> v2.cardSurface
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    },
                    border = when {
                        isToday && !isSelected -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        isV2 && !isSelected -> BorderStroke(1.dp, v2.hairlineBorder)
                        else -> null
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = date.dayOfMonth.toString(),
                            style = if (isV2) MaterialTheme.typography.titleMedium.tabularNumbers() else MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface
                        )
                        if (isV2) {
                            val ringTrack = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f)
                            } else {
                                v2.chartTrack
                            }
                            val ringFill = when {
                                isFrozen -> if (isSelected) MaterialTheme.colorScheme.onPrimary else v2.mineralsTintFg
                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                completion >= 0.7f -> v2.optimal
                                completion > 0f -> v2.brandForest
                                else -> Color.Transparent
                            }
                            Canvas(modifier = Modifier.size(11.dp)) {
                                val stroke = 2.dp.toPx()
                                val inset = stroke / 2f
                                val arcSize = Size(size.width - stroke, size.height - stroke)
                                val topLeft = Offset(inset, inset)
                                drawArc(
                                    color = ringTrack,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                if (isFrozen) {
                                    drawCircle(color = ringFill, radius = 2.4.dp.toPx())
                                } else if (completion > 0.01f) {
                                    drawArc(
                                        color = ringFill,
                                        startAngle = -90f,
                                        sweepAngle = completion.coerceIn(0.12f, 1f) * 360f,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
