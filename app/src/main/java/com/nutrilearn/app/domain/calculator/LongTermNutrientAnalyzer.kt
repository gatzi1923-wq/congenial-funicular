package com.nutrilearn.app.domain.calculator

import com.nutrilearn.app.domain.model.DailyNutrientPoint
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.DeficiencyRiskLevel
import com.nutrilearn.app.domain.model.LongTermNutritionReport
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.domain.model.NutrientStorageProfile
import com.nutrilearn.app.domain.model.NutrientTrendReport
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.TrendWindow
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Analyzes multi-day micronutrient intake patterns over 7, 14, or 30 days to identify
 * sustained dietary shortfalls that could lead to unhealthy nutrient depletion.
 *
 * Key safeguards against false alarms:
 * 1. Qualified-day filter: ignores unlogged/incomplete days (< 40% kcal target or < 600 kcal).
 * 2. Baseline gate: requires >= 5 qualified days before raising Persistent Deficit / High Risk alerts.
 * 3. Storage-aware daily credit cap: prevents a single mega-dose of a water-soluble vitamin from
 *    masking 6 zero-intake days, while allowing weekly servings of stored nutrients (Vit A/D/B12) to buffer.
 */
object LongTermNutrientAnalyzer {

    const val MIN_BASELINE_TRACKED_DAYS = 5
    private const val MIN_QUALIFIED_KCAL_FLOOR = 600.0
    private const val MIN_QUALIFIED_KCAL_RATIO = 0.40
    private const val LOW_DAY_THRESHOLD_PCT = 70.0

    fun storageProfileFor(type: NutrientType): NutrientStorageProfile = when (type) {
        NutrientType.VITAMIN_B1,
        NutrientType.VITAMIN_B2,
        NutrientType.VITAMIN_B3,
        NutrientType.VITAMIN_B5,
        NutrientType.VITAMIN_B6,
        NutrientType.VITAMIN_B7,
        NutrientType.VITAMIN_B9,
        NutrientType.VITAMIN_C,
        NutrientType.POTASSIUM,
        NutrientType.MAGNESIUM -> NutrientStorageProfile.DAILY_WATER_SOLUBLE

        NutrientType.VITAMIN_A,
        NutrientType.VITAMIN_D,
        NutrientType.VITAMIN_B12 -> NutrientStorageProfile.LONG_TERM_STORED

        NutrientType.VITAMIN_E,
        NutrientType.VITAMIN_K,
        NutrientType.CALCIUM,
        NutrientType.PHOSPHORUS,
        NutrientType.SODIUM,
        NutrientType.IRON,
        NutrientType.ZINC,
        NutrientType.IODINE,
        NutrientType.SELENIUM,
        NutrientType.COPPER,
        NutrientType.MANGANESE -> NutrientStorageProfile.MEDIUM_RESERVE
    }

    private fun contextNoteFor(type: NutrientType): String? = when (type) {
        NutrientType.VITAMIN_D ->
            "Dietary pattern note: Sunlight exposure synthesizes Vitamin D in skin; blood 25(OH)D testing is the only way to confirm true clinical status."
        NutrientType.SODIUM ->
            "Logging note: Pinches of cooking or table salt are frequently unlogged; low readings only reflect a true shortfall if you also avoid added salt."
        NutrientType.VITAMIN_B12 ->
            "Reserve note: Liver B12 stores can last months to years, so chronic low dietary intake causes silent depletion well before symptoms appear."
        else -> null
    }

    fun analyze(
        window: TrendWindow,
        endEpochDay: Long,
        entries: List<MealLogEntry>,
        targets: DailyTargets
    ): LongTermNutritionReport {
        val startEpochDay = endEpochDay - (window.days - 1)
        val entriesByDay = entries
            .filter { it.epochDay in startEpochDay..endEpochDay }
            .groupBy { it.epochDay }

        val minKcalForQualifiedDay = max(
            MIN_QUALIFIED_KCAL_FLOOR,
            targets.kcal * MIN_QUALIFIED_KCAL_RATIO
        )

        val dayTotals: Map<Long, NutrientProfile> = (startEpochDay..endEpochDay).associateWith { day ->
            val dayEntries = entriesByDay[day].orEmpty()
            dayEntries.fold(NutrientProfile.EMPTY) { acc, entry -> acc + entry.nutrients }
        }

        val qualifiedDays = (startEpochDay..endEpochDay).filter { day ->
            val kcal = dayTotals[day]?.kcal ?: 0.0
            kcal >= minKcalForQualifiedDay
        }
        val qualifiedDaySet = qualifiedDays.toSet()
        val skippedIncompleteDays = window.days - qualifiedDays.size
        val hasBaseline = qualifiedDays.size >= MIN_BASELINE_TRACKED_DAYS

        val reports = NutrientType.entries.map { type ->
            val rda = targets.rdaFor(type).coerceAtLeast(0.001)
            val storage = storageProfileFor(type)

            val dailyPoints = (startEpochDay..endEpochDay).map { day ->
                val consumed = dayTotals[day]?.amountOf(type) ?: 0.0
                val pct = ((consumed / rda) * 100.0).toFloat()
                val status = NutritionCalculator.classifyNutrientStatus(type, consumed, rda)
                DailyNutrientPoint(
                    epochDay = day,
                    consumed = consumed,
                    percentOfRda = pct,
                    status = status,
                    isQualifiedDay = day in qualifiedDaySet
                )
            }

            val qualifiedPoints = dailyPoints.filter { it.isQualifiedDay }
            val qCount = qualifiedPoints.size

            val rawAvgPct = if (qCount > 0) {
                qualifiedPoints.map { it.percentOfRda.toDouble() }.average().toFloat()
            } else {
                0f
            }

            val adjustedAvgPct = if (qCount > 0) {
                qualifiedPoints.map { pt ->
                    min(pt.percentOfRda.toDouble(), storage.dailyCreditCapPercent)
                }.average().toFloat()
            } else {
                0f
            }

            val avgConsumed = if (qCount > 0) {
                qualifiedPoints.map { it.consumed }.average()
            } else {
                0.0
            }

            val lowDaysCount = qualifiedPoints.count { it.percentOfRda < LOW_DAY_THRESHOLD_PCT }
            val lowDayRatio = if (qCount > 0) lowDaysCount.toDouble() / qCount.toDouble() else 0.0

            // Current consecutive low streak across qualified tracked days (counting backwards)
            var lowStreak = 0
            for (pt in qualifiedPoints.asReversed()) {
                if (pt.percentOfRda < LOW_DAY_THRESHOLD_PCT) {
                    lowStreak++
                } else {
                    break
                }
            }

            val riskLevel = classifyRisk(
                type = type,
                hasBaseline = hasBaseline,
                qualifiedDays = qCount,
                adjustedAvgPct = adjustedAvgPct.toDouble(),
                lowDayRatio = lowDayRatio,
                storage = storage
            )

            val reason = buildSummaryReason(
                riskLevel = riskLevel,
                adjustedAvgPct = adjustedAvgPct.roundToInt(),
                lowDaysCount = lowDaysCount,
                qualifiedDays = qCount,
                lowStreak = lowStreak
            )

            NutrientTrendReport(
                type = type,
                storageProfile = storage,
                riskLevel = riskLevel,
                adjustedAveragePercent = adjustedAvgPct,
                rawAveragePercent = rawAvgPct,
                averageConsumed = avgConsumed,
                targetRda = rda,
                lowDaysCount = lowDaysCount,
                qualifiedDaysCount = qCount,
                currentLowStreak = lowStreak,
                dailyPoints = dailyPoints,
                summaryReason = reason,
                contextNote = contextNoteFor(type)
            )
        }.sortedWith(
            compareBy<NutrientTrendReport> { it.riskLevel.severityRank }
                .thenBy { it.adjustedAveragePercent }
                .thenBy { it.type.ordinal }
        )

        return LongTermNutritionReport(
            window = window,
            startEpochDay = startEpochDay,
            endEpochDay = endEpochDay,
            qualifiedDaysCount = qualifiedDays.size,
            skippedIncompleteDays = skippedIncompleteDays,
            minRequiredDays = MIN_BASELINE_TRACKED_DAYS,
            hasBaseline = hasBaseline,
            nutrientReports = reports
        )
    }

    private fun classifyRisk(
        type: NutrientType,
        hasBaseline: Boolean,
        qualifiedDays: Int,
        adjustedAvgPct: Double,
        lowDayRatio: Double,
        storage: NutrientStorageProfile
    ): DeficiencyRiskLevel {
        if (!hasBaseline) return DeficiencyRiskLevel.INSUFFICIENT_DATA

        // Added cooking/table salt is frequently unlogged, so cap low-sodium alerts at WATCH
        // rather than raising false clinical red alarms.
        if (type == NutrientType.SODIUM) {
            return if (adjustedAvgPct < 65.0 && lowDayRatio >= 0.60) {
                DeficiencyRiskLevel.WATCH
            } else {
                DeficiencyRiskLevel.HEALTHY
            }
        }

        // Long-term liver-stored nutrients need slightly deeper/longer consistency before HIGH_RISK
        val highRiskAvgThreshold = when (storage) {
            NutrientStorageProfile.DAILY_WATER_SOLUBLE -> 48.0
            NutrientStorageProfile.MEDIUM_RESERVE -> 45.0
            NutrientStorageProfile.LONG_TERM_STORED -> if (qualifiedDays >= 12) 45.0 else 35.0
        }

        return when {
            (adjustedAvgPct < highRiskAvgThreshold && lowDayRatio >= 0.75) ||
                (qualifiedDays >= 14 && adjustedAvgPct < 50.0 && lowDayRatio >= 0.70) ->
                DeficiencyRiskLevel.HIGH_RISK

            adjustedAvgPct < 65.0 && lowDayRatio >= 0.60 ->
                DeficiencyRiskLevel.PERSISTENT_DEFICIT

            adjustedAvgPct < 85.0 || lowDayRatio >= 0.50 ->
                DeficiencyRiskLevel.WATCH

            else ->
                DeficiencyRiskLevel.HEALTHY
        }
    }

    private fun buildSummaryReason(
        riskLevel: DeficiencyRiskLevel,
        adjustedAvgPct: Int,
        lowDaysCount: Int,
        qualifiedDays: Int,
        lowStreak: Int
    ): String {
        if (riskLevel == DeficiencyRiskLevel.INSUFFICIENT_DATA) {
            return "Log at least $MIN_BASELINE_TRACKED_DAYS full days to unlock chronic shortfall detection ($qualifiedDays/$MIN_BASELINE_TRACKED_DAYS so far)."
        }
        val streakSuffix = if (lowStreak >= 3) " • $lowStreak-day low streak" else ""
        return when (riskLevel) {
            DeficiencyRiskLevel.HIGH_RISK ->
                "Averaging $adjustedAvgPct% RDA — low on $lowDaysCount of $qualifiedDays tracked days$streakSuffix"
            DeficiencyRiskLevel.PERSISTENT_DEFICIT ->
                "Consistent gap ($adjustedAvgPct% avg) — below target on $lowDaysCount/$qualifiedDays days$streakSuffix"
            DeficiencyRiskLevel.WATCH ->
                "Borderline ($adjustedAvgPct% avg) — low on $lowDaysCount/$qualifiedDays tracked days"
            DeficiencyRiskLevel.HEALTHY ->
                "Consistently adequate ($adjustedAvgPct% avg across $qualifiedDays tracked days)"
            DeficiencyRiskLevel.INSUFFICIENT_DATA -> ""
        }
    }
}
