package com.nutrilearn.app.data.remote.gemini

import com.nutrilearn.app.data.remote.openfoodfacts.MicronutrientEnrichmentEngine
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.DetectedMealItem
import com.nutrilearn.app.domain.model.MealVisionAnalysis
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientType
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.util.UUID
import kotlin.math.max

@Serializable
data class InteractionGenerationConfig(
    @SerialName("thinking_level") val thinkingLevel: String? = null
)

@Serializable
data class CreateInteractionRequest(
    val model: String,
    val store: Boolean = false,
    @SerialName("system_instruction") val systemInstruction: String,
    val input: List<InteractionStep>,
    @SerialName("generation_config") val generationConfig: InteractionGenerationConfig? = null,
    @SerialName("response_format") val responseFormat: TextResponseFormat
)

@Serializable
data class InteractionContentBlock(
    val type: String,
    val text: String? = null,
    val data: String? = null,
    @SerialName("mime_type") val mimeType: String? = null
)

@Serializable
data class TextResponseFormat(
    val type: String = "text",
    @SerialName("mime_type") val mimeType: String = "application/json",
    val schema: JsonObject
)

@Serializable
data class InteractionResponse(
    val id: String? = null,
    val status: String? = null,
    val model: String? = null,
    val steps: List<InteractionStep> = emptyList()
)

@Serializable
data class InteractionStep(
    val type: String = "",
    val content: List<InteractionContentBlock> = emptyList()
)

@Serializable
data class MealVisionResponseDto(
    @SerialName("meal_title") val mealTitle: String,
    val items: List<MealVisionItemDto> = emptyList()
)

@Serializable
data class MealVisionItemDto(
    val name: String,
    @SerialName("estimated_grams") val estimatedGrams: Double,
    val confidence: Double = 0.85,
    val kcal: Double = 0.0,
    @SerialName("protein_g") val proteinG: Double = 0.0,
    @SerialName("carbs_g") val carbsG: Double = 0.0,
    @SerialName("fat_g") val fatG: Double = 0.0,
    @SerialName("fiber_g") val fiberG: Double = 0.0,
    @SerialName("key_micronutrients") val keyMicronutrients: Map<String, Double> = emptyMap()
)

object GeminiVisionParser {
    @OptIn(ExperimentalSerializationApi::class)
    val wireJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        encodeDefaults = true
        explicitNulls = false
    }

    private val json = wireJson

    /**
     * Explicit JSON Schema for key_micronutrients (all 24 canonical micronutrient keys as optional numbers).
     * Avoids `additionalProperties` on empty-properties objects, which Gemini Structured Output rejects with HTTP 400.
     */
    val canonicalMicronutrientsSchema: JsonObject = buildJsonObject {
        put("type", "object")
        put("properties", buildJsonObject {
            NutrientType.entries.forEach { type ->
                val canonicalKey = type.aliases.first()
                put(canonicalKey, buildJsonObject { put("type", "number") })
            }
        })
    }

    /**
     * Complete 24-micronutrient JSON Schema requiring Gemini to evaluate every tracked micronutrient
     * for Meal Vision & Text-Only Meal Estimation (returning 0 only when genuinely absent/negligible),
     * preventing sparse 2-3 nutrient shortcut responses on whole foods like fish, meat, or vegetables.
     */
    val completeMicronutrientsSchema: JsonObject = buildJsonObject {
        put("type", "object")
        put("properties", buildJsonObject {
            NutrientType.entries.forEach { type ->
                val canonicalKey = type.aliases.first()
                put(canonicalKey, buildJsonObject { put("type", "number") })
            }
        })
        put("required", buildJsonArray {
            NutrientType.entries.forEach { type ->
                add(kotlinx.serialization.json.JsonPrimitive(type.aliases.first()))
            }
        })
    }

    fun formatApiError(throwable: Throwable): String {
        if (throwable is SocketTimeoutException) {
            return "Gemini request timed out. Try again or switch AI Speed to Ultra-Fast (Gemini 3.5 Flash-Lite) in Profile."
        }
        if (throwable is HttpException) {
            val code = throwable.code()
            val body = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull().orEmpty()
            val message = Regex("\"message\"\\s*:\\s*\"([^\"]+)\"")
                .find(body)
                ?.groupValues
                ?.getOrNull(1)
            return if (!message.isNullOrBlank()) {
                "Gemini API error ($code): $message"
            } else {
                "Gemini API error (HTTP $code): ${body.take(200).ifBlank { throwable.message() }}"
            }
        }
        return throwable.localizedMessage ?: "Unexpected Gemini API error"
    }

    val mealVisionJsonSchema: JsonObject = buildJsonObject {
        put("type", "object")
        put("properties", buildJsonObject {
            put("meal_title", buildJsonObject { put("type", "string") })
            put("items", buildJsonObject {
                put("type", "array")
                put("items", buildJsonObject {
                    put("type", "object")
                    put("properties", buildJsonObject {
                        put("name", buildJsonObject { put("type", "string") })
                        put("estimated_grams", buildJsonObject { put("type", "number") })
                        put("confidence", buildJsonObject { put("type", "number") })
                        put("kcal", buildJsonObject { put("type", "number") })
                        put("protein_g", buildJsonObject { put("type", "number") })
                        put("carbs_g", buildJsonObject { put("type", "number") })
                        put("fat_g", buildJsonObject { put("type", "number") })
                        put("fiber_g", buildJsonObject { put("type", "number") })
                        put("key_micronutrients", completeMicronutrientsSchema)
                    })
                    put("required", buildJsonArray {
                        add(kotlinx.serialization.json.JsonPrimitive("name"))
                        add(kotlinx.serialization.json.JsonPrimitive("estimated_grams"))
                        add(kotlinx.serialization.json.JsonPrimitive("confidence"))
                        add(kotlinx.serialization.json.JsonPrimitive("kcal"))
                        add(kotlinx.serialization.json.JsonPrimitive("protein_g"))
                        add(kotlinx.serialization.json.JsonPrimitive("carbs_g"))
                        add(kotlinx.serialization.json.JsonPrimitive("fat_g"))
                        add(kotlinx.serialization.json.JsonPrimitive("key_micronutrients"))
                    })
                })
            })
        })
        put("required", buildJsonArray {
            add(kotlinx.serialization.json.JsonPrimitive("meal_title"))
            add(kotlinx.serialization.json.JsonPrimitive("items"))
        })
    }

    const val SYSTEM_PROMPT = """You are a clinical nutritionist and food-vision analyst using USDA and German BLS food composition data.
Inspect the meal photo carefully and return ONLY valid JSON matching the schema.
If the user provides an optional description or context note (e.g., naming a soup, stew, smoothie, sauce, fish species, milk type, or cooking oil), treat it as authoritative guidance for identifying visually ambiguous or blended ingredients while still estimating realistic portion sizes from the photo.
Break the meal down into individual recognizable ingredients with realistic cooked or raw gram estimates, confidence scores (0.0 to 1.0), macros (kcal, protein_g, carbs_g, fat_g, fiber_g), and COMPLETE key_micronutrients covering all 24 canonical keys:
vitamin_a_mcg, vitamin_b1_mg, vitamin_b2_mg, vitamin_b3_mg, vitamin_b5_mg, vitamin_b6_mg, vitamin_b7_mcg, vitamin_b9_mcg, vitamin_b12_mcg, vitamin_c_mg, vitamin_d_mcg, vitamin_e_mg, vitamin_k_mcg, calcium_mg, phosphorus_mg, potassium_mg, sodium_mg, magnesium_mg, iron_mg, zinc_mg, iodine_mcg, selenium_mcg, copper_mg, manganese_mg.
Estimate ALL present micronutrients realistically for the exact portion weight (set a key to 0 ONLY when genuinely absent or negligible; never stop after 3-5 headline nutrients or omit everyday minerals/vitamins like phosphorus, potassium, magnesium, calcium, sodium, iron, zinc, iodine, B1-B6, vitamin D, or vitamin E from frying/cooking oils).
For vitamin_k_mcg, always include BOTH Vitamin K1 (phylloquinone in leafy greens, vegetables, and plant oils) AND Vitamin K2 (menaquinones MK-4 through MK-10 in eggs, aged/soft cheeses, butter, dark poultry, beef, pork, liver, natto, and fermented dairy/sauerkraut).
Do not wrap the JSON in markdown fences or include prose."""

    const val TEXT_ONLY_SYSTEM_PROMPT = """You are a clinical nutritionist and dietary intake analyst using USDA and German BLS food composition data.
The user will describe a meal or drink in natural or spoken/dictated text (no photo is attached). Return ONLY valid JSON matching the schema.
Parse conversational or voice-dictated descriptions gracefully (ignoring filler words and speech-to-text quirks).
Honor any explicit quantities or weights (e.g. "250g", "2 eggs", "300 ml"). When quantities are qualitative or omitted (e.g. "a bowl", "a handful", "a slice", "a large latte"), infer realistic standard adult serving weights in grams.
Break composite meals (e.g., lentil soup, chicken curry with rice, pasta bolognese, smoothies, Döner Kebab) into recognizable individual ingredients or logical components with realistic cooked/prepared gram estimates, confidence scores (0.0 to 1.0), macros (kcal, protein_g, carbs_g, fat_g, fiber_g), and COMPLETE key_micronutrients covering all 24 canonical keys:
vitamin_a_mcg, vitamin_b1_mg, vitamin_b2_mg, vitamin_b3_mg, vitamin_b5_mg, vitamin_b6_mg, vitamin_b7_mcg, vitamin_b9_mcg, vitamin_b12_mcg, vitamin_c_mg, vitamin_d_mcg, vitamin_e_mg, vitamin_k_mcg, calcium_mg, phosphorus_mg, potassium_mg, sodium_mg, magnesium_mg, iron_mg, zinc_mg, iodine_mcg, selenium_mcg, copper_mg, manganese_mg.
Estimate ALL present micronutrients realistically for the exact portion weight (set a key to 0 ONLY when genuinely absent or negligible; never stop after 3-5 headline nutrients or omit everyday minerals/vitamins like phosphorus, potassium, magnesium, calcium, sodium, iron, zinc, iodine, B1-B6, vitamin D, or vitamin E from frying/cooking oils).
For vitamin_k_mcg, always include BOTH Vitamin K1 (phylloquinone in leafy greens, vegetables, and plant oils) AND Vitamin K2 (menaquinones MK-4 through MK-10 in eggs, aged/soft cheeses, butter, dark poultry, beef, pork, liver, natto, and fermented dairy/sauerkraut).
Do not wrap the JSON in markdown fences or include prose."""

    fun buildUserPrompt(language: AppLanguage, userContext: String = ""): String {
        val cleanedContext = userContext.trim()
        val base = if (language == AppLanguage.GERMAN) {
            "Identify each food item in this meal photo with realistic grams, macros, and complete estimates for all 24 tracked micronutrients (use 0 only if genuinely absent). Write meal_title and every item name in natural German (Deutsch), while keeping all JSON property names and key_micronutrients keys in their exact English schema format."
        } else {
            "Identify each food item in this meal photo with realistic grams, macros, and complete estimates for all 24 tracked micronutrients (use 0 only if genuinely absent)."
        }
        if (cleanedContext.isBlank()) return base
        return "$base\n\nUser-provided meal context: \"$cleanedContext\"\nUse this description as authoritative context to accurately identify visually ambiguous, blended, or hidden ingredients (such as soup bases, legumes, fish species, smoothies, sauces, milk types, or cooking oils) while estimating portion grams from the photo."
    }

    fun buildTextOnlyPrompt(language: AppLanguage, mealDescription: String): String {
        val cleanedDescription = mealDescription.trim()
        val instruction = if (language == AppLanguage.GERMAN) {
            "Estimate each food item and drink described in this meal with realistic grams, macros, and complete estimates for all 24 tracked micronutrients (use 0 only if genuinely absent). Write meal_title and every item name in natural German (Deutsch), while keeping all JSON property names and key_micronutrients keys in their exact English schema format."
        } else {
            "Estimate each food item and drink described in this meal with realistic grams, macros, and complete estimates for all 24 tracked micronutrients (use 0 only if genuinely absent)."
        }
        return "$instruction\n\nUser meal description: \"$cleanedDescription\""
    }

    fun extractModelOutputText(response: InteractionResponse): String? {
        val outputStep = response.steps.lastOrNull { it.type == "model_output" } ?: return null
        val text = outputStep.content
            .filter { it.type == "text" && !it.text.isNullOrBlank() }
            .joinToString(separator = "") { it.text.orEmpty() }
            .trim()
        return text.ifBlank { null }
    }

    fun parseMealVisionJson(
        rawJson: String,
        photoUri: String?,
        modelUsed: String,
        isDemo: Boolean = false
    ): MealVisionAnalysis {
        val cleaned = rawJson.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        val dto = json.decodeFromString<MealVisionResponseDto>(cleaned)
        val items = dto.items.mapIndexed { idx, item ->
            val mappedMicros = buildMap<NutrientType, Double> {
                item.keyMicronutrients.forEach { (key, value) ->
                    if (value > 0.0) {
                        NutrientType.fromAlias(key)?.let { type ->
                            put(type, (get(type) ?: 0.0) + value)
                        }
                    }
                }
            }
            val grams = max(1.0, item.estimatedGrams)
            val rawPortionProfile = NutrientProfile(
                kcal = max(0.0, item.kcal),
                proteinG = max(0.0, item.proteinG),
                carbsG = max(0.0, item.carbsG),
                fatG = max(0.0, item.fatG),
                fiberG = max(0.0, item.fiberG),
                micronutrients = mappedMicros
            )
            val enrichedPortionProfile = if (isDemo) {
                rawPortionProfile
            } else {
                MicronutrientEnrichmentEngine.enrichSparseVisionItem(
                    itemName = item.name.trim(),
                    estimatedGrams = grams,
                    portionNutrients = rawPortionProfile
                )
            }
            DetectedMealItem(
                id = "${idx}_${UUID.randomUUID()}",
                name = item.name.trim(),
                estimatedGrams = grams,
                confidence = item.confidence.toFloat().coerceIn(0f, 1f),
                nutrientsPerEstimatedPortion = enrichedPortionProfile,
                editedGrams = grams,
                included = true
            )
        }

        return MealVisionAnalysis(
            mealTitle = dto.mealTitle.ifBlank { "Analyzed Meal" },
            items = items,
            photoUri = photoUri,
            isDemoResult = isDemo,
            modelUsed = modelUsed
        )
    }
}
