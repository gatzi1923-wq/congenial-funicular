package com.nutrilearn.app

import com.nutrilearn.app.data.local.seed.FoodSeedData
import com.nutrilearn.app.domain.calculator.MealSuggestionEngine
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.UserProfile
import org.junit.Assert.assertTrue
import org.junit.Test

class MealSuggestionEngineTest {

    private val allFoods = FoodSeedData.initialFoods
    private val targets = NutritionCalculator.calculateDailyTargets(UserProfile())

    @Test
    fun emptyDay_suggestsCompleteBalancedMealsCoveringMissingMicronutrients() {
        val summary = NutritionCalculator.aggregateDay(20000L, emptyList(), targets)
        val result = MealSuggestionEngine.suggestCompleteMeals(summary, allFoods, maxResults = 4)

        assertTrue("Expected missing nutrients on empty day", result.missingNutrients.size == 24)
        assertTrue("Expected no avoided high nutrients on empty day", result.avoidedHighNutrients.isEmpty())
        assertTrue("Expected up to 4 meal suggestions", result.suggestions.size == 4)

        result.suggestions.forEach { meal ->
            assertTrue("${meal.title} should have at least 3 ingredients", meal.ingredients.size >= 3)
            assertTrue("${meal.title} should provide meaningful protein", meal.totalNutrients.proteinG >= 10.0)
            assertTrue("${meal.title} should cover multiple missing nutrients", meal.coveredMissingNutrients.size >= 4)
        }
    }

    @Test
    fun highVitaminA_avoidsVitaminARichFoodsWhileCoveringOtherGaps() {
        val carrots = allFoods.first { it.name == "Carrots (Raw)" }
        // 360g carrots ~= 3006 mcg Vitamin A (> 3000 mcg UL -> HIGH)
        val entry = MealLogEntry(
            epochDay = 20000L,
            mealSlot = MealSlot.SNACK,
            foodName = carrots.name,
            gramsOrMl = 360.0,
            nutrients = NutritionCalculator.scalePer100(carrots.nutrientsPer100, 360.0)
        )
        val summary = NutritionCalculator.aggregateDay(20000L, listOf(entry), targets)
        val result = MealSuggestionEngine.suggestCompleteMeals(summary, allFoods)

        assertTrue("VITAMIN_A must be marked avoided", NutrientType.VITAMIN_A in result.avoidedHighNutrients)
        assertTrue("Should still suggest complete meals", result.suggestions.isNotEmpty())

        val vitARda = targets.rdaFor(NutrientType.VITAMIN_A)
        result.suggestions.forEach { meal ->
            val addedVitA = meal.totalNutrients.amountOf(NutrientType.VITAMIN_A)
            assertTrue(
                "${meal.title} added too much Vitamin A: $addedVitA mcg",
                addedVitA <= vitARda * 0.12
            )
            assertTrue("${meal.title} should still cover missing micronutrients", meal.coveredMissingNutrients.isNotEmpty())
        }
    }

    @Test
    fun highSodium_suggestsLowSodiumCompleteMeals() {
        val sauerkraut = allFoods.first { it.name == "Sauerkraut (Fermented Cabbage)" }
        // 400g sauerkraut ~= 2644 mg Sodium (> 2300 mg UL -> HIGH)
        val entry = MealLogEntry(
            epochDay = 20000L,
            mealSlot = MealSlot.LUNCH,
            foodName = sauerkraut.name,
            gramsOrMl = 400.0,
            nutrients = NutritionCalculator.scalePer100(sauerkraut.nutrientsPer100, 400.0)
        )
        val summary = NutritionCalculator.aggregateDay(20000L, listOf(entry), targets)
        val result = MealSuggestionEngine.suggestCompleteMeals(summary, allFoods)

        assertTrue("SODIUM must be marked avoided", NutrientType.SODIUM in result.avoidedHighNutrients)
        assertTrue("Should suggest low-sodium complete meals", result.suggestions.isNotEmpty())

        val sodiumRda = targets.rdaFor(NutrientType.SODIUM)
        result.suggestions.forEach { meal ->
            val addedSodium = meal.totalNutrients.amountOf(NutrientType.SODIUM)
            assertTrue(
                "${meal.title} added too much Sodium: $addedSodium mg",
                addedSodium <= sodiumRda * 0.12
            )
        }
    }

    @Test
    fun highSelenium_selectsLowSeleniumPlantCompleteMeals() {
        val brazilNuts = allFoods.first { it.name == "Brazil Nuts" }
        // 20g Brazil Nuts ~= 383 mcg Selenium (>= 75% of 400 mcg UL -> avoided)
        val entry = MealLogEntry(
            epochDay = 20000L,
            mealSlot = MealSlot.SNACK,
            foodName = brazilNuts.name,
            gramsOrMl = 20.0,
            nutrients = NutritionCalculator.scalePer100(brazilNuts.nutrientsPer100, 20.0)
        )
        val summary = NutritionCalculator.aggregateDay(20000L, listOf(entry), targets)
        val result = MealSuggestionEngine.suggestCompleteMeals(summary, allFoods)

        assertTrue("SELENIUM must be marked avoided", NutrientType.SELENIUM in result.avoidedHighNutrients)
        assertTrue("Should suggest low-selenium complete meals", result.suggestions.isNotEmpty())

        val seleniumRda = targets.rdaFor(NutrientType.SELENIUM)
        result.suggestions.forEach { meal ->
            val addedSe = meal.totalNutrients.amountOf(NutrientType.SELENIUM)
            assertTrue(
                "${meal.title} added too much Selenium: $addedSe mcg",
                addedSe <= seleniumRda * 0.12
            )
        }
    }

    @Test
    fun highIron_protectsAgainstAddingMoreIron() {
        val syntheticHighIron = MealLogEntry(
            epochDay = 20000L,
            mealSlot = MealSlot.BREAKFAST,
            foodName = "Iron-Fortified Supplemented Meal",
            gramsOrMl = 100.0,
            nutrients = NutrientProfile(
                kcal = 350.0,
                proteinG = 20.0,
                carbsG = 40.0,
                fatG = 10.0,
                micronutrients = mapOf(NutrientType.IRON to 40.0) // >= 75% of 45mg UL
            )
        )
        val summary = NutritionCalculator.aggregateDay(20000L, listOf(syntheticHighIron), targets)
        val result = MealSuggestionEngine.suggestCompleteMeals(summary, allFoods)

        assertTrue("IRON must be marked avoided", NutrientType.IRON in result.avoidedHighNutrients)
        assertTrue("Should suggest low-iron complete meals", result.suggestions.isNotEmpty())

        val ironRda = targets.rdaFor(NutrientType.IRON)
        result.suggestions.forEach { meal ->
            val addedIron = meal.totalNutrients.amountOf(NutrientType.IRON)
            assertTrue(
                "${meal.title} added too much Iron: $addedIron mg",
                addedIron <= ironRda * 0.12
            )
        }
    }
}
