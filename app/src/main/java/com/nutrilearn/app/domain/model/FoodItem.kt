package com.nutrilearn.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class FoodSource {
    SEEDED,
    CUSTOM,
    OPEN_FOOD_FACTS,
    AI_VISION
}

data class FoodItem(
    val id: Long = 0L,
    val name: String,
    val brand: String? = null,
    val category: String = "Whole Foods",
    val per100Unit: String = "g",
    val defaultServingLabel: String = "100 g",
    val defaultServingGrams: Double = 100.0,
    val barcode: String? = null,
    val source: FoodSource = FoodSource.SEEDED,
    val nutrientsPer100: NutrientProfile
)
