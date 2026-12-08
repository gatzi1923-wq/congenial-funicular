package com.nutrilearn.app

import com.nutrilearn.app.data.remote.gemini.GeminiMealSuggestionParser
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiMealSuggestionParserTest {

    private val targets = NutritionCalculator.calculateDailyTargets(UserProfile())

    @Test
    fun buildUserPrompt_includesMissingProtectedSlotAndUserPreference() {
        val summary = NutritionCalculator.aggregateDay(20000L, emptyList(), targets)
        val prompt = GeminiMealSuggestionParser.buildUserPrompt(
            summary = summary,
            missingNutrients = listOf(NutrientType.VITAMIN_D, NutrientType.MAGNESIUM),
            avoidedHighNutrients = listOf(NutrientType.VITAMIN_A, NutrientType.SODIUM),
            preferredSlot = MealSlot.DINNER,
            userNote = "quick 10-minute high-protein meal"
        )

        assertTrue(prompt.contains("Dinner"))
        assertTrue(prompt.contains("Vitamin D"))
        assertTrue(prompt.contains("Magnesium"))
        assertTrue(prompt.contains("AVOID Vitamin A"))
        assertTrue(prompt.contains("AVOID Sodium"))
        assertTrue(prompt.contains("quick 10-minute high-protein meal"))
    }

    @Test
    fun parseMealSuggestions_filtersUnsafeAiMealAndKeepsHighNutrientSafeMeal() {
        val summary = NutritionCalculator.aggregateDay(20000L, emptyList(), targets)
        val rawJson = """
            {
              "meals": [
                {
                  "title": "Lemon-Herb Salmon & Boiled Potato Plate",
                  "subtitle": "Rich in Vitamin D, Potassium, B12 and Vitamin C with low Vitamin A & Sodium",
                  "prep_tip": "Bake salmon at 190°C for 14 minutes with fresh lemon juice.",
                  "absorption_synergy_note": "Salmon omega-3 fats maximize Vitamin D absorption.",
                  "ingredients": [
                    {
                      "name": "Atlantic Salmon",
                      "grams": 150,
                      "kcal": 309,
                      "protein_g": 33.0,
                      "carbs_g": 0.0,
                      "fat_g": 18.6,
                      "key_micronutrients": { "vitamin_d_mcg": 19.6, "vitamin_b12_mcg": 4.2, "selenium_mcg": 62.0, "sodium_mg": 90.0, "vitamin_a_mcg": 60.0 }
                    },
                    {
                      "name": "Boiled Potatoes",
                      "grams": 180,
                      "kcal": 156,
                      "protein_g": 3.4,
                      "carbs_g": 36.2,
                      "fat_g": 0.2,
                      "key_micronutrients": { "potassium_mg": 682.0, "vitamin_c_mg": 23.4, "magnesium_mg": 40.0 }
                    }
                  ]
                },
                {
                  "title": "Roasted Carrot & Liver Hash (Violates Avoided Vitamin A)",
                  "subtitle": "Should be filtered out when Vitamin A is protected",
                  "prep_tip": "Sauté liver and carrots.",
                  "absorption_synergy_note": "Fat helps carotenoid absorption.",
                  "ingredients": [
                    {
                      "name": "Beef Liver",
                      "grams": 100,
                      "kcal": 175,
                      "protein_g": 26.5,
                      "carbs_g": 5.1,
                      "fat_g": 4.7,
                      "key_micronutrients": { "vitamin_a_mcg": 7740.0, "iron_mg": 6.5 }
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val parsed = GeminiMealSuggestionParser.parseMealSuggestions(
            rawJson = rawJson,
            summary = summary,
            missingNutrients = listOf(NutrientType.VITAMIN_D, NutrientType.POTASSIUM, NutrientType.MAGNESIUM),
            avoidedHighNutrients = listOf(NutrientType.VITAMIN_A, NutrientType.SODIUM),
            preferredSlot = MealSlot.DINNER
        )

        assertEquals(1, parsed.size)
        val safeMeal = parsed.first()
        assertEquals("Lemon-Herb Salmon & Boiled Potato Plate", safeMeal.title)
        assertTrue(safeMeal.isAiGenerated)
        assertEquals("Bake salmon at 190°C for 14 minutes with fresh lemon juice.", safeMeal.prepTip)
        assertTrue(safeMeal.maxAvoidedRdaPercentAdded <= 12)
        assertTrue(safeMeal.coveredMissingNutrients.any { it.type == NutrientType.VITAMIN_D })
    }
}
