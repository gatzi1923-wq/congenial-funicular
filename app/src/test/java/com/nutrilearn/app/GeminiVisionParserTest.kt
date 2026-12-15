package com.nutrilearn.app

import com.nutrilearn.app.data.remote.gemini.CreateInteractionRequest
import com.nutrilearn.app.data.remote.gemini.GeminiMealSuggestionParser
import com.nutrilearn.app.data.remote.gemini.GeminiMicroEstimator
import com.nutrilearn.app.data.remote.gemini.GeminiVisionParser
import com.nutrilearn.app.data.remote.gemini.InteractionContentBlock
import com.nutrilearn.app.data.remote.gemini.InteractionGenerationConfig
import com.nutrilearn.app.data.remote.gemini.InteractionResponse
import com.nutrilearn.app.data.remote.gemini.InteractionStep
import com.nutrilearn.app.data.remote.gemini.TextResponseFormat
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.ui.logfood.vision.MealVisionViewModel
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.SocketTimeoutException

class GeminiVisionParserTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun extractsAndParsesInteractionsApiStructuredJsonOutput() {
        val interactionsEnvelope = """
            {
              "id": "v1_test_123",
              "status": "completed",
              "model": "gemini-4-hydrogen",
              "steps": [
                {
                  "type": "model_output",
                  "content": [
                    {
                      "type": "text",
                      "text": "{\"meal_title\":\"Pan-Seared Chicken Thighs with Potatoes & Broccoli\",\"items\":[{\"name\":\"Chicken Thigh (skin-on, cooked)\",\"estimated_grams\":220,\"confidence\":0.91,\"kcal\":506,\"protein_g\":52.8,\"carbs_g\":0.0,\"fat_g\":31.9,\"key_micronutrients\":{\"zinc_mg\":4.2,\"vitamin_b6_mg\":0.9,\"iron_mg\":2.4}}]}"
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val response = json.decodeFromString<InteractionResponse>(interactionsEnvelope)
        val rawText = GeminiVisionParser.extractModelOutputText(response)
        assertNotNull(rawText)

        val analysis = GeminiVisionParser.parseMealVisionJson(
            rawJson = rawText!!,
            photoUri = "file:///tmp/meal.jpg",
            modelUsed = "gemini-4-hydrogen",
            isDemo = false
        )

        assertEquals("Pan-Seared Chicken Thighs with Potatoes & Broccoli", analysis.mealTitle)
        assertEquals(1, analysis.items.size)
        val chicken = analysis.items.first()
        assertEquals(220.0, chicken.estimatedGrams, 0.01)
        assertEquals(0.91f, chicken.confidence, 0.001f)
        assertEquals(506.0, chicken.currentNutrients.kcal, 0.01)
        assertEquals(4.2, chicken.currentNutrients.amountOf(NutrientType.ZINC), 0.01)
        assertEquals(0.9, chicken.currentNutrients.amountOf(NutrientType.VITAMIN_B6), 0.01)
        assertEquals(2.4, chicken.currentNutrients.amountOf(NutrientType.IRON), 0.01)

        // Verify live scaling when user edits grams from 220g -> 110g (50%)
        val halved = chicken.copy(editedGrams = 110.0)
        assertEquals(253.0, halved.currentNutrients.kcal, 0.01)
        assertEquals(2.1, halved.currentNutrients.amountOf(NutrientType.ZINC), 0.01)
    }

    @Test
    fun wireJsonSerialization_omitsNullFieldsAndAvoidsAdditionalProperties() {
        val request = CreateInteractionRequest(
            model = "gemini-4-hydrogen",
            store = false,
            systemInstruction = "Return JSON.",
            input = listOf(
                InteractionStep(
                    type = "user_input",
                    content = listOf(
                        InteractionContentBlock(type = "text", text = "Suggest 3 meals."),
                        InteractionContentBlock(type = "image", data = "AAAA", mimeType = "image/jpeg")
                    )
                )
            ),
            generationConfig = InteractionGenerationConfig(thinkingLevel = "low"),
            responseFormat = TextResponseFormat(
                type = "text",
                mimeType = "application/json",
                schema = GeminiMealSuggestionParser.mealSuggestionsJsonSchema
            )
        )

        val serialized = GeminiVisionParser.wireJson.encodeToString(request)
        assertTrue("v1 input must wrap blocks in user_input step", serialized.contains("\"type\":\"user_input\""))
        assertTrue("Request must set thinking_level=low", serialized.contains("\"thinking_level\":\"low\""))
        assertFalse("Text block must not serialize null data/mime_type", serialized.contains("\"data\":null"))
        assertFalse("Text block must not serialize null mime_type", serialized.contains("\"mime_type\":null"))
        assertFalse("Image block must not serialize null text", serialized.contains("\"text\":null"))
        assertFalse("Schema must not contain additionalProperties", serialized.contains("additionalProperties"))
        assertTrue("Schema must explicitly list canonical vitamin_d_mcg", serialized.contains("\"vitamin_d_mcg\""))
        assertTrue("Schema must explicitly list canonical zinc_mg", serialized.contains("\"zinc_mg\""))

        val visionSchemaStr = GeminiVisionParser.wireJson.encodeToString(GeminiVisionParser.mealVisionJsonSchema)
        assertFalse("Vision schema must not contain additionalProperties", visionSchemaStr.contains("additionalProperties"))

        val timeoutMsg = GeminiVisionParser.formatApiError(SocketTimeoutException("timeout"))
        assertTrue(timeoutMsg.contains("Ultra-Fast"))
    }

    @Test
    fun buildUserPrompt_injectsOptionalContextInEnglishAndGermanAndOmitsWhenBlank() {
        val enBlank = GeminiVisionParser.buildUserPrompt(AppLanguage.ENGLISH, "   ")
        assertFalse("Blank context must not append user context header", enBlank.contains("User-provided meal context"))

        val enWithSoup = GeminiVisionParser.buildUserPrompt(
            AppLanguage.ENGLISH,
            "This is red lentil soup with carrots and olive oil"
        )
        assertTrue(enWithSoup.contains("User-provided meal context:"))
        assertTrue(enWithSoup.contains("This is red lentil soup with carrots and olive oil"))

        val deWithSoup = GeminiVisionParser.buildUserPrompt(
            AppLanguage.GERMAN,
            "Das ist eine rote Linsensuppe"
        )
        assertTrue(deWithSoup.contains("German (Deutsch)"))
        assertTrue(deWithSoup.contains("Das ist eine rote Linsensuppe"))
    }

    @Test
    fun buildTextOnlyPrompt_andWireRequest_workWithoutImageInEnglishAndGerman() {
        val enPrompt = GeminiVisionParser.buildTextOnlyPrompt(
            AppLanguage.ENGLISH,
            "  Two scrambled eggs, sourdough toast with butter, and a large oat latte  "
        )
        assertTrue(enPrompt.contains("User meal description:"))
        assertTrue(enPrompt.contains("Two scrambled eggs, sourdough toast with butter, and a large oat latte"))
        assertFalse(enPrompt.contains("meal photo"))

        val dePrompt = GeminiVisionParser.buildTextOnlyPrompt(
            AppLanguage.GERMAN,
            "Eine Schüssel rote Linsensuppe mit zwei Scheiben Brot"
        )
        assertTrue(dePrompt.contains("German (Deutsch)"))
        assertTrue(dePrompt.contains("Eine Schüssel rote Linsensuppe mit zwei Scheiben Brot"))

        val request = CreateInteractionRequest(
            model = "gemini-4-hydrogen",
            store = false,
            systemInstruction = GeminiVisionParser.TEXT_ONLY_SYSTEM_PROMPT,
            input = listOf(
                InteractionStep(
                    type = "user_input",
                    content = listOf(
                        InteractionContentBlock(type = "text", text = enPrompt)
                    )
                )
            ),
            generationConfig = InteractionGenerationConfig(thinkingLevel = "low"),
            responseFormat = TextResponseFormat(
                type = "text",
                mimeType = "application/json",
                schema = GeminiVisionParser.mealVisionJsonSchema
            )
        )
        val serialized = GeminiVisionParser.wireJson.encodeToString(request)
        assertFalse("Text-only request must not contain an image block", serialized.contains("\"type\":\"image\""))
        assertTrue("Text-only request must contain text block", serialized.contains("\"type\":\"text\""))
        assertTrue("Text-only system prompt must be serialized", serialized.contains("no photo is attached"))
    }

    @Test
    fun mergeDictatedText_appendsCleanlyWithoutDuplicateSpaces() {
        assertEquals(
            "Red lentil soup",
            MealVisionViewModel.mergeDictatedText("", "  Red lentil soup  ")
        )
        assertEquals(
            "Red lentil soup with two slices of bread",
            MealVisionViewModel.mergeDictatedText("Red lentil soup", "with two slices of bread")
        )
        assertEquals(
            "Red lentil soup and orange juice",
            MealVisionViewModel.mergeDictatedText("Red lentil soup ", "and orange juice")
        )
        assertEquals(
            "Existing note",
            MealVisionViewModel.mergeDictatedText("Existing note", "   ")
        )
    }

    @Test
    fun vitaminK2AliasesPromptsAndParsersSumK1AndK2() {
        // Alias resolution covers K1, K2, menaquinones, MK-4, MK-7
        listOf(
            "vitamin_k_mcg", "vitamin_k1_mcg", "vitamin_k2_mcg",
            "menaquinone_mcg", "menaquinone-7", "mk7_mcg", "mk-4", "phylloquinone"
        ).forEach { alias ->
            assertEquals("Expected $alias -> VITAMIN_K", NutrientType.VITAMIN_K, NutrientType.fromAlias(alias))
        }

        // Prompts explicitly instruct Gemini to include K2 menaquinones
        assertTrue(GeminiVisionParser.SYSTEM_PROMPT.contains("Vitamin K2"))
        assertTrue(GeminiVisionParser.TEXT_ONLY_SYSTEM_PROMPT.contains("Vitamin K2"))
        assertTrue(GeminiMealSuggestionParser.SYSTEM_PROMPT.contains("Vitamin K2"))

        // Meal vision parser sums separate K1 + K2 keys
        val visionJson = """
            {
              "meal_title": "Gouda Omelette",
              "items": [
                {
                  "name": "Gouda Cheese",
                  "estimated_grams": 50,
                  "confidence": 0.9,
                  "kcal": 178,
                  "protein_g": 12.5,
                  "carbs_g": 1.1,
                  "fat_g": 13.7,
                  "key_micronutrients": {
                    "vitamin_k1_mcg": 3.0,
                    "vitamin_k2_mcg": 31.0
                  }
                }
              ]
            }
        """.trimIndent()
        val parsed = GeminiVisionParser.parseMealVisionJson(visionJson, null, "gemini-4-hydrogen")
        assertEquals(34.0, parsed.items.first().currentNutrients.amountOf(NutrientType.VITAMIN_K), 0.01)

        // Micro estimator also sums K1 + K2 keys
        val estJson = """{"micronutrients_per_100": {"vitamin_k1_mcg": 7.0, "mk4_mcg": 14.0}}"""
        val estMicros = GeminiMicroEstimator.parseEstimateJson(estJson)
        assertEquals(21.0, estMicros[NutrientType.VITAMIN_K] ?: 0.0, 0.01)
    }

    @Test
    fun mealVisionSchemaRequiresAll24MicrosAndEnrichesSparseWholeFoodResponses() {
        // 1. Schema requires all 24 canonical micronutrients so Gemini evaluates every tracked nutrient
        val completeSchemaStr = GeminiVisionParser.wireJson.encodeToString(GeminiVisionParser.completeMicronutrientsSchema)
        assertTrue("Schema must have required list", completeSchemaStr.contains("\"required\""))
        assertTrue("Schema must require phosphorus_mg", completeSchemaStr.contains("\"phosphorus_mg\""))
        assertTrue("Schema must require potassium_mg", completeSchemaStr.contains("\"potassium_mg\""))
        assertTrue("Schema must require vitamin_d_mcg", completeSchemaStr.contains("\"vitamin_d_mcg\""))

        val visionPromptEn = GeminiVisionParser.buildUserPrompt(AppLanguage.ENGLISH)
        assertFalse("Prompt must no longer cap at top 5-8 micros", visionPromptEn.contains("5-8"))
        assertTrue("Prompt must request all 24 tracked micronutrients", visionPromptEn.contains("all 24 tracked micronutrients"))

        // 2. Regression test: Fried Pike ("Gebratener Hecht") returning only B12, Selenium, Manganese
        val sparsePikeJson = """
            {
              "meal_title": "Gebratener Hecht",
              "items": [
                {
                  "name": "Gebratener Hecht",
                  "estimated_grams": 200,
                  "confidence": 0.90,
                  "kcal": 240,
                  "protein_g": 38.0,
                  "carbs_g": 0.0,
                  "fat_g": 8.0,
                  "key_micronutrients": {
                    "vitamin_b12_mcg": 3.6,
                    "selenium_mcg": 25.0,
                    "manganese_mg": 0.4
                  }
                }
              ]
            }
        """.trimIndent()
        val pikeAnalysis = GeminiVisionParser.parseMealVisionJson(sparsePikeJson, null, "gemini-4-hydrogen", isDemo = false)
        val pike = pikeAnalysis.items.first().currentNutrients
        // Gemini's original estimates are preserved verbatim
        assertEquals(3.6, pike.amountOf(NutrientType.VITAMIN_B12), 0.01)
        assertEquals(25.0, pike.amountOf(NutrientType.SELENIUM), 0.01)
        assertEquals(0.4, pike.amountOf(NutrientType.MANGANESE), 0.01)
        // Missing fish baseline nutrients are filled proportionally for 200g
        assertTrue("Expected >= 15 micronutrients after enrichment, got ${pike.micronutrients.size}", pike.micronutrients.size >= 15)
        assertTrue("Expected Phosphorus > 300mg for 200g pike", pike.amountOf(NutrientType.PHOSPHORUS) > 300.0)
        assertTrue("Expected Potassium > 500mg for 200g pike", pike.amountOf(NutrientType.POTASSIUM) > 500.0)
        assertTrue("Expected Vitamin D > 1.5mcg for 200g pike", pike.amountOf(NutrientType.VITAMIN_D) > 1.5)
        assertTrue("Expected Magnesium > 50mg for 200g pike", pike.amountOf(NutrientType.MAGNESIUM) > 50.0)

        // 3. Guard: non-nutritive drinks like Cola must NEVER get fabricated micronutrients
        val colaJson = """
            {
              "meal_title": "Cola",
              "items": [
                {
                  "name": "Sparkling Cola",
                  "estimated_grams": 250,
                  "confidence": 0.95,
                  "kcal": 105,
                  "protein_g": 0.0,
                  "carbs_g": 26.5,
                  "fat_g": 0.0,
                  "key_micronutrients": {}
                }
              ]
            }
        """.trimIndent()
        val cola = GeminiVisionParser.parseMealVisionJson(colaJson, null, "gemini-4-hydrogen", isDemo = false)
        assertTrue("Cola must remain at 0 micronutrients", cola.items.first().currentNutrients.micronutrients.isEmpty())
    }
}
