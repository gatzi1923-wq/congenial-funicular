package com.nutrilearn.app.ui.logfood

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.i18n.FoodGermanCatalog
import com.nutrilearn.app.domain.i18n.localizedLabel
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.ui.components.NutrientFormatters
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr
import kotlin.math.roundToInt

private enum class PortionInputMode(val label: String) {
    STANDARD("Standard Portion"),
    CUSTOM_MIX("Custom Mix / Dilution")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PortionLogSheet(
    food: FoodItem,
    onDismiss: () -> Unit,
    onLogStandard: (gramsOrMl: Double, mealSlot: MealSlot) -> Unit,
    onLogCustomMix: (totalVolumeMl: Double, ratioPercent: Double, addedSaltGrams: Double, mealSlot: MealSlot) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val lang = LocalAppLanguage.current
    val localizedFoodName = FoodGermanCatalog.localizeFoodName(food.name, lang)
    var mode by remember { mutableStateOf(PortionInputMode.STANDARD) }
    var mealSlot by remember(food) { mutableStateOf(MealSlot.forNow()) }

    // Standard portion state
    var gramsText by remember(food) {
        mutableStateOf(NutrientFormatters.formatNumber(food.defaultServingGrams))
    }

    // Custom Mix / Dilution state (e.g., 1000 ml drink with 60% yogurt + water + optional salt)
    var totalVolumeText by remember { mutableStateOf("1000") }
    var ratioPercent by remember { mutableDoubleStateOf(60.0) }
    var saltGramsText by remember { mutableStateOf("2") }

    val parsedGrams = gramsText.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val parsedVolume = totalVolumeText.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val parsedSalt = saltGramsText.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    val previewMix = remember(food, parsedVolume, ratioPercent, parsedSalt) {
        NutritionCalculator.calculateCustomMix(food, parsedVolume, ratioPercent, parsedSalt)
    }
    val previewProfile = remember(mode, food, parsedGrams, previewMix) {
        when (mode) {
            PortionInputMode.STANDARD -> NutritionCalculator.scalePer100(food.nutrientsPer100, parsedGrams)
            PortionInputMode.CUSTOM_MIX -> previewMix.nutrients
        }
    }

    val topMicros = remember(previewProfile) {
        previewProfile.micronutrients.entries
            .filter { it.value > 0.0 }
            .sortedByDescending { (type, amt) -> amt / type.defaultMaleRda }
            .take(5)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(localizedFoodName, style = MaterialTheme.typography.headlineSmall)
                val subtitle = buildString {
                    if (!food.brand.isNullOrBlank()) append("${food.brand} • ")
                    append("${food.nutrientsPer100.kcal.roundToInt()} kcal ${tr("per", "pro")} 100 ${food.per100Unit}")
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Mode toggle: Standard vs Custom Mix / Dilution
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PortionInputMode.entries.forEach { option ->
                    val optionLabel = when (option) {
                        PortionInputMode.STANDARD -> tr("Standard Portion", "Standardportion")
                        PortionInputMode.CUSTOM_MIX -> tr("Custom Mix / Dilution", "Mix / Verdünnung")
                    }
                    FilterChip(
                        selected = mode == option,
                        onClick = { mode = option },
                        label = { Text(optionLabel) }
                    )
                }
            }

            // Meal slot selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(tr("Meal Slot", "Mahlzeit"), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MealSlot.entries.forEach { slot ->
                        FilterChip(
                            selected = mealSlot == slot,
                            onClick = { mealSlot = slot },
                            label = { Text(slot.localizedLabel(lang)) }
                        )
                    }
                }
            }

            if (mode == PortionInputMode.STANDARD) {
                OutlinedTextField(
                    value = gramsText,
                    onValueChange = { gramsText = it },
                    label = { Text(tr("Amount (${food.per100Unit})", "Menge (${food.per100Unit})")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val presets = listOf(
                        food.defaultServingLabel to food.defaultServingGrams,
                        "50 ${food.per100Unit}" to 50.0,
                        "100 ${food.per100Unit}" to 100.0,
                        "200 ${food.per100Unit}" to 200.0,
                        "500 ${food.per100Unit}" to 500.0
                    ).distinctBy { it.second }

                    presets.forEach { (label, amount) ->
                        FilterChip(
                            selected = parsedGrams == amount,
                            onClick = { gramsText = NutrientFormatters.formatNumber(amount) },
                            label = { Text(label) }
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = tr("Smart Ratio & Dilution Helper", "Misch- & Verdünnungs-Rechner"),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = tr(
                                "Ideal for diluted drinks (e.g., 1000 ml Ayran = 60% Yogurt + 40% Water + Salt) or shakes.",
                                "Ideal für verdünnte Getränke (z. B. 1000 ml Ayran = 60 % Joghurt + 40 % Wasser + Salz) oder Shakes."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = totalVolumeText,
                                onValueChange = { totalVolumeText = it },
                                label = { Text(tr("Total Volume (ml)", "Gesamtmenge (ml)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = saltGramsText,
                                onValueChange = { saltGramsText = it },
                                label = { Text(tr("Added Salt (g)", "Salzzugabe (g)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    tr("$localizedFoodName Ratio", "$localizedFoodName Anteil"),
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    "${ratioPercent.roundToInt()}% (${previewMix.baseIngredientGrams.roundToInt()} ${food.per100Unit})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Slider(
                                value = ratioPercent.toFloat(),
                                onValueChange = { ratioPercent = it.toDouble() },
                                valueRange = 10f..100f,
                                steps = 17
                            )
                            Text(
                                text = "${tr("Breakdown", "Aufteilung")}: ${previewMix.baseIngredientGrams.roundToInt()} ${food.per100Unit} $localizedFoodName + " +
                                    "${previewMix.waterMl.roundToInt()} ml ${tr("water", "Wasser")}" +
                                    if (parsedSalt > 0.0) " + ${NutrientFormatters.formatNumber(parsedSalt)}g ${tr("salt", "Salz")}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            // Live Nutrition Preview Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tr("Live Preview", "Live-Vorschau"), style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${previewProfile.kcal.roundToInt()} kcal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${tr("Protein", "Eiweiß")}: ${NutrientFormatters.formatNumber(previewProfile.proteinG)}g", style = MaterialTheme.typography.bodySmall)
                        Text("${tr("Carbs", "Kohlenh.")}: ${NutrientFormatters.formatNumber(previewProfile.carbsG)}g", style = MaterialTheme.typography.bodySmall)
                        Text("${tr("Fat", "Fett")}: ${NutrientFormatters.formatNumber(previewProfile.fatG)}g", style = MaterialTheme.typography.bodySmall)
                    }
                    if (topMicros.isNotEmpty()) {
                        Text(
                            text = "${tr("Top Micronutrients", "Top-Mikronährstoffe")}: " + topMicros.joinToString(" • ") { (type, amt) ->
                                "${type.shortCode} ${NutrientFormatters.formatNutrientAmount(amt, type)}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Button(
                onClick = {
                    if (mode == PortionInputMode.STANDARD) {
                        onLogStandard(parsedGrams, mealSlot)
                    } else {
                        onLogCustomMix(parsedVolume, ratioPercent, parsedSalt, mealSlot)
                    }
                },
                enabled = (mode == PortionInputMode.STANDARD && parsedGrams > 0.0) ||
                    (mode == PortionInputMode.CUSTOM_MIX && parsedVolume > 0.0),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(tr("Add to ${mealSlot.label}", "Zu ${mealSlot.localizedLabel(lang)} hinzufügen"))
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
