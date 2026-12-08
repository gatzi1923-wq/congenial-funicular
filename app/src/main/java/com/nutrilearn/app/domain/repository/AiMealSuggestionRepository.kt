package com.nutrilearn.app.domain.repository

import com.nutrilearn.app.domain.model.CompleteMealSuggestion
import com.nutrilearn.app.domain.model.DailyNutritionSummary
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientType

class MissingGeminiApiKeyException : IllegalStateException(
    "No Gemini API key configured. Add your free key from Google AI Studio in Profile."
)

interface AiMealSuggestionRepository {
    suspend fun generateSmartMeals(
        summary: DailyNutritionSummary,
        missingNutrients: List<NutrientType>,
        avoidedHighNutrients: List<NutrientType>,
        preferredSlot: MealSlot,
        userNote: String = "",
        chronicDeficitNutrients: List<NutrientType> = emptyList()
    ): Result<List<CompleteMealSuggestion>>
}
