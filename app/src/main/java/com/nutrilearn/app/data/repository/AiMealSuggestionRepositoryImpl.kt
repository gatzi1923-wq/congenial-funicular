package com.nutrilearn.app.data.repository

import com.nutrilearn.app.BuildConfig
import com.nutrilearn.app.data.remote.gemini.CreateInteractionRequest
import com.nutrilearn.app.data.remote.gemini.GeminiInteractionsApi
import com.nutrilearn.app.data.remote.gemini.GeminiMealSuggestionParser
import com.nutrilearn.app.data.remote.gemini.GeminiVisionParser
import com.nutrilearn.app.data.remote.gemini.InteractionContentBlock
import com.nutrilearn.app.data.remote.gemini.InteractionGenerationConfig
import com.nutrilearn.app.data.remote.gemini.InteractionStep
import com.nutrilearn.app.data.remote.gemini.TextResponseFormat
import com.nutrilearn.app.domain.model.CompleteMealSuggestion
import com.nutrilearn.app.domain.model.DailyNutritionSummary
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.repository.AiMealSuggestionRepository
import com.nutrilearn.app.domain.repository.MissingGeminiApiKeyException
import com.nutrilearn.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.first

class AiMealSuggestionRepositoryImpl(
    private val geminiApi: GeminiInteractionsApi,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val buildConfigApiKey: String = BuildConfig.GEMINI_API_KEY,
    private val modelName: String = BuildConfig.GEMINI_MODEL
) : AiMealSuggestionRepository {

    override suspend fun generateSmartMeals(
        summary: DailyNutritionSummary,
        missingNutrients: List<NutrientType>,
        avoidedHighNutrients: List<NutrientType>,
        preferredSlot: MealSlot,
        userNote: String,
        chronicDeficitNutrients: List<NutrientType>
    ): Result<List<CompleteMealSuggestion>> = runCatching {
        val profile = userPreferencesRepository.observeUserProfile().first()
        val effectiveKey = profile.geminiApiKey.trim().ifBlank { buildConfigApiKey.trim() }
        if (effectiveKey.isBlank()) {
            throw MissingGeminiApiKeyException()
        }

        val speedMode = profile.aiSpeedMode

        val prompt = GeminiMealSuggestionParser.buildUserPrompt(
            summary = summary,
            missingNutrients = missingNutrients,
            avoidedHighNutrients = avoidedHighNutrients,
            preferredSlot = preferredSlot,
            userNote = userNote,
            chronicDeficitNutrients = chronicDeficitNutrients,
            language = profile.language
        )

        val request = CreateInteractionRequest(
            model = speedMode.modelId,
            store = false,
            systemInstruction = GeminiMealSuggestionParser.SYSTEM_PROMPT,
            input = listOf(
                InteractionStep(
                    type = "user_input",
                    content = listOf(
                        InteractionContentBlock(type = "text", text = prompt)
                    )
                )
            ),
            generationConfig = InteractionGenerationConfig(
                thinkingLevel = speedMode.thinkingLevel
            ),
            responseFormat = TextResponseFormat(
                type = "text",
                mimeType = "application/json",
                schema = GeminiMealSuggestionParser.mealSuggestionsJsonSchema
            )
        )

        val response = geminiApi.createInteraction(apiKey = effectiveKey, request = request)
        val rawOutput = GeminiVisionParser.extractModelOutputText(response)
            ?: error("Gemini returned an empty meal suggestion response")

        GeminiMealSuggestionParser.parseMealSuggestions(
            rawJson = rawOutput,
            summary = summary,
            missingNutrients = missingNutrients,
            avoidedHighNutrients = avoidedHighNutrients,
            preferredSlot = preferredSlot
        )
    }
}
