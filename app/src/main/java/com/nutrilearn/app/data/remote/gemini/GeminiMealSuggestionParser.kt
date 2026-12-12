package com.nutrilearn.app.data.remote.gemini

import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.CompleteMealSuggestion
import com.nutrilearn.app.domain.model.DailyNutritionSummary
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientGapCoverage
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.SuggestedMealIngredient
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Serializable
data class AiMealSuggestionsResponseDto(
    val meals: List<AiSuggestedMealDto> = emptyList()
)

@Serializable
data class AiSuggestedMealDto(
    val title: String,
    val subtitle: String = "",
    @SerialName("prep_tip") val prepTip: String = "",
    @SerialName("absorption_synergy_note") val absorptionSynergyNote: String = "",
    val ingredients: List<AiSuggestedIngredientDto> = emptyList()
)

@Serializable
data class AiSuggestedIngredientDto(
    val name: String,
    val grams: Double = 100.0,
    val kcal: Double = 0.0,
    @SerialName("protein_g") val proteinG: Double = 0.0,
    @SerialName("carbs_g") val carbsG: Double = 0.0,
    @SerialName("fat_g") val fatG: Double = 0.0,
    @SerialName("fiber_g") val fiberG: Double = 0.0,
    @SerialName("key_micronutrients") val keyMicronutrients: Map<String, Double> = emptyMap()
)

object GeminiMealSuggestionParser {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    const val SYSTEM_PROMPT = """You are a clinical registered dietitian and culinary chef.
Design 3 appetizing, practical, complete real-world meals (each with 3 to 5 whole-food ingredients and realistic gram weights) tailored to close the user's MISSING micronutrients while STRICTLY AVOIDING ingredients high in any PROTECTED / ALREADY-HIGH micronutrients.
Rules:
1. Return ONLY valid JSON matching the schema (no markdown fences or prose).
2. Each meal must be a cohesive, delicious meal appropriate for the requested meal slot.
3. For every PROTECTED / AVOIDED micronutrient, keep the total meal contribution <= 12% of its daily RDA (choose naturally low alternatives; e.g. no liver/sweet potato/carrots/spinach if Vitamin A is avoided; no added salt/cheese/cured meats/sauerkraut if Sodium is avoided; no Brazil nuts/tuna if Selenium is avoided; no red meat/liver if Iron is avoided).
4. Use realistic USDA nutrition values for the exact gram weight of each ingredient, and use canonical key_micronutrients names:
vitamin_a_mcg, vitamin_b1_mg, vitamin_b2_mg, vitamin_b3_mg, vitamin_b5_mg, vitamin_b6_mg, vitamin_b7_mcg, vitamin_b9_mcg, vitamin_b12_mcg, vitamin_c_mg, vitamin_d_mcg, vitamin_e_mg, vitamin_k_mcg, calcium_mg, phosphorus_mg, potassium_mg, sodium_mg, magnesium_mg, iron_mg, zinc_mg, iodine_mcg, selenium_mcg, copper_mg, manganese_mg.
For vitamin_k_mcg, include BOTH Vitamin K1 (phylloquinone) and Vitamin K2 (menaquinones MK-4–MK-10 in eggs, aged cheeses, butter, dark poultry, meat, liver, natto, and fermented foods)."""

    val mealSuggestionsJsonSchema: JsonObject = buildJsonObject {
        put("type", "object")
        put("properties", buildJsonObject {
            put("meals", buildJsonObject {
                put("type", "array")
                put("items", buildJsonObject {
                    put("type", "object")
                    put("properties", buildJsonObject {
                        put("title", buildJsonObject { put("type", "string") })
                        put("subtitle", buildJsonObject { put("type", "string") })
                        put("prep_tip", buildJsonObject { put("type", "string") })
                        put("absorption_synergy_note", buildJsonObject { put("type", "string") })
                        put("ingredients", buildJsonObject {
                            put("type", "array")
                            put("items", buildJsonObject {
                                put("type", "object")
                                put("properties", buildJsonObject {
                                    put("name", buildJsonObject { put("type", "string") })
                                    put("grams", buildJsonObject { put("type", "number") })
                                    put("kcal", buildJsonObject { put("type", "number") })
                                    put("protein_g", buildJsonObject { put("type", "number") })
                                    put("carbs_g", buildJsonObject { put("type", "number") })
                                    put("fat_g", buildJsonObject { put("type", "number") })
                                    put("fiber_g", buildJsonObject { put("type", "number") })
                                    put("key_micronutrients", GeminiVisionParser.canonicalMicronutrientsSchema)
                                })
                                put("required", buildJsonArray {
                                    add(JsonPrimitive("name"))
                                    add(JsonPrimitive("grams"))
                                    add(JsonPrimitive("kcal"))
                                    add(JsonPrimitive("protein_g"))
                                    add(JsonPrimitive("carbs_g"))
                                    add(JsonPrimitive("fat_g"))
                                    add(JsonPrimitive("key_micronutrients"))
                                })
                            })
                        })
                    })
                    put("required", buildJsonArray {
                        add(JsonPrimitive("title"))
                        add(JsonPrimitive("subtitle"))
                        add(JsonPrimitive("absorption_synergy_note"))
                        add(JsonPrimitive("ingredients"))
                    })
                })
            })
        })
        put("required", buildJsonArray {
            add(JsonPrimitive("meals"))
        })
    }

    fun buildUserPrompt(
        summary: DailyNutritionSummary,
        missingNutrients: List<NutrientType>,
        avoidedHighNutrients: List<NutrientType>,
        preferredSlot: MealSlot,
        userNote: String,
        chronicDeficitNutrients: List<NutrientType> = emptyList(),
        language: AppLanguage = AppLanguage.ENGLISH
    ): String = buildString {
        val remKcal = (summary.targets.kcal - summary.totals.kcal).coerceAtLeast(250.0).roundToInt()
        val remP = (summary.targets.proteinG - summary.totals.proteinG).coerceAtLeast(15.0).roundToInt()
        val remC = (summary.targets.carbsG - summary.totals.carbsG).coerceAtLeast(20.0).roundToInt()
        val remF = (summary.targets.fatG - summary.totals.fatG).coerceAtLeast(10.0).roundToInt()

        appendLine("Meal slot requested: ${preferredSlot.label}")
        appendLine("Remaining daily macro budget: ~$remKcal kcal, ${remP}g protein, ${remC}g carbs, ${remF}g fat.")
        if (userNote.isNotBlank()) {
            appendLine("User preference / available ingredients: ${userNote.trim()}")
        }
        appendLine()

        appendLine("MISSING MICRONUTRIENTS TO COVER (prioritize these):")
        if (missingNutrients.isEmpty()) {
            appendLine("- All 24 micronutrients are currently >= 70% RDA; design balanced whole-food meals.")
        } else {
            missingNutrients.take(14).forEach { type ->
                val intake = summary.statusFor(type)
                val remaining = ((intake?.targetRda ?: type.defaultMaleRda) - (intake?.consumed ?: 0.0))
                    .coerceAtLeast(0.0)
                appendLine(
                    "- ${type.displayName}: need ~${String.format(Locale.US, "%.1f", remaining)} ${type.unit.symbol} more " +
                        "(currently ${intake?.percentOfRda?.roundToInt() ?: 0}% RDA)"
                )
            }
        }
        if (chronicDeficitNutrients.isNotEmpty()) {
            val safeChronic = chronicDeficitNutrients.filter { it !in avoidedHighNutrients }
            if (safeChronic.isNotEmpty()) {
                appendLine()
                appendLine("CHRONIC 14-DAY SHORTFALLS (give extra priority to these alongside today's missing nutrients without neglecting today's gaps):")
                safeChronic.take(8).forEach { type ->
                    appendLine("- ${type.displayName} (consistently low over recent weeks)")
                }
            }
        }
        appendLine()

        appendLine("PROTECTED / ALREADY-HIGH MICRONUTRIENTS (STRICTLY AVOID adding these; keep each <= 12% RDA):")
        if (avoidedHighNutrients.isEmpty()) {
            appendLine("- None currently high.")
        } else {
            avoidedHighNutrients.forEach { type ->
                val intake = summary.statusFor(type)
                appendLine(
                    "- AVOID ${type.displayName}: already at ${String.format(Locale.US, "%.1f", intake?.consumed ?: 0.0)} / " +
                        "${String.format(Locale.US, "%.1f", intake?.targetRda ?: type.defaultMaleRda)} ${type.unit.symbol} " +
                        "(${intake?.percentOfRda?.roundToInt() ?: 0}% RDA)"
                )
            }
        }
        appendLine()
        if (language == AppLanguage.GERMAN) {
            appendLine("OUTPUT LANGUAGE REQUIREMENT: Write ALL human-readable values (title, subtitle, prep_tip, absorption_synergy_note, and every ingredient name) in natural, idiomatic German (Deutsch). Keep ALL JSON property names and key_micronutrients keys in their exact English schema names.")
        }
        append("Return 3 distinct complete ${preferredSlot.label} meal ideas in strict JSON.")
    }

    fun parseMealSuggestions(
        rawJson: String,
        summary: DailyNutritionSummary,
        missingNutrients: List<NutrientType>,
        avoidedHighNutrients: List<NutrientType>,
        preferredSlot: MealSlot
    ): List<CompleteMealSuggestion> {
        val cleaned = rawJson.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        val dto = json.decodeFromString<AiMealSuggestionsResponseDto>(cleaned)
        val targets = summary.targets
        val gapTargets = missingNutrients.ifEmpty { NutrientType.entries }

        val mapped = dto.meals.mapIndexedNotNull { idx, mealDto ->
            if (mealDto.ingredients.isEmpty()) return@mapIndexedNotNull null

            val ingredients = mealDto.ingredients.map { ing ->
                val grams = max(1.0, ing.grams)
                val micros = buildMap<NutrientType, Double> {
                    ing.keyMicronutrients.forEach { (rawKey, value) ->
                        if (value > 0.0) {
                            NutrientType.fromAlias(rawKey)?.let { type ->
                                put(type, (get(type) ?: 0.0) + value)
                            }
                        }
                    }
                }
                val portionNutrients = NutrientProfile(
                    kcal = max(0.0, ing.kcal),
                    proteinG = max(0.0, ing.proteinG),
                    carbsG = max(0.0, ing.carbsG),
                    fatG = max(0.0, ing.fatG),
                    fiberG = max(0.0, ing.fiberG),
                    micronutrients = micros
                )
                val per100 = portionNutrients.scale(100.0 / grams)
                SuggestedMealIngredient(
                    food = FoodItem(
                        name = ing.name.trim(),
                        category = "Gemini AI Chef",
                        per100Unit = "g",
                        defaultServingLabel = "${grams.roundToInt()} g",
                        defaultServingGrams = grams,
                        source = FoodSource.AI_VISION,
                        nutrientsPer100 = per100
                    ),
                    grams = grams,
                    nutrients = portionNutrients
                )
            }

            val total = ingredients.fold(NutrientProfile.EMPTY) { acc, i -> acc + i.nutrients }

            val covered = gapTargets.mapNotNull { type ->
                val added = total.amountOf(type)
                val rda = targets.rdaFor(type).coerceAtLeast(0.001)
                val pct = ((added / rda) * 100.0).roundToInt()
                if (pct >= 10) NutrientGapCoverage(type, added, pct) else null
            }.sortedByDescending { it.percentOfRdaAdded }

            val maxAvoidedPct = avoidedHighNutrients.maxOfOrNull { type ->
                val rda = targets.rdaFor(type).coerceAtLeast(0.001)
                ((total.amountOf(type) / rda) * 100.0).roundToInt()
            } ?: 0

            val gapScore = gapTargets.sumOf { type ->
                val rda = targets.rdaFor(type).coerceAtLeast(0.001)
                val current = summary.totals.amountOf(type)
                val remGap = ((rda - current) / rda).coerceIn(0.0, 1.0)
                min(total.amountOf(type) / rda, remGap)
            }

            CompleteMealSuggestion(
                id = "ai_meal_${idx}_${mealDto.title.hashCode()}",
                title = mealDto.title.trim().ifBlank { "AI Balanced Meal ${idx + 1}" },
                subtitle = mealDto.subtitle.trim().ifBlank { "Tailored by Gemini 4 Hydrogen" },
                suggestedSlot = preferredSlot,
                ingredients = ingredients,
                totalNutrients = total,
                coveredMissingNutrients = covered.take(8),
                avoidedHighNutrientsRespected = avoidedHighNutrients,
                maxAvoidedRdaPercentAdded = maxAvoidedPct,
                absorptionSynergyNote = mealDto.absorptionSynergyNote.trim()
                    .ifBlank { "Balanced whole-food pairing for optimal micronutrient bioavailability." },
                score = gapScore - (if (maxAvoidedPct > 15) (maxAvoidedPct / 100.0) * 2.0 else 0.0),
                isAiGenerated = true,
                prepTip = mealDto.prepTip.trim().takeIf { it.isNotBlank() }
            )
        }

        // Prefer meals that strictly respect avoided high nutrients (<= 20% RDA) when available
        val safeMeals = mapped.filter { avoidedHighNutrients.isEmpty() || it.maxAvoidedRdaPercentAdded <= 20 }
        return (safeMeals.ifEmpty { mapped }).sortedByDescending { it.score }
    }
}
