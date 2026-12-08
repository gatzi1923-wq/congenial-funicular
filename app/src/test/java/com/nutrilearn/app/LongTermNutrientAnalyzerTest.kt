package com.nutrilearn.app

import com.nutrilearn.app.data.local.seed.FoodSeedData
import com.nutrilearn.app.data.local.seed.FoodSeedDataExtended
import com.nutrilearn.app.domain.calculator.LongTermNutrientAnalyzer
import com.nutrilearn.app.domain.calculator.MealSuggestionEngine
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.DeficiencyRiskLevel
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.TrendWindow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LongTermNutrientAnalyzerTest {

    private val targets = DailyTargets(kcal = 2000.0)

    private fun dayMeal(
        epochDay: Long,
        kcal: Double = 1800.0,
        overrides: Map<NutrientType, Double> = emptyMap()
    ): MealLogEntry {
        val micros = NutrientType.entries.associateWith { type ->
            overrides[type] ?: targets.rdaFor(type) // default 100% RDA unless overridden
        }
        return MealLogEntry(
            epochDay = epochDay,
            mealSlot = MealSlot.LUNCH,
            foodName = "Day $epochDay Meals",
            gramsOrMl = 500.0,
            unit = "g",
            nutrients = NutrientProfile(
                kcal = kcal,
                proteinG = 120.0,
                carbsG = 200.0,
                fatG = 60.0,
                micronutrients = micros
            )
        )
    }

    @Test
    fun `ignores skipped and incomplete days so they do not trigger false deficiency alarms`() {
        val endDay = 20013L
        val entries = mutableListOf<MealLogEntry>()
        // 6 full tracked days with 100% RDA for all nutrients
        for (offset in 0..5) {
            entries.add(dayMeal(endDay - offset, kcal = 1900.0))
        }
        // 3 incomplete days (only a 120 kcal coffee logged -> 0% micros, < 40% kcal target)
        for (offset in 6..8) {
            entries.add(
                dayMeal(
                    epochDay = endDay - offset,
                    kcal = 120.0,
                    overrides = NutrientType.entries.associateWith { 0.0 }
                )
            )
        }
        // Remaining 5 days completely unlogged

        val report = LongTermNutrientAnalyzer.analyze(
            window = TrendWindow.DAYS_14,
            endEpochDay = endDay,
            entries = entries,
            targets = targets
        )

        assertTrue(report.hasBaseline)
        assertEquals(6, report.qualifiedDaysCount)
        assertEquals(8, report.skippedIncompleteDays)
        assertTrue(report.highRiskNutrients.isEmpty())
        assertTrue(report.persistentDeficitNutrients.isEmpty())
        assertEquals(24, report.healthyCount)
    }

    @Test
    fun `baseline gate requires at least 5 qualified tracked days`() {
        val endDay = 20013L
        val entries = (0..3).map { offset ->
            dayMeal(
                epochDay = endDay - offset,
                overrides = mapOf(NutrientType.VITAMIN_D to 0.0)
            )
        }

        val report = LongTermNutrientAnalyzer.analyze(
            window = TrendWindow.DAYS_14,
            endEpochDay = endDay,
            entries = entries,
            targets = targets
        )

        assertFalse(report.hasBaseline)
        assertEquals(4, report.qualifiedDaysCount)
        assertTrue(report.nutrientReports.all { it.riskLevel == DeficiencyRiskLevel.INSUFFICIENT_DATA })
    }

    @Test
    fun `water-soluble daily credit cap prevents one mega-dose day from hiding 6 zero-intake days`() {
        val endDay = 20006L
        val entries = (0..6).map { offset ->
            // Day 0 has 1000% Vitamin C (mega-dose) and 1000% Vitamin A (liver),
            // Days 1..6 have 0% of both.
            val vitC = if (offset == 6) targets.rdaFor(NutrientType.VITAMIN_C) * 10.0 else 0.0
            val vitA = if (offset == 6) targets.rdaFor(NutrientType.VITAMIN_A) * 10.0 else 0.0
            dayMeal(
                epochDay = endDay - offset,
                overrides = mapOf(
                    NutrientType.VITAMIN_C to vitC,
                    NutrientType.VITAMIN_A to vitA
                )
            )
        }

        val report = LongTermNutrientAnalyzer.analyze(
            window = TrendWindow.DAYS_7,
            endEpochDay = endDay,
            entries = entries,
            targets = targets
        )

        val vitCReport = report.reportFor(NutrientType.VITAMIN_C)!!
        val vitAReport = report.reportFor(NutrientType.VITAMIN_A)!!

        // Water-soluble Vitamin C: capped at 150% on 1 day / 7 days = ~21.4% adjusted avg -> HIGH_RISK!
        assertEquals(DeficiencyRiskLevel.HIGH_RISK, vitCReport.riskLevel)
        assertTrue(vitCReport.adjustedAveragePercent < 25f)
        assertEquals(6, vitCReport.currentLowStreak)

        // Fat-soluble Vitamin A: 300% cap / 7 = ~42.8% adjusted avg, 6/7 days low -> PERSISTENT_DEFICIT
        // (protected against over-triggering HIGH_RISK on a short 7-day window for liver-stored nutrients)
        assertEquals(DeficiencyRiskLevel.PERSISTENT_DEFICIT, vitAReport.riskLevel)
        assertTrue(vitAReport.adjustedAveragePercent > vitCReport.adjustedAveragePercent)
    }

    @Test
    fun `detects chronic high risk deficit watch and healthy tiers accurately and caps low sodium at watch`() {
        val endDay = 20013L
        val entries = (0..13).map { offset ->
            dayMeal(
                epochDay = endDay - offset,
                overrides = mapOf(
                    NutrientType.MAGNESIUM to targets.rdaFor(NutrientType.MAGNESIUM) * 0.30, // 30% -> HIGH_RISK
                    NutrientType.IRON to targets.rdaFor(NutrientType.IRON) * 0.55, // 55% -> PERSISTENT_DEFICIT
                    NutrientType.CALCIUM to targets.rdaFor(NutrientType.CALCIUM) * 0.78, // 78% -> WATCH
                    NutrientType.SODIUM to targets.rdaFor(NutrientType.SODIUM) * 0.25, // unlogged salt safeguard -> WATCH
                    NutrientType.VITAMIN_B12 to targets.rdaFor(NutrientType.VITAMIN_B12) * 1.10 // 110% -> HEALTHY
                )
            )
        }

        val report = LongTermNutrientAnalyzer.analyze(
            window = TrendWindow.DAYS_14,
            endEpochDay = endDay,
            entries = entries,
            targets = targets
        )

        assertEquals(DeficiencyRiskLevel.HIGH_RISK, report.reportFor(NutrientType.MAGNESIUM)?.riskLevel)
        assertEquals(14, report.reportFor(NutrientType.MAGNESIUM)?.currentLowStreak)
        assertEquals(DeficiencyRiskLevel.PERSISTENT_DEFICIT, report.reportFor(NutrientType.IRON)?.riskLevel)
        assertEquals(DeficiencyRiskLevel.WATCH, report.reportFor(NutrientType.CALCIUM)?.riskLevel)
        assertEquals(DeficiencyRiskLevel.WATCH, report.reportFor(NutrientType.SODIUM)?.riskLevel)
        assertEquals(DeficiencyRiskLevel.HEALTHY, report.reportFor(NutrientType.VITAMIN_B12)?.riskLevel)
        assertTrue(report.chronicShortfallTypes.contains(NutrientType.MAGNESIUM))
        assertTrue(report.chronicShortfallTypes.contains(NutrientType.IRON))
        assertFalse(report.chronicShortfallTypes.contains(NutrientType.SODIUM))
    }

    @Test
    fun `meal suggestion engine boosts chronic deficit meals without neglecting today missing nutrients`() {
        val allFoods = FoodSeedData.initialFoods + FoodSeedDataExtended.extendedFoods
        // Today: Vitamin D, Vitamin C, Potassium, Magnesium are all missing
        val todaySummary = NutritionCalculator.aggregateDay(
            epochDay = 20013L,
            entries = emptyList(),
            targets = targets
        )

        val baseline = MealSuggestionEngine.suggestCompleteMeals(
            summary = todaySummary,
            availableFoods = allFoods,
            maxResults = 4,
            chronicDeficitNutrients = emptySet()
        )
        val chronicBoosted = MealSuggestionEngine.suggestCompleteMeals(
            summary = todaySummary,
            availableFoods = allFoods,
            maxResults = 4,
            chronicDeficitNutrients = setOf(NutrientType.VITAMIN_D)
        )

        assertTrue(chronicBoosted.suggestions.isNotEmpty())
        val topVitD = chronicBoosted.suggestions.first().totalNutrients.amountOf(NutrientType.VITAMIN_D)
        assertTrue("Top chronic-boosted suggestion should provide meaningful Vitamin D", topVitD >= 5.0)
        // Still covers multiple today missing nutrients (not neglecting today's gaps!)
        assertTrue(
            "Top suggestion should still cover >= 4 distinct missing nutrients today",
            chronicBoosted.suggestions.first().coveredMissingNutrients.size >= 4
        )
        assertTrue(
            "Chronic boost should increase score for meals covering the chronic shortfall",
            chronicBoosted.suggestions.first().score > baseline.suggestions.first().score
        )
    }
}
