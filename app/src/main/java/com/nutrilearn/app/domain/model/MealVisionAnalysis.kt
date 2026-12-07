package com.nutrilearn.app.domain.model

data class DetectedMealItem(
    val id: String,
    val name: String,
    val estimatedGrams: Double,
    val confidence: Float,
    val nutrientsPerEstimatedPortion: NutrientProfile,
    val editedGrams: Double = estimatedGrams,
    val included: Boolean = true
) {
    val currentNutrients: NutrientProfile
        get() {
            if (estimatedGrams <= 0.0) return nutrientsPerEstimatedPortion
            return nutrientsPerEstimatedPortion.scale(editedGrams / estimatedGrams)
        }
}

data class MealVisionAnalysis(
    val mealTitle: String,
    val items: List<DetectedMealItem>,
    val photoUri: String?,
    val isDemoResult: Boolean,
    val modelUsed: String
) {
    val totalSelectedNutrients: NutrientProfile
        get() = items
            .filter { it.included }
            .fold(NutrientProfile.EMPTY) { acc, item -> acc + item.currentNutrients }
}
