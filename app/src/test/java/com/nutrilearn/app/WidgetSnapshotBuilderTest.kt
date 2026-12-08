package com.nutrilearn.app

import com.nutrilearn.app.data.local.seed.NutrientEncyclopediaData
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientProgress
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.ui.widget.WidgetSnapshotBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetSnapshotBuilderTest {

    private fun entryWith(
        kcal: Double,
        protein: Double,
        carbs: Double,
        fat: Double,
        micros: Map<NutrientType, Double>
    ): MealLogEntry = MealLogEntry(
        id = 1L,
        epochDay = 20000L,
        mealSlot = MealSlot.LUNCH,
        foodName = "Test Meal",
        gramsOrMl = 250.0,
        unit = "g",
        nutrients = NutrientProfile(
            kcal = kcal,
            proteinG = protein,
            carbsG = carbs,
            fatG = fat,
            micronutrients = micros
        )
    )

    @Test
    fun `computes calories macros remaining kcal and top missing micros sorted lowest first`() {
        val targets = DailyTargets(kcal = 2200.0, proteinG = 150.0, carbsG = 240.0, fatG = 70.0)
        val micros = NutrientType.entries.associateWith { type ->
            when (type) {
                NutrientType.VITAMIN_D -> 0.0 // 0%
                NutrientType.MAGNESIUM -> targets.rdaFor(type) * 0.15 // 15%
                NutrientType.IRON -> targets.rdaFor(type) * 0.30 // 30%
                NutrientType.POTASSIUM -> targets.rdaFor(type) * 0.50 // 50%
                NutrientType.VITAMIN_E -> targets.rdaFor(type) * 0.60 // 60% (5th lowest, outside top 4)
                else -> targets.rdaFor(type) * 1.0 // Optimal
            }
        }
        val summary = NutritionCalculator.aggregateDay(
            epochDay = 20000L,
            entries = listOf(entryWith(1450.0, 95.0, 160.0, 45.0, micros)),
            targets = targets
        )

        val snapshot = WidgetSnapshotBuilder.build(
            summary = summary,
            progressMap = emptyMap(),
            articles = NutrientEncyclopediaData.articles,
            epochDay = 20000L
        )

        assertEquals(1450, snapshot.consumedKcal)
        assertEquals(2200, snapshot.targetKcal)
        assertEquals(750, snapshot.remainingKcal)
        assertEquals(95, snapshot.proteinG)
        assertEquals(160, snapshot.carbsG)
        assertEquals(45, snapshot.fatG)
        assertEquals(19, snapshot.optimalCount)
        assertEquals(5, snapshot.lowCount)
        assertEquals(24, snapshot.totalMicronutrients)

        // Top 4 missing micros must be strictly ordered lowest % RDA first
        assertEquals(
            listOf(
                NutrientType.VITAMIN_D,
                NutrientType.MAGNESIUM,
                NutrientType.IRON,
                NutrientType.POTASSIUM
            ),
            snapshot.topMissingMicros.map { it.type }
        )

        // Spotlight always contains Vitamin D, Magnesium, Iron in order
        assertEquals(
            listOf(NutrientType.VITAMIN_D, NutrientType.MAGNESIUM, NutrientType.IRON),
            snapshot.spotlightMicros.map { it.type }
        )
    }

    @Test
    fun `detects high nutrient shield for high and near-UL nutrients`() {
        val targets = DailyTargets(kcal = 2000.0)
        val micros = mapOf(
            NutrientType.SODIUM to 2600.0, // > 2300 mg UL -> HIGH
            NutrientType.VITAMIN_A to 2500.0 // >= 80% of 3000 mcg UL -> shielded
        )
        val summary = NutritionCalculator.aggregateDay(
            epochDay = 20001L,
            entries = listOf(entryWith(2300.0, 120.0, 200.0, 80.0, micros)),
            targets = targets
        )

        val snapshot = WidgetSnapshotBuilder.build(
            summary = summary,
            progressMap = emptyMap(),
            articles = NutrientEncyclopediaData.articles,
            epochDay = 20001L
        )

        assertEquals(-300, snapshot.remainingKcal)
        assertEquals(1f, snapshot.calorieProgress, 0.001f)
        assertTrue(snapshot.highShieldMicros.contains(NutrientType.SODIUM))
        assertTrue(snapshot.highShieldMicros.contains(NutrientType.VITAMIN_A))
    }

    @Test
    fun `daily absorption tip prioritizes low and unmastered nutrients and tracks mastery`() {
        val targets = DailyTargets()
        val micros = NutrientType.entries.associateWith { type ->
            when (type) {
                NutrientType.VITAMIN_D -> 0.0 // Low, mastered below
                NutrientType.IRON -> 0.0 // Low, NOT mastered -> must be picked!
                else -> targets.rdaFor(type) * 1.0 // Optimal
            }
        }
        val summary = NutritionCalculator.aggregateDay(
            epochDay = 20010L,
            entries = listOf(entryWith(1800.0, 110.0, 200.0, 60.0, micros)),
            targets = targets
        )
        val progress = mapOf(
            NutrientType.VITAMIN_D to NutrientProgress(NutrientType.VITAMIN_D, isMastered = true),
            NutrientType.VITAMIN_C to NutrientProgress(NutrientType.VITAMIN_C, isMastered = true)
        )

        val snapshot = WidgetSnapshotBuilder.build(
            summary = summary,
            progressMap = progress,
            articles = NutrientEncyclopediaData.articles,
            epochDay = 20010L
        )

        assertEquals(NutrientType.IRON, snapshot.dailyTipArticle.type)
        assertNotNull(snapshot.dailyTipIntake)
        assertEquals(NutrientStatus.LOW, snapshot.dailyTipIntake?.status)
        assertEquals(2, snapshot.masteredCount)
    }

    @Test
    fun `daily absorption tip still selects a valid article when all nutrients are optimal and mastered`() {
        val targets = DailyTargets()
        val micros = NutrientType.entries.associateWith { targets.rdaFor(it) }
        val summary = NutritionCalculator.aggregateDay(
            epochDay = 20015L,
            entries = listOf(entryWith(2100.0, 140.0, 230.0, 65.0, micros)),
            targets = targets
        )
        val allMastered = NutrientType.entries.associateWith {
            NutrientProgress(it, isMastered = true)
        }

        val day1 = WidgetSnapshotBuilder.build(summary, allMastered, NutrientEncyclopediaData.articles, 20015L)
        val day2 = WidgetSnapshotBuilder.build(summary, allMastered, NutrientEncyclopediaData.articles, 20016L)

        assertEquals(24, day1.optimalCount)
        assertTrue(day1.topMissingMicros.isEmpty())
        assertEquals(24, day1.masteredCount)
        assertTrue(day1.dailyTipArticle.absorptionTip.isNotBlank())
        assertTrue(day1.dailyTipArticle.type != day2.dailyTipArticle.type)
    }
}
