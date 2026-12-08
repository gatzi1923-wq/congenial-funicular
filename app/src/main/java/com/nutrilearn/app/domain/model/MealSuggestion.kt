package com.nutrilearn.app.domain.model

data class SuggestedMealIngredient(
    val food: FoodItem,
    val grams: Double,
    val nutrients: NutrientProfile
)

data class NutrientGapCoverage(
    val type: NutrientType,
    val addedAmount: Double,
    val percentOfRdaAdded: Int
)

data class CompleteMealSuggestion(
    val id: String,
    val title: String,
    val subtitle: String,
    val suggestedSlot: MealSlot,
    val ingredients: List<SuggestedMealIngredient>,
    val totalNutrients: NutrientProfile,
    val coveredMissingNutrients: List<NutrientGapCoverage>,
    val avoidedHighNutrientsRespected: List<NutrientType>,
    val maxAvoidedRdaPercentAdded: Int,
    val absorptionSynergyNote: String,
    val score: Double,
    val isAiGenerated: Boolean = false,
    val prepTip: String? = null
)

data class MealSuggestionResult(
    val missingNutrients: List<NutrientType>,
    val avoidedHighNutrients: List<NutrientType>,
    val suggestions: List<CompleteMealSuggestion>
)
