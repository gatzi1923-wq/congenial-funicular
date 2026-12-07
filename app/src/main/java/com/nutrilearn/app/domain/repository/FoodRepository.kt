package com.nutrilearn.app.domain.repository

import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.NutrientType
import kotlinx.coroutines.flow.Flow

interface FoodRepository {
    fun observeAllFoods(): Flow<List<FoodItem>>
    fun searchFoods(query: String): Flow<List<FoodItem>>
    suspend fun getFoodById(id: Long): FoodItem?
    suspend fun getFoodByBarcode(barcode: String): FoodItem?
    suspend fun saveCustomFood(food: FoodItem): Long
    suspend fun getTopFoodsForNutrient(type: NutrientType, limit: Int = 6): List<FoodItem>
    suspend fun ensureSeeded()
}
