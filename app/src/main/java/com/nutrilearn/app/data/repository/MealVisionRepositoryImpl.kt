package com.nutrilearn.app.data.repository

import android.net.Uri
import com.nutrilearn.app.BuildConfig
import com.nutrilearn.app.data.remote.gemini.CreateInteractionRequest
import com.nutrilearn.app.data.remote.gemini.GeminiInteractionsApi
import com.nutrilearn.app.data.remote.gemini.GeminiVisionParser
import com.nutrilearn.app.data.remote.gemini.ImageCompressor
import com.nutrilearn.app.data.remote.gemini.InteractionContentBlock
import com.nutrilearn.app.data.remote.gemini.InteractionGenerationConfig
import com.nutrilearn.app.data.remote.gemini.InteractionStep
import com.nutrilearn.app.data.remote.gemini.TextResponseFormat
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.MealVisionAnalysis
import com.nutrilearn.app.domain.repository.MealVisionRepository
import com.nutrilearn.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

class MealVisionRepositoryImpl(
    private val geminiApi: GeminiInteractionsApi,
    private val imageCompressor: ImageCompressor,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val buildConfigApiKey: String = BuildConfig.GEMINI_API_KEY,
    private val modelName: String = BuildConfig.GEMINI_MODEL
) : MealVisionRepository {

    override fun isBuildApiConfigured(): Boolean = buildConfigApiKey.isNotBlank()

    private suspend fun resolveEffectiveApiKey(): String {
        val userKey = userPreferencesRepository.observeUserProfile().first().geminiApiKey.trim()
        return userKey.ifBlank { buildConfigApiKey.trim() }
    }

    override suspend fun isLiveApiConfigured(): Boolean = resolveEffectiveApiKey().isNotBlank()

    override suspend fun analyzeMealPhoto(
        imageUri: Uri,
        userContext: String,
        forceDemo: Boolean
    ): Result<MealVisionAnalysis> = runCatching {
        val compressed = imageCompressor.compressForUpload(
            sourceUri = imageUri,
            maxDimensionPx = 768,
            jpegQuality = 78
        )
        val profile = userPreferencesRepository.observeUserProfile().first()
        val effectiveKey = profile.geminiApiKey.trim().ifBlank { buildConfigApiKey.trim() }

        if (forceDemo || effectiveKey.isBlank()) {
            delay(850)
            return@runCatching buildDemoAnalysis(
                sampleIndex = (compressed.base64Jpeg.hashCode().ushr(1)) % DEMO_JSON_SAMPLES.size,
                photoUri = compressed.savedFileUri,
                language = profile.language
            )
        }

        val speedMode = profile.aiSpeedMode
        val activeModel = speedMode.modelId
        val visionPrompt = GeminiVisionParser.buildUserPrompt(
            language = profile.language,
            userContext = userContext
        )

        val request = CreateInteractionRequest(
            model = activeModel,
            store = false,
            systemInstruction = GeminiVisionParser.SYSTEM_PROMPT,
            input = listOf(
                InteractionStep(
                    type = "user_input",
                    content = listOf(
                        InteractionContentBlock(
                            type = "text",
                            text = visionPrompt
                        ),
                        InteractionContentBlock(
                            type = "image",
                            data = compressed.base64Jpeg,
                            mimeType = "image/jpeg"
                        )
                    )
                )
            ),
            generationConfig = InteractionGenerationConfig(
                thinkingLevel = speedMode.thinkingLevel
            ),
            responseFormat = TextResponseFormat(
                type = "text",
                mimeType = "application/json",
                schema = GeminiVisionParser.mealVisionJsonSchema
            )
        )

        val response = geminiApi.createInteraction(apiKey = effectiveKey, request = request)
        val rawOutput = GeminiVisionParser.extractModelOutputText(response)
            ?: error("Gemini returned an empty response")

        GeminiVisionParser.parseMealVisionJson(
            rawJson = rawOutput,
            photoUri = compressed.savedFileUri,
            modelUsed = "$activeModel (${speedMode.thinkingLevel} thinking)",
            isDemo = false
        )
    }

    override suspend fun analyzeMealDescription(
        description: String,
        forceDemo: Boolean
    ): Result<MealVisionAnalysis> = runCatching {
        val cleaned = description.trim()
        require(cleaned.isNotBlank()) { "Meal description cannot be empty" }

        val profile = userPreferencesRepository.observeUserProfile().first()
        val effectiveKey = profile.geminiApiKey.trim().ifBlank { buildConfigApiKey.trim() }

        if (forceDemo || effectiveKey.isBlank()) {
            delay(700)
            return@runCatching buildDemoAnalysis(
                sampleIndex = (cleaned.hashCode().ushr(1)) % DEMO_JSON_SAMPLES.size,
                photoUri = null,
                language = profile.language
            )
        }

        val speedMode = profile.aiSpeedMode
        val activeModel = speedMode.modelId
        val textPrompt = GeminiVisionParser.buildTextOnlyPrompt(
            language = profile.language,
            mealDescription = cleaned
        )

        val request = CreateInteractionRequest(
            model = activeModel,
            store = false,
            systemInstruction = GeminiVisionParser.TEXT_ONLY_SYSTEM_PROMPT,
            input = listOf(
                InteractionStep(
                    type = "user_input",
                    content = listOf(
                        InteractionContentBlock(
                            type = "text",
                            text = textPrompt
                        )
                    )
                )
            ),
            generationConfig = InteractionGenerationConfig(
                thinkingLevel = speedMode.thinkingLevel
            ),
            responseFormat = TextResponseFormat(
                type = "text",
                mimeType = "application/json",
                schema = GeminiVisionParser.mealVisionJsonSchema
            )
        )

        val response = geminiApi.createInteraction(apiKey = effectiveKey, request = request)
        val rawOutput = GeminiVisionParser.extractModelOutputText(response)
            ?: error("Gemini returned an empty response")

        GeminiVisionParser.parseMealVisionJson(
            rawJson = rawOutput,
            photoUri = null,
            modelUsed = "$activeModel (${speedMode.thinkingLevel} thinking)",
            isDemo = false
        )
    }

    override suspend fun runInstantDemo(sampleIndex: Int): MealVisionAnalysis {
        delay(650)
        val lang = userPreferencesRepository.observeUserProfile().first().language
        return buildDemoAnalysis(sampleIndex = sampleIndex, photoUri = null, language = lang)
    }

    private fun buildDemoAnalysis(
        sampleIndex: Int,
        photoUri: String?,
        language: AppLanguage = AppLanguage.ENGLISH
    ): MealVisionAnalysis {
        val safeIdx = ((sampleIndex % DEMO_JSON_SAMPLES.size) + DEMO_JSON_SAMPLES.size) % DEMO_JSON_SAMPLES.size
        val parsed = GeminiVisionParser.parseMealVisionJson(
            rawJson = DEMO_JSON_SAMPLES[safeIdx],
            photoUri = photoUri,
            modelUsed = if (language == AppLanguage.GERMAN) {
                "Demo-Modus (Gemini API-Schlüssel im Profil hinzufügen)"
            } else {
                "Demo Mode (add GEMINI_API_KEY for $modelName)"
            },
            isDemo = true
        )
        if (language != AppLanguage.GERMAN) return parsed
        return parsed.copy(
            mealTitle = DEMO_TITLES_DE[parsed.mealTitle] ?: parsed.mealTitle,
            items = parsed.items.map { item ->
                item.copy(name = DEMO_ITEM_NAMES_DE[item.name] ?: item.name)
            }
        )
    }

    companion object {
        private val DEMO_TITLES_DE = mapOf(
            "Pan-Seared Chicken Thighs with Potatoes & Broccoli" to "Gebratene Hähnchenschenkel mit Kartoffeln & Brokkoli",
            "Baked Salmon Bowl with Sweet Potato & Spinach" to "Gebackene Lachs-Bowl mit Süßkartoffel & Spinat",
            "Whole Milk Yogurt Bowl with Oats, Banana & Almonds" to "Vollmilchjoghurt-Bowl mit Haferflocken, Banane & Mandeln"
        )
        private val DEMO_ITEM_NAMES_DE = mapOf(
            "Chicken Thigh (skin-on, cooked)" to "Hähnchenschenkel (mit Haut, gegart)",
            "Roasted Potatoes (with skin)" to "Ofenkartoffeln (mit Schale)",
            "Steamed Broccoli Florets" to "Gedämpfte Brokkoliröschen",
            "Atlantic Salmon Fillet (baked)" to "Atlantisches Lachsfilet (gebacken)",
            "Baked Sweet Potato" to "Gebackene Süßkartoffel",
            "Sautéed Baby Spinach (with Olive Oil)" to "Gedünsteter Babyspinat (mit Olivenöl)",
            "Whole Milk Yogurt 3.5%" to "Vollmilchjoghurt 3,5 %",
            "Rolled Oats" to "Haferflocken",
            "Sliced Banana" to "Banane (geschnitten)",
            "Raw Almonds" to "Mandeln (naturbelassen)"
        )

        val DEMO_JSON_SAMPLES: List<String> = listOf(
            """
            {
              "meal_title": "Pan-Seared Chicken Thighs with Potatoes & Broccoli",
              "items": [
                {
                  "name": "Chicken Thigh (skin-on, cooked)",
                  "estimated_grams": 220,
                  "confidence": 0.91,
                  "kcal": 506,
                  "protein_g": 52.8,
                  "carbs_g": 0.0,
                  "fat_g": 31.9,
                  "fiber_g": 0.0,
                  "key_micronutrients": {
                    "zinc_mg": 4.2,
                    "vitamin_b6_mg": 0.9,
                    "iron_mg": 2.4,
                    "vitamin_b3_mg": 13.6,
                    "selenium_mcg": 53.9,
                    "phosphorus_mg": 413.6
                  }
                },
                {
                  "name": "Roasted Potatoes (with skin)",
                  "estimated_grams": 180,
                  "confidence": 0.88,
                  "kcal": 157,
                  "protein_g": 3.4,
                  "carbs_g": 36.2,
                  "fat_g": 0.2,
                  "fiber_g": 3.2,
                  "key_micronutrients": {
                    "potassium_mg": 682.0,
                    "vitamin_c_mg": 23.4,
                    "vitamin_b6_mg": 0.54,
                    "magnesium_mg": 39.6
                  }
                },
                {
                  "name": "Steamed Broccoli Florets",
                  "estimated_grams": 130,
                  "confidence": 0.94,
                  "kcal": 46,
                  "protein_g": 3.1,
                  "carbs_g": 9.4,
                  "fat_g": 0.5,
                  "fiber_g": 4.3,
                  "key_micronutrients": {
                    "vitamin_c_mg": 84.4,
                    "vitamin_k_mcg": 183.3,
                    "vitamin_b9_mcg": 140.4,
                    "calcium_mg": 52.0
                  }
                }
              ]
            }
            """.trimIndent(),
            """
            {
              "meal_title": "Baked Salmon Bowl with Sweet Potato & Spinach",
              "items": [
                {
                  "name": "Atlantic Salmon Fillet (baked)",
                  "estimated_grams": 160,
                  "confidence": 0.93,
                  "kcal": 330,
                  "protein_g": 35.4,
                  "carbs_g": 0.0,
                  "fat_g": 19.8,
                  "fiber_g": 0.0,
                  "key_micronutrients": {
                    "vitamin_d_mcg": 21.0,
                    "vitamin_b12_mcg": 4.5,
                    "selenium_mcg": 66.2,
                    "potassium_mg": 614.0,
                    "iodine_mcg": 51.2
                  }
                },
                {
                  "name": "Baked Sweet Potato",
                  "estimated_grams": 170,
                  "confidence": 0.89,
                  "kcal": 153,
                  "protein_g": 3.4,
                  "carbs_g": 35.2,
                  "fat_g": 0.3,
                  "fiber_g": 5.6,
                  "key_micronutrients": {
                    "vitamin_a_mcg": 1633.0,
                    "vitamin_c_mg": 33.3,
                    "potassium_mg": 807.5,
                    "manganese_mg": 0.85
                  }
                },
                {
                  "name": "Sautéed Baby Spinach (with Olive Oil)",
                  "estimated_grams": 85,
                  "confidence": 0.86,
                  "kcal": 96,
                  "protein_g": 2.5,
                  "carbs_g": 3.1,
                  "fat_g": 8.3,
                  "fiber_g": 1.9,
                  "key_micronutrients": {
                    "vitamin_k_mcg": 415.0,
                    "vitamin_b9_mcg": 165.0,
                    "magnesium_mg": 67.2,
                    "iron_mg": 2.3,
                    "vitamin_e_mg": 2.9
                  }
                }
              ]
            }
            """.trimIndent(),
            """
            {
              "meal_title": "Whole Milk Yogurt Bowl with Oats, Banana & Almonds",
              "items": [
                {
                  "name": "Whole Milk Yogurt 3.5%",
                  "estimated_grams": 250,
                  "confidence": 0.90,
                  "kcal": 153,
                  "protein_g": 8.8,
                  "carbs_g": 11.8,
                  "fat_g": 8.8,
                  "fiber_g": 0.0,
                  "key_micronutrients": {
                    "calcium_mg": 302.5,
                    "vitamin_b12_mcg": 0.93,
                    "iodine_mcg": 65.0,
                    "phosphorus_mg": 237.5,
                    "vitamin_b2_mg": 0.35
                  }
                },
                {
                  "name": "Rolled Oats",
                  "estimated_grams": 50,
                  "confidence": 0.87,
                  "kcal": 190,
                  "protein_g": 6.6,
                  "carbs_g": 33.9,
                  "fat_g": 3.3,
                  "fiber_g": 5.1,
                  "key_micronutrients": {
                    "magnesium_mg": 69.0,
                    "manganese_mg": 1.82,
                    "iron_mg": 2.13,
                    "zinc_mg": 1.82
                  }
                },
                {
                  "name": "Sliced Banana",
                  "estimated_grams": 110,
                  "confidence": 0.95,
                  "kcal": 98,
                  "protein_g": 1.2,
                  "carbs_g": 25.1,
                  "fat_g": 0.4,
                  "fiber_g": 2.9,
                  "key_micronutrients": {
                    "potassium_mg": 394.0,
                    "vitamin_b6_mg": 0.41,
                    "vitamin_c_mg": 9.6
                  }
                },
                {
                  "name": "Raw Almonds",
                  "estimated_grams": 25,
                  "confidence": 0.89,
                  "kcal": 145,
                  "protein_g": 5.3,
                  "carbs_g": 5.4,
                  "fat_g": 12.5,
                  "fiber_g": 3.1,
                  "key_micronutrients": {
                    "vitamin_e_mg": 6.4,
                    "magnesium_mg": 67.5,
                    "vitamin_b7_mcg": 12.3,
                    "copper_mg": 0.26
                  }
                }
              ]
            }
            """.trimIndent()
        )
    }
}
