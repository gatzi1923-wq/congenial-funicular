package com.nutrilearn.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class MealSlot(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snack")
}

data class MealLogEntry(
    val id: Long = 0L,
    val epochDay: Long,
    val loggedAtMillis: Long = System.currentTimeMillis(),
    val mealSlot: MealSlot,
    val foodName: String,
    val foodId: Long? = null,
    val gramsOrMl: Double,
    val unit: String = "g",
    val mixSummary: String? = null,
    val photoUri: String? = null,
    val nutrients: NutrientProfile
)
