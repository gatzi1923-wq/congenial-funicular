package com.nutrilearn.app

import com.nutrilearn.app.data.local.seed.FoodFactCatalog
import com.nutrilearn.app.data.remote.gemini.FoodFactDeepDiveRepository
import com.nutrilearn.app.domain.calculator.GentleNudgeTemplate
import com.nutrilearn.app.domain.calculator.HabitStreakCalculator
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.NutrientType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HabitStreakAndV2Test {

    @Test
    fun streakFreezeProtectsSingleSkippedDayPerRollingWeek() {
        val today = 20500L
        // Tracked today, yesterday, skipped day-2, tracked day-3 and day-4 -> 4 active tracked days bridged by 1 freeze
        val tracked = setOf(today, today - 1, today - 3, today - 4)
        val summary = HabitStreakCalculator.calculateStreak(
            trackedEpochDays = tracked,
            todayEpochDay = today,
            freezesPerRollingWeek = 1
        )
        assertEquals(4, summary.streakDays)
        assertEquals(setOf(today - 2), summary.frozenEpochDays)
        assertEquals(1, summary.freezesUsedThisWeek)
        assertEquals(0, summary.freezesRemainingThisWeek)
    }

    @Test
    fun twoSkipsWithinSameRollingWeekBreakStreak() {
        val today = 20500L
        // Skipped day-1 AND day-3 (both within 7 days) -> second skip breaks the streak
        val tracked = setOf(today, today - 2, today - 4, today - 5)
        val summary = HabitStreakCalculator.calculateStreak(
            trackedEpochDays = tracked,
            todayEpochDay = today,
            freezesPerRollingWeek = 1
        )
        assertEquals(2, summary.streakDays)
        assertEquals(setOf(today - 1), summary.frozenEpochDays)
    }

    @Test
    fun twoConsecutiveSkippedDaysAlwaysBreakStreak() {
        val today = 20500L
        val tracked = setOf(today, today - 3, today - 4)
        val summary = HabitStreakCalculator.calculateStreak(
            trackedEpochDays = tracked,
            todayEpochDay = today,
            freezesPerRollingWeek = 1
        )
        assertEquals(1, summary.streakDays)
        assertTrue(summary.frozenEpochDays.isEmpty())
    }

    @Test
    fun sevenDayStreakMarksMilestoneAndUnloggedTodayKeepsGracePeriod() {
        val today = 20500L
        val tracked = (1L..7L).map { today - it }.toSet()
        val summary = HabitStreakCalculator.calculateStreak(
            trackedEpochDays = tracked,
            todayEpochDay = today,
            freezesPerRollingWeek = 1
        )
        assertEquals(7, summary.streakDays)
        assertTrue(summary.isMilestone)
        assertFalse(today in summary.frozenEpochDays)
    }

    @Test
    fun dailyFocusSelectsTwoNutrientsAndGentleNudgeFormatsCleanly() {
        val emptySummary = NutritionCalculator.aggregateDay(20500L, emptyList(), DailyTargets())
        val focus = HabitStreakCalculator.selectDailyFocusNutrients(emptySummary, emptyList(), count = 2)
        assertEquals(2, focus.size)

        val de = GentleNudgeTemplate.buildEveningReminder(
            listOf(NutrientType.VITAMIN_D, NutrientType.MAGNESIUM),
            AppLanguage.GERMAN
        )
        assertEquals("Nur noch Vitamin D & Magnesium offen — 1 Tipp für heute Abend", de)

        val en = GentleNudgeTemplate.buildEveningReminder(
            listOf(NutrientType.VITAMIN_C, NutrientType.IRON),
            AppLanguage.ENGLISH
        )
        assertEquals("Just Vitamin C & Iron left — 1 quick tip for tonight", en)
    }

    @Test
    fun contextualGeminiDeepDivePromptIncludesAngleAndTodaysMeals() {
        val fact = FoodFactCatalog.factForEpochDay(0, AppLanguage.GERMAN)
        val prompt = FoodFactDeepDiveRepository.buildUserPrompt(
            fact = fact,
            language = AppLanguage.GERMAN,
            customAngle = "Mit meinem Menü kombinieren",
            todayMealsContext = "Haferflocken, Linsensuppe"
        )
        assertTrue(prompt.contains("Mit meinem Menü kombinieren"))
        assertTrue(prompt.contains("Haferflocken, Linsensuppe"))
        assertTrue(prompt.contains("German (Deutsch)"))
    }
}
