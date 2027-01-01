package com.nutrilearn.app.ui.today

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.i18n.FoodGermanCatalog
import com.nutrilearn.app.domain.i18n.localizedLabel
import com.nutrilearn.app.domain.i18n.localizedName
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.ui.components.NutrientFormatters
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr
import com.nutrilearn.app.ui.theme.CarbsAccent
import com.nutrilearn.app.ui.theme.FatAccent
import com.nutrilearn.app.ui.theme.ProteinAccent
import com.nutrilearn.app.ui.theme.StatusHighColor
import com.nutrilearn.app.ui.theme.StatusOptimalColor
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditLoggedMealSheet(
    entry: MealLogEntry,
    dailyTargets: DailyTargets,
    dayTotals: NutrientProfile,
    onDismiss: () -> Unit,
    onSave: (MealLogEntry) -> Unit,
    onDelete: (Long) -> Unit,
    onOpenNutrient: (NutrientType) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val lang = LocalAppLanguage.current
    val initialDisplayName = remember(entry.id, lang) {
        FoodGermanCatalog.localizeFoodName(entry.foodName, lang)
    }

    var nameText by remember(entry.id) { mutableStateOf(initialDisplayName) }
    var amountText by remember(entry.id) {
        mutableStateOf(NutrientFormatters.formatNumber(entry.gramsOrMl))
    }
    var selectedSlot by remember(entry.id) { mutableStateOf(entry.mealSlot) }

    val parsedAmount = amountText.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val previewEntry = remember(entry, parsedAmount, selectedSlot, nameText) {
        // Keep canonical name if user didn't modify the localized display name
        val finalName = if (nameText.trim() == initialDisplayName) entry.foodName else nameText.trim()
        NutritionCalculator.rescaleMealEntry(
            entry = entry,
            newGramsOrMl = parsedAmount,
            newMealSlot = selectedSlot,
            newFoodName = finalName
        )
    }

    val previewNutrients = previewEntry.nutrients
    val microContributions = remember(previewNutrients, dailyTargets) {
        NutrientType.entries
            .mapNotNull { type ->
                val amount = previewNutrients.amountOf(type)
                if (amount <= 0.0) return@mapNotNull null
                val rda = dailyTargets.rdaFor(type).coerceAtLeast(0.001)
                val pctOfRda = ((amount / rda) * 100.0).toFloat()
                Triple(type, amount, pctOfRda)
            }
            .sortedByDescending { it.third }
    }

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
            Text(
                text = tr("Edit Logged Product", "Eintrag bearbeiten"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = nameText,
                onValueChange = { nameText = it },
                label = { Text(tr("Product Name", "Produktname")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Meal Slot Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(tr("Meal Slot", "Mahlzeit"), style = MaterialTheme.typography.labelLarge)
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

            // Amount + Quick Adjust Buttons
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(tr("Amount (${entry.unit})", "Menge (${entry.unit})")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(-50.0, -20.0, 20.0, 50.0).forEach { delta ->
                        val label = if (delta > 0) "+${delta.toInt()}" else "${delta.toInt()}"
                        OutlinedButton(
                            onClick = {
                                val next = (parsedAmount + delta).coerceAtLeast(1.0)
                                amountText = NutrientFormatters.formatNumber(next)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(label, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // Save & Delete Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onDelete(entry.id) },
                    modifier = Modifier.weight(0.75f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusHighColor)
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(tr("Delete", "Löschen"))
                }
                Button(
                    onClick = { onSave(previewEntry) },
                    enabled = parsedAmount > 0.0,
                    modifier = Modifier.weight(1.25f).height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("Save Changes", "Speichern"))
                }
            }

            HorizontalDivider()

            // Per-Product Nutrient Contribution Breakdown
            Text(
                text = tr("Contribution to Daily Nutrients", "Beitrag zu deinen Tageswerten"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Macros Contribution Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val kcalPct = if (dailyTargets.kcal > 0) ((previewNutrients.kcal / dailyTargets.kcal) * 100.0).roundToInt() else 0
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tr("Calories", "Kalorien"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${previewNutrients.kcal.roundToInt()} kcal ($kcalPct% ${tr("of goal", "vom Ziel")})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    ContributionMacroBar(
                        label = tr("Protein", "Eiweiß"),
                        amountG = previewNutrients.proteinG,
                        targetG = dailyTargets.proteinG,
                        color = ProteinAccent
                    )
                    ContributionMacroBar(
                        label = tr("Carbs", "Kohlenhydrate"),
                        amountG = previewNutrients.carbsG,
                        targetG = dailyTargets.carbsG,
                        color = CarbsAccent
                    )
                    ContributionMacroBar(
                        label = tr("Fat", "Fett"),
                        amountG = previewNutrients.fatG,
                        targetG = dailyTargets.fatG,
                        color = FatAccent
                    )
                    if (previewNutrients.fiberG > 0.0) {
                        ContributionMacroBar(
                            label = tr("Fiber", "Ballaststoffe"),
                            amountG = previewNutrients.fiberG,
                            targetG = dailyTargets.fiberG,
                            color = StatusOptimalColor
                        )
                    }
                }
            }

            // Micronutrients Contribution List
            if (microContributions.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ) {
                    Text(
                        text = tr(
                            "No micronutrient values recorded for this product.",
                            "Für dieses Produkt sind keine Mikronährstoffwerte hinterlegt."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                Text(
                    text = tr(
                        "Micronutrients Contributed (${microContributions.size}) — tap any to learn",
                        "Beigesteuerte Mikronährstoffe (${microContributions.size}) – tippen für Details"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    microContributions.forEach { (type, amount, pctOfRda) ->
                        val adjustedDayTotal = (dayTotals.amountOf(type) - entry.nutrients.amountOf(type) + amount)
                            .coerceAtLeast(amount)
                        val shareOfTodayPct = if (adjustedDayTotal > 0.0) {
                            ((amount / adjustedDayTotal) * 100.0).roundToInt().coerceIn(0, 100)
                        } else 0

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenNutrient(type) },
                            shape = RoundedCornerShape(12.dp),
                            tonalElevation = 1.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = type.localizedName(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "+${pctOfRda.roundToInt()}% ${tr("RDA", "Bedarf")}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = NutrientFormatters.formatNutrientAmount(amount, type),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = tr(
                                            "$shareOfTodayPct% of today's total",
                                            "$shareOfTodayPct % deines Tageswerts"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (pctOfRda / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = if (pctOfRda >= 25f) StatusOptimalColor else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContributionMacroBar(
    label: String,
    amountG: Double,
    targetG: Double,
    color: Color
) {
    val pct = if (targetG > 0.0) ((amountG / targetG) * 100.0).roundToInt() else 0
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = "${NutrientFormatters.formatNumber(amountG)}g ($pct%)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        LinearProgressIndicator(
            progress = { (amountG / targetG.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color
        )
    }
}
