package com.nutrilearn.app.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nutrilearn.app.domain.model.CompleteMealSuggestion
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.MealSuggestionResult
import com.nutrilearn.app.ui.theme.StatusHighColor
import com.nutrilearn.app.ui.theme.StatusLowColor
import com.nutrilearn.app.ui.theme.StatusOptimalColor
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MealSuggestionsSheet(
    result: MealSuggestionResult,
    isGeminiConfigured: Boolean,
    aiMealState: AiMealSuggestionState,
    onGenerateAiMeals: (MealSlot, String) -> Unit,
    onOpenProfileForKey: () -> Unit,
    onDismiss: () -> Unit,
    onLogCompleteMeal: (CompleteMealSuggestion, MealSlot) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedSlot by remember { mutableStateOf(MealSlot.DINNER) }
    var userNote by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                Text("Smart Complete Meals", style = MaterialTheme.typography.headlineSmall)
            }

            Text(
                text = "Balanced meals tailored to fill your missing micronutrients while avoiding already high or near-limit nutrients.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Missing Micronutrients Strip
            if (result.missingNutrients.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Missing Today (${result.missingNutrients.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = StatusLowColor
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        result.missingNutrients.take(10).forEach { type ->
                            NutrientTagPill(
                                text = type.shortCode,
                                color = StatusLowColor
                            )
                        }
                        if (result.missingNutrients.size > 10) {
                            NutrientTagPill(
                                text = "+${result.missingNutrients.size - 10} more",
                                color = StatusLowColor
                            )
                        }
                    }
                }
            }

            // Protected / Avoided High Micronutrients Strip
            if (result.avoidedHighNutrients.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StatusHighColor.copy(alpha = 0.09f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = StatusHighColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Protected (Not Adding High Nutrients)",
                                style = MaterialTheme.typography.labelLarge,
                                color = StatusHighColor
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            result.avoidedHighNutrients.forEach { type ->
                                NutrientTagPill(
                                    text = "Avoid ${type.displayName}",
                                    color = StatusHighColor
                                )
                            }
                        }
                    }
                }
            }

            // Target meal slot
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Log Suggestion Into:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MealSlot.entries.forEach { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = { selectedSlot = slot },
                            label = { Text(slot.label) }
                        )
                    }
                }
            }

            // Gemini AI Chef Panel
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Gemini 4 Hydrogen AI Chef",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (isGeminiConfigured) {
                        Text(
                            text = "Generate custom real-world recipes tuned to your exact micronutrient gaps, remaining macros, and what you have in the fridge.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = userNote,
                            onValueChange = { userNote = it },
                            placeholder = { Text("Optional: e.g. quick 10-min dinner, vegetarian, eggs...") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onGenerateAiMeals(selectedSlot, userNote) },
                            enabled = !aiMealState.isLoading,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (aiMealState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Crafting Gemini Meals...")
                            } else {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Generate Custom AI Meals (${selectedSlot.label})")
                            }
                        }
                    } else {
                        Text(
                            text = "Add your free Gemini API key in Profile to unlock custom AI Chef meal ideas tailored to your fridge and missing micronutrients.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FilledTonalButton(
                            onClick = onOpenProfileForKey,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Free Gemini Key in Profile")
                        }
                    }

                    aiMealState.errorMessage?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // AI-generated meals (shown at top when generated)
            if (aiMealState.meals.isNotEmpty()) {
                Text(
                    text = "Gemini AI Chef Recommendations",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                aiMealState.meals.forEach { suggestion ->
                    CompleteMealSuggestionCard(
                        suggestion = suggestion,
                        targetSlot = selectedSlot,
                        onLogClick = { onLogCompleteMeal(suggestion, selectedSlot) }
                    )
                }
            }

            HorizontalDivider()

            Text(
                text = "Instant Offline Complete Meals",
                style = MaterialTheme.typography.titleMedium
            )

            if (result.suggestions.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "No safe offline complete meals match your current nutrient constraints right now.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                result.suggestions.forEach { suggestion ->
                    CompleteMealSuggestionCard(
                        suggestion = suggestion,
                        targetSlot = selectedSlot,
                        onLogClick = { onLogCompleteMeal(suggestion, selectedSlot) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompleteMealSuggestionCard(
    suggestion: CompleteMealSuggestion,
    targetSlot: MealSlot,
    onLogClick: () -> Unit
) {
    val totals = suggestion.totalNutrients
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                if (suggestion.isAiGenerated) {
                    NutrientTagPill(
                        text = "Gemini AI Chef",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = suggestion.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = suggestion.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Macro bar summary
            Text(
                text = "${totals.kcal.roundToInt()} kcal  •  " +
                    "P ${totals.proteinG.roundToInt()}g  •  " +
                    "C ${totals.carbsG.roundToInt()}g  •  " +
                    "F ${totals.fatG.roundToInt()}g",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )

            // Ingredients list
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    suggestion.ingredients.forEach { ing ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "• ${ing.food.name}",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${ing.grams.roundToInt()} ${ing.food.per100Unit}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (!suggestion.prepTip.isNullOrBlank()) {
                Text(
                    text = "Prep: ${suggestion.prepTip}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }

            // Missing nutrients covered
            if (suggestion.coveredMissingNutrients.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = "Covers Missing Nutrients:",
                        style = MaterialTheme.typography.labelMedium,
                        color = StatusOptimalColor
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        suggestion.coveredMissingNutrients.take(6).forEach { cov ->
                            NutrientTagPill(
                                text = "${cov.type.shortCode} +${cov.percentOfRdaAdded}%",
                                color = StatusOptimalColor
                            )
                        }
                    }
                }
            }

            // Avoided high nutrients confirmation
            if (suggestion.avoidedHighNutrientsRespected.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = StatusOptimalColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Keeps avoided nutrients minimal (≤ ${suggestion.maxAvoidedRdaPercentAdded}% RDA added)",
                        style = MaterialTheme.typography.labelSmall,
                        color = StatusOptimalColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = "Synergy: ${suggestion.absorptionSynergyNote}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onLogClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Log Complete Meal to ${targetSlot.label}")
            }
        }
    }
}

@Composable
private fun NutrientTagPill(
    text: String,
    color: androidx.compose.ui.graphics.Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = color
        )
    }
}
