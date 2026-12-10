package com.nutrilearn.app.domain.model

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
}
