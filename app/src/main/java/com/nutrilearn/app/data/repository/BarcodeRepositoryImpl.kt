package com.nutrilearn.app.data.repository

import com.nutrilearn.app.data.local.dao.FoodDao
import com.nutrilearn.app.data.local.dao.ScannedProductDao
import com.nutrilearn.app.data.local.entity.FoodItemEntity
import com.nutrilearn.app.data.local.entity.ScannedProductEntity
import com.nutrilearn.app.data.remote.gemini.GeminiMicroEstimator
import com.nutrilearn.app.data.remote.openfoodfacts.MicronutrientEnrichmentEngine
import com.nutrilearn.app.data.remote.openfoodfacts.OpenFoodFactsApi
import com.nutrilearn.app.data.remote.openfoodfacts.OpenFoodFactsMapper
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.repository.BarcodeLookupResult
import com.nutrilearn.app.domain.repository.BarcodeRepository
import retrofit2.HttpException
import java.io.IOException

class BarcodeRepositoryImpl(
    private val openFoodFactsApi: OpenFoodFactsApi,
    private val scannedProductDao: ScannedProductDao,
    private val foodDao: FoodDao,
    private val geminiMicroEstimator: GeminiMicroEstimator? = null
) : BarcodeRepository {

    override suspend fun isAiEstimatorConfigured(): Boolean =
        geminiMicroEstimator?.isConfigured() == true

    override suspend fun lookupBarcode(barcode: String): BarcodeLookupResult {
        val cleanCode = barcode.trim()
        if (cleanCode.isEmpty()) return BarcodeLookupResult.NotFound(cleanCode)

        // 1. Offline-first: check scanned cache and local custom foods
        scannedProductDao.getByBarcode(cleanCode)?.let { cachedEntity ->
            val cachedFood = cachedEntity.toFoodItem()
            val isStaleUnenriched = MicronutrientEnrichmentEngine.isStaleUnenriched(cachedFood)

            if (!isStaleUnenriched) {
                val synced = upsertIntoFoodCatalog(cachedFood)
                return BarcodeLookupResult.Found(synced, fromCache = true)
            }

            // Transparently upgrade stale pre-enrichment / Label-only cache (online refresh preferred, offline fallback)
            var ingredientsHint: String? = null
            val upgraded = runCatching {
                val refreshed = openFoodFactsApi.getProduct(cleanCode)
                ingredientsHint = refreshed.product?.ingredients
                    ?.mapNotNull { it.text?.takeIf { t -> t.isNotBlank() } }
                    ?.take(12)
                    ?.joinToString(", ")
                OpenFoodFactsMapper.mapToFoodItem(cleanCode, refreshed)
            }.getOrNull() ?: MicronutrientEnrichmentEngine.enrichCachedOffline(cachedFood)

            val finalFood = maybeApplyAiFallback(upgraded, ingredientsHint)
            scannedProductDao.upsert(ScannedProductEntity.fromFoodItem(finalFood))
            val synced = upsertIntoFoodCatalog(finalFood)
            return BarcodeLookupResult.Found(synced, fromCache = false)
        }

        foodDao.getByBarcode(cleanCode)?.let { custom ->
            return BarcodeLookupResult.Found(custom.toDomain(), fromCache = true)
        }

        // 2. Network lookup via OpenFoodFacts v2 (with 4-stage offline + optional Gemini AI enrichment)
        return try {
            val response = openFoodFactsApi.getProduct(cleanCode)
            val mapped = OpenFoodFactsMapper.mapToFoodItem(cleanCode, response)
            if (mapped != null) {
                val ingredientsHint = response.product?.ingredients
                    ?.mapNotNull { it.text?.takeIf { t -> t.isNotBlank() } }
                    ?.take(12)
                    ?.joinToString(", ")
                val finalFood = maybeApplyAiFallback(mapped, ingredientsHint)
                scannedProductDao.upsert(ScannedProductEntity.fromFoodItem(finalFood))
                val synced = upsertIntoFoodCatalog(finalFood)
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

    override suspend fun enrichBarcodeWithAi(scannedFood: FoodItem): Result<FoodItem> {
        val estimator = geminiMicroEstimator
            ?: return Result.failure(IllegalStateException("Gemini AI estimator is not configured"))
        return estimator.estimateForFood(scannedFood).map { aiMicros ->
            val updated = applyAiMicronutrientEstimate(scannedFood, aiMicros)
            if (!updated.barcode.isNullOrBlank()) {
                scannedProductDao.upsert(ScannedProductEntity.fromFoodItem(updated))
            }
            upsertIntoFoodCatalog(updated)
        }
    }

    private suspend fun maybeApplyAiFallback(food: FoodItem, ingredientsHint: String?): FoodItem {
        val estimator = geminiMicroEstimator ?: return food
        if (food.nutrientsPer100.micronutrients.size > 2) return food
        if (MicronutrientEnrichmentEngine.isNonNutritiveNote(food.nutrientsPer100.micronutrientNote)) return food
        if (!estimator.isConfigured()) return food

        val aiMicros = estimator.estimateForFood(food, ingredientsHint).getOrNull() ?: return food
        if (aiMicros.isEmpty()) return food
        return applyAiMicronutrientEstimate(food, aiMicros)
    }

    private fun applyAiMicronutrientEstimate(
        food: FoodItem,
        aiMicros: Map<NutrientType, Double>
    ): FoodItem {
        val note = food.nutrientsPer100.micronutrientNote.orEmpty()
        val isPureLabel = note.isBlank() ||
            note.startsWith("From product label") ||
            note.startsWith("Label only")
        val preservedLabel = if (isPureLabel) {
            food.nutrientsPer100.micronutrients
        } else {
            food.nutrientsPer100.micronutrients.filterKeys { it == NutrientType.SODIUM }
        }
        val merged = aiMicros.filterValues { it > 0.0 }.toMutableMap()
        preservedLabel.forEach { (type, value) ->
            if (value > 0.0) merged[type] = value
        }
        val provenance = if (preservedLabel.isNotEmpty()) {
            "Label + Estimated via Gemini AI"
        } else {
            "Estimated via Gemini AI"
        }
        return food.copy(
            nutrientsPer100 = food.nutrientsPer100.copy(
                micronutrients = merged,
                micronutrientNote = provenance
            )
        )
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
