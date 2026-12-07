package com.nutrilearn.app.domain.model

enum class NutrientStatus(val label: String) {
    LOW("Low"),
    OPTIMAL("Optimal"),
    HIGH("High")
}

data class MicronutrientIntake(
    val type: NutrientType,
    val consumed: Double,
    val targetRda: Double,
    val percentOfRda: Float,
    val status: NutrientStatus
)

data class DailyNutritionSummary(
    val epochDay: Long,
    val totals: NutrientProfile,
    val targets: DailyTargets,
    val micronutrientStatuses: List<MicronutrientIntake>,
    val entries: List<MealLogEntry>
) {
    fun statusFor(type: NutrientType): MicronutrientIntake? =
        micronutrientStatuses.firstOrNull { it.type == type }

    fun byCategory(category: NutrientCategory): List<MicronutrientIntake> =
        micronutrientStatuses.filter { it.type.category == category }
}
