package com.nutrilearn.app.data.repository

import com.nutrilearn.app.data.local.datastore.UserPreferencesDataStore
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.model.AiSpeedMode
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.FoodFactDeepDive
import com.nutrilearn.app.domain.model.ThemeMode
import com.nutrilearn.app.domain.model.UserProfile
import com.nutrilearn.app.domain.repository.MealLogRepository
import com.nutrilearn.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow

class UserPreferencesRepositoryImpl(
    private val dataStore: UserPreferencesDataStore,
    private val mealLogRepository: MealLogRepository,
    private val onLanguageChanged: suspend () -> Unit = {},
    private val onProfileChanged: suspend () -> Unit = {}
) : UserPreferencesRepository {

    override fun observeUserProfile(): Flow<UserProfile> = dataStore.userProfileFlow

    override suspend fun updateUserProfile(profile: UserProfile) {
        dataStore.saveProfile(profile)
        onProfileChanged()
    }

    override suspend fun completeOnboarding(profile: UserProfile) {
        val completed = profile.copy(onboardingCompleted = true)
        dataStore.saveProfile(completed)
        mealLogRepository.saveDailyTargets(NutritionCalculator.calculateDailyTargets(completed))
        onProfileChanged()
    }

    override suspend fun updateTheme(themeMode: ThemeMode, useDynamicColor: Boolean) {
        dataStore.updateTheme(themeMode, useDynamicColor)
        onProfileChanged()
    }

    override suspend fun updateForceDemoVision(forceDemo: Boolean) {
        dataStore.updateForceDemoVision(forceDemo)
        onProfileChanged()
    }

    override suspend fun updateGeminiApiKey(apiKey: String) {
        dataStore.updateGeminiApiKey(apiKey)
    }

    override suspend fun updateAiSpeedMode(mode: AiSpeedMode) {
        dataStore.updateAiSpeedMode(mode)
        onProfileChanged()
    }

    override suspend fun updateLanguage(language: AppLanguage) {
        dataStore.updateLanguage(language)
        onLanguageChanged()
        onProfileChanged()
    }

    override suspend fun updateAddActiveBurnToTarget(enabled: Boolean) {
        dataStore.updateAddActiveBurnToTarget(enabled)
    }

    override suspend fun updateShowHealthCardOnToday(show: Boolean) {
        dataStore.updateShowHealthCardOnToday(show)
    }

    override suspend fun updateShowDailyFoodFactPopup(show: Boolean) {
        dataStore.updateShowDailyFoodFactPopup(show)
    }

    override suspend fun updateExperimentalUiV2(enabled: Boolean) {
        dataStore.updateExperimentalUiV2(enabled)
    }

    override suspend fun updateShakeForAiVision(enabled: Boolean) {
        dataStore.updateShakeForAiVision(enabled)
    }

    override suspend fun unlockLaborWunder() {
        dataStore.unlockLaborWunder()
    }

    override suspend fun markExactKcalConfettiShown(epochDay: Long) {
        dataStore.markExactKcalConfettiShown(epochDay)
    }

    override suspend fun updateEveningNudgeEnabled(enabled: Boolean) {
        dataStore.updateEveningNudgeEnabled(enabled)
    }

    override suspend fun markFoodFactSeenForDay(epochDay: Long) {
        dataStore.markFoodFactSeenForDay(epochDay)
    }

    override suspend fun getCachedFoodFactDeepDive(factId: String, language: AppLanguage): FoodFactDeepDive? =
        dataStore.getCachedFoodFactDeepDive(factId, language)

    override suspend fun saveCachedFoodFactDeepDive(deepDive: FoodFactDeepDive) {
        dataStore.saveCachedFoodFactDeepDive(deepDive)
    }
}
