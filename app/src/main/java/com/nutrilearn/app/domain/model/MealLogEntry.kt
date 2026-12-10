package com.nutrilearn.app.domain.model

import kotlinx.serialization.Serializable
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

@Serializable
enum class MealSlot(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snack");

    companion object {
        /** Natural daily display order on TodayScreen (keeps enum ordinals/serialization unchanged). */
        val displayOrder: List<MealSlot> = listOf(BREAKFAST, LUNCH, SNACK, DINNER)

        /**
         * Classifies a meal slot based on local hour of day (0..23):
         * - 05:00..10:59 -> Breakfast
         * - 11:00..14:59 -> Lunch
         * - 15:00..17:59 -> Snack
         * - 18:00..21:59 -> Dinner
         * - 22:00..04:59 -> Snack (late-night / early-morning)
         */
        fun forHour(hourOfDay: Int): MealSlot = when (hourOfDay) {
            in 5..10 -> BREAKFAST
            in 11..14 -> LUNCH
            in 15..17 -> SNACK
            in 18..21 -> DINNER
            else -> SNACK
        }

        fun forTimestamp(
            epochMillis: Long,
            zoneId: ZoneId = ZoneId.systemDefault()
        ): MealSlot {
            val hour = Instant.ofEpochMilli(epochMillis).atZone(zoneId).hour
            return forHour(hour)
        }

        fun forNow(clock: Clock = Clock.systemDefaultZone()): MealSlot =
            forHour(Instant.now(clock).atZone(clock.zone).hour)
    }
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
