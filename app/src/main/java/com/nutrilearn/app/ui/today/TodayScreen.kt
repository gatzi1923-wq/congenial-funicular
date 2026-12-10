package com.nutrilearn.app.ui.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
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
import com.nutrilearn.app.domain.model.NutrientCategory
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.ui.components.CalorieProgressRing
import com.nutrilearn.app.ui.components.DateStripSelector
import com.nutrilearn.app.ui.components.MacroProgressBar
import com.nutrilearn.app.ui.components.MicronutrientRow
import com.nutrilearn.app.ui.components.NutrientFormatters
import com.nutrilearn.app.ui.components.ProfileCornerButton
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr
import com.nutrilearn.app.ui.theme.CarbsAccent
import com.nutrilearn.app.ui.theme.FatAccent
import com.nutrilearn.app.ui.theme.ProteinAccent
import com.nutrilearn.app.ui.theme.StatusHighColor
import com.nutrilearn.app.ui.theme.StatusLowColor
import java.time.Instant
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
    onOpenProfile: () -> Unit,
    onOpenTrends: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lang = LocalAppLanguage.current
    val summary = state.summary
    var showSuggestionsSheet by remember { mutableStateOf(false) }
    var entryToEdit by remember { mutableStateOf<MealLogEntry?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Eco,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("NutriLearn", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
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
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "date_strip") {
                DateStripSelector(
                    selectedEpochDay = state.selectedEpochDay,
                    onSelectEpochDay = viewModel::selectDay
                )
            }

            item(key = "macro_overview") {
                MacroOverviewCard(
                    summary = summary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (state.healthConnectConnected) {
                item(key = "health_energy_balance") {
                    HealthEnergyBalanceCard(
                        activity = state.healthActivity,
                        balance = state.energyBalance,
                        expanded = state.showHealthCardOnToday,
                        isRefreshing = state.isRefreshingHealth,
                        onRefresh = viewModel::refreshHealthActivity,
                        onToggleExpanded = viewModel::toggleHealthCardExpanded,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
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

            item(key = "micro_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text(
                        text = tr("Micronutrient Breakdown (24)", "Mikronährstoffe im Detail (24)"),
                        style = MaterialTheme.typography.titleLarge,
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

            NutrientCategory.entries.forEach { category ->
                val filtered = summary.byCategory(category).filter { intake ->
                    state.statusFilter == null || intake.status == state.statusFilter
                }
                if (filtered.isNotEmpty()) {
                    item(key = "cat_${category.name}") {
                        Text(
                            text = category.localizedLabel(lang),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp)
                        )
                    }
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
}

@Composable
private fun MacroOverviewCard(
    summary: com.nutrilearn.app.domain.model.DailyNutritionSummary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            CalorieProgressRing(
                consumedKcal = summary.totals.kcal,
                targetKcal = summary.targets.kcal,
                size = 138.dp,
                strokeWidth = 13.dp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MacroProgressBar(
                    label = tr("Protein", "Eiweiß"),
                    consumedGrams = summary.totals.proteinG,
                    targetGrams = summary.targets.proteinG,
                    barColor = ProteinAccent
                )
                MacroProgressBar(
                    label = tr("Carbohydrates", "Kohlenhydrate"),
                    consumedGrams = summary.totals.carbsG,
                    targetGrams = summary.targets.carbsG,
                    barColor = CarbsAccent
                )
                MacroProgressBar(
                    label = tr("Fats", "Fette"),
                    consumedGrams = summary.totals.fatG,
                    targetGrams = summary.targets.fatG,
                    barColor = FatAccent
                )
            }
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
    val displayFoodName = FoodGermanCatalog.localizeFoodName(entry.foodName, lang)
    val loggedTimeText = remember(entry.loggedAtMillis) {
        runCatching {
            Instant.ofEpochMilli(entry.loggedAtMillis)
                .atZone(ZoneId.systemDefault())
                .format(mealTimeFormatter)
        }.getOrNull()
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        tonalElevation = 1.dp,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!entry.photoUri.isNullOrBlank()) {
                AsyncImage(
                    model = entry.photoUri,
                    contentDescription = entry.foodName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayFoodName,
                    style = MaterialTheme.typography.titleSmall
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
                if (!entry.mixSummary.isNullOrBlank()) {
                    Text(
                        text = entry.mixSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${entry.nutrients.kcal.roundToInt()} kcal  •  " +
                        "${tr("P", "E")} ${entry.nutrients.proteinG.roundToInt()}g  " +
                        "${tr("C", "KH")} ${entry.nutrients.carbsG.roundToInt()}g  " +
                        "F ${entry.nutrients.fatG.roundToInt()}g",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onClick) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = tr("Edit meal & view nutrients", "Mahlzeit bearbeiten & Nährstoffe ansehen"),
                    tint = MaterialTheme.colorScheme.primary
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
}

@Composable
private fun HealthEnergyBalanceCard(
    activity: DailyHealthActivity?,
    balance: DailyEnergyBalance?,
    expanded: Boolean,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onToggleExpanded: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        )
    ) {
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
                        tint = MaterialTheme.colorScheme.primary,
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
                        val netPreview = balance?.netBalanceKcal?.roundToInt()?.let { net ->
                            val sign = if (net > 0) "+" else ""
                            "• $sign$net kcal"
                        }
                        if (netPreview != null) {
                            Text(
                                text = netPreview,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                val netColor = when (balance.tone) {
                                    EnergyBalanceTone.ON_TRACK -> MaterialTheme.colorScheme.primary
                                    EnergyBalanceTone.SLIGHT_DRIFT -> StatusLowColor
                                    EnergyBalanceTone.OFF_TARGET -> StatusHighColor
                                }
                                if (netVal != null) {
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
}
