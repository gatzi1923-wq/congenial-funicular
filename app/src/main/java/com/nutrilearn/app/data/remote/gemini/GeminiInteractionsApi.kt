package com.nutrilearn.app.data.remote.gemini

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface GeminiInteractionsApi {
    @POST("v1/interactions")
    suspend fun createInteraction(
        @Header("x-goog-api-key") apiKey: String,
        @Body request: CreateInteractionRequest
    ): InteractionResponse
}
