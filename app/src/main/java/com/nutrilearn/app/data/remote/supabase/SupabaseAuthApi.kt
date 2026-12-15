package com.nutrilearn.app.data.remote.supabase

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface SupabaseAuthApi {
    @POST("auth/v1/signup")
    suspend fun signUp(
        @Header("apikey") apiKey: String,
        @Body request: SupabaseCredentialsRequest
    ): SupabaseTokenResponse

    @POST("auth/v1/token?grant_type=password")
    suspend fun signInWithPassword(
        @Header("apikey") apiKey: String,
        @Body request: SupabaseCredentialsRequest
    ): SupabaseTokenResponse

    @POST("auth/v1/token?grant_type=refresh_token")
    suspend fun refreshToken(
        @Header("apikey") apiKey: String,
        @Body request: SupabaseRefreshTokenRequest
    ): SupabaseTokenResponse

    @POST("auth/v1/resend")
    suspend fun resendConfirmation(
        @Header("apikey") apiKey: String,
        @Body request: SupabaseResendRequest
    ): Response<Unit>

    @POST("auth/v1/logout?scope=local")
    suspend fun signOut(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String
    ): Response<Unit>
}
