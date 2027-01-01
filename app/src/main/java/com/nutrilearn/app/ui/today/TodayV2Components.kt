package com.nutrilearn.app.ui.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import com.nutrilearn.app.ui.components.V2Springs
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign
import kotlin.math.tanh
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutrilearn.app.domain.i18n.localizedName
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.CompleteMealSuggestion
import com.nutrilearn.app.domain.model.DailyEnergyBalance
import com.nutrilearn.app.domain.model.DailyHealthActivity
import com.nutrilearn.app.domain.model.EnergyBalanceTone
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.MealSuggestionResult
import com.nutrilearn.app.domain.model.MicronutrientIntake
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.ui.components.V2Card
import com.nutrilearn.app.ui.components.balancedHeadline
import com.nutrilearn.app.ui.components.rememberReducedMotionEnabled
import com.nutrilearn.app.ui.components.tabularNumbers
import com.nutrilearn.app.ui.components.v2MinTouchTarget
import com.nutrilearn.app.ui.components.v2NestedCornerShape
import com.nutrilearn.app.ui.components.v2PressScale
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr
import com.nutrilearn.app.ui.theme.LocalNutriV2Colors
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private fun formatGroupedInt(value: Long, lang: AppLanguage): String {
    val locale = if (lang == AppLanguage.GERMAN) Locale.GERMANY else Locale.US
    return NumberFormat.getIntegerInstance(locale).format(value)
}

/**
 * Phase 2 V2 Energy Balance bar: collapsed to a sleek 1-line summary by default
 * (e.g., "7.596 Schritte • 1.366 kcal verbrannt ⌄"); tap expands full Health Connect breakdown.
 */
@Composable
fun V2CollapsibleEnergyBalanceBar(
    activity: DailyHealthActivity?,
    balance: DailyEnergyBalance?,
    calmEmptyState: Boolean,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val v2 = LocalNutriV2Colors.current
    var expanded by rememberSaveable { mutableStateOf(false) }

    val summaryLine = remember(activity, balance, lang) {
        val parts = mutableListOf<String>()
        activity?.steps?.takeIf { it > 0L }?.let { steps ->
            parts += "${formatGroupedInt(steps, lang)} ${if (lang == AppLanguage.GERMAN) "Schritte" else "steps"}"
        }
        balance?.burnedKcal?.takeIf { it > 0.0 }?.let { burned ->
            val burnedStr = formatGroupedInt(burned.roundToInt().toLong(), lang)
            parts += if (lang == AppLanguage.GERMAN) "$burnedStr kcal verbrannt" else "$burnedStr kcal burned"
        }
        if (parts.isEmpty()) {
            if (lang == AppLanguage.GERMAN) "Health Connect • Noch keine Daten" else "Health Connect • No activity yet"
        } else {
            parts.joinToString(" • ")
        }
    }

    val reducedMotion = rememberReducedMotionEnabled()
    val morphCorner by animateDpAsState(
        targetValue = if (expanded) 22.dp else 16.dp,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 380f),
        label = "v2_energy_corner_morph"
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (reducedMotion) snap() else V2Springs.criticallyDampedFloat,
        label = "v2_energy_chevron_rot"
    )

    V2Card(
        modifier = modifier.then(
            if (reducedMotion) Modifier else Modifier.animateContentSize(
                animationSpec = V2Springs.criticallyDampedSize
            )
        ),
        shape = RoundedCornerShape(morphCorner),
        borderColor = if (expanded) v2.brandForest.copy(alpha = 0.35f) else v2.hairlineBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .v2MinTouchTarget()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = v2.brandForest,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = summaryLine,
                        style = MaterialTheme.typography.labelLarge.tabularNumbers(),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!expanded && isRefreshing) {
                        // Subtle non-blocking stale-while-revalidate refresh indicator
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .size(12.dp),
                            strokeWidth = 1.6.dp,
                            color = v2.brandForest
                        )
                    }
                    if (expanded) {
                        IconButton(
                            onClick = onRefresh,
                            enabled = !isRefreshing,
                            modifier = Modifier.v2MinTouchTarget()
                        ) {
                            if (isRefreshing) {
                                CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = tr("Refresh activity", "Aktivität aktualisieren"),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) tr("Collapse", "Zuklappen") else tr("Expand", "Aufklappen"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(20.dp)
                            .graphicsLayer { rotationZ = chevronRotation }
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (balance == null || activity?.hasAnyData != true) {
                        Text(
                            text = tr(
                                "No activity recorded yet in Health Connect for this day.",
                                "Für diesen Tag wurden in Health Connect noch keine Aktivitätsdaten gefunden."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr("Eaten", "Gegessen"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${formatGroupedInt(balance.eatenKcal.roundToInt().toLong(), lang)} kcal",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (balance.isTotalBurn) tr("Burned", "Verbrannt") else tr("Active Burn", "Aktiv"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = balance.burnedKcal?.let { "${formatGroupedInt(it.roundToInt().toLong(), lang)} kcal" } ?: "—",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = tr("Net", "Bilanz"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (calmEmptyState) {
                                    Text(
                                        text = tr("Still open", "Noch offen"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = v2.calmNeutral
                                    )
                                } else {
                                    val netVal = balance.netBalanceKcal
                                    val netColor = when (balance.tone) {
                                        EnergyBalanceTone.ON_TRACK -> v2.optimal
                                        EnergyBalanceTone.SLIGHT_DRIFT -> v2.watch
                                        EnergyBalanceTone.OFF_TARGET -> v2.deficit
                                    }
                                    if (netVal != null) {
                                        val rounded = netVal.roundToInt()
                                        val sign = if (rounded > 0) "+" else ""
                                        Text(
                                            text = "$sign${formatGroupedInt(rounded.toLong(), lang)} kcal",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = netColor
                                        )
                                    } else {
                                        Text("—", style = MaterialTheme.typography.titleSmall)
                                    }
                                }
                            }
                        }

                        val steps = activity.steps?.takeIf { it > 0L }
                        val workoutMin = activity.exerciseMinutes?.takeIf { it > 0L }
                        if (steps != null || workoutMin != null) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (steps != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                                            contentDescription = null,
                                            tint = v2.proteinAccent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "${formatGroupedInt(steps, lang)} ${tr("steps", "Schritte")}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (workoutMin != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.FitnessCenter,
                                            contentDescription = null,
                                            tint = v2.proteinAccent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "$workoutMin ${tr("min workout", "Min. Training")}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
}

/**
 * Phase 2 V2 3-chip quick-start strip replacing the passive empty-day box.
 */
@Composable
fun V2EmptyMealsQuickStartStrip(
    previousDayMealCount: Int,
    onCopyPreviousDay: () -> Unit,
    onOpenBarcodeScanner: () -> Unit,
    onOpenMealVision: () -> Unit,
    modifier: Modifier = Modifier
) {
    val v2 = LocalNutriV2Colors.current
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
            Text(
                text = tr("Quick-start your day", "Schnellstart für heute"),
                style = MaterialTheme.typography.titleSmall.balancedHeadline(),
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickStartChipButton(
                    icon = Icons.Filled.History,
                    label = if (previousDayMealCount > 0) {
                        tr("Like yesterday ($previousDayMealCount)", "Wie gestern ($previousDayMealCount)")
                    } else {
                        tr("Like yesterday", "Wie gestern")
                    },
                    enabled = previousDayMealCount > 0,
                    onClick = onCopyPreviousDay,
                    modifier = Modifier.weight(1.15f)
                )
                QuickStartChipButton(
                    icon = Icons.Filled.QrCodeScanner,
                    label = "Barcode",
                    enabled = true,
                    onClick = onOpenBarcodeScanner,
                    modifier = Modifier.weight(0.95f)
                )
                QuickStartChipButton(
                    icon = Icons.Filled.CameraAlt,
                    label = tr("Photo", "Foto"),
                    enabled = true,
                    onClick = onOpenMealVision,
                    modifier = Modifier.weight(0.9f)
                )
            }
        }
    }
}

@Composable
private fun QuickStartChipButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val v2 = LocalNutriV2Colors.current
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .v2PressScale(interactionSource, enabled = enabled)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(14.dp),
        color = if (enabled) v2.brandForestSoft else v2.calmNeutralBg,
        border = BorderStroke(1.dp, if (enabled) v2.brandForest.copy(alpha = 0.25f) else v2.hairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) v2.brandForest else v2.calmNeutral,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (enabled) v2.brandForest else v2.calmNeutral,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Commit 1 V2 Smart Meal Suggestions botanical hero-accent card:
 * Restores the clean on-demand AI recipe generation button ("KI-Rezept vorschlagen")
 * with concise gap count and 2–3 compact read-only priority gap chips, plus smooth loading state.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun V2SmartMealHeroCard(
    result: MealSuggestionResult,
    chronicShortfallTypes: List<com.nutrilearn.app.domain.model.NutrientType>,
    isGeneratingAi: Boolean,
    onOpenSuggestionsSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val v2 = LocalNutriV2Colors.current
    val lang = LocalAppLanguage.current
    val priorityGaps = remember(result.missingNutrients, chronicShortfallTypes) {
        (chronicShortfallTypes + result.missingNutrients).distinct().take(3)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = v2.heroSoftContainer,
        border = BorderStroke(1.dp, v2.brandForest.copy(alpha = if (v2.isDark) 0.42f else 0.28f)),
        shadowElevation = if (v2.isDark) 0.dp else 1.5.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(v2.heroGradientStart, v2.heroGradientEnd)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Smart Meal Suggestions", "Smarte Mahlzeiten-Vorschläge"),
                        style = MaterialTheme.typography.titleMedium.balancedHeadline(),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (result.missingNutrients.isEmpty()) {
                            tr("All key micronutrients look covered today", "Alle wichtigen Mikronährstoffe heute gut gedeckt")
                        } else {
                            tr(
                                "${result.missingNutrients.size} missing micronutrients today",
                                "${result.missingNutrients.size} fehlende Mikronährstoffe heute"
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (priorityGaps.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    priorityGaps.forEach { gapType ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = v2.cardSurface.copy(alpha = if (v2.isDark) 0.72f else 0.92f),
                            border = BorderStroke(1.dp, v2.hairlineBorder)
                        ) {
                            Text(
                                text = gapType.localizedName(lang).substringBefore(" ("),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = v2.brandForest,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onOpenSuggestionsSheet,
                enabled = !isGeneratingAi,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = v2.brandForest,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                if (isGeneratingAi) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(17.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr("Crafting AI Recipe…", "KI-Rezept wird erstellt…"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = tr("Suggest AI Recipe", "KI-Rezept vorschlagen"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Phase 3 V2 "Tages-Fokus (2 Nährstoffe)" mini quest right above the micronutrient grid.
 * Automatically surfaces the 2 most chronically low / achievable gaps and celebrates cleanly
 * when both reach Optimal (>= 70% RDA).
 */
@Composable
fun V2DailyFocusQuestCard(
    focusNutrients: List<MicronutrientIntake>,
    onTapNutrient: (MicronutrientIntake) -> Unit,
    modifier: Modifier = Modifier
) {
    if (focusNutrients.isEmpty()) return
    val lang = LocalAppLanguage.current
    val v2 = LocalNutriV2Colors.current
    val completedCount = focusNutrients.count { it.status == NutrientStatus.OPTIMAL }
    val allDone = completedCount == focusNutrients.size

    V2Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        containerColor = if (allDone) v2.heroSoftContainer else v2.cardSurface,
        borderColor = if (allDone) v2.optimal.copy(alpha = 0.45f) else v2.hairlineBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = if (allDone) Icons.Filled.EmojiEvents else Icons.Filled.GpsFixed,
                        contentDescription = null,
                        tint = if (allDone) v2.optimal else v2.brandForest,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = tr(
                            "Daily Focus (${focusNutrients.size} Nutrients)",
                            "Tages-Fokus (${focusNutrients.size} Nährstoffe)"
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (allDone) v2.optimalBg else v2.brandForestSoft
                ) {
                    Text(
                        text = if (allDone) {
                            tr("Completed! ✨", "Geschafft! ✨")
                        } else {
                            "$completedCount / ${focusNutrients.size}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (allDone) v2.optimal else v2.brandForest,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                focusNutrients.forEach { intake ->
                    val done = intake.status == NutrientStatus.OPTIMAL
                    val pct = intake.percentOfRda.roundToInt()
                    val interaction = remember { MutableInteractionSource() }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .v2PressScale(interaction)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                onClick = { onTapNutrient(intake) }
                            ),
                        shape = RoundedCornerShape(14.dp),
                        color = if (done) v2.optimalBg else v2.cardSubtleSurface,
                        border = BorderStroke(
                            1.dp,
                            if (done) v2.optimal.copy(alpha = 0.4f) else v2.hairlineBorder
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = intake.type.localizedName(lang).substringBefore(" ("),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (done) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = v2.optimal,
                                        modifier = Modifier.size(15.dp)
                                    )
                                } else {
                                    Text(
                                        text = "$pct%",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = v2.watch
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { (intake.percentOfRda / 100f).coerceIn(0f, 1f) },
                                color = if (done) v2.optimal else v2.brandForest,
                                trackColor = v2.chartTrack,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Phase 2 V2 compact 3-column micronutrient mini-gauge grid row.
 * Tapping any tile opens the inline NutrientQuickSheet.
 */
@Composable
fun V2MicronutrientGridRow(
    rowItems: List<MicronutrientIntake>,
    highlightedOptimalTypes: Set<com.nutrilearn.app.domain.model.NutrientType> = emptySet(),
    onTileClick: (MicronutrientIntake) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rowItems.forEach { intake ->
            V2MicronutrientMiniTile(
                intake = intake,
                recentlyReachedOptimal = intake.type in highlightedOptimalTypes,
                onClick = { onTileClick(intake) },
                modifier = Modifier.weight(1f)
            )
        }
        repeat((3 - rowItems.size).coerceAtLeast(0)) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun V2MicronutrientMiniTile(
    intake: MicronutrientIntake,
    recentlyReachedOptimal: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val v2 = LocalNutriV2Colors.current
    val reducedMotion = rememberReducedMotionEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val pct = intake.percentOfRda.roundToInt()
    val progress by animateFloatAsState(
        targetValue = (intake.percentOfRda / 100f).coerceIn(0f, 1f),
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
        label = "micro_tile_ring_${intake.type.name}"
    )

    val ringColor = when {
        intake.consumed <= 0.0 -> v2.categoryTintFg(intake.type.category).copy(alpha = 0.45f)
        intake.status == NutrientStatus.OPTIMAL -> v2.optimal
        intake.status == NutrientStatus.HIGH -> v2.deficit
        else -> v2.watch
    }
    val catBg = v2.categoryTintBg(intake.type.category)
    val catFg = v2.categoryTintFg(intake.type.category)

    Surface(
        modifier = modifier
            .v2PressScale(interactionSource)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(16.dp),
        color = if (recentlyReachedOptimal) v2.optimalBg else v2.cardSurface,
        border = BorderStroke(
            width = if (recentlyReachedOptimal) 1.75.dp else 1.dp,
            color = when {
                recentlyReachedOptimal -> v2.optimal
                intake.status == NutrientStatus.OPTIMAL -> v2.optimal.copy(alpha = 0.35f)
                else -> v2.hairlineBorder
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Subtle category-tinted short code badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(catBg)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = intake.type.shortCode,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = catFg,
                    maxLines = 1
                )
            }

            // Compact mini progress ring with centered %
            Box(
                modifier = Modifier.size(46.dp),
                contentAlignment = Alignment.Center
            ) {
                val track = v2.chartTrack
                Canvas(modifier = Modifier.size(44.dp)) {
                    val strokePx = 4.5.dp.toPx()
                    val inset = strokePx / 2f
                    val arcSize = Size(size.width - strokePx, size.height - strokePx)
                    val topLeft = Offset(inset, inset)
                    drawArc(
                        color = track,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                    if (progress > 0.005f) {
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = progress * 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                }
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp).tabularNumbers(),
                    fontWeight = FontWeight.Bold,
                    color = if (intake.consumed <= 0.0) v2.calmNeutral else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }

            Text(
                text = intake.type.localizedName(lang).substringBefore(" ("),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Commit 3 V2 Elastic Rubber-Band Swipe wrapper for Logged Meal Cards:
 * - Soft edge resistance on sideways drag (smooth tanh rubber-banding).
 * - Swipe right → forest-green Edit glow; Swipe left → crimson Delete glow (triggers 5s Undo toast).
 * - Single crisp haptic pop right when crossing the armed threshold.
 * - Momentum spring bounce-back on release/cancel.
 */
@Composable
fun V2ElasticSwipeMealCard(
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val v2 = LocalNutriV2Colors.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotionEnabled()
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val armThresholdPx = with(density) { 74.dp.toPx() }
    val maxElasticPx = with(density) { 108.dp.toPx() }
    val offsetX = remember { Animatable(0f) }
    var rawDragPx by remember { mutableStateOf(0f) }
    var armedDirection by remember { mutableStateOf(0) } // -1 delete, +1 edit, 0 neutral

    val progress = (abs(offsetX.value) / armThresholdPx).coerceIn(0f, 1.15f)
    val isRightEdit = offsetX.value > 0f
    val isLeftDelete = offsetX.value < 0f
    val isArmed = abs(offsetX.value) >= armThresholdPx * 0.92f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
    ) {
        // Progressive threshold glow backdrop behind the card
        if (abs(offsetX.value) > 2f) {
            val bgColor = if (isRightEdit) {
                v2.swipeEditBg.copy(alpha = (0.35f + progress * 0.65f).coerceIn(0f, 1f))
            } else {
                v2.swipeDeleteBg.copy(alpha = (0.35f + progress * 0.65f).coerceIn(0f, 1f))
            }
            val iconTint = if (isRightEdit) v2.brandForest else v2.deficit
            val iconScale = (0.82f + progress * 0.28f).coerceAtMost(1.18f)

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(bgColor)
                    .padding(horizontal = 20.dp),
                contentAlignment = if (isRightEdit) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
                ) {
                    Icon(
                        imageVector = if (isRightEdit) Icons.Filled.Edit else Icons.Filled.DeleteOutline,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                    if (isArmed) {
                        Text(
                            text = if (isRightEdit) tr("Edit", "Bearbeiten") else tr("Remove", "Entfernen"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = iconTint
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(reducedMotion) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            rawDragPx = offsetX.value
                            armedDirection = 0
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            rawDragPx += dragAmount
                            // Elastic rubber-banding curve: tracks 1:1 early, resists gently near maxElasticPx
                            val elastic = (sign(rawDragPx) * maxElasticPx * tanh((abs(rawDragPx) / (maxElasticPx * 1.15f)).toDouble())).toFloat()
                            val nextArmed = when {
                                elastic >= armThresholdPx * 0.92f -> 1
                                elastic <= -armThresholdPx * 0.92f -> -1
                                else -> 0
                            }
                            if (nextArmed != 0 && nextArmed != armedDirection) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            armedDirection = nextArmed
                            scope.launch { offsetX.snapTo(elastic) }
                        },
                        onDragCancel = {
                            rawDragPx = 0f
                            armedDirection = 0
                            scope.launch {
                                if (reducedMotion) offsetX.snapTo(0f)
                                else offsetX.animateTo(0f, animationSpec = V2Springs.momentumBounceFloat)
                            }
                        },
                        onDragEnd = {
                            val trigger = armedDirection
                            rawDragPx = 0f
                            armedDirection = 0
                            scope.launch {
                                if (reducedMotion) offsetX.snapTo(0f)
                                else offsetX.animateTo(0f, animationSpec = V2Springs.momentumBounceFloat)
                            }
                            when (trigger) {
                                1 -> onEdit()
                                -1 -> onDelete()
                            }
                        }
                    )
                }
        ) {
            content()
        }
    }
}
