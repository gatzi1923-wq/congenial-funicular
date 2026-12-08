package com.nutrilearn.app

import com.nutrilearn.app.data.local.seed.FoodSeedData
import com.nutrilearn.app.data.local.seed.NutrientEncyclopediaData
import com.nutrilearn.app.domain.model.NutrientType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SeedDataIntegrityTest {

    @Test
    fun seededFoodsMeetMinimumCountAndHaveValidNutritionProfiles() {
        val foods = FoodSeedData.initialFoods
        assertTrue("Expected at least 100 seeded foods, found ${foods.size}", foods.size >= 100)
        assertEquals(
            "Seeded food names must be unique",
            foods.size,
            foods.map { it.name }.toSet().size
        )

        foods.forEach { food ->
            assertTrue("Food name blank", food.name.isNotBlank())
            assertTrue("${food.name} kcal negative", food.nutrientsPer100.kcal >= 0.0)
            assertTrue("${food.name} default serving invalid", food.defaultServingGrams > 0.0)
            food.nutrientsPer100.micronutrients.forEach { (type, value) ->
                assertTrue("${food.name} has negative $type", value >= 0.0)
            }
        }
    }

    @Test
    fun encyclopediaCoversAll24MicronutrientsWithValidQuizzes() {
        assertEquals(24, NutrientType.entries.size)
        assertEquals(24, NutrientEncyclopediaData.articles.size)

        NutrientType.entries.forEach { type ->
            val article = NutrientEncyclopediaData.get(type)
            assertTrue("${type.name} missing whatItDoes", article.whatItDoes.isNotBlank())
            assertTrue("${type.name} missing absorptionEnhancers", article.absorptionEnhancers.isNotEmpty())
            assertTrue("${type.name} quiz options invalid", article.quizOptions.size >= 2)
            assertTrue(
                "${type.name} correctOptionIndex out of range",
                article.correctOptionIndex in article.quizOptions.indices
            )
        }
    }
}
