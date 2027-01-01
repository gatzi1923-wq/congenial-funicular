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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import com.nutrilearn.app.domain.i18n.FoodGermanCatalog
import com.nutrilearn.app.domain.i18n.localizedLabel
import com.nutrilearn.app.domain.i18n.localizedName
import com.nutrilearn.app.domain.model.CompleteMealSuggestion
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.MealSuggestionResult
import com.nutrilearn.app.ui.components.V2ContentSkeletonCard
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr
import com.nutrilearn.app.ui.theme.LocalExperimentalUiV2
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
    val lang = LocalAppLanguage.current
    val isV2 = LocalExperimentalUiV2.current
    var selectedSlot by remember { mutableStateOf(MealSlot.forNow()) }
    var userNote by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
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
                Text(tr("Smart Complete Meals", "Smarte Mahlzeiten"), style = MaterialTheme.typography.headlineSmall)
            }

            Text(
                text = tr(
                    "Balanced meals tailored to fill your missing micronutrients while avoiding already high or near-limit nutrients.",
                    "Ausgewogene Mahlzeiten, die fehlende Mikronährstoffe schließen und bereits hohe Nährstoffe zuverlässig meiden."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Missing Micronutrients Strip
            if (result.missingNutrients.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr("Missing Today (${result.missingNutrients.size})", "Heute fehlend (${result.missingNutrients.size})"),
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
                                text = tr("+${result.missingNutrients.size - 10} more", "+${result.missingNutrients.size - 10} weitere"),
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
                                text = tr("Protected (Not Adding High Nutrients)", "Geschützt (Hohe Nährstoffe vermieden)"),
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
                                    text = tr("Avoid ${type.displayName}", "Meide ${type.localizedName(lang)}"),
                                    color = StatusHighColor
                                )
                            }
                        }
                    }
                }
            }

            // Target meal slot
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(tr("Log Suggestion Into:", "Vorschlag speichern unter:"), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MealSlot.entries.forEach { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = { selectedSlot = slot },
                            label = { Text(slot.localizedLabel(lang)) }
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
                            text = tr("Gemini AI Chef", "Gemini KI-Koch"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (isGeminiConfigured) {
                        Text(
                            text = tr(
                                "Generate custom real-world recipes tuned to your exact micronutrient gaps, remaining macros, and what you have in the fridge.",
                                "Erstelle individuelle Rezepte auf Deutsch – abgestimmt auf deine Mikronährstofflücken, übrigen Makros und Vorräte."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = userNote,
                            onValueChange = { userNote = it },
                            placeholder = {
                                Text(
                                    tr(
                                        "Optional: e.g. quick 10-min dinner, vegetarian, eggs...",
                                        "Optional: z. B. schnelles 10-Min-Abendessen, vegetarisch, Eier..."
                                    )
                                )
                            },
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
                                Text(tr("Crafting Gemini Meals...", "Erstelle Gemini-Rezepte..."))
                            } else {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    tr(
                                        "Generate Custom AI Meals (${selectedSlot.label})",
                                        "KI-Rezepte erstellen (${selectedSlot.localizedLabel(lang)})"
                                    )
                                )
                            }
                        }
                    } else {
                        Text(
                            text = tr(
                                "Add your free Gemini API key in Profile to unlock custom AI Chef meal ideas tailored to your fridge and missing micronutrients.",
                                "Füge deinen kostenlosen Gemini API-Schlüssel im Profil hinzu, um individuelle KI-Rezepte freizuschalten."
                            ),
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
                            Text(tr("Add Free Gemini Key in Profile", "Kostenlosen Gemini-Schlüssel im Profil hinzufügen"))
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

            // Shimmering skeleton cards while Gemini AI Chef is crafting recipes in V2
            if (isV2 && aiMealState.isLoading) {
                V2ContentSkeletonCard(lines = 3)
                V2ContentSkeletonCard(lines = 2)
            }

            // AI-generated meals (shown at top when generated)
            if (aiMealState.meals.isNotEmpty()) {
                Text(
                    text = tr("Gemini AI Chef Recommendations", "Gemini KI-Koch Empfehlungen"),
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
                text = tr("Instant Offline Complete Meals", "Sofortige Offline-Mahlzeiten"),
                style = MaterialTheme.typography.titleMedium
            )

            if (result.suggestions.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = tr(
                            "No safe offline complete meals match your current nutrient constraints right now.",
                            "Derzeit passen keine Offline-Mahlzeiten zu deinen aktuellen Nährstoffgrenzen."
                        ),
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
    val lang = LocalAppLanguage.current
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
                        text = tr("Gemini AI Chef", "Gemini KI-Koch"),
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
                    "${tr("P", "E")} ${totals.proteinG.roundToInt()}g  •  " +
                    "${tr("C", "KH")} ${totals.carbsG.roundToInt()}g  •  " +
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
                                text = "• ${FoodGermanCatalog.localizeFoodName(ing.food.name, lang)}",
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
                    text = "${tr("Prep", "Zubereitung")}: ${suggestion.prepTip}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }

            // Missing nutrients covered
            if (suggestion.coveredMissingNutrients.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = tr("Covers Missing Nutrients:", "Deckt fehlende Nährstoffe:"),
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
                        text = tr(
                            "Keeps avoided nutrients minimal (≤ ${suggestion.maxAvoidedRdaPercentAdded}% RDA added)",
                            "Hält geschützte Nährstoffe minimal (≤ ${suggestion.maxAvoidedRdaPercentAdded} % Tagesbedarf)"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = StatusOptimalColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = "${tr("Synergy", "Synergie")}: ${suggestion.absorptionSynergyNote}",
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
                Text(
                    tr(
                        "Log Complete Meal to ${targetSlot.label}",
                        "Mahlzeit zu ${targetSlot.localizedLabel(lang)} hinzufügen"
                    )
                )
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
