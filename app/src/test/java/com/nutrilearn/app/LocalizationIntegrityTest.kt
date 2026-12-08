package com.nutrilearn.app

import com.nutrilearn.app.data.local.seed.FoodSeedData
import com.nutrilearn.app.data.local.seed.FoodSeedDataExtended
import com.nutrilearn.app.data.local.seed.NutrientEncyclopediaData
import com.nutrilearn.app.data.remote.gemini.GeminiMealSuggestionParser
import com.nutrilearn.app.domain.calculator.MealSuggestionEngine
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.i18n.FoodGermanCatalog
import com.nutrilearn.app.domain.i18n.MealTemplatesDe
import com.nutrilearn.app.domain.i18n.localizedName
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalizationIntegrityTest {

    @Test
    fun `every seeded food and category has a German translation`() {
        val allFoods = FoodSeedData.initialFoods + FoodSeedDataExtended.extendedFoods
        val missingFoods = allFoods
            .map { it.name }
            .filter { FoodGermanCatalog.foodNamesDe[it].isNullOrBlank() }

        assertTrue(
            "All ${allFoods.size} seeded foods must have German names, missing: $missingFoods",
            missingFoods.isEmpty()
        )

        val missingCategories = allFoods
            .map { it.category }
            .distinct()
            .filter { FoodGermanCatalog.categoriesDe[it].isNullOrBlank() }

        assertTrue(
            "All food categories must have German translations, missing: $missingCategories",
            missingCategories.isEmpty()
        )
    }

    @Test
    fun `every micronutrient has complete German encyclopedia article and quiz`() {
        val deArticles = NutrientEncyclopediaData.articles(AppLanguage.GERMAN)
        assertEquals(NutrientType.entries.size, deArticles.size)

        NutrientType.entries.forEach { type ->
            val article = NutrientEncyclopediaData.get(type, AppLanguage.GERMAN)
            assertNotNull(article)
            assertTrue("${type.name} German name blank", type.localizedName(AppLanguage.GERMAN).isNotBlank())
            assertTrue("${type.name} tagline blank", article.tagline.isNotBlank())
            assertTrue("${type.name} whatItDoes blank", article.whatItDoes.isNotBlank())
            assertTrue("${type.name} whyItMatters blank", article.whyItMatters.isNotBlank())
            assertTrue("${type.name} absorptionTip blank", article.absorptionTip.isNotBlank())
            assertTrue("${type.name} enhancers empty", article.absorptionEnhancers.isNotEmpty())
            assertTrue("${type.name} inhibitors empty", article.absorptionInhibitors.isNotEmpty())
            assertTrue("${type.name} deficiencySigns empty", article.deficiencySigns.isNotEmpty())
            assertTrue("${type.name} excessNote blank", article.excessNote.isNotBlank())
            assertEquals("${type.name} quiz must have 4 options", 4, article.quizOptions.size)
            assertTrue(
                "${type.name} quiz index out of range",
                article.correctOptionIndex in 0 until article.quizOptions.size
            )
            assertTrue("${type.name} quiz explanation blank", article.quizExplanation.isNotBlank())
        }
    }

    @Test
    fun `bilingual search matches both German and English food queries`() {
        val allFoods = FoodSeedData.initialFoods + FoodSeedDataExtended.extendedFoods

        val salmonMatchesDe = allFoods.filter { FoodGermanCatalog.matchesQuery(it, "Lachs") }
        assertTrue(salmonMatchesDe.any { it.name == "Atlantic Salmon (Baked)" })

        val pepperMatchesDe = allFoods.filter { FoodGermanCatalog.matchesQuery(it, "Paprika") }
        assertTrue(pepperMatchesDe.any { it.name == "Red Bell Pepper (Raw)" })

        val beefMatchesDe = allFoods.filter { FoodGermanCatalog.matchesQuery(it, "Rinderfilet") }
        assertTrue(beefMatchesDe.any { it.name == "Beef Tenderloin / Filet (Cooked)" })

        val categoryMatchesDe = allFoods.filter { FoodGermanCatalog.matchesQuery(it, "Gemüse") }
        assertTrue(categoryMatchesDe.size >= 15)

        val englishMatches = allFoods.filter { FoodGermanCatalog.matchesQuery(it, "Salmon") }
        assertTrue(englishMatches.any { it.name == "Atlantic Salmon (Baked)" })
    }

    @Test
    fun `offline meal suggestions and Gemini prompt localize cleanly to German`() {
        val allFoods = FoodSeedData.initialFoods + FoodSeedDataExtended.extendedFoods
        val summary = NutritionCalculator.aggregateDay(20020L, emptyList(), DailyTargets())

        assertEquals(15, MealTemplatesDe.byTemplateId.size)

        val deResult = MealSuggestionEngine.suggestCompleteMeals(
            summary = summary,
            availableFoods = allFoods,
            maxResults = 4,
            language = AppLanguage.GERMAN
        )
        assertTrue(deResult.suggestions.isNotEmpty())
        val firstTitle = deResult.suggestions.first().title
        assertFalse(
            "German meal suggestion should not use untranslated English title: $firstTitle",
            firstTitle.startsWith("Baked ") || firstTitle.startsWith("Grilled ") || firstTitle.startsWith("Custom Gap-Closer")
        )

        val promptDe = GeminiMealSuggestionParser.buildUserPrompt(
            summary = summary,
            missingNutrients = listOf(NutrientType.VITAMIN_D, NutrientType.MAGNESIUM),
            avoidedHighNutrients = emptyList(),
            preferredSlot = MealSlot.DINNER,
            userNote = "schnelles Abendessen",
            language = AppLanguage.GERMAN
        )
        assertTrue(promptDe.contains("German (Deutsch)"))
        assertTrue(promptDe.contains("exact English schema names"))
    }
}
