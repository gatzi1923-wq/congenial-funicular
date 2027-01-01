package com.nutrilearn.app.data.remote.gemini

import com.nutrilearn.app.BuildConfig
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.FoodFact
import com.nutrilearn.app.domain.model.FoodFactDeepDive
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
private data class DeepDiveResponseDto(
    @SerialName("why_it_works") val whyItWorks: String = "",
    @SerialName("how_to_apply") val howToApply: List<String> = emptyList(),
    @SerialName("key_nuance") val keyNuance: String = ""
)

class FoodFactDeepDiveRepository(
    private val geminiApi: GeminiInteractionsApi,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val buildConfigApiKey: String = BuildConfig.GEMINI_API_KEY
) {
    suspend fun getCached(factId: String, language: AppLanguage): FoodFactDeepDive? =
        userPreferencesRepository.getCachedFoodFactDeepDive(factId, language)

    suspend fun generateDeepDive(
        fact: FoodFact,
        language: AppLanguage,
        customAngle: String? = null,
        todayMealsContext: String? = null
    ): Result<FoodFactDeepDive> = runCatching {
        val trimmedAngle = customAngle?.trim()?.takeIf { it.isNotBlank() }
        if (trimmedAngle == null) {
            userPreferencesRepository.getCachedFoodFactDeepDive(fact.id, language)?.let { return@runCatching it }
        }

        val profile = userPreferencesRepository.observeUserProfile().first()
        val apiKey = profile.geminiApiKey.trim().ifBlank { buildConfigApiKey.trim() }

        if (profile.forceDemoVision || apiKey.isBlank()) {
            val fallback = buildOfflineFallback(fact, language, missingKey = apiKey.isBlank(), customAngle = trimmedAngle)
            return@runCatching fallback
        }

        val speed = profile.aiSpeedMode
        val request = CreateInteractionRequest(
            model = speed.modelId,
            store = false,
            systemInstruction = SYSTEM_PROMPT,
            input = listOf(
                InteractionStep(
                    type = "user_input",
                    content = listOf(
                        InteractionContentBlock(
                            type = "text",
                            text = buildUserPrompt(fact, language, trimmedAngle, todayMealsContext)
                        )
                    )
                )
            ),
            generationConfig = InteractionGenerationConfig(thinkingLevel = speed.thinkingLevel),
            responseFormat = TextResponseFormat(
                type = "text",
                mimeType = "application/json",
                schema = deepDiveSchema
            )
        )

        val response = geminiApi.createInteraction(apiKey = apiKey, request = request)
        val raw = GeminiVisionParser.extractModelOutputText(response)
            ?: error(
                if (language == AppLanguage.GERMAN) "Gemini hat keine Antwort zurückgegeben."
                else "Gemini returned an empty response."
            )
        val parsed = parseDeepDiveJson(raw, fact.id, language)
        if (trimmedAngle == null) {
            userPreferencesRepository.saveCachedFoodFactDeepDive(parsed)
        }
        parsed
    }

    companion object {
        private const val SYSTEM_PROMPT = """You are an evidence-based nutrition educator explaining food science clearly and concisely.
Given a daily food science fact and its scientific source, produce a practical, accurate deep-dive in strict JSON matching the schema.
Keep "why_it_works" to 2–3 clear sentences explaining the underlying chemistry or physiology.
Provide 2–3 concrete, actionable kitchen or meal steps in "how_to_apply" (each under 18 words).
Provide 1 concise sentence in "key_nuance" highlighting a caveat, myth-check, or safety note.
Never invent fake URLs or medical claims. Output JSON only with no markdown fences."""

        val deepDiveSchema: JsonObject = buildJsonObject {
            put("type", "object")
            put("properties", buildJsonObject {
                put("why_it_works", buildJsonObject { put("type", "string") })
                put("how_to_apply", buildJsonObject {
                    put("type", "array")
                    put("items", buildJsonObject { put("type", "string") })
                })
                put("key_nuance", buildJsonObject { put("type", "string") })
            })
            put("required", buildJsonArray {
                add(JsonPrimitive("why_it_works"))
                add(JsonPrimitive("how_to_apply"))
                add(JsonPrimitive("key_nuance"))
            })
        }

        fun buildUserPrompt(
            fact: FoodFact,
            language: AppLanguage,
            customAngle: String? = null,
            todayMealsContext: String? = null
        ): String {
            val langInstruction = if (language == AppLanguage.GERMAN) {
                "Respond entirely in natural, idiomatic German (Deutsch)."
            } else {
                "Respond entirely in clear, natural English."
            }
            return buildString {
                appendLine(langInstruction)
                appendLine("Daily Food Fact: ${fact.title}")
                appendLine("Summary: ${fact.body}")
                appendLine("Related nutrient: ${fact.relatedNutrient.displayName}")
                appendLine("Reference authority: ${fact.sourceOrganization} — ${fact.sourceTitle}")
                if (!todayMealsContext.isNullOrBlank()) {
                    appendLine("User's logged meals today: $todayMealsContext")
                }
                if (!customAngle.isNullOrBlank()) {
                    append("Specific user focus request: $customAngle")
                } else {
                    append("Explain why this works biologically/chemically and how to apply it in everyday meals today.")
                }
            }
        }

        fun parseDeepDiveJson(
            rawJson: String,
            factId: String,
            language: AppLanguage
        ): FoodFactDeepDive {
            val cleaned = rawJson.trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val dto = GeminiVisionParser.wireJson.decodeFromString<DeepDiveResponseDto>(cleaned)
            val why = dto.whyItWorks.trim()
            require(why.isNotBlank()) { "Deep-dive explanation was empty." }
            val steps = dto.howToApply.map { it.trim() }.filter { it.isNotBlank() }.take(4)
            return FoodFactDeepDive(
                factId = factId,
                languageCode = language.code,
                whyItWorks = why,
                howToApply = steps,
                keyNuance = dto.keyNuance.trim()
            )
        }

        fun buildOfflineFallback(
            fact: FoodFact,
            language: AppLanguage,
            missingKey: Boolean,
            customAngle: String? = null
        ): FoodFactDeepDive {
            val anglePrefix = customAngle?.takeIf { it.isNotBlank() }?.let { "[$it] " } ?: ""
            return if (language == AppLanguage.GERMAN) {
                FoodFactDeepDive(
                    factId = fact.id,
                    languageCode = language.code,
                    whyItWorks = "$anglePrefix${fact.body}",
                    howToApply = listOf(
                        "Nutze diesen Effekt gezielt bei deiner nächsten Mahlzeit rund um ${fact.relatedNutrient.displayName}.",
                        "Tippe auf die wissenschaftliche Quelle oben (${fact.sourceOrganization}), um die Originaldetails nachzulesen."
                    ),
                    keyNuance = if (missingKey) {
                        "Tipp: Hinterlege im Profil deinen kostenlosen Gemini-Schlüssel, um individuelle KI-Vertiefungen freizuschalten."
                    } else {
                        "Demo-Modus aktiv — schalte ihn im Profil aus, um Live-Gemini-Vertiefungen zu erhalten."
                    }
                )
            } else {
                FoodFactDeepDive(
                    factId = fact.id,
                    languageCode = language.code,
                    whyItWorks = "$anglePrefix${fact.body}",
                    howToApply = listOf(
                        "Apply this pairing or prep step in your next meal targeting ${fact.relatedNutrient.displayName}.",
                        "Tap the scientific source above (${fact.sourceOrganization}) to read the primary reference."
                    ),
                    keyNuance = if (missingKey) {
                        "Tip: Add a free Gemini API key in Profile to unlock live AI deep-dives for every food fact."
                    } else {
                        "Demo Mode is active — turn it off in Profile for live Gemini deep-dives."
                    }
                )
            }
        }
    }
}
