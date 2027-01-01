package com.nutrilearn.app.ui.widget

import com.nutrilearn.app.data.local.seed.FoodFactCatalog
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.DailyNutritionSummary
import com.nutrilearn.app.domain.model.FoodFact
import com.nutrilearn.app.domain.model.MicronutrientIntake
import com.nutrilearn.app.domain.model.NutrientArticle
import com.nutrilearn.app.domain.model.NutrientProgress
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.domain.model.NutrientType
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

data class WidgetDashboardSnapshot(
    val epochDay: Long,
    val consumedKcal: Int,
    val targetKcal: Int,
    val remainingKcal: Int,
    val calorieProgress: Float,
    val proteinG: Int,
    val targetProteinG: Int,
    val proteinProgress: Float,
    val carbsG: Int,
    val targetCarbsG: Int,
    val carbsProgress: Float,
    val fatG: Int,
    val targetFatG: Int,
    val fatProgress: Float,
    val optimalCount: Int,
    val lowCount: Int,
    val highCount: Int,
    val totalMicronutrients: Int,
    val topMissingMicros: List<MicronutrientIntake>,
    val highShieldMicros: List<NutrientType>,
    val spotlightMicros: List<MicronutrientIntake>,
    val dailyTipArticle: NutrientArticle,
    val dailyTipIntake: MicronutrientIntake?,
    val dailyFoodFact: FoodFact,
    val masteredCount: Int,
    val mealsLoggedCount: Int,
    val language: AppLanguage = AppLanguage.ENGLISH
)

object WidgetSnapshotBuilder {
    val DEFAULT_SPOTLIGHT_NUTRIENTS: List<NutrientType> = listOf(
        NutrientType.VITAMIN_D,
        NutrientType.MAGNESIUM,
        NutrientType.IRON
    )

    fun build(
        summary: DailyNutritionSummary,
        progressMap: Map<NutrientType, NutrientProgress>,
        articles: List<NutrientArticle>,
        epochDay: Long = summary.epochDay,
        language: AppLanguage = AppLanguage.ENGLISH
    ): WidgetDashboardSnapshot {
        val consumedKcal = summary.totals.kcal.roundToInt()
        val targetKcal = max(1, summary.targets.kcal.roundToInt())
        val remainingKcal = targetKcal - consumedKcal

        val proteinG = summary.totals.proteinG.roundToInt()
        val targetProteinG = max(1, summary.targets.proteinG.roundToInt())

        val carbsG = summary.totals.carbsG.roundToInt()
        val targetCarbsG = max(1, summary.targets.carbsG.roundToInt())

        val fatG = summary.totals.fatG.roundToInt()
        val targetFatG = max(1, summary.targets.fatG.roundToInt())

        val optimalCount = summary.micronutrientStatuses.count { it.status == NutrientStatus.OPTIMAL }
        val lowCount = summary.micronutrientStatuses.count { it.status == NutrientStatus.LOW }
        val highCount = summary.micronutrientStatuses.count { it.status == NutrientStatus.HIGH }

        val lowSorted = summary.micronutrientStatuses
            .filter { it.status == NutrientStatus.LOW }
            .sortedWith(compareBy<MicronutrientIntake> { it.percentOfRda }.thenBy { it.type.ordinal })

        val highShield = summary.micronutrientStatuses
            .filter { intake ->
                intake.status == NutrientStatus.HIGH ||
                    (intake.type.upperLimit != null && intake.consumed >= intake.type.upperLimit * 0.80)
            }
            .map { it.type }

        val spotlight = DEFAULT_SPOTLIGHT_NUTRIENTS.mapNotNull { summary.statusFor(it) }

        val articleByType = articles.associateBy { it.type }
        val lowTypes = lowSorted.map { it.type }
        val lowAndUnmastered = lowTypes.filter { progressMap[it]?.isMastered != true }
        val allUnmastered = articles.map { it.type }.filter { progressMap[it]?.isMastered != true }

        val tipCandidates = when {
            lowAndUnmastered.isNotEmpty() -> lowAndUnmastered
            lowTypes.isNotEmpty() -> lowTypes
            allUnmastered.isNotEmpty() -> allUnmastered
            else -> articles.map { it.type }
        }

        val dayIndex = if (tipCandidates.isNotEmpty()) {
            (abs(epochDay) % tipCandidates.size).toInt()
        } else {
            0
        }
        val selectedTipType = tipCandidates.getOrNull(dayIndex) ?: NutrientType.VITAMIN_C
        val dailyTipArticle = articleByType[selectedTipType] ?: articles.first()
        val dailyTipIntake = summary.statusFor(dailyTipArticle.type)
        val dailyFoodFact = FoodFactCatalog.factForEpochDay(epochDay, language)
        val masteredCount = progressMap.values.count { it.isMastered }

        return WidgetDashboardSnapshot(
            epochDay = epochDay,
            consumedKcal = consumedKcal,
            targetKcal = targetKcal,
            remainingKcal = remainingKcal,
            calorieProgress = (consumedKcal.toFloat() / targetKcal.toFloat()).coerceIn(0f, 1f),
            proteinG = proteinG,
            targetProteinG = targetProteinG,
            proteinProgress = (proteinG.toFloat() / targetProteinG.toFloat()).coerceIn(0f, 1f),
            carbsG = carbsG,
            targetCarbsG = targetCarbsG,
            carbsProgress = (carbsG.toFloat() / targetCarbsG.toFloat()).coerceIn(0f, 1f),
            fatG = fatG,
            targetFatG = targetFatG,
            fatProgress = (fatG.toFloat() / targetFatG.toFloat()).coerceIn(0f, 1f),
            optimalCount = optimalCount,
            lowCount = lowCount,
            highCount = highCount,
            totalMicronutrients = summary.micronutrientStatuses.size,
            topMissingMicros = lowSorted.take(4),
            highShieldMicros = highShield,
            spotlightMicros = spotlight,
            dailyTipArticle = dailyTipArticle,
            dailyTipIntake = dailyTipIntake,
            dailyFoodFact = dailyFoodFact,
            masteredCount = masteredCount,
            mealsLoggedCount = summary.entries.size,
            language = language
        )
    }
}
