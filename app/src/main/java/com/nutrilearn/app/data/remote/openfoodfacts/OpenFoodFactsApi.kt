package com.nutrilearn.app.data.remote.openfoodfacts

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path

interface OpenFoodFactsApi {
    @GET("api/v2/product/{barcode}.json")
    suspend fun getProduct(
        @Path("barcode") barcode: String,
        @Header("User-Agent") userAgent: String = "NutriLearn-Android/1.0 (https://nutrilearn.app)"
    ): OpenFoodFactsResponseDto
}
