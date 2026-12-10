package com.nutrilearn.app.data.remote.supabase

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseSyncApi {
    @GET("rest/v1/nutrilearn_profiles")
    suspend fun getProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("select") select: String = "*",
        @Query("user_id") userIdFilter: String
    ): List<RemoteProfileDto>

    @POST("rest/v1/nutrilearn_profiles")
    suspend fun upsertProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=minimal",
        @Query("on_conflict") onConflict: String = "user_id",
        @Body body: List<RemoteProfileDto>
    ): Response<Unit>

    @GET("rest/v1/nutrilearn_meal_logs")
    suspend fun getMealLogs(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("select") select: String = "*",
        @Query("user_id") userIdFilter: String,
        @Query("order") order: String = "logged_at_millis.asc"
    ): List<RemoteMealLogDto>

    @POST("rest/v1/nutrilearn_meal_logs")
    suspend fun upsertMealLogs(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=minimal",
        @Query("on_conflict") onConflict: String = "user_id,client_key",
        @Body body: List<RemoteMealLogDto>
    ): Response<Unit>

    @GET("rest/v1/nutrilearn_foods")
    suspend fun getFoods(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("select") select: String = "*",
        @Query("user_id") userIdFilter: String
    ): List<RemoteFoodDto>

    @POST("rest/v1/nutrilearn_foods")
    suspend fun upsertFoods(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=minimal",
        @Query("on_conflict") onConflict: String = "user_id,food_key",
        @Body body: List<RemoteFoodDto>
    ): Response<Unit>

    @GET("rest/v1/nutrilearn_learning_progress")
    suspend fun getLearningProgress(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("select") select: String = "*",
        @Query("user_id") userIdFilter: String
    ): List<RemoteLearningProgressDto>

    @POST("rest/v1/nutrilearn_learning_progress")
    suspend fun upsertLearningProgress(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=minimal",
        @Query("on_conflict") onConflict: String = "user_id,nutrient_type",
        @Body body: List<RemoteLearningProgressDto>
    ): Response<Unit>
}
