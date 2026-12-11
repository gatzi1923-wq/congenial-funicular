package com.nutrilearn.app

import com.nutrilearn.app.domain.model.DailyHealthActivity
import com.nutrilearn.app.domain.model.EnergyBalanceTone
import com.nutrilearn.app.domain.model.HealthBalanceCalculator
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutritionGoal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class HealthConnectCalculatorTest {

    @Test
    fun computeBalance_prefersTotalBurnWithoutDoubleCountingAndEvaluatesGoalTone() {
        val activity = DailyHealthActivity(
            epochDay = 20100L,
            totalCaloriesBurnedKcal = 2400.0,
            activeCaloriesBurnedKcal = 550.0,
            steps = 9200L,
            exerciseMinutes = 45L
        )

        val loseBalance = HealthBalanceCalculator.computeBalance(
            eatenKcal = 1950.0,
            activity = activity,
            goal = NutritionGoal.LOSE
        )
        assertTrue(loseBalance.isTotalBurn)
        assertEquals(2400.0, loseBalance.burnedKcal ?: 0.0, 0.01)
        assertEquals(550.0, loseBalance.activeBurnKcal ?: 0.0, 0.01)
        assertEquals(-450.0, loseBalance.netBalanceKcal ?: 0.0, 0.01)
        assertEquals(EnergyBalanceTone.ON_TRACK, loseBalance.tone)

        val surplusOnLose = HealthBalanceCalculator.computeBalance(
            eatenKcal = 2750.0,
            activity = activity,
            goal = NutritionGoal.LOSE
        )
        assertEquals(350.0, surplusOnLose.netBalanceKcal ?: 0.0, 0.01)
        assertEquals(EnergyBalanceTone.OFF_TARGET, surplusOnLose.tone)

        val gainOnTrack = HealthBalanceCalculator.computeBalance(
            eatenKcal = 2700.0,
            activity = activity,
            goal = NutritionGoal.GAIN
        )
        assertEquals(300.0, gainOnTrack.netBalanceKcal ?: 0.0, 0.01)
        assertEquals(EnergyBalanceTone.ON_TRACK, gainOnTrack.tone)
    }

    @Test
    fun computeBalance_fallsBackCleanlyToActiveBurnOnlyWhenTotalIsUnavailable() {
        val miFitnessActiveOnly = DailyHealthActivity(
            epochDay = 20100L,
            totalCaloriesBurnedKcal = null,
            activeCaloriesBurnedKcal = 480.0,
            steps = 7400L
        )
        val balance = HealthBalanceCalculator.computeBalance(
            eatenKcal = 1800.0,
            activity = miFitnessActiveOnly,
            goal = NutritionGoal.MAINTAIN
        )
        assertFalse(balance.isTotalBurn)
        assertEquals(480.0, balance.burnedKcal ?: 0.0, 0.01)
        assertEquals(1320.0, balance.netBalanceKcal ?: 0.0, 0.01)
    }

    @Test
    fun effectiveCalorieTarget_keepsStaticByDefaultAndAddsActiveBurnOnlyWhenEnabled() {
        val activity = DailyHealthActivity(
            epochDay = 20100L,
            totalCaloriesBurnedKcal = 2300.0,
            activeCaloriesBurnedKcal = 420.0
        )
        assertEquals(
            2100.0,
            HealthBalanceCalculator.effectiveCalorieTarget(2100.0, activity, addActiveBurnToTarget = false),
            0.01
        )
        assertEquals(
            2520.0,
            HealthBalanceCalculator.effectiveCalorieTarget(2100.0, activity, addActiveBurnToTarget = true),
            0.01
        )

        val meal = MealLogEntry(
            id = 5L,
            epochDay = 20100L,
            loggedAtMillis = 1700000123456L,
            mealSlot = MealSlot.LUNCH,
            foodName = "Lentil Soup",
            gramsOrMl = 350.0,
            nutrients = NutrientProfile(kcal = 290.0)
        )
        assertEquals("nutrilearn_meal_20100_1700000123456", HealthBalanceCalculator.healthConnectClientRecordId(meal))
    }

    @Test
    fun dayTimeWindow_clampsTodayToNowAndUsesFullDayForPastDates() {
        val zone = ZoneId.of("Europe/Berlin")
        val nowAt0948 = ZonedDateTime.of(2026, 12, 11, 9, 48, 0, 0, zone).toInstant()
        val todayEpoch = LocalDate.of(2026, 12, 11).toEpochDay()
        val yesterdayEpoch = LocalDate.of(2026, 12, 10).toEpochDay()
        val tomorrowEpoch = LocalDate.of(2026, 12, 12).toEpochDay()

        val todayWindow = HealthBalanceCalculator.dayTimeWindow(todayEpoch, now = nowAt0948, zone = zone)
        assertNotNull(todayWindow)
        assertEquals(ZonedDateTime.of(2026, 12, 11, 0, 0, 0, 0, zone).toInstant(), todayWindow!!.first)
        assertEquals(nowAt0948, todayWindow.second)

        val yesterdayWindow = HealthBalanceCalculator.dayTimeWindow(yesterdayEpoch, now = nowAt0948, zone = zone)
        assertNotNull(yesterdayWindow)
        assertEquals(ZonedDateTime.of(2026, 12, 10, 0, 0, 0, 0, zone).toInstant(), yesterdayWindow!!.first)
        assertEquals(ZonedDateTime.of(2026, 12, 11, 0, 0, 0, 0, zone).toInstant(), yesterdayWindow.second)

        val tomorrowWindow = HealthBalanceCalculator.dayTimeWindow(tomorrowEpoch, now = nowAt0948, zone = zone)
        assertNull(tomorrowWindow)
    }

    @Test
    fun selectAuthoritativeCalories_preventsMultiAppDoubleCounting() {
        // Both Google Fit (905 kcal) and Mi Fitness (1037 kcal) wrote TotalCaloriesBurned -> combined was 1942!
        val deduplicated = HealthBalanceCalculator.selectAuthoritativeCalories(
            combinedKcal = 1942.0,
            perOriginKcal = mapOf(
                "com.xiaomi.wearable" to 1037.0,
                "com.google.android.apps.fitness" to 905.0
            )
        )
        assertEquals(905.0, deduplicated ?: 0.0, 0.01)

        // Single source (Mi Fitness only) passes through untouched
        val singleOrigin = HealthBalanceCalculator.selectAuthoritativeCalories(
            combinedKcal = 905.0,
            perOriginKcal = mapOf("com.xiaomi.wearable" to 905.0)
        )
        assertEquals(905.0, singleOrigin ?: 0.0, 0.01)
    }
}
