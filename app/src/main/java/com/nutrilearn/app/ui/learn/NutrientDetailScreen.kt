package com.nutrilearn.app.ui.learn

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.ui.components.NutrientFormatters
import com.nutrilearn.app.ui.components.NutrientTrendSparkline
import com.nutrilearn.app.ui.components.color
import com.nutrilearn.app.ui.logfood.PortionLogSheet
import com.nutrilearn.app.ui.theme.StatusLowColor
import com.nutrilearn.app.ui.theme.StatusOptimalColor
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutrientDetailScreen(
    viewModel: NutrientDetailViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val article = state.article
    var selectedQuizIndex by remember { mutableIntStateOf(-1) }
    var foodToLog by remember { mutableStateOf<FoodItem?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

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
                title = { Text(article.type.displayName, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero + Today's live intake card
            item(key = "hero") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = article.type.category.label.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            if (state.isMastered) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = StatusOptimalColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        "Mastered",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StatusOptimalColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Text(article.tagline, style = MaterialTheme.typography.titleMedium)

                        state.todayIntake?.let { intake ->
                            val statusColor = intake.status.color()
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Selected Day Intake", style = MaterialTheme.typography.labelLarge)
                                        Text(
                                            text = "${intake.status.label} (${intake.percentOfRda.roundToInt()}% RDA)",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = statusColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "${NutrientFormatters.formatNumber(intake.consumed)} / " +
                                            "${NutrientFormatters.formatNumber(intake.targetRda)} ${article.type.unit.symbol}" +
                                            (article.type.upperLimit?.let {
                                                "  •  Upper Limit: ${NutrientFormatters.formatNumber(it)} ${article.type.unit.symbol}"
                                            } ?: ""),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    LinearProgressIndicator(
                                        progress = { (intake.percentOfRda / 100f).coerceIn(0f, 1f) },
                                        color = statusColor,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 14-Day Personal Trend Card
            state.trend14Day?.let { trend ->
                item(key = "trend_14d") {
                    val riskColor = trend.riskLevel.color()
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "14-Day Personal Trend",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = riskColor.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = if (trend.qualifiedDaysCount > 0) {
                                            "${trend.adjustedAveragePercent.roundToInt()}% avg • ${trend.riskLevel.label}"
                                        } else {
                                            trend.riskLevel.label
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = riskColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            NutrientTrendSparkline(
                                points = trend.dailyPoints,
                                height = 40.dp
                            )
                            Text(
                                text = trend.summaryReason,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${trend.storageProfile.label}: ${trend.storageProfile.shortNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            trend.contextNote?.let { note ->
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }

            // What it does & Why it matters
            item(key = "science") {
                SectionCard(
                    icon = Icons.Filled.Science,
                    title = "What It Does in the Body",
                    body = article.whatItDoes
                )
            }

            item(key = "why") {
                SectionCard(
                    icon = Icons.Filled.Lightbulb,
                    title = "Why It Matters",
                    body = article.whyItMatters
                )
            }

            // Absorption optimization card
            item(key = "absorption") {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("How to Optimize Absorption", style = MaterialTheme.typography.titleMedium)

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StatusOptimalColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "Pro Tip: ${article.absorptionTip}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }

                        Text(
                            "Synergies & Boosters",
                            style = MaterialTheme.typography.titleSmall,
                            color = StatusOptimalColor
                        )
                        article.absorptionEnhancers.forEach { item ->
                            Text("• $item", style = MaterialTheme.typography.bodySmall)
                        }

                        Text(
                            "Inhibitors & Watch-Outs",
                            style = MaterialTheme.typography.titleSmall,
                            color = StatusLowColor
                        )
                        article.absorptionInhibitors.forEach { item ->
                            Text("• $item", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Deficiency & Excess
            item(key = "deficiency") {
                Card(shape = RoundedCornerShape(18.dp)) {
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
                            Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = StatusLowColor)
                            Text("Deficiency Signs & Upper Limits", style = MaterialTheme.typography.titleMedium)
                        }
                        article.deficiencySigns.forEach { sign ->
                            Text("• $sign", style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Safety note: ${article.excessNote}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Top Food Sources from local database
            if (state.topFoods.isNotEmpty()) {
                item(key = "top_foods_title") {
                    Text(
                        text = "Top Food Sources (per 100g/ml)",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                items(state.topFoods, key = { "top_${it.id}_${it.name}" }) { food ->
                    val amount = food.nutrientsPer100.amountOf(article.type)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(food.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${NutrientFormatters.formatNutrientAmount(amount, article.type)} per 100${food.per100Unit}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            FilledTonalButton(
                                onClick = { foodToLog = food },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Log")
                            }
                        }
                    }
                }
            }

            // Interactive 1-question mastery check
            item(key = "quiz") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Quick Mastery Check", style = MaterialTheme.typography.titleMedium)
                        Text(article.quizQuestion, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)

                        article.quizOptions.forEachIndexed { idx, option ->
                            val isChosen = selectedQuizIndex == idx
                            val isCorrect = idx == article.correctOptionIndex
                            val btnModifier = Modifier.fillMaxWidth()
                            if (isChosen) {
                                Button(
                                    onClick = {
                                        selectedQuizIndex = idx
                                        if (isCorrect) viewModel.markMastered(true)
                                    },
                                    modifier = btnModifier,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(option)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        selectedQuizIndex = idx
                                        if (isCorrect) viewModel.markMastered(true)
                                    },
                                    modifier = btnModifier,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(option)
                                }
                            }
                        }

                        if (selectedQuizIndex >= 0) {
                            val correct = selectedQuizIndex == article.correctOptionIndex
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (correct) StatusOptimalColor.copy(alpha = 0.16f)
                                        else StatusLowColor.copy(alpha = 0.16f)
                                    )
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = (if (correct) "Correct! Marked as Mastered. " else "Not quite — ") +
                                        article.quizExplanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    foodToLog?.let { food ->
        PortionLogSheet(
            food = food,
            onDismiss = { foodToLog = null },
            onLogStandard = { grams, slot ->
                foodToLog = null
                viewModel.quickLogFood(food, grams, slot)
            },
            onLogCustomMix = { totalMl, ratio, salt, slot ->
                foodToLog = null
                viewModel.quickLogCustomMix(food, totalMl, ratio, salt, slot)
            }
        )
    }
}

@Composable
private fun SectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String
) {
    Card(shape = RoundedCornerShape(18.dp)) {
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
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
