package com.nutrilearn.app

import com.nutrilearn.app.data.remote.openfoodfacts.OpenFoodFactsMapper
import com.nutrilearn.app.data.remote.openfoodfacts.OpenFoodFactsResponseDto
import com.nutrilearn.app.domain.model.NutrientType
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
        // 0.048 g sodium -> 48 mg
        assertEquals(48.0, food.nutrientsPer100.amountOf(NutrientType.SODIUM), 0.01)
        // 0.125 g calcium -> 125 mg
        assertEquals(125.0, food.nutrientsPer100.amountOf(NutrientType.CALCIUM), 0.01)
        // 0.001 g Vit C -> 1 mg
        assertEquals(1.0, food.nutrientsPer100.amountOf(NutrientType.VITAMIN_C), 0.01)
        // 0.0000004 g B12 -> 0.4 mcg
        assertEquals(0.4, food.nutrientsPer100.amountOf(NutrientType.VITAMIN_B12), 0.01)
    }

    @Test
    fun returnsNullWhenProductStatusIsNotFound() {
        val dto = json.decodeFromString<OpenFoodFactsResponseDto>("""{"status": 0, "status_verbose": "product not found"}""")
        assertNull(OpenFoodFactsMapper.mapToFoodItem("0000000000000", dto))
    }
}
