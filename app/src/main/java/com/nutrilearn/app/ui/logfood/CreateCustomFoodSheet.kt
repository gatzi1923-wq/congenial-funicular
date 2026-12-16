package com.nutrilearn.app.ui.logfood

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.ui.i18n.tr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCustomFoodSheet(
    prefilledBarcode: String? = null,
    onDismiss: () -> Unit,
    onSave: (FoodItem) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var barcode by remember(prefilledBarcode) { mutableStateOf(prefilledBarcode.orEmpty()) }
    var unit by remember { mutableStateOf("g") }
    var servingGrams by remember { mutableStateOf("100") }

    var kcal by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var fiber by remember { mutableStateOf("") }

    // Key optional micronutrients per 100g/100ml
    var sodiumMg by remember { mutableStateOf("") }
    var calciumMg by remember { mutableStateOf("") }
    var ironMg by remember { mutableStateOf("") }
    var magnesiumMg by remember { mutableStateOf("") }
    var potassiumMg by remember { mutableStateOf("") }
    var zincMg by remember { mutableStateOf("") }
    var vitaminCMg by remember { mutableStateOf("") }
    var vitaminDMcg by remember { mutableStateOf("") }
    var vitaminB12Mcg by remember { mutableStateOf("") }

    fun String.toPosDouble(): Double = replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (prefilledBarcode != null) tr("Create Custom Food for Barcode", "Eigenes Lebensmittel für Barcode")
                else tr("Create Custom Food", "Eigenes Lebensmittel erstellen"),
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = tr("Enter nutrition values per 100 $unit.", "Nährwerte pro 100 $unit eingeben."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(tr("Food / Recipe Name *", "Lebensmittel / Rezeptname *")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text(tr("Brand (optional)", "Marke (optional)")) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = barcode,
                    onValueChange = { barcode = it },
                    label = { Text("Barcode") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(selected = unit == "g", onClick = { unit = "g" }, label = { Text(tr("Per 100 g", "Pro 100 g")) })
                FilterChip(selected = unit == "ml", onClick = { unit = "ml" }, label = { Text(tr("Per 100 ml", "Pro 100 ml")) })
                OutlinedTextField(
                    value = servingGrams,
                    onValueChange = { servingGrams = it },
                    label = { Text(tr("Serving ($unit)", "Portion ($unit)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(tr("Macronutrients (per 100 $unit)", "Makronährstoffe (pro 100 $unit)"), style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = kcal,
                    onValueChange = { kcal = it },
                    label = { Text(tr("Calories *", "Kalorien *")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = protein,
                    onValueChange = { protein = it },
                    label = { Text(tr("Protein (g)", "Eiweiß (g)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = carbs,
                    onValueChange = { carbs = it },
                    label = { Text(tr("Carbs (g)", "Kohlenhydrate (g)"), maxLines = 1, softWrap = false) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = fat,
                    onValueChange = { fat = it },
                    label = { Text(tr("Fat (g)", "Fett (g)"), maxLines = 1, softWrap = false) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = fiber,
                onValueChange = { fiber = it },
                label = { Text(tr("Fiber (g)", "Ballaststoffe (g)"), maxLines = 1, softWrap = false) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()
            Text(tr("Key Micronutrients (optional, per 100 $unit)", "Wichtige Mikronährstoffe (optional, pro 100 $unit)"), style = MaterialTheme.typography.titleSmall)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = sodiumMg, onValueChange = { sodiumMg = it },
                    label = { Text(tr("Sodium (mg)", "Natrium (mg)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = calciumMg, onValueChange = { calciumMg = it },
                    label = { Text(tr("Calcium (mg)", "Kalzium (mg)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = potassiumMg, onValueChange = { potassiumMg = it },
                    label = { Text(tr("Potassium (mg)", "Kalium (mg)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = magnesiumMg, onValueChange = { magnesiumMg = it },
                    label = { Text("Magnesium (mg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = ironMg, onValueChange = { ironMg = it },
                    label = { Text(tr("Iron (mg)", "Eisen (mg)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = zincMg, onValueChange = { zincMg = it },
                    label = { Text(tr("Zinc (mg)", "Zink (mg)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = vitaminCMg, onValueChange = { vitaminCMg = it },
                    label = { Text("Vit C (mg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = vitaminDMcg, onValueChange = { vitaminDMcg = it },
                    label = { Text("Vit D (µg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = vitaminB12Mcg, onValueChange = { vitaminB12Mcg = it },
                    label = { Text("B12 (µg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = {
                    val micros = buildMap<NutrientType, Double> {
                        if (sodiumMg.toPosDouble() > 0) put(NutrientType.SODIUM, sodiumMg.toPosDouble())
                        if (calciumMg.toPosDouble() > 0) put(NutrientType.CALCIUM, calciumMg.toPosDouble())
                        if (potassiumMg.toPosDouble() > 0) put(NutrientType.POTASSIUM, potassiumMg.toPosDouble())
                        if (magnesiumMg.toPosDouble() > 0) put(NutrientType.MAGNESIUM, magnesiumMg.toPosDouble())
                        if (ironMg.toPosDouble() > 0) put(NutrientType.IRON, ironMg.toPosDouble())
                        if (zincMg.toPosDouble() > 0) put(NutrientType.ZINC, zincMg.toPosDouble())
                        if (vitaminCMg.toPosDouble() > 0) put(NutrientType.VITAMIN_C, vitaminCMg.toPosDouble())
                        if (vitaminDMcg.toPosDouble() > 0) put(NutrientType.VITAMIN_D, vitaminDMcg.toPosDouble())
                        if (vitaminB12Mcg.toPosDouble() > 0) put(NutrientType.VITAMIN_B12, vitaminB12Mcg.toPosDouble())
                    }
                    val serving = servingGrams.toPosDouble().takeIf { it > 0 } ?: 100.0
                    onSave(
                        FoodItem(
                            name = name.trim(),
                            brand = brand.trim().takeIf { it.isNotBlank() },
                            category = "Custom Foods",
                            per100Unit = unit,
                            defaultServingLabel = "${serving.toInt()} $unit",
                            defaultServingGrams = serving,
                            barcode = barcode.trim().takeIf { it.isNotBlank() },
                            source = FoodSource.CUSTOM,
                            nutrientsPer100 = NutrientProfile(
                                kcal = kcal.toPosDouble(),
                                proteinG = protein.toPosDouble(),
                                carbsG = carbs.toPosDouble(),
                                fatG = fat.toPosDouble(),
                                fiberG = fiber.toPosDouble(),
                                micronutrients = micros
                            )
                        )
                    )
                },
                enabled = name.isNotBlank() && kcal.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(tr("Save Custom Food", "Eigenes Lebensmittel speichern"))
            }
        }
    }
}
