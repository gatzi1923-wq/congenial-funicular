package com.nutrilearn.app.ui.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.nutrilearn.app.domain.i18n.FoodGermanCatalog
import com.nutrilearn.app.domain.i18n.localizedLabel
import com.nutrilearn.app.domain.model.DailyEnergyBalance
import com.nutrilearn.app.domain.model.DailyHealthActivity
import com.nutrilearn.app.domain.model.DeficiencyRiskLevel
import com.nutrilearn.app.domain.model.EnergyBalanceTone
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.MicronutrientIntake
import com.nutrilearn.app.domain.model.NutrientCategory
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.ui.components.CalorieProgressRing
import com.nutrilearn.app.ui.components.DateStripSelector
import com.nutrilearn.app.ui.components.FadingHorizontalChipRow
import com.nutrilearn.app.ui.components.LocalV2NavScrollConnection
import com.nutrilearn.app.ui.components.MacroProgressBar
import com.nutrilearn.app.ui.components.MicronutrientRow
import com.nutrilearn.app.ui.components.NutrientFormatters
import com.nutrilearn.app.ui.components.ProfileCornerButton
import com.nutrilearn.app.ui.components.RapidTapCounter
import com.nutrilearn.app.ui.components.V2AmbientPhotoThumbnail
import com.nutrilearn.app.ui.components.V2Card
import com.nutrilearn.app.ui.components.V2DriftingLeavesOverlay
import com.nutrilearn.app.ui.components.V2FloatingNavBottomClearance
import com.nutrilearn.app.ui.components.V2GoldConfettiBurstOverlay
import com.nutrilearn.app.ui.components.V2Springs
import com.nutrilearn.app.ui.components.V2UndoToastBanner
import com.nutrilearn.app.ui.components.balancedHeadline
import com.nutrilearn.app.ui.components.rememberReducedMotionEnabled
import com.nutrilearn.app.ui.components.rememberV2GoldFoilBrush
import com.nutrilearn.app.ui.components.tabularNumbers
import com.nutrilearn.app.ui.components.v2MinTouchTarget
import com.nutrilearn.app.ui.components.v2PointerDownScale
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr
import com.nutrilearn.app.ui.theme.CarbsAccent
import com.nutrilearn.app.ui.theme.FatAccent
import com.nutrilearn.app.ui.theme.LocalExperimentalUiV2
import com.nutrilearn.app.ui.theme.LocalNutriV2Colors
import com.nutrilearn.app.ui.theme.ProteinAccent
import com.nutrilearn.app.ui.theme.StatusHighColor
import com.nutrilearn.app.ui.theme.StatusLowColor
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    openSuggestionsTrigger: Int = 0,
    onSuggestionsTriggerConsumed: () -> Unit = {},
    onNutrientClick: (NutrientType) -> Unit,
    onQuickLogClick: () -> Unit,
    onOpenBarcodeScanner: () -> Unit = {},
    onOpenMealVision: () -> Unit = {},
    onOpenProfile: () -> Unit,
    onOpenTrends: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lang = LocalAppLanguage.current
    val isV2 = LocalExperimentalUiV2.current
    val v2 = LocalNutriV2Colors.current
    val summary = state.summary
    val isTodayZeroMeals = remember(state.selectedEpochDay, summary.entries.size) {
        summary.entries.isEmpty() && state.selectedEpochDay == LocalDate.now().toEpochDay()
    }
    var showSuggestionsSheet by remember { mutableStateOf(false) }
    var entryToEdit by remember { mutableStateOf<MealLogEntry?>(null) }
    var quickSheetNutrient by remember { mutableStateOf<MicronutrientIntake?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotionEnabled()
    val scope = rememberCoroutineScope()
    val navScrollConnection = LocalV2NavScrollConnection.current

    // Commit 3 Silent Micro-Animations (zero text/toasts; session cooldowns)
    val flameTapCounter = remember { RapidTapCounter(targetTaps = 7) }
    val leafTapCounter = remember { RapidTapCounter(targetTaps = 7) }
    val flameWobble = remember { Animatable(0f) }
    var flameHotFlash by remember { mutableStateOf(false) }
    val leafSpin = remember { Animatable(0f) }
    var leafBurstTrigger by remember { mutableIntStateOf(0) }
    var exactKcalConfettiTrigger by remember { mutableIntStateOf(0) }

    val optimalCount = summary.micronutrientStatuses.count { it.status == NutrientStatus.OPTIMAL }
    val all24Optimal = optimalCount >= NutrientType.entries.size

    // Permanent silent unlock of "Labor-Wunder" collectible sticker when reaching 24/24 optimal in a single day
    LaunchedEffect(all24Optimal, state.laborWunderUnlocked) {
        if (all24Optimal && !state.laborWunderUnlocked) {
            viewModel.unlockLaborWunder()
        }
    }

    // Exact calorie target (0 kcal übrig after logging food) -> subtle gold confetti burst (max once per day)
    val exactRemaining = (summary.targets.kcal - summary.totals.kcal).roundToInt()
    LaunchedEffect(exactRemaining, summary.entries.size, state.selectedEpochDay, state.lastExactKcalConfettiEpochDay, isV2) {
        if (isV2 &&
            summary.entries.isNotEmpty() &&
            exactRemaining == 0 &&
            state.lastExactKcalConfettiEpochDay != state.selectedEpochDay
        ) {
            viewModel.markExactKcalConfettiShown(state.selectedEpochDay)
            exactKcalConfettiTrigger += 1
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    // Phase 3 V2: Detect LOW -> OPTIMAL transitions & full Daily Focus milestone for restrained haptics + emerald glow
    var prevStatuses by remember(state.selectedEpochDay) { mutableStateOf<Map<NutrientType, NutrientStatus>?>(null) }
    var newlyOptimalTypes by remember(state.selectedEpochDay) { mutableStateOf<Set<NutrientType>>(emptySet()) }
    LaunchedEffect(summary.micronutrientStatuses, isV2) {
        val currentMap = summary.micronutrientStatuses.associate { it.type to it.status }
        val prior = prevStatuses
        if (isV2 && prior != null) {
            val crossed = currentMap.filter { (type, status) ->
                status == NutrientStatus.OPTIMAL && prior[type] == NutrientStatus.LOW
            }.keys
            if (crossed.isNotEmpty()) {
                newlyOptimalTypes = crossed
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
        prevStatuses = currentMap
    }

    LaunchedEffect(openSuggestionsTrigger) {
        if (openSuggestionsTrigger > 0) {
            showSuggestionsSheet = true
            onSuggestionsTriggerConsumed()
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    ProfileCornerButton(onClick = onOpenProfile)
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                enabled = isV2
                            ) {
                                if (leafTapCounter.registerTap(System.currentTimeMillis())) {
                                    leafBurstTrigger += 1
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (!reducedMotion) {
                                        scope.launch {
                                            leafSpin.snapTo(0f)
                                            leafSpin.animateTo(
                                                targetValue = 720f,
                                                animationSpec = V2Springs.criticallyDampedFloat
                                            )
                                            leafSpin.snapTo(0f)
                                        }
                                    }
                                }
                            }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Eco,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.graphicsLayer {
                                if (isV2 && !reducedMotion) rotationZ = leafSpin.value
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("NutriLearn", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    if (isV2) {
                        val streak = state.streakSummary
                        val flameTintTarget = when {
                            flameHotFlash -> v2.flameBlueHot
                            streak.isMilestone -> v2.optimal
                            streak.streakDays > 0 -> v2.watch
                            else -> v2.calmNeutral
                        }
                        val flameBgTarget = when {
                            flameHotFlash -> v2.flameWhiteHot
                            streak.isMilestone -> v2.optimalBg
                            streak.streakDays > 0 -> v2.watchBg
                            else -> v2.calmNeutralBg
                        }
                        val animatedFlameTint by animateColorAsState(
                            targetValue = flameTintTarget,
                            animationSpec = tween(durationMillis = if (reducedMotion) 1 else 160),
                            label = "v2_flame_tint"
                        )
                        val animatedFlameBg by animateColorAsState(
                            targetValue = flameBgTarget,
                            animationSpec = tween(durationMillis = if (reducedMotion) 1 else 160),
                            label = "v2_flame_bg"
                        )
                        Row(
                            modifier = Modifier.padding(end = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = animatedFlameBg,
                                modifier = Modifier
                                    .v2MinTouchTarget()
                                    .v2PointerDownScale()
                                    .graphicsLayer {
                                        if (!reducedMotion) rotationZ = flameWobble.value
                                    }
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable {
                                        if (flameTapCounter.registerTap(System.currentTimeMillis())) {
                                            scope.launch {
                                                flameHotFlash = true
                                                repeat(3) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    delay(65L)
                                                }
                                                if (!reducedMotion) {
                                                    val angles = listOf(-14f, 14f, -10f, 10f, -5f, 0f)
                                                    for (angle in angles) {
                                                        flameWobble.animateTo(angle, tween(55))
                                                    }
                                                }
                                                delay(240L)
                                                flameHotFlash = false
                                            }
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = tr("Streak", "Serie"),
                                        tint = animatedFlameTint,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "${streak.streakDays}",
                                        style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                                        fontWeight = FontWeight.Bold,
                                        color = animatedFlameTint
                                    )
                                    if (streak.freezesUsedThisWeek > 0) {
                                        Icon(
                                            imageVector = Icons.Filled.AcUnit,
                                            contentDescription = tr("Streak Freeze active", "Streak Freeze aktiv"),
                                            tint = v2.mineralsTintFg,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }

                            if (all24Optimal) {
                                val goldBrush = rememberV2GoldFoilBrush()
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.Transparent,
                                    border = BorderStroke(1.2.dp, v2.goldFoilMid),
                                    modifier = Modifier
                                        .v2MinTouchTarget()
                                        .v2PointerDownScale()
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable(onClick = onOpenTrends)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(goldBrush)
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$optimalCount/24",
                                            style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = v2.goldFoilOnBg
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (optimalCount > 0) v2.brandForestSoft else v2.calmNeutralBg,
                                    modifier = Modifier
                                        .v2MinTouchTarget()
                                        .v2PointerDownScale()
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable(onClick = onOpenTrends)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$optimalCount/24",
                                            style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                                            fontWeight = FontWeight.Bold,
                                            color = if (optimalCount > 0) v2.brandForest else v2.calmNeutral,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        FilledTonalButton(
                            onClick = onQuickLogClick,
                            modifier = Modifier.padding(end = 12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tr("Log", "Erfassen"))
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (navScrollConnection != null) Modifier.nestedScroll(navScrollConnection) else Modifier
                    ),
                contentPadding = PaddingValues(
                    bottom = when {
                        isV2 && state.pendingMealDelete != null -> 168.dp
                        isV2 -> V2FloatingNavBottomClearance
                        state.pendingMealDelete != null -> 88.dp
                        else -> 28.dp
                    }
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            item(key = "date_strip") {
                DateStripSelector(
                    selectedEpochDay = state.selectedEpochDay,
                    onSelectEpochDay = viewModel::selectDay,
                    dayCompletionByEpochDay = state.dayCompletionByEpochDay,
                    frozenEpochDays = state.streakSummary.frozenEpochDays
                )
            }

            item(key = "macro_overview") {
                MacroOverviewCard(
                    summary = summary,
                    calmEmptyState = isTodayZeroMeals,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (state.healthConnectConnected) {
                item(key = "health_energy_balance") {
                    if (isV2) {
                        V2CollapsibleEnergyBalanceBar(
                            activity = state.healthActivity,
                            balance = state.energyBalance,
                            calmEmptyState = isTodayZeroMeals,
                            isRefreshing = state.isRefreshingHealth,
                            onRefresh = viewModel::refreshHealthActivity,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    } else {
                        HealthEnergyBalanceCard(
                            activity = state.healthActivity,
                            balance = state.energyBalance,
                            expanded = state.showHealthCardOnToday,
                            calmEmptyState = isTodayZeroMeals,
                            isRefreshing = state.isRefreshingHealth,
                            onRefresh = viewModel::refreshHealthActivity,
                            onToggleExpanded = viewModel::toggleHealthCardExpanded,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            item(key = "logged_meals_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr("Logged Meals (${summary.entries.size})", "Erfasste Mahlzeiten (${summary.entries.size})"),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${tr("Fiber", "Ballaststoffe")}: ${summary.totals.fiberG.roundToInt()}g / ${summary.targets.fiberG.roundToInt()}g",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (summary.entries.isEmpty()) {
                item(key = "empty_meals") {
                    if (isV2) {
                        V2EmptyMealsQuickStartStrip(
                            previousDayMealCount = state.previousLoggedDayEntries.size,
                            onCopyPreviousDay = viewModel::copyPreviousDayMeals,
                            onOpenBarcodeScanner = onOpenBarcodeScanner,
                            onOpenMealVision = onOpenMealVision,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    } else {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Restaurant,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tr("No meals logged yet", "Noch keine Mahlzeiten erfasst"), style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        tr(
                                            "Search foods, scan a barcode, or snap a meal photo to watch your 24 micronutrients fill up.",
                                            "Suche Lebensmittel, scanne einen Barcode oder fotografiere dein Essen, um alle 24 Mikronährstoffe zu verfolgen."
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                val groupedBySlot = summary.entries.groupBy { it.mealSlot }
                MealSlot.displayOrder.forEach { slot ->
                    val slotEntries = groupedBySlot[slot]
                        ?.sortedBy { it.loggedAtMillis }
                        .orEmpty()
                    if (slotEntries.isNotEmpty()) {
                        item(key = "slot_header_${slot.name}") {
                            MealSlotSectionHeader(
                                slot = slot,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                            )
                        }
                        items(slotEntries, key = { "meal_${it.id}" }) { entry ->
                            if (isV2) {
                                V2ElasticSwipeMealCard(
                                    onEdit = { entryToEdit = entry },
                                    onDelete = { viewModel.deleteMeal(entry.id) },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                ) {
                                    LoggedMealCard(
                                        entry = entry,
                                        onClick = { entryToEdit = entry },
                                        onDelete = { viewModel.deleteMeal(entry.id) }
                                    )
                                }
                            } else {
                                LoggedMealCard(
                                    entry = entry,
                                    onClick = { entryToEdit = entry },
                                    onDelete = { viewModel.deleteMeal(entry.id) },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (state.chronicShortfalls.isNotEmpty()) {
                item(key = "chronic_gap_alert") {
                    val hasHighRisk = state.chronicShortfalls.any { it.riskLevel == DeficiencyRiskLevel.HIGH_RISK }
                    val accent = if (hasHighRisk) StatusHighColor else StatusLowColor
                    val avgWord = tr("avg", "Ø")
                    val topSummary = state.chronicShortfalls.take(3).joinToString(" • ") {
                        "${it.type.shortCode} ${it.adjustedAveragePercent.roundToInt()}% $avgWord"
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.12f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.HealthAndSafety,
                                    contentDescription = null,
                                    tint = accent
                                )
                                Text(
                                    text = tr(
                                        "14-Day Chronic Shortfall Alert (${state.chronicShortfalls.size})",
                                        "14-Tage-Mangelhinweis (${state.chronicShortfalls.size})"
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = accent
                                )
                            }
                            Text(
                                text = topSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            FilledTonalButton(
                                onClick = onOpenTrends,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(tr("Inspect Long-Term Trends", "Langzeit-Trends ansehen"))
                            }
                        }
                    }
                }
            }

            item(key = "smart_meal_suggester") {
                val sug = state.mealSuggestionResult
                if (isV2) {
                    V2SmartMealHeroCard(
                        result = sug,
                        chronicShortfallTypes = state.chronicShortfalls.map { it.type },
                        isGeneratingAi = state.aiMealState.isLoading,
                        onOpenSuggestionsSheet = { showSuggestionsSheet = true },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                } else {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = tr("Complete Meal Gap-Filler", "Smarte Mahlzeiten-Vorschläge"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            val detailText = buildString {
                                append(
                                    tr(
                                        "${sug.missingNutrients.size} missing micronutrients today",
                                        "${sug.missingNutrients.size} fehlende Mikronährstoffe heute"
                                    )
                                )
                                if (state.chronicShortfalls.isNotEmpty()) {
                                    append(
                                        tr(
                                            " • Boosting ${state.chronicShortfalls.size} chronic 14d gap${if (state.chronicShortfalls.size == 1) "" else "s"}",
                                            " • Priorisiert ${state.chronicShortfalls.size} chronische 14-Tage-Lücke${if (state.chronicShortfalls.size == 1) "" else "n"}"
                                        )
                                    )
                                }
                                if (sug.avoidedHighNutrients.isNotEmpty()) {
                                    append(
                                        tr(
                                            " • Protecting ${sug.avoidedHighNutrients.joinToString(", ") { it.shortCode }}",
                                            " • Schützt ${sug.avoidedHighNutrients.joinToString(", ") { it.shortCode }}"
                                        )
                                    )
                                }
                            }
                            Text(
                                text = detailText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { showSuggestionsSheet = true },
                                enabled = sug.suggestions.isNotEmpty(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    tr(
                                        "Suggest Complete Meals (${sug.suggestions.size})",
                                        "Mahlzeiten vorschlagen (${sug.suggestions.size})"
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (isV2 && state.dailyFocusNutrients.isNotEmpty()) {
                item(key = "daily_focus_quest") {
                    V2DailyFocusQuestCard(
                        focusNutrients = state.dailyFocusNutrients,
                        onTapNutrient = { tapped -> quickSheetNutrient = tapped },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            item(key = "micro_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text(
                        text = tr("Micronutrient Breakdown (24)", "Mikronährstoffe im Detail (24)"),
                        style = if (isV2) MaterialTheme.typography.titleLarge.balancedHeadline() else MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Text(
                        text = tr(
                            "Tap any micronutrient to open its science & absorption deep-dive",
                            "Tippe auf einen Nährstoff für Wissenschaft & Aufnahme-Tipps"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                    )
                    if (isV2) {
                        FadingHorizontalChipRow(
                            fadeColor = v2.canvas,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = state.statusFilter == null,
                                    onClick = { viewModel.setStatusFilter(null) },
                                    label = { Text(tr("All (24)", "Alle (24)")) }
                                )
                            }
                            items(NutrientStatus.entries) { status ->
                                val count = summary.micronutrientStatuses.count { it.status == status }
                                FilterChip(
                                    selected = state.statusFilter == status,
                                    onClick = {
                                        viewModel.setStatusFilter(
                                            if (state.statusFilter == status) null else status
                                        )
                                    },
                                    label = { Text("${status.localizedLabel(lang)} ($count)") }
                                )
                            }
                        }
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = state.statusFilter == null,
                                    onClick = { viewModel.setStatusFilter(null) },
                                    label = { Text(tr("All (24)", "Alle (24)")) }
                                )
                            }
                            items(NutrientStatus.entries) { status ->
                                val count = summary.micronutrientStatuses.count { it.status == status }
                                FilterChip(
                                    selected = state.statusFilter == status,
                                    onClick = {
                                        viewModel.setStatusFilter(
                                            if (state.statusFilter == status) null else status
                                        )
                                    },
                                    label = { Text("${status.localizedLabel(lang)} ($count)") }
                                )
                            }
                        }
                    }
                }
            }

            NutrientCategory.entries.forEach { category ->
                val filtered = summary.byCategory(category).filter { intake ->
                    state.statusFilter == null || intake.status == state.statusFilter
                }
                if (filtered.isNotEmpty()) {
                    item(key = "cat_${category.name}") {
                        Text(
                            text = category.localizedLabel(lang),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isV2) v2.categoryTintFg(category) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp)
                        )
                    }
                    if (isV2) {
                        val rows = filtered.chunked(3)
                        items(rows.size, key = { idx -> "micro_grid_${category.name}_$idx" }) { idx ->
                            V2MicronutrientGridRow(
                                rowItems = rows[idx],
                                highlightedOptimalTypes = newlyOptimalTypes,
                                onTileClick = { tapped -> quickSheetNutrient = tapped },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(filtered, key = { "micro_${it.type.name}" }) { intake ->
                            MicronutrientRow(
                                intake = intake,
                                onClick = { onNutrientClick(intake.type) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
            }

            // Phase 2 Craft: 5-second Undo toast with live countdown bar for optimistic meal delete
            val pendingDelete = state.pendingMealDelete
            AnimatedVisibility(
                visible = pendingDelete != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = if (isV2) 96.dp else 12.dp
                    )
            ) {
                pendingDelete?.let { pending ->
                    val deletedName = FoodGermanCatalog.localizeFoodName(pending.entry.foodName, lang)
                    V2UndoToastBanner(
                        message = tr("Removed $deletedName", "$deletedName entfernt"),
                        undoLabel = tr("Undo", "Rückgängig"),
                        durationMillis = 5_000L,
                        key = pending.token,
                        onUndo = viewModel::undoPendingMealDelete
                    )
                }
            }

            if (isV2) {
                V2DriftingLeavesOverlay(burstTrigger = leafBurstTrigger)
                V2GoldConfettiBurstOverlay(burstTrigger = exactKcalConfettiTrigger)
            }
        }
    }

    if (showSuggestionsSheet) {
        MealSuggestionsSheet(
            result = state.mealSuggestionResult,
            isGeminiConfigured = state.isGeminiConfigured,
            aiMealState = state.aiMealState,
            onGenerateAiMeals = viewModel::generateAiSmartMeals,
            onOpenProfileForKey = {
                showSuggestionsSheet = false
                onOpenProfile()
            },
            onDismiss = { showSuggestionsSheet = false },
            onLogCompleteMeal = { suggestion, slot ->
                showSuggestionsSheet = false
                viewModel.logCompleteSuggestedMeal(suggestion, slot)
            }
        )
    }

    entryToEdit?.let { editingEntry ->
        EditLoggedMealSheet(
            entry = editingEntry,
            dailyTargets = summary.targets,
            dayTotals = summary.totals,
            onDismiss = { entryToEdit = null },
            onSave = { updated ->
                entryToEdit = null
                viewModel.updateMeal(updated)
            },
            onDelete = { id ->
                entryToEdit = null
                viewModel.deleteMeal(id)
            },
            onOpenNutrient = { type ->
                entryToEdit = null
                onNutrientClick(type)
            }
        )
    }

    quickSheetNutrient?.let { selectedIntake ->
        val latestIntake = summary.statusFor(selectedIntake.type) ?: selectedIntake
        NutrientQuickSheet(
            intake = latestIntake,
            dayEntries = summary.entries,
            onDismiss = { quickSheetNutrient = null },
            onOpenFullEncyclopedia = { type ->
                quickSheetNutrient = null
                onNutrientClick(type)
            }
        )
    }
}

@Composable
private fun MacroOverviewCard(
    summary: com.nutrilearn.app.domain.model.DailyNutritionSummary,
    calmEmptyState: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isV2 = LocalExperimentalUiV2.current
    val v2 = LocalNutriV2Colors.current
    val proteinColor = if (isV2) v2.proteinAccent else ProteinAccent
    val carbsColor = if (isV2) v2.carbsAccent else CarbsAccent
    val fatColor = if (isV2) v2.fatAccent else FatAccent

    val body: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isV2) 14.dp else 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isV2) 12.dp else 14.dp)
        ) {
            CalorieProgressRing(
                consumedKcal = summary.totals.kcal,
                targetKcal = summary.targets.kcal,
                size = if (isV2) 118.dp else 130.dp,
                strokeWidth = if (isV2) 11.dp else 12.dp,
                calmEmptyState = calmEmptyState
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MacroProgressBar(
                    label = tr("Protein", "Eiweiß"),
                    consumedGrams = summary.totals.proteinG,
                    targetGrams = summary.targets.proteinG,
                    barColor = proteinColor
                )
                MacroProgressBar(
                    label = tr("Carbohydrates", "Kohlenhydrate"),
                    consumedGrams = summary.totals.carbsG,
                    targetGrams = summary.targets.carbsG,
                    barColor = carbsColor
                )
                MacroProgressBar(
                    label = tr("Fats", "Fette"),
                    consumedGrams = summary.totals.fatG,
                    targetGrams = summary.targets.fatG,
                    barColor = fatColor
                )
            }
        }
    }

    if (isV2) {
        V2Card(
            modifier = modifier,
            shape = RoundedCornerShape(22.dp)
        ) {
            body()
        }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            body()
        }
    }
}

private val mealTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
private fun MealSlotSectionHeader(
    slot: MealSlot,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val icon = when (slot) {
        MealSlot.BREAKFAST -> Icons.Filled.WbTwilight
        MealSlot.LUNCH -> Icons.Filled.WbSunny
        MealSlot.SNACK -> Icons.Filled.Cookie
        MealSlot.DINNER -> Icons.Filled.NightsStay
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = slot.localizedLabel(lang),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun LoggedMealCard(
    entry: MealLogEntry,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val isV2 = LocalExperimentalUiV2.current
    val v2 = LocalNutriV2Colors.current
    val displayFoodName = FoodGermanCatalog.localizeFoodName(entry.foodName, lang)
    val loggedTimeText = remember(entry.loggedAtMillis) {
        runCatching {
            Instant.ofEpochMilli(entry.loggedAtMillis)
                .atZone(ZoneId.systemDefault())
                .format(mealTimeFormatter)
        }.getOrNull()
    }
    val compactMixChip = remember(entry.mixSummary, lang) {
        val raw = entry.mixSummary?.trim()?.takeIf { it.isNotBlank() } ?: return@remember null
        val shortLabel = raw
            .replace("Smart Meal: Individueller Lückenschließer:", "Smart Meal ·")
            .replace("Smart Meal: Custom Gap-Filler:", "Smart Meal ·")
            .replace("Gemini AI Meal:", if (lang == com.nutrilearn.app.domain.model.AppLanguage.GERMAN) "KI-Rezept ·" else "AI Meal ·")
            .replace("Smart Meal:", "Smart Meal ·")
        shortLabel
    }

    val rowInner: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!entry.photoUri.isNullOrBlank()) {
                if (isV2) {
                    V2AmbientPhotoThumbnail(
                        model = entry.photoUri,
                        contentDescription = entry.foodName,
                        modifier = Modifier.size(52.dp),
                        cornerRadius = 10.dp
                    )
                } else {
                    AsyncImage(
                        model = entry.photoUri,
                        contentDescription = entry.foodName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = displayFoodName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isV2) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        if (!loggedTimeText.isNullOrBlank()) {
                            append(loggedTimeText)
                            append("  •  ")
                        }
                        append("${NutrientFormatters.formatNumber(entry.gramsOrMl)} ${entry.unit}")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isV2 && compactMixChip != null) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = v2.brandForestSoft,
                        modifier = Modifier.padding(top = 1.dp)
                    ) {
                        Text(
                            text = compactMixChip,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = v2.brandForest,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                } else if (!isV2 && !entry.mixSummary.isNullOrBlank()) {
                    Text(
                        text = entry.mixSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = "${entry.nutrients.kcal.roundToInt()} kcal  •  " +
                        "${tr("P", "E")} ${entry.nutrients.proteinG.roundToInt()}g  " +
                        "${tr("C", "KH")} ${entry.nutrients.carbsG.roundToInt()}g  " +
                        "F ${entry.nutrients.fatG.roundToInt()}g",
                    style = if (isV2) MaterialTheme.typography.bodySmall.tabularNumbers() else MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onClick) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = tr("Edit meal & view nutrients", "Mahlzeit bearbeiten & Nährstoffe ansehen"),
                    tint = if (isV2) v2.brandForest else MaterialTheme.colorScheme.primary
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = tr("Delete meal entry", "Mahlzeit löschen"),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (isV2) {
        V2Card(
            modifier = modifier
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(16.dp)
        ) {
            rowInner()
        }
    } else {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(14.dp),
            tonalElevation = 1.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            rowInner()
        }
    }
}

@Composable
private fun HealthEnergyBalanceCard(
    activity: DailyHealthActivity?,
    balance: DailyEnergyBalance?,
    expanded: Boolean,
    calmEmptyState: Boolean = false,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onToggleExpanded: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isV2 = LocalExperimentalUiV2.current
    val v2 = LocalNutriV2Colors.current
    val showCalmZeroState = isV2 && calmEmptyState

    val cardContent: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpanded),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (isV2) v2.brandForest else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (expanded) {
                            tr("Energy Balance • Health Connect", "Energiebilanz • Health Connect")
                        } else {
                            tr("Energy Balance", "Energiebilanz")
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (!expanded) {
                        val previewText = when {
                            showCalmZeroState -> "• ${tr("Still open", "Noch offen")}"
                            balance?.netBalanceKcal != null -> {
                                val net = balance.netBalanceKcal.roundToInt()
                                val sign = if (net > 0) "+" else ""
                                "• $sign$net kcal"
                            }
                            else -> null
                        }
                        if (previewText != null) {
                            Text(
                                text = previewText,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (showCalmZeroState) v2.calmNeutral else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (expanded) {
                        IconButton(
                            onClick = onRefresh,
                            enabled = !isRefreshing,
                            modifier = Modifier.size(30.dp)
                        ) {
                            if (isRefreshing) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = tr("Refresh activity", "Aktivität aktualisieren"),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = onToggleExpanded,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (expanded) {
                                tr("Collapse health card", "Health-Karte einklappen")
                            } else {
                                tr("Expand health card", "Health-Karte ausklappen")
                            },
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (balance == null || (activity?.hasAnyData != true)) {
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
                                    text = "${balance.eatenKcal.roundToInt()} kcal",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (balance.isTotalBurn) tr("Burned", "Verbrannt") else tr("Active Burn", "Aktiv verbrannt"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = balance.burnedKcal?.let { "${it.roundToInt()} kcal" } ?: "—",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (balance.isTotalBurn && balance.activeBurnKcal != null && balance.activeBurnKcal > 0.0) {
                                    Text(
                                        text = tr(
                                            "${balance.activeBurnKcal.roundToInt()} active",
                                            "${balance.activeBurnKcal.roundToInt()} aktiv"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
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
                                val netVal = balance.netBalanceKcal
                                if (showCalmZeroState) {
                                    Text(
                                        text = tr("Still open", "Noch offen"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = v2.calmNeutral
                                    )
                                    Text(
                                        text = tr("Log 1st meal", "Nach 1. Mahlzeit"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = v2.calmNeutral
                                    )
                                } else if (netVal != null) {
                                    val netColor = when (balance.tone) {
                                        EnergyBalanceTone.ON_TRACK -> if (isV2) v2.optimal else MaterialTheme.colorScheme.primary
                                        EnergyBalanceTone.SLIGHT_DRIFT -> if (isV2) v2.watch else StatusLowColor
                                        EnergyBalanceTone.OFF_TARGET -> if (isV2) v2.deficit else StatusHighColor
                                    }
                                    val rounded = netVal.roundToInt()
                                    val sign = if (rounded > 0) "+" else ""
                                    Text(
                                        text = "$sign$rounded kcal",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = netColor
                                    )
                                    Text(
                                        text = if (rounded <= 0) tr("Deficit", "Defizit") else tr("Surplus", "Überschuss"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = netColor
                                    )
                                } else {
                                    Text(
                                        text = "—",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        val steps = activity.steps?.takeIf { it > 0L }
                        val workoutMin = activity.exerciseMinutes?.takeIf { it > 0L }
                        if (steps != null || workoutMin != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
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
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "$steps ${tr("steps", "Schritte")}",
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
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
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

    if (isV2) {
        V2Card(
            modifier = modifier,
            shape = RoundedCornerShape(18.dp)
        ) {
            cardContent()
        }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            )
        ) {
            cardContent()
        }
    }
}
