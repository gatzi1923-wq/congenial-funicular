package com.nutrilearn.app.data.repository

import com.nutrilearn.app.data.local.dao.FoodDao
import com.nutrilearn.app.data.local.entity.FoodItemEntity
import com.nutrilearn.app.data.local.seed.FoodSeedData
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.repository.FoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FoodRepositoryImpl(
    private val foodDao: FoodDao
) : FoodRepository {

    private val seedMutex = Mutex()

    override fun observeAllFoods(): Flow<List<FoodItem>> =
        foodDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun searchFoods(query: String): Flow<List<FoodItem>> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty()) {
            observeAllFoods()
        } else {
            foodDao.search(trimmed).map { list -> list.map { it.toDomain() } }
        }
    }

    override suspend fun getFoodById(id: Long): FoodItem? =
        foodDao.getById(id)?.toDomain()

    override suspend fun getFoodByBarcode(barcode: String): FoodItem? =
        foodDao.getByBarcode(barcode)?.toDomain()

    override suspend fun saveCustomFood(food: FoodItem): Long =
        foodDao.insert(FoodItemEntity.fromDomain(food))

    override suspend fun getTopFoodsForNutrient(type: NutrientType, limit: Int): List<FoodItem> {
        ensureSeeded()
        return foodDao.getAllSnapshot()
            .map { it.toDomain() }
            .filter { it.nutrientsPer100.amountOf(type) > 0.0 }
            .sortedByDescending { it.nutrientsPer100.amountOf(type) }
            .take(limit)
    }

    override suspend fun ensureSeeded() {
        seedMutex.withLock {
            val existingNames = foodDao.getAllSnapshot().map { it.name }.toSet()
            val missingSeeds = FoodSeedData.initialFoods
                .filter { it.name !in existingNames }
                .map { FoodItemEntity.fromDomain(it) }
            if (missingSeeds.isNotEmpty()) {
                foodDao.insertAll(missingSeeds)
            }
        }
    }
}
