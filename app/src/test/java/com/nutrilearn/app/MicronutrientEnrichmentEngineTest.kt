package com.nutrilearn.app

import com.nutrilearn.app.data.local.seed.FoodSeedData
import com.nutrilearn.app.data.remote.openfoodfacts.MicronutrientEnrichmentEngine
import com.nutrilearn.app.data.remote.openfoodfacts.OpenFoodFactsMapper
import com.nutrilearn.app.data.remote.openfoodfacts.OpenFoodFactsResponseDto
import com.nutrilearn.app.domain.model.NutrientType
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MicronutrientEnrichmentEngineTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    @Test
    fun stageA_germanEuLabelYogurt_preservesLabelSaltAndEnrichesMissingMicros() {
        val offJson = """
            {
              "code": "4388844001234",
              "status": 1,
              "product": {
                "product_name_de": "Bio Naturjoghurt 3,5%",
                "brands": "Rewe Bio",
                "categories_tags": ["en:dairies", "en:yogurts", "en:plain-yogurts"],
                "nutriments": {
                  "energy-kcal_100g": 62.0,
                  "proteins_100g": 3.8,
                  "carbohydrates_100g": 4.5,
                  "fat_100g": 3.5,
                  "salt_100g": 0.12
                }
              }
            }
        """.trimIndent()

        val food = OpenFoodFactsMapper.mapToFoodItem(
            "4388844001234",
            json.decodeFromString<OpenFoodFactsResponseDto>(offJson)
        )
        assertNotNull(food)
        food!!

        // Exact label macros and salt-derived sodium (0.12g * 0.393 * 1000 = 47.16 mg) preserved
        assertEquals(62.0, food.nutrientsPer100.kcal, 0.01)
        assertEquals(47.16, food.nutrientsPer100.amountOf(NutrientType.SODIUM), 0.2)
        // Missing dairy micronutrients enriched via Whole Milk Yogurt 3.5%
        assertTrue(food.nutrientsPer100.amountOf(NutrientType.CALCIUM) >= 100.0)
        assertTrue(food.nutrientsPer100.amountOf(NutrientType.VITAMIN_B12) >= 0.3)
        assertTrue(food.nutrientsPer100.amountOf(NutrientType.IODINE) >= 20.0)
        assertTrue(food.nutrientsPer100.micronutrients.size >= 18)
        assertTrue(food.nutrientsPer100.micronutrientNote.orEmpty().contains("Whole Milk Yogurt"))
    }

    @Test
    fun stageB_multiIngredientMuesli_blendsIngredientsByPercentEstimate() {
        val offJson = """
            {
              "code": "4104420099999",
              "status": 1,
              "product": {
                "product_name": "Knusper Basis Crunch",
                "ingredients": [
                  { "id": "en:oat-flakes", "text": "Haferflocken", "percent_estimate": 60.0 },
                  { "id": "en:almonds", "text": "Mandeln", "percent_estimate": 15.0 },
                  { "id": "en:sunflower-seeds", "text": "Sonnenblumenkerne", "percent_estimate": 10.0 }
                ],
                "nutriments": {
                  "energy-kcal_100g": 420.0,
                  "proteins_100g": 14.0,
                  "carbohydrates_100g": 52.0,
                  "fat_100g": 15.0,
                  "fiber_100g": 9.0
                }
              }
            }
        """.trimIndent()

        val food = OpenFoodFactsMapper.mapToFoodItem(
            "4104420099999",
            json.decodeFromString<OpenFoodFactsResponseDto>(offJson)
        )
        assertNotNull(food)
        food!!

        // Weighted Magnesium: 0.60*138 + 0.15*270 + 0.10*325 = 82.8 + 40.5 + 32.5 = 155.8 mg
        assertEquals(155.8, food.nutrientsPer100.amountOf(NutrientType.MAGNESIUM), 2.0)
        // Weighted Vitamin E: 0.60*0.42 + 0.15*25.6 + 0.10*35.17 = 0.25 + 3.84 + 3.52 = 7.61 mg
        assertEquals(7.61, food.nutrientsPer100.amountOf(NutrientType.VITAMIN_E), 0.5)
        assertTrue(food.nutrientsPer100.micronutrientNote.orEmpty().contains("ingredients"))
    }

    @Test
    fun stageC_unknownBrandedProductWithPnnsGroup_usesGenericFoodGroupProfile() {
        val offJson = """
            {
              "code": "4009999888777",
              "status": 1,
              "product": {
                "product_name": "Alpenland Spezialität",
                "pnns_groups_1": "Milk and dairy products",
                "pnns_groups_2": "Cheese",
                "nutriments": {
                  "energy-kcal_100g": 345.0,
                  "proteins_100g": 24.0,
                  "carbohydrates_100g": 1.0,
                  "fat_100g": 27.0,
                  "salt_100g": 1.6
                }
              }
            }
        """.trimIndent()

        val food = OpenFoodFactsMapper.mapToFoodItem(
            "4009999888777",
            json.decodeFromString<OpenFoodFactsResponseDto>(offJson)
        )
        assertNotNull(food)
        food!!

        assertTrue(food.nutrientsPer100.amountOf(NutrientType.CALCIUM) >= 500.0)
        assertTrue(food.nutrientsPer100.amountOf(NutrientType.VITAMIN_B12) >= 0.8)
        assertTrue(food.nutrientsPer100.amountOf(NutrientType.ZINC) >= 2.0)
        // Exact label salt-derived sodium (~628.8 mg) preserved
        assertEquals(628.8, food.nutrientsPer100.amountOf(NutrientType.SODIUM), 1.0)
        assertTrue(food.nutrientsPer100.micronutrientNote.orEmpty().contains("Generic group: Cheese"))
    }

    @Test
    fun stageD_zeroMetadataMacroSignature_classifiesRealFoodAndSkipsSoda() {
        val mysteryGrainJson = """
            {
              "code": "4001111222333",
              "status": 1,
              "product": {
                "product_name": "Hausmarke Spezial Mix",
                "nutriments": {
                  "energy-kcal_100g": 355.0,
                  "proteins_100g": 11.5,
                  "carbohydrates_100g": 61.0,
                  "fat_100g": 4.2,
                  "fiber_100g": 8.5
                }
              }
            }
        """.trimIndent()

        val grainFood = OpenFoodFactsMapper.mapToFoodItem(
            "4001111222333",
            json.decodeFromString<OpenFoodFactsResponseDto>(mysteryGrainJson)
        )!!
        assertTrue(grainFood.nutrientsPer100.amountOf(NutrientType.MAGNESIUM) > 50.0)
        assertTrue(grainFood.nutrientsPer100.amountOf(NutrientType.IRON) > 1.5)
        assertTrue(grainFood.nutrientsPer100.micronutrientNote.orEmpty().contains("macro profile"))

        val sodaJson = """
            {
              "code": "5449000000996",
              "status": 1,
              "product": {
                "product_name": "Sparkling Cola",
                "nutrition_data_per": "100ml",
                "nutriments": {
                  "energy-kcal_100g": 42.0,
                  "proteins_100g": 0.0,
                  "carbohydrates_100g": 10.6,
                  "fat_100g": 0.0,
                  "fiber_100g": 0.0
                }
              }
            }
        """.trimIndent()

        val soda = OpenFoodFactsMapper.mapToFoodItem(
            "5449000000996",
            json.decodeFromString<OpenFoodFactsResponseDto>(sodaJson)
        )!!
        // Should NOT fabricate vitamins for sugary soft drinks
        assertTrue(soda.nutrientsPer100.micronutrients.isEmpty())
    }

    @Test
    fun labelPreservationAndManualBaseFoodOverride_neverOverwritePrintedLabelValues() {
        val fortifiedOatMilkJson = """
            {
              "code": "7394376616228",
              "status": 1,
              "product": {
                "product_name": "Haferdrink Calcium",
                "categories_tags": ["en:oat-milks"],
                "nutrition_data_per": "100ml",
                "nutriments": {
                  "energy-kcal_100g": 46.0,
                  "proteins_100g": 1.0,
                  "carbohydrates_100g": 6.7,
                  "fat_100g": 1.5,
                  "calcium_100g": 0.145,
                  "vitamin-d_100g": 0.0000011
                }
              }
            }
        """.trimIndent()

        val mapped = OpenFoodFactsMapper.mapToFoodItem(
            "7394376616228",
            json.decodeFromString<OpenFoodFactsResponseDto>(fortifiedOatMilkJson)
        )!!
        // Exact label calcium (145 mg) and Vit D (1.1 mcg) kept verbatim, NOT replaced by reference 120 mg / 0.75 mcg
        assertEquals(145.0, mapped.nutrientsPer100.amountOf(NutrientType.CALCIUM), 0.1)
        assertEquals(1.1, mapped.nutrientsPer100.amountOf(NutrientType.VITAMIN_D), 0.01)

        // Switching manual base match replaces estimated micros cleanly with the newly selected base food
        val salmon = FoodSeedData.initialFoods.first { it.name == "Atlantic Salmon (Baked)" }
        val overridden = MicronutrientEnrichmentEngine.applyManualBaseFoodMatch(mapped, salmon)
        assertEquals(
            salmon.nutrientsPer100.amountOf(NutrientType.SELENIUM),
            overridden.nutrientsPer100.amountOf(NutrientType.SELENIUM),
            0.1
        )
        assertEquals(mapped.nutrientsPer100.kcal, overridden.nutrientsPer100.kcal, 0.01)
        assertEquals("Matched to Atlantic Salmon (Baked)", overridden.nutrientsPer100.micronutrientNote)
    }
}
