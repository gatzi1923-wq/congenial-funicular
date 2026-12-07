package com.nutrilearn.app.data.remote.openfoodfacts

import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.NutrientUnit
import kotlin.math.max

object OpenFoodFactsMapper {

    private val servingNumberRegex = Regex("""(\d+(?:[.,]\d+)?)\s*(ml|g)""", RegexOption.IGNORE_CASE)

    fun mapToFoodItem(barcode: String, response: OpenFoodFactsResponseDto): FoodItem? {
        if (response.status != 1) return null
        val product = response.product ?: return null
        val name = product.productName?.takeIf { it.isNotBlank() }
            ?: product.productNameEn?.takeIf { it.isNotBlank() }
            ?: return null

        val nutriments = product.nutriments
        val kcal = nutriments?.energyKcal100g
            ?: nutriments?.energyKj100g?.div(4.184)
            ?: 0.0

        val micros = buildMap<NutrientType, Double> {
            if (nutriments == null) return@buildMap

            fun putGramsNormalized(type: NutrientType, gramsPer100g: Double?) {
                val g = gramsPer100g ?: return
                if (g <= 0.0) return
                val converted = when (type.unit) {
                    NutrientUnit.MG -> g * 1_000.0
                    NutrientUnit.MCG -> g * 1_000_000.0
                }
                put(type, converted)
            }

            // Sodium falls back to salt_100g * 0.393 if sodium_100g is absent
            val sodiumGrams = nutriments.sodium100g ?: nutriments.salt100g?.times(0.393)
            putGramsNormalized(NutrientType.SODIUM, sodiumGrams)
            putGramsNormalized(NutrientType.POTASSIUM, nutriments.potassium100g)
            putGramsNormalized(NutrientType.CALCIUM, nutriments.calcium100g)
            putGramsNormalized(NutrientType.PHOSPHORUS, nutriments.phosphorus100g)
            putGramsNormalized(NutrientType.MAGNESIUM, nutriments.magnesium100g)
            putGramsNormalized(NutrientType.IRON, nutriments.iron100g)
            putGramsNormalized(NutrientType.ZINC, nutriments.zinc100g)
            putGramsNormalized(NutrientType.IODINE, nutriments.iodine100g)
            putGramsNormalized(NutrientType.SELENIUM, nutriments.selenium100g)
            putGramsNormalized(NutrientType.COPPER, nutriments.copper100g)
            putGramsNormalized(NutrientType.MANGANESE, nutriments.manganese100g)

            putGramsNormalized(NutrientType.VITAMIN_A, nutriments.vitaminA100g)
            putGramsNormalized(NutrientType.VITAMIN_B1, nutriments.vitaminB1100g)
            putGramsNormalized(NutrientType.VITAMIN_B2, nutriments.vitaminB2100g)
            putGramsNormalized(NutrientType.VITAMIN_B3, nutriments.vitaminB3100g)
            putGramsNormalized(NutrientType.VITAMIN_B5, nutriments.vitaminB5100g)
            putGramsNormalized(NutrientType.VITAMIN_B6, nutriments.vitaminB6100g)
            putGramsNormalized(NutrientType.VITAMIN_B7, nutriments.vitaminB7100g)
            putGramsNormalized(NutrientType.VITAMIN_B9, nutriments.vitaminB9100g)
            putGramsNormalized(NutrientType.VITAMIN_B12, nutriments.vitaminB12100g)
            putGramsNormalized(NutrientType.VITAMIN_C, nutriments.vitaminC100g)
            putGramsNormalized(NutrientType.VITAMIN_D, nutriments.vitaminD100g)
            putGramsNormalized(NutrientType.VITAMIN_E, nutriments.vitaminE100g)
            putGramsNormalized(NutrientType.VITAMIN_K, nutriments.vitaminK100g)
        }

        val parsedServing = parseServing(product.servingSize, product.servingQuantity)
        val unit = if (product.nutritionDataPer?.contains("ml", ignoreCase = true) == true ||
            parsedServing.second.equals("ml", ignoreCase = true)
        ) "ml" else "g"

        return FoodItem(
            name = name.trim(),
            brand = product.brands?.split(",")?.firstOrNull()?.trim()?.takeIf { it.isNotBlank() },
            category = "Scanned Products",
            per100Unit = unit,
            defaultServingLabel = product.servingSize?.takeIf { it.isNotBlank() }
                ?: "${parsedServing.first.toInt()} $unit",
            defaultServingGrams = max(1.0, parsedServing.first),
            barcode = barcode,
            source = FoodSource.OPEN_FOOD_FACTS,
            nutrientsPer100 = NutrientProfile(
                kcal = max(0.0, kcal),
                proteinG = max(0.0, nutriments?.proteins100g ?: 0.0),
                carbsG = max(0.0, nutriments?.carbohydrates100g ?: 0.0),
                fatG = max(0.0, nutriments?.fat100g ?: 0.0),
                fiberG = max(0.0, nutriments?.fiber100g ?: 0.0),
                micronutrients = micros
            )
        )
    }

    private fun parseServing(servingSize: String?, servingQuantity: Double?): Pair<Double, String> {
        if (servingSize != null) {
            val match = servingNumberRegex.find(servingSize)
            if (match != null) {
                val qty = match.groupValues[1].replace(',', '.').toDoubleOrNull()
                val unit = match.groupValues[2].lowercase()
                if (qty != null && qty > 0.0) {
                    return qty to unit
                }
            }
        }
        return (servingQuantity?.takeIf { it > 0.0 } ?: 100.0) to "g"
    }
}
