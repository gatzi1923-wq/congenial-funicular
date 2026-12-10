package com.nutrilearn.app.domain.repository

import com.nutrilearn.app.domain.model.FoodItem

sealed interface BarcodeLookupResult {
    data class Found(val food: FoodItem, val fromCache: Boolean) : BarcodeLookupResult
    data class NotFound(val barcode: String) : BarcodeLookupResult
    data class Error(val barcode: String, val message: String) : BarcodeLookupResult
}

interface BarcodeRepository {
    suspend fun lookupBarcode(barcode: String): BarcodeLookupResult
    suspend fun cacheCustomBarcodeFood(food: FoodItem): FoodItem
    suspend fun enrichBarcodeWithBaseFood(scannedFood: FoodItem, referenceFood: FoodItem): FoodItem
    suspend fun isAiEstimatorConfigured(): Boolean = false
    suspend fun enrichBarcodeWithAi(scannedFood: FoodItem): Result<FoodItem> =
        Result.failure(UnsupportedOperationException("AI estimator unavailable"))
}
