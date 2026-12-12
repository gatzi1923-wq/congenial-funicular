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

    @Test
    fun recognizesVitaminK2AndCombinesK1PlusK2WithoutDoubleCounting() {
        // Case 1: Standalone vitamin-k2_100g (75 mcg = 0.000075 g)
        val k2OnlyJson = """
            {
              "code": "4009999000001",
              "status": 1,
              "product": {
                "product_name": "Vitamin D3 + K2 Drops",
                "serving_size": "100 ml",
                "nutriments": {
                  "energy-kcal_100g": 820.0,
                  "vitamin-k2_100g": 0.000075
                }
              }
            }
        """.trimIndent()
        val k2Only = OpenFoodFactsMapper.mapToFoodItem(
            "4009999000001",
            json.decodeFromString<OpenFoodFactsResponseDto>(k2OnlyJson)
        )!!
        assertEquals(75.0, k2Only.nutrientsPer100.amountOf(NutrientType.VITAMIN_K), 0.1)

        // Case 2: Both K1 (10 mcg) and K2 MK-7 (45 mcg), while vitamin-k only copied K1 (10 mcg)
        val k1PlusK2Json = """
            {
              "code": "4009999000002",
              "status": 1,
              "product": {
                "product_name": "Aged Farmhouse Gouda",
                "serving_size": "30 g",
                "nutriments": {
                  "energy-kcal_100g": 356.0,
                  "vitamin-k_100g": 0.000010,
                  "vitamin-k1_100g": 0.000010,
                  "menaquinone-7_100g": 0.000045
                }
              }
            }
        """.trimIndent()
        val k1PlusK2 = OpenFoodFactsMapper.mapToFoodItem(
            "4009999000002",
            json.decodeFromString<OpenFoodFactsResponseDto>(k1PlusK2Json)
        )!!
        assertEquals(55.0, k1PlusK2.nutrientsPer100.amountOf(NutrientType.VITAMIN_K), 0.1)

        // Case 3: Total vitamin-k already equals K1 + K2 (55 mcg) -> must NOT double-count
        val alreadyTotalledJson = """
            {
              "code": "4009999000003",
              "status": 1,
              "product": {
                "product_name": "Fortified K1+K2 Cheese",
                "serving_size": "30 g",
                "nutriments": {
                  "energy-kcal_100g": 350.0,
                  "vitamin-k_100g": 0.000055,
                  "vitamin-k1_100g": 0.000010,
                  "vitamin-k2_100g": 0.000045
                }
              }
            }
        """.trimIndent()
        val alreadyTotalled = OpenFoodFactsMapper.mapToFoodItem(
            "4009999000003",
            json.decodeFromString<OpenFoodFactsResponseDto>(alreadyTotalledJson)
        )!!
        assertEquals(55.0, alreadyTotalled.nutrientsPer100.amountOf(NutrientType.VITAMIN_K), 0.1)

        // Case 4: Supplement specifying total vitamin-k == vitamin-k2 (100 mcg) -> must NOT double-count
        val supplementDupJson = """
            {
              "code": "4009999000004",
              "status": 1,
              "product": {
                "product_name": "MK-7 Fortified Oil",
                "serving_size": "10 ml",
                "nutriments": {
                  "energy-kcal_100g": 880.0,
                  "vitamin-k_100g": 0.000100,
                  "mk-7_100g": 0.000100
                }
              }
            }
        """.trimIndent()
        val supplementDup = OpenFoodFactsMapper.mapToFoodItem(
            "4009999000004",
            json.decodeFromString<OpenFoodFactsResponseDto>(supplementDupJson)
        )!!
        assertEquals(100.0, supplementDup.nutrientsPer100.amountOf(NutrientType.VITAMIN_K), 0.1)

        // Case 5: Scanned Natto without label K2 gets high Vitamin K2 via reference enrichment
        val nattoJson = """
            {
              "code": "4900000000005",
              "status": 1,
              "product": {
                "product_name": "Organic Natto Fermented Soybeans",
                "categories_tags": ["en:natto"],
                "serving_size": "50 g",
                "nutriments": {
                  "energy-kcal_100g": 212.0,
                  "proteins_100g": 17.7,
                  "carbohydrates_100g": 14.4,
                  "fat_100g": 11.0
                }
              }
            }
        """.trimIndent()
        val natto = OpenFoodFactsMapper.mapToFoodItem(
            "4900000000005",
            json.decodeFromString<OpenFoodFactsResponseDto>(nattoJson)
        )!!
        assertTrue(
            "Natto should enrich high Vitamin K2 (MK-7), got ${natto.nutrientsPer100.amountOf(NutrientType.VITAMIN_K)}",
            natto.nutrientsPer100.amountOf(NutrientType.VITAMIN_K) >= 500.0
        )
    }
}
