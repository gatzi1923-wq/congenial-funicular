package com.nutrilearn.app.domain.repository

import com.nutrilearn.app.domain.model.AiSpeedMode
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.FoodFactDeepDive
import com.nutrilearn.app.domain.model.ThemeMode
import com.nutrilearn.app.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    fun observeUserProfile(): Flow<UserProfile>
    suspend fun updateUserProfile(profile: UserProfile)
    suspend fun completeOnboarding(profile: UserProfile)
    suspend fun updateTheme(themeMode: ThemeMode, useDynamicColor: Boolean)
    suspend fun updateForceDemoVision(forceDemo: Boolean)
    suspend fun updateGeminiApiKey(apiKey: String)
    suspend fun updateAiSpeedMode(mode: AiSpeedMode)
    suspend fun updateLanguage(language: AppLanguage)
    suspend fun updateAddActiveBurnToTarget(enabled: Boolean)
    suspend fun updateShowHealthCardOnToday(show: Boolean)
    suspend fun updateShowDailyFoodFactPopup(show: Boolean)
    suspend fun updateExperimentalUiV2(enabled: Boolean)
    suspend fun updateShakeForAiVision(enabled: Boolean)
    suspend fun unlockLaborWunder()
    suspend fun markExactKcalConfettiShown(epochDay: Long)
    suspend fun updateEveningNudgeEnabled(enabled: Boolean)
    suspend fun markFoodFactSeenForDay(epochDay: Long)
    suspend fun getCachedFoodFactDeepDive(factId: String, language: AppLanguage): FoodFactDeepDive?
    suspend fun saveCachedFoodFactDeepDive(deepDive: FoodFactDeepDive)
}
