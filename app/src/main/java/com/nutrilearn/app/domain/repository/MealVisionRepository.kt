package com.nutrilearn.app.domain.repository

import android.net.Uri
import com.nutrilearn.app.domain.model.MealVisionAnalysis

interface MealVisionRepository {
    fun isBuildApiConfigured(): Boolean
    suspend fun isLiveApiConfigured(): Boolean
    suspend fun analyzeMealPhoto(
        imageUri: Uri,
        userContext: String = "",
        forceDemo: Boolean = false
    ): Result<MealVisionAnalysis>
    suspend fun analyzeMealDescription(
        description: String,
        forceDemo: Boolean = false
    ): Result<MealVisionAnalysis>
    suspend fun runInstantDemo(sampleIndex: Int = 0): MealVisionAnalysis
}
