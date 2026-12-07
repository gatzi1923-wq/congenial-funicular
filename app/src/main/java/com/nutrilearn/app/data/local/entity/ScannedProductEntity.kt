package com.nutrilearn.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.model.NutrientProfile

@Entity(tableName = "scanned_products")
data class ScannedProductEntity(
    @PrimaryKey val barcode: String,
    val name: String,
    val brand: String? = null,
    val servingLabel: String = "100 g",
    val servingGrams: Double = 100.0,
    val per100Unit: String = "g",
    val source: FoodSource = FoodSource.OPEN_FOOD_FACTS,
    val nutrientsPer100: NutrientProfile,
    val cachedAtMillis: Long = System.currentTimeMillis()
) {
    fun toFoodItem(): FoodItem = FoodItem(
        id = 0L,
        name = name,
        brand = brand,
        category = "Scanned Products",
        per100Unit = per100Unit,
        defaultServingLabel = servingLabel,
        defaultServingGrams = servingGrams,
        barcode = barcode,
        source = source,
        nutrientsPer100 = nutrientsPer100
    )

    companion object {
        fun fromFoodItem(food: FoodItem): ScannedProductEntity = ScannedProductEntity(
            barcode = food.barcode.orEmpty(),
            name = food.name,
            brand = food.brand,
            servingLabel = food.defaultServingLabel,
            servingGrams = food.defaultServingGrams,
            per100Unit = food.per100Unit,
            source = food.source,
            nutrientsPer100 = food.nutrientsPer100,
            cachedAtMillis = System.currentTimeMillis()
        )
    }
}
