package com.nutrilearn.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nutrilearn.app.domain.model.NutrientProgress
import com.nutrilearn.app.domain.model.NutrientType

@Entity(tableName = "nutrient_progress")
data class NutrientProgressEntity(
    @PrimaryKey val nutrientType: NutrientType,
    val isMastered: Boolean = false,
    val lastReviewedAtMillis: Long? = null
) {
    fun toDomain(): NutrientProgress = NutrientProgress(
        type = nutrientType,
        isMastered = isMastered,
        lastReviewedAtMillis = lastReviewedAtMillis
    )
}
