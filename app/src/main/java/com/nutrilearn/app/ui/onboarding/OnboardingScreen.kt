package com.nutrilearn.app.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.i18n.localizedLabel
import com.nutrilearn.app.domain.i18n.t
import com.nutrilearn.app.domain.model.ActivityLevel
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.BiologicalSex
import com.nutrilearn.app.domain.model.NutritionGoal
import com.nutrilearn.app.domain.model.UserProfile
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialProfile: UserProfile,
    onComplete: (UserProfile) -> Unit
) {
    var language by remember { mutableStateOf(initialProfile.language) }
    var name by remember { mutableStateOf(if (initialProfile.name == "Explorer") "" else initialProfile.name) }
    var ageText by remember { mutableStateOf(initialProfile.age.toString()) }
    var weightText by remember { mutableStateOf(initialProfile.weightKg.roundToInt().toString()) }
    var heightText by remember { mutableStateOf(initialProfile.heightCm.roundToInt().toString()) }
    var sex by remember { mutableStateOf(initialProfile.biologicalSex) }
    var activity by remember { mutableStateOf(initialProfile.activityLevel) }
    var goal by remember { mutableStateOf(initialProfile.goal) }

    val draftProfile = remember(language, name, ageText, weightText, heightText, sex, activity, goal) {
        initialProfile.copy(
            language = language,
            name = name.trim().ifBlank { "Explorer" },
            age = ageText.toIntOrNull()?.coerceIn(14, 100) ?: 26,
            weightKg = weightText.replace(',', '.').toDoubleOrNull()?.coerceIn(30.0, 250.0) ?: 75.0,
            heightCm = heightText.replace(',', '.').toDoubleOrNull()?.coerceIn(120.0, 230.0) ?: 178.0,
            biologicalSex = sex,
            activityLevel = activity,
            goal = goal
        )
    }
    val previewTargets = remember(draftProfile) {
        NutritionCalculator.calculateDailyTargets(draftProfile)
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Eco,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )
                    Text("NutriLearn", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = { onComplete(draftProfile) }) {
                    Text(language.t("Skip", "Überspringen"))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { option ->
                    FilterChip(
                        selected = language == option,
                        onClick = { language = option },
                        label = { Text(option.nativeLabel) }
                    )
                }
            }

            Text(
                text = language.t(
                    "Track all 24 essential micronutrients, scan barcodes, snap meals with AI Vision, and learn how to optimize nutrient absorption.",
                    "Verfolge alle 24 essenziellen Mikronährstoffe, scanne Barcodes, fotografiere Mahlzeiten mit KI und lerne, wie du die Nährstoffaufnahme optimierst."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(language.t("Your Name", "Dein Name")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = ageText, onValueChange = { ageText = it },
                    label = { Text(language.t("Age", "Alter")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = weightText, onValueChange = { weightText = it },
                    label = { Text(language.t("Weight (kg)", "Gewicht (kg)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = heightText, onValueChange = { heightText = it },
                    label = { Text(language.t("Height (cm)", "Größe (cm)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
            }

            Text(language.t("Biological Sex (for tailored RDAs)", "Biologisches Geschlecht (für exakten Tagesbedarf)"), style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BiologicalSex.entries.forEach { option ->
                    FilterChip(
                        selected = sex == option,
                        onClick = { sex = option },
                        label = { Text(option.localizedLabel(language)) }
                    )
                }
            }

            Text(language.t("Activity Level", "Aktivitätslevel"), style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActivityLevel.entries.forEach { level ->
                    FilterChip(
                        selected = activity == level,
                        onClick = { activity = level },
                        label = { Text(level.localizedLabel(language)) }
                    )
                }
            }

            Text(language.t("Goal", "Ziel"), style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NutritionGoal.entries.forEach { option ->
                    FilterChip(
                        selected = goal == option,
                        onClick = { goal = option },
                        label = { Text(option.localizedLabel(language)) }
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(language.t("Your Personalized Daily Targets", "Deine persönlichen Tagesziele"), style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${previewTargets.kcal.roundToInt()} kcal  •  " +
                            "${language.t("P", "E")} ${previewTargets.proteinG.roundToInt()}g  •  " +
                            "${language.t("C", "KH")} ${previewTargets.carbsG.roundToInt()}g  •  " +
                            "F ${previewTargets.fatG.roundToInt()}g",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = language.t(
                            "Includes customized RDAs for all 13 vitamins, 5 minerals & electrolytes, and 6 trace elements.",
                            "Enthält individuelle Tageswerte für alle 13 Vitamine, 5 Mineralstoffe & Elektrolyte und 6 Spurenelemente."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = { onComplete(draftProfile) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(language.t("Start Tracking & Learning", "Jetzt starten"))
            }
        }
    }
}
