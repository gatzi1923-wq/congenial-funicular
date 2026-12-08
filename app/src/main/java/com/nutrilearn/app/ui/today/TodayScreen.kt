package com.nutrilearn.app.ui.today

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.nutrilearn.app.domain.model.DeficiencyRiskLevel
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.NutrientCategory
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.ui.components.CalorieProgressRing
import com.nutrilearn.app.ui.components.DateStripSelector
import com.nutrilearn.app.ui.components.MacroProgressBar
import com.nutrilearn.app.ui.components.MicronutrientRow
import com.nutrilearn.app.ui.components.NutrientFormatters
import com.nutrilearn.app.ui.theme.CarbsAccent
import com.nutrilearn.app.ui.theme.FatAccent
import com.nutrilearn.app.ui.theme.ProteinAccent
import com.nutrilearn.app.ui.theme.StatusHighColor
import com.nutrilearn.app.ui.theme.StatusLowColor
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
    val summary = state.summary
    var showSuggestionsSheet by remember { mutableStateOf(false) }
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
                        Text("Log")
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

            item(key = "logged_meals_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Logged Meals (${summary.entries.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Fiber: ${summary.totals.fiberG.roundToInt()}g / ${summary.targets.fiberG.roundToInt()}g",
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
                                Text("No meals logged yet", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Search foods, scan a barcode, or snap a meal photo to watch your 24 micronutrients fill up.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                items(summary.entries, key = { "meal_${it.id}" }) { entry ->
                    LoggedMealCard(
                        entry = entry,
                        onDelete = { viewModel.deleteMeal(entry.id) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            if (state.chronicShortfalls.isNotEmpty()) {
                item(key = "chronic_gap_alert") {
                    val hasHighRisk = state.chronicShortfalls.any { it.riskLevel == DeficiencyRiskLevel.HIGH_RISK }
                    val accent = if (hasHighRisk) StatusHighColor else StatusLowColor
                    val topSummary = state.chronicShortfalls.take(3).joinToString(" • ") {
                        "${it.type.shortCode} ${it.adjustedAveragePercent.roundToInt()}% avg"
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
                                    text = "14-Day Chronic Shortfall Alert (${state.chronicShortfalls.size})",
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
                                Text("Inspect Long-Term Trends")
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
                                text = "Complete Meal Gap-Filler",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val detailText = buildString {
                            append("${sug.missingNutrients.size} missing micronutrients today")
                            if (state.chronicShortfalls.isNotEmpty()) {
                                append(" • Boosting ${state.chronicShortfalls.size} chronic 14d gap${if (state.chronicShortfalls.size == 1) "" else "s"}")
                            }
                            if (sug.avoidedHighNutrients.isNotEmpty()) {
                                append(" • Protecting ${sug.avoidedHighNutrients.joinToString(", ") { it.shortCode }}")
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
                            Text("Suggest Complete Meals (${sug.suggestions.size})")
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
                        text = "Micronutrient Breakdown (24)",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Text(
                        text = "Tap any micronutrient to open its science & absorption deep-dive",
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
                                label = { Text("All (24)") }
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
                                label = { Text("${status.label} ($count)") }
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
                            text = category.label,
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
                    label = "Protein",
                    consumedGrams = summary.totals.proteinG,
                    targetGrams = summary.targets.proteinG,
                    barColor = ProteinAccent
                )
                MacroProgressBar(
                    label = "Carbohydrates",
                    consumedGrams = summary.totals.carbsG,
                    targetGrams = summary.targets.carbsG,
                    barColor = CarbsAccent
                )
                MacroProgressBar(
                    label = "Fats",
                    consumedGrams = summary.totals.fatG,
                    targetGrams = summary.targets.fatG,
                    barColor = FatAccent
                )
            }
        }
    }
}

@Composable
private fun LoggedMealCard(
    entry: MealLogEntry,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.mealSlot.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• ${NutrientFormatters.formatNumber(entry.gramsOrMl)} ${entry.unit}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = entry.foodName,
                    style = MaterialTheme.typography.titleSmall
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
                        "P ${entry.nutrients.proteinG.roundToInt()}g  " +
                        "C ${entry.nutrients.carbsG.roundToInt()}g  " +
                        "F ${entry.nutrients.fatG.roundToInt()}g",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Delete meal entry",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
