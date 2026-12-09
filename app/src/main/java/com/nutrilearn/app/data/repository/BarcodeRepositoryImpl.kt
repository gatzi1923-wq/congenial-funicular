package com.nutrilearn.app.data.repository

import com.nutrilearn.app.data.local.dao.FoodDao
import com.nutrilearn.app.data.local.dao.ScannedProductDao
import com.nutrilearn.app.data.local.entity.FoodItemEntity
import com.nutrilearn.app.data.local.entity.ScannedProductEntity
import com.nutrilearn.app.data.remote.openfoodfacts.MicronutrientEnrichmentEngine
import com.nutrilearn.app.data.remote.openfoodfacts.OpenFoodFactsApi
import com.nutrilearn.app.data.remote.openfoodfacts.OpenFoodFactsMapper
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.repository.BarcodeLookupResult
import com.nutrilearn.app.domain.repository.BarcodeRepository
import retrofit2.HttpException
import java.io.IOException

class BarcodeRepositoryImpl(
    private val openFoodFactsApi: OpenFoodFactsApi,
    private val scannedProductDao: ScannedProductDao,
    private val foodDao: FoodDao
) : BarcodeRepository {

    override suspend fun lookupBarcode(barcode: String): BarcodeLookupResult {
        val cleanCode = barcode.trim()
        if (cleanCode.isEmpty()) return BarcodeLookupResult.NotFound(cleanCode)

        // 1. Offline-first: check scanned cache and local custom foods
        scannedProductDao.getByBarcode(cleanCode)?.let { cachedEntity ->
            val cachedFood = cachedEntity.toFoodItem()
            val note = cachedFood.nutrientsPer100.micronutrientNote
            val isStaleUnenriched = cachedFood.source == FoodSource.OPEN_FOOD_FACTS &&
                cachedFood.nutrientsPer100.micronutrients.size <= 2 &&
                (note == null || note == "Minimal natural micronutrients" || note == "Label only (beverage / refined)")

            if (!isStaleUnenriched) {
                val synced = upsertIntoFoodCatalog(cachedFood)
                return BarcodeLookupResult.Found(synced, fromCache = true)
            }

            // Transparently upgrade stale pre-enrichment cache (online refresh preferred, offline fallback)
            val upgraded = runCatching {
                val refreshed = openFoodFactsApi.getProduct(cleanCode)
                OpenFoodFactsMapper.mapToFoodItem(cleanCode, refreshed)
            }.getOrNull() ?: MicronutrientEnrichmentEngine.enrichCachedOffline(cachedFood)

            scannedProductDao.upsert(ScannedProductEntity.fromFoodItem(upgraded))
            val synced = upsertIntoFoodCatalog(upgraded)
            return BarcodeLookupResult.Found(synced, fromCache = false)
        }

        foodDao.getByBarcode(cleanCode)?.let { custom ->
            return BarcodeLookupResult.Found(custom.toDomain(), fromCache = true)
        }

        // 2. Network lookup via OpenFoodFacts v2 (with 4-stage micronutrient enrichment)
        return try {
            val response = openFoodFactsApi.getProduct(cleanCode)
            val mapped = OpenFoodFactsMapper.mapToFoodItem(cleanCode, response)
            if (mapped != null) {
                scannedProductDao.upsert(ScannedProductEntity.fromFoodItem(mapped))
                val synced = upsertIntoFoodCatalog(mapped)
                BarcodeLookupResult.Found(synced, fromCache = false)
            } else {
                BarcodeLookupResult.NotFound(cleanCode)
            }
        } catch (e: HttpException) {
            if (e.code() == 404) {
                BarcodeLookupResult.NotFound(cleanCode)
            } else {
                BarcodeLookupResult.Error(cleanCode, "Server returned HTTP ${e.code()}")
            }
        } catch (e: IOException) {
            BarcodeLookupResult.Error(
                cleanCode,
                "Offline or network unavailable. You can still create a custom food for this barcode."
            )
        } catch (e: Exception) {
            BarcodeLookupResult.Error(cleanCode, e.localizedMessage ?: "Failed to look up barcode")
        }
    }

    override suspend fun cacheCustomBarcodeFood(food: FoodItem): FoodItem {
        val id = foodDao.insert(FoodItemEntity.fromDomain(food))
        val saved = food.copy(id = id)
        if (!saved.barcode.isNullOrBlank()) {
            scannedProductDao.upsert(ScannedProductEntity.fromFoodItem(saved))
        }
        return saved
    }

    override suspend fun enrichBarcodeWithBaseFood(
        scannedFood: FoodItem,
        referenceFood: FoodItem
    ): FoodItem {
        val enriched = MicronutrientEnrichmentEngine.applyManualBaseFoodMatch(
            scannedFood = scannedFood,
            referenceFood = referenceFood
        )
        if (!enriched.barcode.isNullOrBlank()) {
            scannedProductDao.upsert(ScannedProductEntity.fromFoodItem(enriched))
        }
        return upsertIntoFoodCatalog(enriched)
    }

    /**
     * Automatically saves/updates any scanned product into the main searchable `foods` database
     * (deduplicated by barcode so repeat scans or base-food enrichments never duplicate entries).
     */
    private suspend fun upsertIntoFoodCatalog(food: FoodItem): FoodItem {
        val code = food.barcode?.trim().takeUnless { it.isNullOrEmpty() }
        val existing = code?.let { foodDao.getByBarcode(it) }
        val catalogItem = food.copy(
            id = existing?.id ?: 0L,
            category = existing?.category?.takeIf { it.isNotBlank() && existing.source == FoodSource.CUSTOM }
                ?: "Scanned Products"
        )
        val savedId = foodDao.insert(FoodItemEntity.fromDomain(catalogItem))
        return catalogItem.copy(id = if (savedId > 0L) savedId else catalogItem.id)
    }
}
