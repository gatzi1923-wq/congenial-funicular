package com.nutrilearn.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class NutrientProfile(
    val kcal: Double = 0.0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val fiberG: Double = 0.0,
    val micronutrients: Map<NutrientType, Double> = emptyMap(),
    val micronutrientNote: String? = null
) {
    fun amountOf(type: NutrientType): Double = micronutrients[type] ?: 0.0

    fun scale(factor: Double): NutrientProfile {
        if (factor <= 0.0) return EMPTY
        return NutrientProfile(
            kcal = kcal * factor,
            proteinG = proteinG * factor,
            carbsG = carbsG * factor,
            fatG = fatG * factor,
            fiberG = fiberG * factor,
            micronutrients = micronutrients.mapValues { (_, v) -> v * factor }
        )
    }

    operator fun plus(other: NutrientProfile): NutrientProfile {
        val merged = micronutrients.toMutableMap()
        other.micronutrients.forEach { (type, amount) ->
            merged[type] = (merged[type] ?: 0.0) + amount
        }
        return NutrientProfile(
            kcal = kcal + other.kcal,
            proteinG = proteinG + other.proteinG,
            carbsG = carbsG + other.carbsG,
            fatG = fatG + other.fatG,
            fiberG = fiberG + other.fiberG,
            micronutrients = merged
        )
    }

    fun withAddedMicro(type: NutrientType, delta: Double): NutrientProfile {
        val updated = micronutrients.toMutableMap()
        updated[type] = (updated[type] ?: 0.0) + delta
        return copy(micronutrients = updated)
    }

    companion object {
        val EMPTY = NutrientProfile()
    }
}
