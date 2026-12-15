package com.nutrilearn.app

import com.nutrilearn.app.data.local.seed.FoodSeedData
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.model.ActivityLevel
import com.nutrilearn.app.domain.model.BiologicalSex
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.NutritionGoal
import com.nutrilearn.app.domain.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionCalculatorTest {

    @Test
    fun customMixDilution_60PercentYogurtIn1000mlWithSalt_calculatesExactMacrosAndSodium() {
        val yogurt = FoodSeedData.initialFoods.first { it.name == "Whole Milk Yogurt 3.5%" }

        val mix = NutritionCalculator.calculateCustomMix(
            baseFood = yogurt,
            totalVolumeMl = 1000.0,
            baseRatioPercent = 60.0,
            addedSaltGrams = 4.0
        )

        assertEquals(600.0, mix.baseIngredientGrams, 0.01)
        assertEquals(400.0, mix.waterMl, 0.01)
        // 600g * 61 kcal/100g = 366 kcal
        assertEquals(366.0, mix.nutrients.kcal, 0.1)
        // 600g * 3.5g protein/100g = 21g protein
        assertEquals(21.0, mix.nutrients.proteinG, 0.1)
        // Calcium: 600g * 121mg/100g = 726mg
        assertEquals(726.0, mix.nutrients.amountOf(NutrientType.CALCIUM), 0.1)
        // Sodium: 600g * 46mg/100g (276mg) + 4g * 387.6mg (1550.4mg) = 1826.4mg
        assertEquals(1826.4, mix.nutrients.amountOf(NutrientType.SODIUM), 0.2)
    }

    @Test
    fun dailyTargets_reflectBiologicalSexRdaDifferences() {
        val maleProfile = UserProfile(
            age = 28,
            biologicalSex = BiologicalSex.MALE,
            weightKg = 80.0,
            heightCm = 180.0,
            activityLevel = ActivityLevel.MODERATE,
            goal = NutritionGoal.MAINTAIN
        )
        val femaleProfile = maleProfile.copy(biologicalSex = BiologicalSex.FEMALE, weightKg = 62.0, heightCm = 166.0)

        val maleTargets = NutritionCalculator.calculateDailyTargets(maleProfile)
        val femaleTargets = NutritionCalculator.calculateDailyTargets(femaleProfile)

        assertEquals(8.0, maleTargets.rdaFor(NutrientType.IRON), 0.01)
        assertEquals(18.0, femaleTargets.rdaFor(NutrientType.IRON), 0.01)
        assertEquals(90.0, maleTargets.rdaFor(NutrientType.VITAMIN_C), 0.01)
        assertEquals(75.0, femaleTargets.rdaFor(NutrientType.VITAMIN_C), 0.01)
        assertTrue(maleTargets.kcal > femaleTargets.kcal)
    }

    @Test
    fun aggregateDay_classifiesLowOptimalHighCorrectly() {
        val targets = NutritionCalculator.calculateDailyTargets(UserProfile())
        val beefLiver = FoodSeedData.initialFoods.first { it.name == "Beef Liver (Pan-Seared)" }
        val orange = FoodSeedData.initialFoods.first { it.name == "Oranges (Navel)" }

        val entries = listOf(
            MealLogEntry(
                epochDay = 20000L,
                mealSlot = MealSlot.LUNCH,
                foodName = beefLiver.name,
                gramsOrMl = 100.0,
                nutrients = NutritionCalculator.scalePer100(beefLiver.nutrientsPer100, 100.0)
            ),
            MealLogEntry(
                epochDay = 20000L,
                mealSlot = MealSlot.SNACK,
                foodName = orange.name,
                gramsOrMl = 150.0,
                nutrients = NutritionCalculator.scalePer100(orange.nutrientsPer100, 150.0)
            )
        )

        val summary = NutritionCalculator.aggregateDay(20000L, entries, targets)
        assertEquals(24, summary.micronutrientStatuses.size)
        // 100g beef liver has 7740 mcg Vitamin A > 3000 mcg UL -> HIGH
        assertEquals(NutrientStatus.HIGH, summary.statusFor(NutrientType.VITAMIN_A)?.status)
        // 150g orange (~88.65 mg Vit C) + liver (~1.9 mg) ~= 90.5 mg vs 90 mg RDA -> OPTIMAL
        assertEquals(NutrientStatus.OPTIMAL, summary.statusFor(NutrientType.VITAMIN_C)?.status)
        // Calcium is very low across liver + orange -> LOW
        assertEquals(NutrientStatus.LOW, summary.statusFor(NutrientType.CALCIUM)?.status)
    }

    @Test
    fun computeNutrientContributors_mergesDuplicatesSumsTo100PercentAndGroupsOtherSlices() {
        val entries = listOf(
            // Duplicate Eggs logged twice on the same day -> merged to 200g, 2x, 26 mcg Vit K
            MealLogEntry(
                epochDay = 20100L,
                mealSlot = MealSlot.BREAKFAST,
                foodName = "Eggs (Whole, Boiled)",
                gramsOrMl = 100.0,
                nutrients = NutrientProfile(micronutrients = mapOf(NutrientType.VITAMIN_K to 13.0))
            ),
            MealLogEntry(
                epochDay = 20100L,
                mealSlot = MealSlot.SNACK,
                foodName = "Eggs (Whole, Boiled)",
                gramsOrMl = 100.0,
                nutrients = NutrientProfile(micronutrients = mapOf(NutrientType.VITAMIN_K to 13.0))
            ),
            MealLogEntry(
                epochDay = 20100L,
                mealSlot = MealSlot.LUNCH,
                foodName = "Gouda Cheese",
                gramsOrMl = 50.0,
                nutrients = NutrientProfile(micronutrients = mapOf(NutrientType.VITAMIN_K to 34.0))
            ),
            MealLogEntry(
                epochDay = 20100L,
                mealSlot = MealSlot.LUNCH,
                foodName = "Chicken Thighs",
                gramsOrMl = 100.0,
                nutrients = NutrientProfile(micronutrients = mapOf(NutrientType.VITAMIN_K to 20.0))
            ),
            MealLogEntry(
                epochDay = 20100L,
                mealSlot = MealSlot.DINNER,
                foodName = "Grass-Fed Butter",
                gramsOrMl = 20.0,
                nutrients = NutrientProfile(micronutrients = mapOf(NutrientType.VITAMIN_K to 10.0))
            ),
            MealLogEntry(
                epochDay = 20100L,
                mealSlot = MealSlot.DINNER,
                foodName = "Broccoli",
                gramsOrMl = 50.0,
                nutrients = NutrientProfile(micronutrients = mapOf(NutrientType.VITAMIN_K to 6.0))
            ),
            MealLogEntry(
                epochDay = 20100L,
                mealSlot = MealSlot.DINNER,
                foodName = "Carrots",
                gramsOrMl = 50.0,
                nutrients = NutrientProfile(micronutrients = mapOf(NutrientType.VITAMIN_K to 3.0))
            ),
            MealLogEntry(
                epochDay = 20100L,
                mealSlot = MealSlot.SNACK,
                foodName = "Banana",
                gramsOrMl = 100.0,
                nutrients = NutrientProfile(micronutrients = mapOf(NutrientType.VITAMIN_K to 1.0))
            ),
            // Zero contributor should be excluded
            MealLogEntry(
                epochDay = 20100L,
                mealSlot = MealSlot.SNACK,
                foodName = "Plain Water",
                gramsOrMl = 250.0,
                unit = "ml",
                nutrients = NutrientProfile.EMPTY
            )
        )

        val contributors = NutritionCalculator.computeNutrientContributors(
            type = NutrientType.VITAMIN_K,
            entries = entries,
            targetRda = 120.0
        )

        // Total = 34 + 26 + 20 + 10 + 6 + 3 + 1 = 100 mcg across 7 distinct positive foods
        assertEquals(7, contributors.size)
        assertEquals("Gouda Cheese", contributors[0].foodName)
        assertEquals(34.0f, contributors[0].shareOfIntakePercent, 0.05f)
        assertEquals("Eggs (Whole, Boiled)", contributors[1].foodName)
        assertEquals(200.0, contributors[1].totalGramsOrMl, 0.01)
        assertEquals(2, contributors[1].logCount)
        assertEquals(26.0, contributors[1].amount, 0.01)
        assertEquals(26.0f, contributors[1].shareOfIntakePercent, 0.05f)
        assertEquals(100.0, contributors.sumOf { it.shareOfIntakePercent.toDouble() }, 0.1)

        val slices = NutritionCalculator.buildDonutSlices(contributors, maxPrimarySlices = 5)
        assertEquals(6, slices.size)
        assertTrue(slices.last().isOther)
        assertEquals(2, slices.last().otherCount)
        assertEquals(4.0, slices.last().amount, 0.01)
        assertEquals(100.0, slices.sumOf { it.sharePercent.toDouble() }, 0.1)

        // Empty day yields empty contributors & slices
        assertTrue(NutritionCalculator.computeNutrientContributors(NutrientType.VITAMIN_D, entries, 15.0).isEmpty())
        assertTrue(NutritionCalculator.buildDonutSlices(emptyList()).isEmpty())
    }
}
