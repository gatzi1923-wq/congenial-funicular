package com.nutrilearn.app.domain.calculator

import com.nutrilearn.app.domain.model.BiologicalSex
import com.nutrilearn.app.domain.model.DailyNutritionSummary
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.MicronutrientIntake
import com.nutrilearn.app.domain.model.NutrientContributor
import com.nutrilearn.app.domain.model.NutrientContributorSlice
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.UserProfile
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

data class CustomMixCalculation(
    val totalVolumeMl: Double,
    val baseIngredientGrams: Double,
    val waterMl: Double,
    val addedSaltGrams: Double,
    val nutrients: NutrientProfile,
    val summaryLabel: String
)

object NutritionCalculator {
    private const val SODIUM_MG_PER_GRAM_TABLE_SALT = 387.6

    fun scalePer100(per100: NutrientProfile, gramsOrMl: Double): NutrientProfile {
        if (gramsOrMl <= 0.0) return NutrientProfile.EMPTY
        return per100.scale(gramsOrMl / 100.0)
    }

    /**
     * Proportionally rescales an existing logged meal entry when the user edits its gram/ml amount,
     * meal slot, or display name. Works uniformly for database foods, scanned barcodes, custom mixes,
     * and AI Meal Vision entries.
     */
    fun rescaleMealEntry(
        entry: MealLogEntry,
        newGramsOrMl: Double,
        newMealSlot: MealSlot = entry.mealSlot,
        newFoodName: String = entry.foodName
    ): MealLogEntry {
        val clampedAmount = max(0.0, newGramsOrMl)
        val rescaledNutrients = when {
            clampedAmount <= 0.0 -> NutrientProfile.EMPTY
            entry.gramsOrMl > 0.0 -> entry.nutrients.scale(clampedAmount / entry.gramsOrMl)
            else -> entry.nutrients
        }
        return entry.copy(
            gramsOrMl = clampedAmount,
            mealSlot = newMealSlot,
            foodName = newFoodName.trim().ifBlank { entry.foodName },
            nutrients = rescaledNutrients
        )
    }

    /**
     * Custom Mix / Dilution helper:
     * Example: 1000 ml drink with 60% Whole Milk Yogurt 3.5% and 4g salt ->
     * 600g yogurt + 400ml water + 4g salt (~1550 mg sodium).
     */
    fun calculateCustomMix(
        baseFood: FoodItem,
        totalVolumeMl: Double,
        baseRatioPercent: Double,
        addedSaltGrams: Double = 0.0
    ): CustomMixCalculation {
        val clampedTotal = max(0.0, totalVolumeMl)
        val clampedRatio = baseRatioPercent.coerceIn(0.0, 100.0)
        val clampedSalt = max(0.0, addedSaltGrams)

        val baseGrams = clampedTotal * (clampedRatio / 100.0)
        val waterMl = clampedTotal - baseGrams
        val baseNutrients = scalePer100(baseFood.nutrientsPer100, baseGrams)
        val finalNutrients = if (clampedSalt > 0.0) {
            baseNutrients.withAddedMicro(
                NutrientType.SODIUM,
                clampedSalt * SODIUM_MG_PER_GRAM_TABLE_SALT
            )
        } else {
            baseNutrients
        }

        val saltPart = if (clampedSalt > 0.0) " + ${formatCompact(clampedSalt)}g salt" else ""
        val summary = "${formatCompact(clampedTotal)} ml mix (${clampedRatio.roundToInt()}% ${baseFood.name}: " +
            "${formatCompact(baseGrams)}${baseFood.per100Unit} + ${formatCompact(waterMl)} ml water$saltPart)"

        return CustomMixCalculation(
            totalVolumeMl = clampedTotal,
            baseIngredientGrams = baseGrams,
            waterMl = waterMl,
            addedSaltGrams = clampedSalt,
            nutrients = finalNutrients,
            summaryLabel = summary
        )
    }

    fun calculateDailyTargets(profile: UserProfile): DailyTargets {
        // Mifflin-St Jeor equation
        val baseBmr = (10.0 * profile.weightKg) + (6.25 * profile.heightCm) - (5.0 * profile.age)
        val bmr = when (profile.biologicalSex) {
            BiologicalSex.MALE -> baseBmr + 5.0
            BiologicalSex.FEMALE -> baseBmr - 161.0
        }
        val tdee = bmr * profile.activityLevel.multiplier
        val targetKcal = max(1200.0, (tdee + profile.goal.calorieDelta).roundToInt().toDouble())

        // Evidence-based balanced athletic macro split:
        // Protein: ~1.8 g/kg (clamped 20%-35% of calories), Fat: 28% of calories, Carbs: remainder
        val rawProteinG = (profile.weightKg * 1.8).coerceIn(
            (targetKcal * 0.20) / 4.0,
            (targetKcal * 0.35) / 4.0
        )
        val proteinG = rawProteinG.roundToInt().toDouble()
        val fatG = ((targetKcal * 0.28) / 9.0).roundToInt().toDouble()
        val remainingKcal = max(0.0, targetKcal - (proteinG * 4.0) - (fatG * 9.0))
        val carbsG = (remainingKcal / 4.0).roundToInt().toDouble()
        val fiberG = ((targetKcal / 1000.0) * 14.0).roundToInt().toDouble()

        val rdas = NutrientType.entries.associateWith { nutrient ->
            when (profile.biologicalSex) {
                BiologicalSex.MALE -> nutrient.defaultMaleRda
                BiologicalSex.FEMALE -> nutrient.defaultFemaleRda
            }
        }

        return DailyTargets(
            kcal = targetKcal,
            proteinG = proteinG,
            carbsG = carbsG,
            fatG = fatG,
            fiberG = fiberG,
            micronutrientRdas = rdas
        )
    }

    fun classifyNutrientStatus(
        type: NutrientType,
        consumed: Double,
        targetRda: Double
    ): NutrientStatus {
        if (targetRda <= 0.0) return NutrientStatus.OPTIMAL
        val ratio = consumed / targetRda
        val upperLimit = type.upperLimit

        return when {
            upperLimit != null && consumed > upperLimit -> NutrientStatus.HIGH
            type == NutrientType.SODIUM && consumed > 2300.0 -> NutrientStatus.HIGH
            ratio < 0.70 -> NutrientStatus.LOW
            upperLimit != null && ratio > 1.80 && consumed > upperLimit * 0.85 -> NutrientStatus.HIGH
            else -> NutrientStatus.OPTIMAL
        }
    }

    fun aggregateDay(
        epochDay: Long,
        entries: List<MealLogEntry>,
        targets: DailyTargets
    ): DailyNutritionSummary {
        val totals = entries.fold(NutrientProfile.EMPTY) { acc, entry -> acc + entry.nutrients }
        val microStatuses = NutrientType.entries.map { type ->
            val consumed = totals.amountOf(type)
            val rda = targets.rdaFor(type)
            val pct = if (rda > 0.0) ((consumed / rda) * 100.0).toFloat() else 0f
            MicronutrientIntake(
                type = type,
                consumed = consumed,
                targetRda = rda,
                percentOfRda = pct,
                status = classifyNutrientStatus(type, consumed, rda)
            )
        }
        return DailyNutritionSummary(
            epochDay = epochDay,
            totals = totals,
            targets = targets,
            micronutrientStatuses = microStatuses,
            entries = entries
        )
    }

    /**
     * Computes which logged foods contributed to a specific micronutrient on a given day.
     * Merges same-day entries sharing the same food name, sorts descending by contribution,
     * and normalizes `shareOfIntakePercent` so all contributors sum to 100% of consumed intake.
     */
    fun computeNutrientContributors(
        type: NutrientType,
        entries: List<MealLogEntry>,
        targetRda: Double
    ): List<NutrientContributor> {
        val positiveEntries = entries.mapNotNull { entry ->
            val amt = entry.nutrients.amountOf(type)
            if (amt > 0.0) entry to amt else null
        }
        if (positiveEntries.isEmpty()) return emptyList()

        val grouped = positiveEntries.groupBy { (entry, _) -> entry.foodName.trim() }
        val totalConsumed = positiveEntries.sumOf { (_, amt) -> amt }
        if (totalConsumed <= 0.0) return emptyList()

        return grouped.entries.map { (name, items) ->
            val summedAmount = items.sumOf { (_, amt) -> amt }
            val summedGrams = items.sumOf { (entry, _) -> entry.gramsOrMl }
            val unit = items.first().first.unit
            val sharePct = ((summedAmount / totalConsumed) * 100.0).toFloat()
            val rdaPct = if (targetRda > 0.0) ((summedAmount / targetRda) * 100.0).toFloat() else 0f
            NutrientContributor(
                foodName = name,
                totalGramsOrMl = summedGrams,
                unit = unit,
                logCount = items.size,
                amount = summedAmount,
                shareOfIntakePercent = sharePct,
                percentOfRda = rdaPct
            )
        }.sortedByDescending { it.amount }
    }

    /**
     * Groups ranked contributors into clean 100% donut chart slices: up to `maxPrimarySlices`
     * individual foods plus an optional combined "Other" slice for remaining smaller contributors.
     */
    fun buildDonutSlices(
        contributors: List<NutrientContributor>,
        maxPrimarySlices: Int = 5
    ): List<NutrientContributorSlice> {
        if (contributors.isEmpty()) return emptyList()
        val limit = max(1, maxPrimarySlices)
        if (contributors.size <= limit) {
            return contributors.mapIndexed { idx, item ->
                NutrientContributorSlice(
                    foodName = item.foodName,
                    amount = item.amount,
                    sharePercent = item.shareOfIntakePercent,
                    percentOfRda = item.percentOfRda,
                    isOther = false,
                    otherCount = 0,
                    colorIndex = idx
                )
            }
        }

        val primary = contributors.take(limit).mapIndexed { idx, item ->
            NutrientContributorSlice(
                foodName = item.foodName,
                amount = item.amount,
                sharePercent = item.shareOfIntakePercent,
                percentOfRda = item.percentOfRda,
                isOther = false,
                otherCount = 0,
                colorIndex = idx
            )
        }
        val tail = contributors.drop(limit)
        val otherSlice = NutrientContributorSlice(
            foodName = null,
            amount = tail.sumOf { it.amount },
            sharePercent = tail.sumOf { it.shareOfIntakePercent.toDouble() }.toFloat(),
            percentOfRda = tail.sumOf { it.percentOfRda.toDouble() }.toFloat(),
            isOther = true,
            otherCount = tail.size,
            colorIndex = -1
        )
        return primary + otherSlice
    }

    private fun formatCompact(value: Double): String {
        return if (value % 1.0 == 0.0) value.roundToInt().toString()
        else String.format(Locale.US, "%.1f", value)
    }
}
