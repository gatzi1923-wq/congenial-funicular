package com.nutrilearn.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientProfile

@Entity(
    tableName = "meal_logs",
    indices = [Index(value = ["epochDay"])]
)
data class MealLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val epochDay: Long,
    val loggedAtMillis: Long,
    val mealSlot: MealSlot,
    val foodName: String,
    val foodId: Long? = null,
    val gramsOrMl: Double,
    val unit: String = "g",
    val mixSummary: String? = null,
    val photoUri: String? = null,
    val nutrients: NutrientProfile
) {
    fun toDomain(): MealLogEntry = MealLogEntry(
        id = id,
        epochDay = epochDay,
        loggedAtMillis = loggedAtMillis,
        mealSlot = mealSlot,
        foodName = foodName,
        foodId = foodId,
        gramsOrMl = gramsOrMl,
        unit = unit,
        mixSummary = mixSummary,
        photoUri = photoUri,
        nutrients = nutrients
    )

    companion object {
        fun fromDomain(entry: MealLogEntry): MealLogEntity = MealLogEntity(
            id = entry.id,
            epochDay = entry.epochDay,
            loggedAtMillis = entry.loggedAtMillis,
            mealSlot = entry.mealSlot,
            foodName = entry.foodName,
            foodId = entry.foodId,
            gramsOrMl = entry.gramsOrMl,
            unit = entry.unit,
            mixSummary = entry.mixSummary,
            photoUri = entry.photoUri,
            nutrients = entry.nutrients
        )
    }
}
