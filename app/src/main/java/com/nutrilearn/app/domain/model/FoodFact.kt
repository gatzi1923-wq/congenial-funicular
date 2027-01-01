package com.nutrilearn.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class FoodFactCategory {
    ABSORPTION,
    PREPARATION,
    STORAGE_FRESHNESS,
    FOOD_SYNERGY,
    METABOLISM;

    fun localizedLabel(language: AppLanguage): String = when (this) {
        ABSORPTION -> if (language == AppLanguage.GERMAN) "Aufnahme" else "Absorption"
        PREPARATION -> if (language == AppLanguage.GERMAN) "Zubereitung" else "Kitchen Prep"
        STORAGE_FRESHNESS -> if (language == AppLanguage.GERMAN) "Lagerung & Frische" else "Freshness"
        FOOD_SYNERGY -> if (language == AppLanguage.GERMAN) "Nährstoff-Synergie" else "Food Synergy"
        METABOLISM -> if (language == AppLanguage.GERMAN) "Stoffwechsel" else "Metabolism"
    }
}

data class FoodFact(
    val id: String,
    val emoji: String,
    val title: String,
    val body: String,
    val category: FoodFactCategory,
    val relatedNutrient: NutrientType,
    val sourceOrganization: String,
    val sourceTitle: String,
    val sourceUrl: String
)

@Serializable
data class FoodFactDeepDive(
    val factId: String,
    val languageCode: String,
    val whyItWorks: String,
    val howToApply: List<String>,
    val keyNuance: String
)
