package com.nutrilearn.app

import com.nutrilearn.app.data.local.seed.FoodFactCatalog
import com.nutrilearn.app.data.local.seed.NutrientEncyclopediaData
import com.nutrilearn.app.data.remote.gemini.FoodFactDeepDiveRepository
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.ui.widget.WidgetSnapshotBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodFactCatalogTest {

    @Test
    fun catalogHasCompleteUniqueBilingualFactsWithVerifiedHttpsSources() {
        val enFacts = FoodFactCatalog.all(AppLanguage.ENGLISH)
        val deFacts = FoodFactCatalog.all(AppLanguage.GERMAN)

        assertTrue("Expected at least 45 curated facts, found ${enFacts.size}", enFacts.size >= 45)
        assertEquals(enFacts.size, deFacts.size)
        assertEquals(enFacts.size, enFacts.map { it.id }.toSet().size)

        enFacts.zip(deFacts).forEach { (en, de) ->
            assertEquals(en.id, de.id)
            assertEquals(en.emoji, de.emoji)
            assertTrue("Emoji blank for ${en.id}", en.emoji.isNotBlank())
            assertEquals(en.relatedNutrient, de.relatedNutrient)
            assertEquals(en.sourceUrl, de.sourceUrl)
            assertTrue("EN title blank for ${en.id}", en.title.isNotBlank())
            assertTrue("DE title blank for ${de.id}", de.title.isNotBlank())
            assertTrue("EN body blank for ${en.id}", en.body.length >= 40)
            assertTrue("DE body blank for ${de.id}", de.body.length >= 40)
            assertTrue("Source org blank for ${en.id}", en.sourceOrganization.isNotBlank())
            assertTrue("Source title blank for ${en.id}", en.sourceTitle.isNotBlank())
            assertTrue("Source URL invalid for ${en.id}: ${en.sourceUrl}", en.sourceUrl.startsWith("https://"))
        }
    }

    @Test
    fun dailySelectionIsDeterministicAndCyclesCleanly() {
        val dayA = 20819L
        val factEn = FoodFactCatalog.factForEpochDay(dayA, AppLanguage.ENGLISH)
        val factDe = FoodFactCatalog.factForEpochDay(dayA, AppLanguage.GERMAN)
        assertEquals(factEn.id, factDe.id)

        val nextDayFact = FoodFactCatalog.factForEpochDay(dayA + 1L, AppLanguage.ENGLISH)
        assertNotEquals(factEn.id, nextDayFact.id)

        val nextViaBrowse = FoodFactCatalog.nextAfter(factEn.id, AppLanguage.ENGLISH)
        assertNotEquals(factEn.id, nextViaBrowse.id)

        // Wrap around the last item returns the first item
        val all = FoodFactCatalog.all(AppLanguage.ENGLISH)
        assertEquals(all.first().id, FoodFactCatalog.nextAfter(all.last().id, AppLanguage.ENGLISH).id)
    }

    @Test
    fun deepDiveParserParsesJsonAndHandlesMarkdownFences() {
        val sampleJson = """
            ```json
            {
              "why_it_works": "Vitamin C reduces ferric iron to soluble ferrous iron in the stomach.",
              "how_to_apply": [
                "Squeeze fresh lemon over lentil soup.",
                "Add red bell pepper to spinach salads."
              ],
              "key_nuance": "Wait 60 minutes before drinking black tea or coffee."
            }
            ```
        """.trimIndent()

        val parsed = FoodFactDeepDiveRepository.parseDeepDiveJson(
            rawJson = sampleJson,
            factId = "vitc_plant_iron",
            language = AppLanguage.ENGLISH
        )
        assertEquals("vitc_plant_iron", parsed.factId)
        assertEquals("en", parsed.languageCode)
        assertTrue(parsed.whyItWorks.contains("ferrous iron"))
        assertEquals(2, parsed.howToApply.size)
        assertTrue(parsed.keyNuance.contains("60 minutes"))
    }

    @Test
    fun widgetSnapshotIncludesDailyFoodFactMatchingLanguage() {
        val summary = NutritionCalculator.aggregateDay(20819L, emptyList(), DailyTargets())
        val snapshot = WidgetSnapshotBuilder.build(
            summary = summary,
            progressMap = emptyMap(),
            articles = NutrientEncyclopediaData.articles(AppLanguage.GERMAN),
            epochDay = 20819L,
            language = AppLanguage.GERMAN
        )
        val expected = FoodFactCatalog.factForEpochDay(20819L, AppLanguage.GERMAN)
        assertEquals(expected.id, snapshot.dailyFoodFact.id)
        assertEquals(expected.title, snapshot.dailyFoodFact.title)
    }
}
