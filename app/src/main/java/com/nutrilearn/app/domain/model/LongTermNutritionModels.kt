package com.nutrilearn.app.domain.model

enum class TrendWindow(val days: Int, val label: String) {
    DAYS_7(7, "7 Days"),
    DAYS_14(14, "14 Days"),
    DAYS_30(30, "30 Days")
}

enum class NutrientStorageProfile(
    val label: String,
    val dailyCreditCapPercent: Double,
    val shortNote: String
) {
    DAILY_WATER_SOLUBLE(
        label = "Daily-Need (Water-Soluble / Electrolyte)",
        dailyCreditCapPercent = 150.0,
        shortNote = "Limited body storage; excess is cleared rapidly, so consistent daily intake matters most."
    ),
    MEDIUM_RESERVE(
        label = "Moderate Body Reserves",
        dailyCreditCapPercent = 225.0,
        shortNote = "Short-to-medium reserves buffer single low days, but 1–3 weeks of shortfall steadily drains pools."
    ),
    LONG_TERM_STORED(
        label = "Long-Term Stored (Liver / Tissue)",
        dailyCreditCapPercent = 300.0,
        shortNote = "Weekly nutrient-rich meals buffer daily dips, but multi-week deficits silently deplete stores."
    )
}

enum class DeficiencyRiskLevel(val label: String, val severityRank: Int) {
    HIGH_RISK("High Deficit Risk", 0),
    PERSISTENT_DEFICIT("Persistent Deficit", 1),
    WATCH("Watch", 2),
    HEALTHY("Healthy Trend", 3),
    INSUFFICIENT_DATA("Collecting Baseline", 4)
}

data class DailyNutrientPoint(
    val epochDay: Long,
    val consumed: Double,
    val percentOfRda: Float,
    val status: NutrientStatus,
    val isQualifiedDay: Boolean
)

data class NutrientTrendReport(
    val type: NutrientType,
    val storageProfile: NutrientStorageProfile,
    val riskLevel: DeficiencyRiskLevel,
    val adjustedAveragePercent: Float,
    val rawAveragePercent: Float,
    val averageConsumed: Double,
    val targetRda: Double,
    val lowDaysCount: Int,
    val qualifiedDaysCount: Int,
    val currentLowStreak: Int,
    val dailyPoints: List<DailyNutrientPoint>,
    val summaryReason: String,
    val contextNote: String? = null
) {
    val isChronicShortfall: Boolean
        get() = riskLevel == DeficiencyRiskLevel.HIGH_RISK ||
            riskLevel == DeficiencyRiskLevel.PERSISTENT_DEFICIT
}

data class LongTermNutritionReport(
    val window: TrendWindow,
    val startEpochDay: Long,
    val endEpochDay: Long,
    val qualifiedDaysCount: Int,
    val skippedIncompleteDays: Int,
    val minRequiredDays: Int,
    val hasBaseline: Boolean,
    val nutrientReports: List<NutrientTrendReport>
) {
    val highRiskNutrients: List<NutrientTrendReport>
        get() = nutrientReports.filter { it.riskLevel == DeficiencyRiskLevel.HIGH_RISK }

    val persistentDeficitNutrients: List<NutrientTrendReport>
        get() = nutrientReports.filter { it.riskLevel == DeficiencyRiskLevel.PERSISTENT_DEFICIT }

    val chronicShortfallTypes: Set<NutrientType>
        get() = nutrientReports.filter { it.isChronicShortfall }.map { it.type }.toSet()

    val watchCount: Int
        get() = nutrientReports.count { it.riskLevel == DeficiencyRiskLevel.WATCH }

    val healthyCount: Int
        get() = nutrientReports.count { it.riskLevel == DeficiencyRiskLevel.HEALTHY }

    fun reportFor(type: NutrientType): NutrientTrendReport? =
        nutrientReports.firstOrNull { it.type == type }
}
