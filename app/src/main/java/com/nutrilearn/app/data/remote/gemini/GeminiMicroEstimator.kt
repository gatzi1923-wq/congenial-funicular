package com.nutrilearn.app.data.remote.gemini

import com.nutrilearn.app.BuildConfig
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
private data class MicroEstimateResponseDto(
    @SerialName("micronutrients_per_100") val micronutrientsPer100: Map<String, Double> = emptyMap()
)

class GeminiMicroEstimator(
    private val geminiApi: GeminiInteractionsApi,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val buildConfigApiKey: String = BuildConfig.GEMINI_API_KEY
) {
    suspend fun isConfigured(): Boolean = resolveApiKey().isNotBlank()

    private suspend fun resolveApiKey(): String {
        val userKey = userPreferencesRepository.observeUserProfile().first().geminiApiKey.trim()
        return userKey.ifBlank { buildConfigApiKey.trim() }
    }

    suspend fun estimateForFood(
        food: FoodItem,
        ingredientsHint: String? = null
    ): Result<Map<NutrientType, Double>> = runCatching {
        val apiKey = resolveApiKey()
        require(apiKey.isNotBlank()) { "Add a free Gemini API key in Profile to use AI estimation." }

        val request = CreateInteractionRequest(
            model = FAST_ESTIMATOR_MODEL,
            store = false,
            systemInstruction = SYSTEM_PROMPT,
            input = listOf(
                InteractionStep(
                    type = "user_input",
                    content = listOf(
                        InteractionContentBlock(
                            type = "text",
                            text = buildPrompt(food, ingredientsHint)
                        )
                    )
                )
            ),
            generationConfig = InteractionGenerationConfig(thinkingLevel = "minimal"),
            responseFormat = TextResponseFormat(
                type = "text",
                mimeType = "application/json",
                schema = microEstimateSchema
            )
        )

        val response = geminiApi.createInteraction(apiKey = apiKey, request = request)
        val raw = GeminiVisionParser.extractModelOutputText(response)
            ?: error("Gemini returned an empty response")
        parseEstimateJson(raw)
    }

    companion object {
        private const val FAST_ESTIMATOR_MODEL = "gemini-3.5-flash-lite"

        private const val SYSTEM_PROMPT = """You are a clinical nutritionist using USDA and German BLS food composition databases.
Given a packaged food or drink's name, brand, macros per 100g/100ml, and optional ingredients, estimate realistic micronutrients per 100g/100ml in valid JSON matching the schema.
For vitamin_k_mcg, always include BOTH Vitamin K1 (phylloquinone in plant foods/oils) AND Vitamin K2 (menaquinones MK-4 through MK-10 in eggs, aged/soft cheeses, butter, dark poultry, meat, liver, natto, fermented dairy/sauerkraut, or K2-fortified products).
Return an empty micronutrients_per_100 object ONLY if the product genuinely contains negligible micronutrients (such as pure white sugar, plain water, diet soda, or cola).
Never invent absurdly high values; stay realistic for a 100g/100ml serving. Do not include markdown fences or prose."""

        val microEstimateSchema: JsonObject = buildJsonObject {
            put("type", "object")
            put("properties", buildJsonObject {
                put("micronutrients_per_100", GeminiVisionParser.canonicalMicronutrientsSchema)
            })
            put("required", buildJsonArray {
                add(JsonPrimitive("micronutrients_per_100"))
            })
        }

        fun buildPrompt(food: FoodItem, ingredientsHint: String? = null): String {
            val n = food.nutrientsPer100
            return buildString {
                append("Estimate realistic micronutrients per 100${food.per100Unit} for this scanned product:\n")
                append("Name: ${food.name}\n")
                if (!food.brand.isNullOrBlank()) append("Brand: ${food.brand}\n")
                append(
                    "Macros per 100${food.per100Unit}: " +
                        "${n.kcal.toInt()} kcal, Protein ${n.proteinG}g, Carbs ${n.carbsG}g, Fat ${n.fatG}g, Fiber ${n.fiberG}g\n"
                )
                if (!ingredientsHint.isNullOrBlank()) {
                    append("Ingredients: ${ingredientsHint.take(400)}\n")
                }
                append("Provide all meaningful vitamins, minerals, and trace elements present in realistic amounts per 100${food.per100Unit}.")
            }
        }

        fun parseEstimateJson(rawJson: String): Map<NutrientType, Double> {
            val cleaned = rawJson.trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val dto = GeminiVisionParser.wireJson.decodeFromString<MicroEstimateResponseDto>(cleaned)
            val result = mutableMapOf<NutrientType, Double>()
            dto.micronutrientsPer100.forEach { (key, value) ->
                val type = NutrientType.fromAlias(key)
                if (type != null && value.isFinite() && value > 0.0) {
                    // Sanity clamp: never accept > 15x male RDA per 100g from an estimate.
                    // Sum aliases that map to the same NutrientType (e.g. vitamin_k1_mcg + vitamin_k2_mcg).
                    val maxSane = type.defaultMaleRda * 15.0
                    val combined = (result[type] ?: 0.0) + value
                    result[type] = combined.coerceAtMost(maxSane)
                }
            }
            return result
        }
    }
}
