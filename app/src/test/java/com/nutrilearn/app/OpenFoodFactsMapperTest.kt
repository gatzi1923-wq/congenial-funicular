package com.nutrilearn.app

import com.nutrilearn.app.data.remote.openfoodfacts.OpenFoodFactsMapper
import com.nutrilearn.app.data.remote.openfoodfacts.OpenFoodFactsResponseDto
import com.nutrilearn.app.domain.model.NutrientType
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenFoodFactsMapperTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    @Test
    fun mapsValidOpenFoodFactsProductAndNormalizesUnitsToMgAndMcg() {
        val sampleJson = """
            {
              "code": "4001234567890",
              "status": 1,
              "product": {
                "product_name": "Organic Plain Yogurt 3.5%",
                "brands": "Alpine Dairy, Bio",
                "serving_size": "150 g",
                "nutriments": {
                  "energy-kcal_100g": 64.0,
                  "proteins_100g": 3.8,
                  "carbohydrates_100g": 4.5,
                  "fat_100g": 3.5,
                  "sodium_100g": 0.048,
                  "calcium_100g": 0.125,
                  "iron_100g": 0.0002,
                  "vitamin-c_100g": 0.001,
                  "vitamin-b12_100g": 0.0000004
                }
              }
            }
        """.trimIndent()

        val dto = json.decodeFromString<OpenFoodFactsResponseDto>(sampleJson)
        val food = OpenFoodFactsMapper.mapToFoodItem("4001234567890", dto)

        assertNotNull(food)
        food!!
        assertEquals("Organic Plain Yogurt 3.5%", food.name)
        assertEquals("Alpine Dairy", food.brand)
        assertEquals(150.0, food.defaultServingGrams, 0.01)
        assertEquals(64.0, food.nutrientsPer100.kcal, 0.01)
        // Label values preserved verbatim
        assertEquals(48.0, food.nutrientsPer100.amountOf(NutrientType.SODIUM), 0.01)
        assertEquals(125.0, food.nutrientsPer100.amountOf(NutrientType.CALCIUM), 0.01)
        assertEquals(1.0, food.nutrientsPer100.amountOf(NutrientType.VITAMIN_C), 0.01)
        assertEquals(0.4, food.nutrientsPer100.amountOf(NutrientType.VITAMIN_B12), 0.01)
    }

    @Test
    fun parsesAlternateKeysServingFallbackAndBetaCarotene() {
        val sampleJson = """
            {
              "code": "0012345678905",
              "status": 1,
              "product": {
                "product_name": "Fortified Super Cereal",
                "serving_size": "50 g",
                "serving_quantity": 50,
                "nutriments": {
                  "energy-kcal_100g": 360.0,
                  "proteins_100g": 11.0,
                  "carbohydrates_100g": 70.0,
                  "fat_100g": 3.0,
                  "fiber_100g": 8.0,
                  "niacin_100g": 0.004,
                  "folates_100g": 0.0001,
                  "thiamin_100g": 0.0005,
                  "beta-carotene_100g": 0.0012,
                  "iron_serving": 0.0025
                }
              }
            }
        """.trimIndent()

        val dto = json.decodeFromString<OpenFoodFactsResponseDto>(sampleJson)
        val food = OpenFoodFactsMapper.mapToFoodItem("0012345678905", dto)

        assertNotNull(food)
        food!!
        // niacin_100g: 0.004 g -> 4.0 mg B3
        assertEquals(4.0, food.nutrientsPer100.amountOf(NutrientType.VITAMIN_B3), 0.01)
        // folates_100g: 0.0001 g -> 100 mcg B9
        assertEquals(100.0, food.nutrientsPer100.amountOf(NutrientType.VITAMIN_B9), 0.1)
        // thiamin_100g: 0.0005 g -> 0.5 mg B1
        assertEquals(0.5, food.nutrientsPer100.amountOf(NutrientType.VITAMIN_B1), 0.01)
        // beta-carotene_100g: 0.0012 g = 1200 mcg / 12 = 100 mcg RAE Vitamin A
        assertEquals(100.0, food.nutrientsPer100.amountOf(NutrientType.VITAMIN_A), 0.5)
        // iron_serving: 0.0025 g per 50g -> 0.005 g per 100g = 5.0 mg Iron
        assertEquals(5.0, food.nutrientsPer100.amountOf(NutrientType.IRON), 0.05)
        assertTrue(food.nutrientsPer100.micronutrients.size >= 5)
    }

    @Test
    fun returnsNullWhenProductStatusIsNotFound() {
        val dto = json.decodeFromString<OpenFoodFactsResponseDto>("""{"status": 0, "status_verbose": "product not found"}""")
        assertNull(OpenFoodFactsMapper.mapToFoodItem("0000000000000", dto))
    }
}
