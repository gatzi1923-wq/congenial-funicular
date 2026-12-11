package com.nutrilearn.app.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max

enum class HealthConnectAvailability {
    AVAILABLE,
    PROVIDER_UPDATE_REQUIRED,
    NOT_SUPPORTED
}

data class HealthConnectConnectionState(
    val availability: HealthConnectAvailability = HealthConnectAvailability.NOT_SUPPORTED,
    val hasReadCaloriesPermission: Boolean = false,
    val hasReadActiveCaloriesPermission: Boolean = false,
    val hasReadStepsPermission: Boolean = false,
    val hasReadExercisePermission: Boolean = false,
    val hasWriteNutritionPermission: Boolean = false,
    val isSyncing: Boolean = false,
    val lastSyncedAtMillis: Long? = null,
    val errorMessage: String? = null
) {
    val hasAnyReadPermission: Boolean
        get() = hasReadCaloriesPermission ||
            hasReadActiveCaloriesPermission ||
            hasReadStepsPermission ||
            hasReadExercisePermission

    val isConnected: Boolean
        get() = availability == HealthConnectAvailability.AVAILABLE &&
            (hasAnyReadPermission || hasWriteNutritionPermission)

    val isFullyConnected: Boolean
        get() = availability == HealthConnectAvailability.AVAILABLE &&
            hasReadCaloriesPermission &&
            hasReadActiveCaloriesPermission &&
            hasReadStepsPermission &&
            hasReadExercisePermission &&
            hasWriteNutritionPermission
}

data class DailyHealthActivity(
    val epochDay: Long,
    val totalCaloriesBurnedKcal: Double? = null,
    val activeCaloriesBurnedKcal: Double? = null,
    val steps: Long? = null,
    val exerciseMinutes: Long? = null
) {
    val hasAnyData: Boolean
        get() = (totalCaloriesBurnedKcal != null && totalCaloriesBurnedKcal > 0.0) ||
            (activeCaloriesBurnedKcal != null && activeCaloriesBurnedKcal > 0.0) ||
            (steps != null && steps > 0L) ||
            (exerciseMinutes != null && exerciseMinutes > 0L)
}

enum class EnergyBalanceTone {
    ON_TRACK,
    SLIGHT_DRIFT,
    OFF_TARGET
}

data class DailyEnergyBalance(
    val eatenKcal: Double,
    val burnedKcal: Double?,
    val activeBurnKcal: Double?,
    val isTotalBurn: Boolean,
    val netBalanceKcal: Double?,
    val tone: EnergyBalanceTone
)

object HealthBalanceCalculator {
    /**
     * Computes clean comparison between logged intake and Health Connect burned calories.
     * - Prefers TotalCaloriesBurned when available (and >= ActiveCaloriesBurned) so resting BMR + movement are included.
     * - Falls back cleanly to ActiveCaloriesBurned (clearly marked isTotalBurn = false) when trackers like Mi Fitness
     *   report active workout calories only, avoiding misleading double-counting.
     */
    fun computeBalance(
        eatenKcal: Double,
        activity: DailyHealthActivity?,
        goal: NutritionGoal
    ): DailyEnergyBalance {
        val totalBurn = activity?.totalCaloriesBurnedKcal?.takeIf { it > 0.0 }
        val activeBurn = activity?.activeCaloriesBurnedKcal?.takeIf { it > 0.0 }

        val effectiveTotal = when {
            totalBurn != null && activeBurn != null -> max(totalBurn, activeBurn)
            totalBurn != null -> totalBurn
            else -> null
        }

        val burned = effectiveTotal ?: activeBurn
        val isTotal = effectiveTotal != null
        val net = burned?.let { eatenKcal - it }

        val tone = if (net == null || !isTotal) {
            EnergyBalanceTone.ON_TRACK
        } else {
            when (goal) {
                NutritionGoal.LOSE -> when {
                    net in -750.0..-100.0 -> EnergyBalanceTone.ON_TRACK
                    net in -100.0..150.0 || net < -750.0 -> EnergyBalanceTone.SLIGHT_DRIFT
                    else -> EnergyBalanceTone.OFF_TARGET
                }
                NutritionGoal.MAINTAIN -> when {
                    net in -250.0..250.0 -> EnergyBalanceTone.ON_TRACK
                    net in -500.0..500.0 -> EnergyBalanceTone.SLIGHT_DRIFT
                    else -> EnergyBalanceTone.OFF_TARGET
                }
                NutritionGoal.GAIN -> when {
                    net in 100.0..600.0 -> EnergyBalanceTone.ON_TRACK
                    net in -150.0..100.0 || net > 600.0 -> EnergyBalanceTone.SLIGHT_DRIFT
                    else -> EnergyBalanceTone.OFF_TARGET
                }
            }
        }

        return DailyEnergyBalance(
            eatenKcal = eatenKcal,
            burnedKcal = burned,
            activeBurnKcal = activeBurn,
            isTotalBurn = isTotal,
            netBalanceKcal = net,
            tone = tone
        )
    }

    /**
     * Optional dynamic calorie target adjustment (OFF by default — comparison-only).
     */
    fun effectiveCalorieTarget(
        baseTargetKcal: Double,
        activity: DailyHealthActivity?,
        addActiveBurnToTarget: Boolean
    ): Double {
        if (!addActiveBurnToTarget) return baseTargetKcal
        val active = activity?.activeCaloriesBurnedKcal?.takeIf { it > 0.0 } ?: 0.0
        return baseTargetKcal + active
    }

    fun healthConnectClientRecordId(entry: MealLogEntry): String =
        "nutrilearn_meal_${entry.epochDay}_${entry.loggedAtMillis}"

    /**
     * Computes the exact [start, end] query window for Health Connect aggregation.
     * - Past days: full 24h [00:00, next day 00:00).
     * - Today: [00:00, now] so Health Connect NEVER includes future projected BMR for the rest of the day!
     * - Future days: returns null (skip querying).
     */
    fun dayTimeWindow(
        epochDay: Long,
        now: Instant = Instant.now(),
        zone: ZoneId = ZoneId.systemDefault()
    ): Pair<Instant, Instant>? {
        val date = LocalDate.ofEpochDay(epochDay)
        val today = LocalDate.ofInstant(now, zone)
        if (date.isAfter(today)) return null

        val start = date.atStartOfDay(zone).toInstant()
        val fullEnd = date.plusDays(1).atStartOfDay(zone).toInstant()
        val end = if (date.isEqual(today)) {
            if (now.isAfter(start)) minOf(fullEnd, now) else start.plusSeconds(1)
        } else {
            fullEnd
        }
        return start to end
    }

    private val PREFERRED_CALORIE_ORIGINS = listOf(
        "com.google.android.apps.fitness", // Google Fit
        "com.sec.android.app.shealth", // Samsung Health
        "com.xiaomi.wearable", // Mi Fitness
        "com.mi.health", // Mi Health / Mi Fitness legacy
        "com.xiaomi.hm.health", // Zepp Life
        "com.huami.watch.hmwatchmanager", // Zepp
        "com.garmin.android.apps.connectmobile", // Garmin Connect
        "com.fitbit.FitbitMobile", // Fitbit
        "com.strava" // Strava
    )

    /**
     * Prevents multi-app double-counting when e.g. both Google Fit and Mi Fitness write
     * TotalCaloriesBurned (or ActiveCaloriesBurned) records into Health Connect.
     * Selects one authoritative origin instead of summing overlapping estimates.
     */
    fun selectAuthoritativeCalories(
        combinedKcal: Double?,
        perOriginKcal: Map<String, Double>
    ): Double? {
        val positive = perOriginKcal.filterValues { it > 0.0 }
        if (positive.isEmpty()) return combinedKcal
        if (positive.size == 1) return positive.values.first()

        for (pkg in PREFERRED_CALORIE_ORIGINS) {
            positive[pkg]?.let { return it }
        }
        return positive.entries.minByOrNull { it.key }?.value ?: combinedKcal
    }
}
