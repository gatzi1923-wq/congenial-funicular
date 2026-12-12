package com.nutrilearn.app.data.remote.openfoodfacts

import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.NutrientUnit
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlin.math.max

object OpenFoodFactsMapper {

    private val servingNumberRegex = Regex("""(\d+(?:[.,]\d+)?)\s*(ml|g)""", RegexOption.IGNORE_CASE)

    private val nutrientOffKeys: Map<NutrientType, List<String>> = mapOf(
        NutrientType.SODIUM to listOf("sodium"),
        NutrientType.POTASSIUM to listOf("potassium"),
        NutrientType.CALCIUM to listOf("calcium"),
        NutrientType.PHOSPHORUS to listOf("phosphorus"),
        NutrientType.MAGNESIUM to listOf("magnesium"),
        NutrientType.IRON to listOf("iron"),
        NutrientType.ZINC to listOf("zinc"),
        NutrientType.IODINE to listOf("iodine"),
        NutrientType.SELENIUM to listOf("selenium"),
        NutrientType.COPPER to listOf("copper"),
        NutrientType.MANGANESE to listOf("manganese"),
        NutrientType.VITAMIN_A to listOf("vitamin-a"),
        NutrientType.VITAMIN_B1 to listOf("vitamin-b1", "thiamin", "thiamine"),
        NutrientType.VITAMIN_B2 to listOf("vitamin-b2", "riboflavin"),
        NutrientType.VITAMIN_B3 to listOf("vitamin-pp", "vitamin-b3", "niacin"),
        NutrientType.VITAMIN_B5 to listOf("pantothenic-acid", "vitamin-b5"),
        NutrientType.VITAMIN_B6 to listOf("vitamin-b6", "pyridoxine"),
        NutrientType.VITAMIN_B7 to listOf("biotin", "vitamin-b7"),
        NutrientType.VITAMIN_B9 to listOf("vitamin-b9", "folates", "folic-acid"),
        NutrientType.VITAMIN_B12 to listOf("vitamin-b12", "cobalamin"),
        NutrientType.VITAMIN_C to listOf("vitamin-c", "ascorbic-acid"),
        NutrientType.VITAMIN_D to listOf("vitamin-d", "cholecalciferol"),
        NutrientType.VITAMIN_E to listOf("vitamin-e", "alpha-tocopherol")
    )

    private val vitaminK1Keys = listOf("vitamin-k1", "phylloquinone")
    private val vitaminK2GenericKeys = listOf("vitamin-k2", "menaquinone")
    private val vitaminK2Mk4Keys = listOf("menaquinone-4", "mk-4")
    private val vitaminK2Mk7Keys = listOf("menaquinone-7", "mk-7")

    fun mapToFoodItem(barcode: String, response: OpenFoodFactsResponseDto): FoodItem? {
        if (response.status != 1) return null
        val product = response.product ?: return null

        val name = listOf(
            product.productName,
            product.productNameDe,
            product.productNameEn,
            product.genericName,
            product.genericNameDe,
            product.genericNameEn
        ).firstOrNull { !it.isNullOrBlank() } ?: return null

        val genericName = listOf(
            product.genericName,
            product.genericNameDe,
            product.genericNameEn
        ).firstOrNull { !it.isNullOrBlank() }

        val parsedServing = parseServing(product.servingSize, product.servingQuantity)
        val servingGrams = max(1.0, parsedServing.first)
        val unit = if (product.nutritionDataPer?.contains("ml", ignoreCase = true) == true ||
            parsedServing.second.equals("ml", ignoreCase = true)
        ) "ml" else "g"

        val nutriments = product.nutriments
        val kcal = readMacroPer100(nutriments, "energy-kcal", servingGrams)
            ?: readMacroPer100(nutriments, "energy-kj", servingGrams)?.div(4.184)
            ?: readMacroPer100(nutriments, "energy", servingGrams)?.let { raw ->
                // OFF `energy_100g` is normally kJ unless energy_unit == kcal
                val energyUnit = nutriments?.stringAt("energy_unit")?.lowercase()
                if (energyUnit == "kcal") raw else raw / 4.184
            }
            ?: 0.0

        val proteinG = max(0.0, readMacroPer100(nutriments, "proteins", servingGrams) ?: 0.0)
        val carbsG = max(0.0, readMacroPer100(nutriments, "carbohydrates", servingGrams) ?: 0.0)
        val fatG = max(0.0, readMacroPer100(nutriments, "fat", servingGrams) ?: 0.0)
        val fiberG = max(0.0, readMacroPer100(nutriments, "fiber", servingGrams) ?: 0.0)

        // Layer 1: Exhaustive label micronutrient extraction
        val labelMicros = extractLabelMicronutrients(nutriments, servingGrams)

        val baseMacros = NutrientProfile(
            kcal = max(0.0, kcal),
            proteinG = proteinG,
            carbsG = carbsG,
            fatG = fatG,
            fiberG = fiberG,
            micronutrients = labelMicros
        )

        // Layer 2 (Stages A -> B -> C -> D): Fill missing micronutrients while preserving label values
        val enriched = MicronutrientEnrichmentEngine.enrich(
            productName = name.trim(),
            genericName = genericName?.trim(),
            categoriesTags = product.categoriesTags,
            foodGroupsTags = product.foodGroupsTags,
            pnnsGroups1 = product.pnnsGroups1,
            pnnsGroups2 = product.pnnsGroups2,
            ingredients = product.ingredients,
            baseMacros = baseMacros,
            per100Unit = unit,
            labelMicros = labelMicros
        )

        return FoodItem(
            name = name.trim(),
            brand = product.brands?.split(",")?.firstOrNull()?.trim()?.takeIf { it.isNotBlank() },
            category = "Scanned Products",
            per100Unit = unit,
            defaultServingLabel = product.servingSize?.takeIf { it.isNotBlank() }
                ?: "${servingGrams.toInt()} $unit",
            defaultServingGrams = servingGrams,
            barcode = barcode,
            source = FoodSource.OPEN_FOOD_FACTS,
            nutrientsPer100 = baseMacros.copy(
                micronutrients = enriched.mergedMicros,
                micronutrientNote = enriched.provenanceNote
            )
        )
    }

    private fun extractLabelMicronutrients(
        nutriments: JsonObject?,
        servingGrams: Double
    ): Map<NutrientType, Double> {
        if (nutriments == null) return emptyMap()
        val result = mutableMapOf<NutrientType, Double>()

        for ((type, offBases) in nutrientOffKeys) {
            for (base in offBases) {
                val amountInTargetUnit = readMicroPer100InTargetUnit(nutriments, base, type, servingGrams)
                if (amountInTargetUnit != null && amountInTargetUnit > 0.0) {
                    result[type] = amountInTargetUnit
                    break
                }
            }
        }

        // Vitamin K: combine Vitamin K1 (phylloquinone) + Vitamin K2 (menaquinones MK-4 / MK-7)
        // without double-counting when `vitamin-k` already reports the combined total.
        extractVitaminKMcg(nutriments, servingGrams)?.let { vitaminK ->
            result[NutrientType.VITAMIN_K] = vitaminK
        }

        // Sodium fallback from salt_100g / salt_serving (Na = 39.3% of NaCl)
        if (NutrientType.SODIUM !in result) {
            val saltGrams = readMacroPer100(nutriments, "salt", servingGrams)
            if (saltGrams != null && saltGrams > 0.0) {
                result[NutrientType.SODIUM] = saltGrams * 0.393 * 1_000.0
            }
        }

        // Vitamin A fallback from beta-carotene (12 mcg beta-carotene = 1 mcg RAE)
        if (NutrientType.VITAMIN_A !in result) {
            val betaCaroteneMcg = readMicroPer100InTargetUnit(
                nutriments = nutriments,
                baseKey = "beta-carotene",
                type = NutrientType.VITAMIN_A,
                servingGrams = servingGrams
            )
            if (betaCaroteneMcg != null && betaCaroteneMcg > 0.0) {
                result[NutrientType.VITAMIN_A] = betaCaroteneMcg / 12.0
            }
        }

        return result
    }

    /**
     * Reads total Vitamin K (mcg per 100g/ml) combining Vitamin K1 (phylloquinone) and
     * Vitamin K2 (menaquinones such as MK-4 and MK-7). Uses `max(totalVitaminK, k1 + k2)`
     * so labels that report both `vitamin-k` (total) and `vitamin-k1`/`vitamin-k2` never
     * double-count, while products that only report K2 or copy K1 into `vitamin-k` still
     * capture K2 accurately.
     */
    private fun extractVitaminKMcg(
        nutriments: JsonObject,
        servingGrams: Double
    ): Double? {
        fun firstPositive(keys: List<String>): Double? {
            for (key in keys) {
                val v = readMicroPer100InTargetUnit(nutriments, key, NutrientType.VITAMIN_K, servingGrams)
                if (v != null && v > 0.0) return v
            }
            return null
        }

        val totalK = readMicroPer100InTargetUnit(nutriments, "vitamin-k", NutrientType.VITAMIN_K, servingGrams)
            ?.takeIf { it > 0.0 }
        val k1 = firstPositive(vitaminK1Keys)
        val k2Generic = firstPositive(vitaminK2GenericKeys)
        val mk4 = firstPositive(vitaminK2Mk4Keys)
        val mk7 = firstPositive(vitaminK2Mk7Keys)
        val k2Subforms = (mk4 ?: 0.0) + (mk7 ?: 0.0)
        val k2 = max(k2Generic ?: 0.0, k2Subforms).takeIf { it > 0.0 }

        val combinedSubforms = (k1 ?: 0.0) + (k2 ?: 0.0)
        val best = max(totalK ?: 0.0, combinedSubforms)
        return best.takeIf { it > 0.0 }
    }

    private fun readMacroPer100(
        nutriments: JsonObject?,
        baseKey: String,
        servingGrams: Double
    ): Double? {
        if (nutriments == null) return null
        nutriments.doubleAt("${baseKey}_100g")?.let { return it }
        nutriments.doubleAt("${baseKey}_serving")?.let { perServing ->
            if (servingGrams > 0.0) return perServing * (100.0 / servingGrams)
        }
        return null
    }

    /**
     * Reads an OpenFoodFacts micronutrient (`*_100g`, falling back to `*_serving` scaled to 100g).
     * OFF normally stores `*_100g` and `*_serving` in grams (g). Also checks `_value` + `_unit`
     * if `_100g` is absent, and handles IU conversions for Vitamins A/D/E.
     */
    private fun readMicroPer100InTargetUnit(
        nutriments: JsonObject,
        baseKey: String,
        type: NutrientType,
        servingGrams: Double
    ): Double? {
        val raw100g = nutriments.doubleAt("${baseKey}_100g")
            ?: nutriments.doubleAt("${baseKey}_serving")?.let { perServing ->
                if (servingGrams > 0.0) perServing * (100.0 / servingGrams) else null
            }

        if (raw100g != null && raw100g > 0.0) {
            val converted = when (type.unit) {
                NutrientUnit.MG -> raw100g * 1_000.0
                NutrientUnit.MCG -> raw100g * 1_000_000.0
            }
            // Guard against corrupted OFF entries where someone typed mg/mcg directly into _100g
            val plausibleCeiling = type.defaultMaleRda * 150.0
            if (converted <= plausibleCeiling) {
                return converted
            }
            // If raw100g itself fits neatly in the target unit, respect declared unit
            val declaredUnit = nutriments.stringAt("${baseKey}_unit")?.lowercase()
            if (declaredUnit == "mg" && type.unit == NutrientUnit.MG && raw100g <= plausibleCeiling) {
                return raw100g
            }
            if ((declaredUnit == "µg" || declaredUnit == "ug" || declaredUnit == "mcg") &&
                type.unit == NutrientUnit.MCG && raw100g <= plausibleCeiling
            ) {
                return raw100g
            }
            return null
        }

        // Fallback: `_value` + `_unit` when `_100g` wasn't populated
        val rawVal = nutriments.doubleAt("${baseKey}_value") ?: return null
        if (rawVal <= 0.0) return null
        val unitStr = nutriments.stringAt("${baseKey}_unit")?.lowercase()?.trim() ?: return null
        return convertValueWithUnit(rawVal, unitStr, type)
    }

    private fun convertValueWithUnit(value: Double, unitStr: String, type: NutrientType): Double? {
        val inGrams = when (unitStr) {
            "g" -> value
            "mg" -> value / 1_000.0
            "µg", "ug", "mcg" -> value / 1_000_000.0
            "iu" -> when (type) {
                NutrientType.VITAMIN_D -> (value * 0.025) / 1_000_000.0
                NutrientType.VITAMIN_A -> (value * 0.3) / 1_000_000.0
                NutrientType.VITAMIN_E -> (value * 0.67) / 1_000.0
                else -> return null
            }
            else -> return null
        }
        return when (type.unit) {
            NutrientUnit.MG -> inGrams * 1_000.0
            NutrientUnit.MCG -> inGrams * 1_000_000.0
        }
    }

    private fun JsonObject.doubleAt(key: String): Double? {
        val primitive = this[key] as? JsonPrimitive ?: return null
        return primitive.doubleOrNull ?: primitive.contentOrNull?.replace(',', '.')?.toDoubleOrNull()
    }

    private fun JsonObject.stringAt(key: String): String? {
        val primitive = this[key] as? JsonPrimitive ?: return null
        return primitive.contentOrNull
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
