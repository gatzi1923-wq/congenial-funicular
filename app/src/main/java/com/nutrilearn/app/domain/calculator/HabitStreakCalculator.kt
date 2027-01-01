package com.nutrilearn.app.domain.calculator

import com.nutrilearn.app.domain.i18n.localizedName
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.DailyNutritionSummary
import com.nutrilearn.app.domain.model.MicronutrientIntake
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.domain.model.NutrientTrendReport
import com.nutrilearn.app.domain.model.NutrientType

data class StreakSummary(
    val streakDays: Int = 0,
    val frozenEpochDays: Set<Long> = emptySet(),
    val freezesUsedThisWeek: Int = 0,
    val freezesRemainingThisWeek: Int = 1
) {
    val isMilestone: Boolean
        get() = streakDays > 0 && streakDays % 7 == 0
}

/**
 * Computes daily logging streak with forgiving Streak Freeze protection (1 free freeze token
 * per rolling 7-day window when a single day is skipped, aligned with Trends' pause tolerance).
 */
object HabitStreakCalculator {

    fun calculateStreak(
        trackedEpochDays: Set<Long>,
        todayEpochDay: Long,
        freezesPerRollingWeek: Int = 1
    ): StreakSummary {
        if (trackedEpochDays.isEmpty()) {
            return StreakSummary(
                streakDays = 0,
                frozenEpochDays = emptySet(),
                freezesUsedThisWeek = 0,
                freezesRemainingThisWeek = freezesPerRollingWeek
            )
        }

        val maxFreezes = freezesPerRollingWeek.coerceAtLeast(0)
        // Grace period for today: if today isn't logged yet, evaluate from yesterday so users
        // never see a broken streak at breakfast time.
        var cursor = if (todayEpochDay in trackedEpochDays) todayEpochDay else todayEpochDay - 1L
        if (cursor !in trackedEpochDays) {
            // If yesterday was skipped too, allow a single freeze ONLY if the day before yesterday was tracked.
            val dayBefore = cursor - 1L
            if (maxFreezes >= 1 && dayBefore in trackedEpochDays) {
                // Evaluate with yesterday treated as a frozen bridge
            } else {
                return StreakSummary(
                    streakDays = 0,
                    frozenEpochDays = emptySet(),
                    freezesUsedThisWeek = 0,
                    freezesRemainingThisWeek = maxFreezes
                )
            }
        }

        var streakCount = 0
        val frozenDays = mutableListOf<Long>()
        var consecutiveSkips = 0

        for (step in 0 until 365) {
            val day = cursor - step
            if (day in trackedEpochDays) {
                streakCount++
                consecutiveSkips = 0
            } else {
                consecutiveSkips++
                // Only single-day skips can be bridged; 2+ consecutive skipped days break the streak.
                if (consecutiveSkips > 1) break
                // Only consume a freeze if there is actually a tracked day immediately prior to bridge to.
                if ((day - 1L) !in trackedEpochDays) break

                val freezesInRolling7 = frozenDays.count { usedDay -> kotlin.math.abs(usedDay - day) < 7L }
                if (freezesInRolling7 < maxFreezes) {
                    frozenDays += day
                } else {
                    break
                }
            }
        }

        val usedInCurrentWeek = frozenDays.count { it > todayEpochDay - 7L && it <= todayEpochDay }
        return StreakSummary(
            streakDays = streakCount,
            frozenEpochDays = frozenDays.toSet(),
            freezesUsedThisWeek = usedInCurrentWeek,
            freezesRemainingThisWeek = (maxFreezes - usedInCurrentWeek).coerceAtLeast(0)
        )
    }

    /**
     * Picks the 2 daily focus micronutrients for the "Tages-Fokus" mini quest:
     * prioritizes the most chronic low gaps from Trends, then fills remaining slots with today's
     * lowest LOW micronutrients (preferring everyday achievable gaps).
     */
    fun selectDailyFocusNutrients(
        summary: DailyNutritionSummary,
        chronicShortfalls: List<NutrientTrendReport>,
        count: Int = 2
    ): List<MicronutrientIntake> {
        val picked = mutableListOf<MicronutrientIntake>()
        val seen = mutableSetOf<NutrientType>()

        for (trend in chronicShortfalls) {
            if (picked.size >= count) break
            val intake = summary.statusFor(trend.type) ?: continue
            if (seen.add(intake.type)) {
                picked += intake
            }
        }

        if (picked.size < count) {
            val remainingCandidates = summary.micronutrientStatuses
                .filter { it.type !in seen && it.status == NutrientStatus.LOW }
                .sortedWith(
                    compareByDescending<MicronutrientIntake> { it.percentOfRda > 0f }
                        .thenBy { it.percentOfRda }
                )
            for (candidate in remainingCandidates) {
                if (picked.size >= count) break
                if (seen.add(candidate.type)) {
                    picked += candidate
                }
            }
        }

        if (picked.size < count) {
            for (fallback in summary.micronutrientStatuses) {
                if (picked.size >= count) break
                if (seen.add(fallback.type)) picked += fallback
            }
        }

        return picked
    }
}

/**
 * Opt-in gentle evening reminder copy template (strictly OFF by default, never spams).
 */
object GentleNudgeTemplate {
    fun buildEveningReminder(
        focusNutrients: List<NutrientType>,
        language: AppLanguage
    ): String {
        val n1 = focusNutrients.getOrNull(0)?.localizedName(language)?.substringBefore(" (")
            ?: if (language == AppLanguage.GERMAN) "Vitamin C" else "Vitamin C"
        val n2 = focusNutrients.getOrNull(1)?.localizedName(language)?.substringBefore(" (")
            ?: if (language == AppLanguage.GERMAN) "Magnesium" else "Magnesium"
        return if (language == AppLanguage.GERMAN) {
            "Nur noch $n1 & $n2 offen — 1 Tipp für heute Abend"
        } else {
            "Just $n1 & $n2 left — 1 quick tip for tonight"
        }
    }
}
