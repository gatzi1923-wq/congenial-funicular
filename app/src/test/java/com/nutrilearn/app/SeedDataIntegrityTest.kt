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

    @Test
    fun vitaminK2RichSeededFoodsReflectTotalK1PlusK2Values() {
        val byName = FoodSeedData.initialFoods.associateBy { it.name }
        fun vitK(name: String): Double =
            byName.getValue(name).nutrientsPer100.amountOf(NutrientType.VITAMIN_K)

        assertTrue("Eggs should include K2 (MK-4)", vitK("Eggs (Whole, Boiled)") >= 10.0)
        assertTrue("Egg Yolks should include rich K2 (MK-4)", vitK("Egg Yolks (Soft-Boiled)") >= 25.0)
        assertTrue("Aged Cheddar should include K2 (MK-8/MK-9)", vitK("Aged Cheddar Cheese") >= 25.0)
        assertTrue("Gouda Cheese should include rich K2", vitK("Gouda Cheese") >= 50.0)
        assertTrue("Chicken Thighs should include rich K2 (MK-4)", vitK("Chicken Thighs (Skin-On, Cooked)") >= 25.0)
        assertTrue("Grass-Fed Butter should include K2 (MK-4)", vitK("Grass-Fed Butter") >= 18.0)
        assertTrue("Pork Chop should include K2 (MK-4)", vitK("Pork Chop (Boneless, Cooked)") >= 7.0)
        assertTrue("Beef Liver should include K2", vitK("Beef Liver (Pan-Seared)") >= 12.0)
        assertTrue("Sauerkraut should include K1 + K2", vitK("Sauerkraut (Fermented Cabbage)") >= 16.0)
    }
}
