package com.nutrilearn.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.model.NutrientProfile

@Entity(
    tableName = "foods",
    indices = [Index(value = ["name"]), Index(value = ["barcode"])]
)
data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val brand: String? = null,
    val category: String = "Whole Foods",
    val per100Unit: String = "g",
    val defaultServingLabel: String = "100 g",
    val defaultServingGrams: Double = 100.0,
    val barcode: String? = null,
    val source: FoodSource = FoodSource.SEEDED,
    val nutrientsPer100: NutrientProfile
) {
    fun toDomain(): FoodItem = FoodItem(
        id = id,
        name = name,
        brand = brand,
        category = category,
        per100Unit = per100Unit,
        defaultServingLabel = defaultServingLabel,
        defaultServingGrams = defaultServingGrams,
        barcode = barcode,
        source = source,
        nutrientsPer100 = nutrientsPer100
    )

    companion object {
        fun fromDomain(item: FoodItem): FoodItemEntity = FoodItemEntity(
            id = item.id,
            name = item.name,
            brand = item.brand,
            category = item.category,
            per100Unit = item.per100Unit,
            defaultServingLabel = item.defaultServingLabel,
            defaultServingGrams = item.defaultServingGrams,
            barcode = item.barcode,
            source = item.source,
            nutrientsPer100 = item.nutrientsPer100
        )
    }
}
