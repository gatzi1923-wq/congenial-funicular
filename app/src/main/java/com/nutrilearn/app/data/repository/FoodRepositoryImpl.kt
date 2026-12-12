package com.nutrilearn.app.data.repository

import com.nutrilearn.app.data.local.dao.FoodDao
import com.nutrilearn.app.data.local.entity.FoodItemEntity
import com.nutrilearn.app.data.local.seed.FoodSeedData
import com.nutrilearn.app.data.remote.openfoodfacts.MicronutrientEnrichmentEngine
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.repository.FoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FoodRepositoryImpl(
    private val foodDao: FoodDao,
    private val onFoodSaved: suspend () -> Unit = {}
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

    override suspend fun saveCustomFood(food: FoodItem): Long {
        val id = foodDao.insert(FoodItemEntity.fromDomain(food))
        onFoodSaved()
        return id
    }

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
            val snapshot = foodDao.getAllSnapshot()
            val existingNames = snapshot.map { it.name }.toSet()
            val missingSeeds = FoodSeedData.initialFoods
                .filter { it.name !in existingNames }
                .map { FoodItemEntity.fromDomain(it) }
            if (missingSeeds.isNotEmpty()) {
                foodDao.insertAll(missingSeeds)
            }

            // Silently refresh existing SEEDED foods when curated nutrient data improves
            // (e.g. adding Vitamin K2 menaquinones to cheeses, eggs, dairy, meats & fermented foods),
            // preserving existing IDs and never touching CUSTOM or OPEN_FOOD_FACTS items.
            val seedByName = FoodSeedData.initialFoods.associateBy { it.name }
            val updatedSeeds = snapshot
                .filter { it.source == FoodSource.SEEDED }
                .mapNotNull { existing ->
                    val latest = seedByName[existing.name] ?: return@mapNotNull null
                    if (existing.nutrientsPer100 != latest.nutrientsPer100) {
                        FoodItemEntity.fromDomain(latest.copy(id = existing.id))
                    } else {
                        null
                    }
                }
            if (updatedSeeds.isNotEmpty()) {
                foodDao.insertAll(updatedSeeds)
            }

            // Silently re-enrich previously scanned OpenFoodFacts items that had <= 2 micros
            // (including older "Label only (0/1 micros)" and "Minimal natural micronutrients" entries).
            val staleScanned = snapshot
                .filter { it.source == FoodSource.OPEN_FOOD_FACTS }
                .map { it.toDomain() }
                .filter { MicronutrientEnrichmentEngine.isStaleUnenriched(it) }
            staleScanned.forEach { food ->
                val upgraded = MicronutrientEnrichmentEngine.enrichCachedOffline(food)
                if (upgraded.nutrientsPer100.micronutrients.size > food.nutrientsPer100.micronutrients.size) {
                    foodDao.insert(FoodItemEntity.fromDomain(upgraded))
                }
            }
        }
    }
}
