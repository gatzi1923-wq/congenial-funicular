package com.nutrilearn.app.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nutrilearn.app.domain.model.ActivityLevel
import com.nutrilearn.app.domain.model.AiSpeedMode
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.BiologicalSex
import com.nutrilearn.app.domain.model.FoodFactDeepDive
import com.nutrilearn.app.domain.model.NutritionGoal
import com.nutrilearn.app.domain.model.ThemeMode
import com.nutrilearn.app.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nutrilearn_user_prefs"
)

class UserPreferencesDataStore(context: Context) {
    private val dataStore = context.applicationContext.userPrefsDataStore

    private object Keys {
        val NAME = stringPreferencesKey("name")
        val AGE = intPreferencesKey("age")
        val SEX = stringPreferencesKey("biological_sex")
        val WEIGHT_KG = doublePreferencesKey("weight_kg")
        val HEIGHT_CM = doublePreferencesKey("height_cm")
        val ACTIVITY = stringPreferencesKey("activity_level")
        val GOAL = stringPreferencesKey("nutrition_goal")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val FORCE_DEMO_VISION = booleanPreferencesKey("force_demo_vision")
        val GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")
        val AI_SPEED_MODE = stringPreferencesKey("ai_speed_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val ADD_ACTIVE_BURN_TO_TARGET = booleanPreferencesKey("add_active_burn_to_target")
        val SHOW_HEALTH_CARD_ON_TODAY = booleanPreferencesKey("show_health_card_on_today")
        val SHOW_DAILY_FOOD_FACT_POPUP = booleanPreferencesKey("show_daily_food_fact_popup")
        val LAST_SEEN_FOOD_FACT_EPOCH_DAY = longPreferencesKey("last_seen_food_fact_epoch_day")
        val CACHED_FOOD_FACT_DEEP_DIVE = stringPreferencesKey("cached_food_fact_deep_dive")
        val EXPERIMENTAL_UI_V2 = booleanPreferencesKey("experimental_ui_v2")
        val SHAKE_FOR_AI_VISION = booleanPreferencesKey("shake_for_ai_vision")
        val LABOR_WUNDER_UNLOCKED = booleanPreferencesKey("labor_wunder_unlocked")
        val LAST_EXACT_KCAL_CONFETTI_EPOCH_DAY = longPreferencesKey("last_exact_kcal_confetti_epoch_day")
        val EVENING_NUDGE_ENABLED = booleanPreferencesKey("evening_nudge_enabled")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val userProfileFlow: Flow<UserProfile> = dataStore.data.map { prefs ->
        UserProfile(
            name = prefs[Keys.NAME] ?: "Explorer",
            age = prefs[Keys.AGE] ?: 26,
            biologicalSex = prefs[Keys.SEX]
                ?.let { runCatching { BiologicalSex.valueOf(it) }.getOrNull() }
                ?: BiologicalSex.MALE,
            weightKg = prefs[Keys.WEIGHT_KG] ?: 75.0,
            heightCm = prefs[Keys.HEIGHT_CM] ?: 178.0,
            activityLevel = prefs[Keys.ACTIVITY]
                ?.let { runCatching { ActivityLevel.valueOf(it) }.getOrNull() }
                ?: ActivityLevel.MODERATE,
            goal = prefs[Keys.GOAL]
                ?.let { runCatching { NutritionGoal.valueOf(it) }.getOrNull() }
                ?: NutritionGoal.MAINTAIN,
            themeMode = prefs[Keys.THEME_MODE]
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            useDynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: true,
            forceDemoVision = prefs[Keys.FORCE_DEMO_VISION] ?: false,
            geminiApiKey = prefs[Keys.GEMINI_API_KEY] ?: "",
            aiSpeedMode = prefs[Keys.AI_SPEED_MODE]
                ?.let { runCatching { AiSpeedMode.valueOf(it) }.getOrNull() }
                ?: AiSpeedMode.BALANCED,
            language = prefs[Keys.APP_LANGUAGE]
                ?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: AppLanguage.ENGLISH,
            addActiveBurnToTarget = prefs[Keys.ADD_ACTIVE_BURN_TO_TARGET] ?: false,
            showHealthCardOnToday = prefs[Keys.SHOW_HEALTH_CARD_ON_TODAY] ?: true,
            showDailyFoodFactPopup = prefs[Keys.SHOW_DAILY_FOOD_FACT_POPUP] ?: true,
            lastSeenFoodFactEpochDay = prefs[Keys.LAST_SEEN_FOOD_FACT_EPOCH_DAY],
            experimentalUiV2 = prefs[Keys.EXPERIMENTAL_UI_V2] ?: true,
            shakeForAiVision = prefs[Keys.SHAKE_FOR_AI_VISION] ?: true,
            laborWunderUnlocked = prefs[Keys.LABOR_WUNDER_UNLOCKED] ?: false,
            lastExactKcalConfettiEpochDay = prefs[Keys.LAST_EXACT_KCAL_CONFETTI_EPOCH_DAY],
            eveningNudgeEnabled = prefs[Keys.EVENING_NUDGE_ENABLED] ?: false,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false
        )
    }

    suspend fun saveProfile(profile: UserProfile) {
        dataStore.edit { prefs ->
            prefs[Keys.NAME] = profile.name
            prefs[Keys.AGE] = profile.age
            prefs[Keys.SEX] = profile.biologicalSex.name
            prefs[Keys.WEIGHT_KG] = profile.weightKg
            prefs[Keys.HEIGHT_CM] = profile.heightCm
            prefs[Keys.ACTIVITY] = profile.activityLevel.name
            prefs[Keys.GOAL] = profile.goal.name
            prefs[Keys.THEME_MODE] = profile.themeMode.name
            prefs[Keys.DYNAMIC_COLOR] = profile.useDynamicColor
            prefs[Keys.FORCE_DEMO_VISION] = profile.forceDemoVision
            prefs[Keys.GEMINI_API_KEY] = profile.geminiApiKey
            prefs[Keys.AI_SPEED_MODE] = profile.aiSpeedMode.name
            prefs[Keys.APP_LANGUAGE] = profile.language.name
            prefs[Keys.ADD_ACTIVE_BURN_TO_TARGET] = profile.addActiveBurnToTarget
            prefs[Keys.SHOW_HEALTH_CARD_ON_TODAY] = profile.showHealthCardOnToday
            prefs[Keys.SHOW_DAILY_FOOD_FACT_POPUP] = profile.showDailyFoodFactPopup
            if (profile.lastSeenFoodFactEpochDay != null) {
                prefs[Keys.LAST_SEEN_FOOD_FACT_EPOCH_DAY] = profile.lastSeenFoodFactEpochDay
            }
            prefs[Keys.EXPERIMENTAL_UI_V2] = profile.experimentalUiV2
            prefs[Keys.SHAKE_FOR_AI_VISION] = profile.shakeForAiVision
            prefs[Keys.LABOR_WUNDER_UNLOCKED] = profile.laborWunderUnlocked
            if (profile.lastExactKcalConfettiEpochDay != null) {
                prefs[Keys.LAST_EXACT_KCAL_CONFETTI_EPOCH_DAY] = profile.lastExactKcalConfettiEpochDay
            }
            prefs[Keys.EVENING_NUDGE_ENABLED] = profile.eveningNudgeEnabled
            prefs[Keys.ONBOARDING_COMPLETED] = profile.onboardingCompleted
        }
    }

    suspend fun updateAddActiveBurnToTarget(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.ADD_ACTIVE_BURN_TO_TARGET] = enabled
        }
    }

    suspend fun updateShowHealthCardOnToday(show: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.SHOW_HEALTH_CARD_ON_TODAY] = show
        }
    }

    suspend fun updateTheme(themeMode: ThemeMode, useDynamicColor: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.name
            prefs[Keys.DYNAMIC_COLOR] = useDynamicColor
        }
    }

    suspend fun updateForceDemoVision(forceDemo: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.FORCE_DEMO_VISION] = forceDemo
        }
    }

    suspend fun updateGeminiApiKey(apiKey: String) {
        dataStore.edit { prefs ->
            prefs[Keys.GEMINI_API_KEY] = apiKey.trim()
        }
    }

    suspend fun updateAiSpeedMode(mode: AiSpeedMode) {
        dataStore.edit { prefs ->
            prefs[Keys.AI_SPEED_MODE] = mode.name
        }
    }

    suspend fun updateLanguage(language: AppLanguage) {
        dataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.name
        }
    }

    suspend fun updateShowDailyFoodFactPopup(show: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.SHOW_DAILY_FOOD_FACT_POPUP] = show
        }
    }

    suspend fun updateExperimentalUiV2(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.EXPERIMENTAL_UI_V2] = enabled
        }
    }

    suspend fun updateShakeForAiVision(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.SHAKE_FOR_AI_VISION] = enabled
        }
    }

    suspend fun unlockLaborWunder() {
        dataStore.edit { prefs ->
            prefs[Keys.LABOR_WUNDER_UNLOCKED] = true
        }
    }

    suspend fun markExactKcalConfettiShown(epochDay: Long) {
        dataStore.edit { prefs ->
            prefs[Keys.LAST_EXACT_KCAL_CONFETTI_EPOCH_DAY] = epochDay
        }
    }

    suspend fun updateEveningNudgeEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.EVENING_NUDGE_ENABLED] = enabled
        }
    }

    suspend fun markFoodFactSeenForDay(epochDay: Long) {
        dataStore.edit { prefs ->
            prefs[Keys.LAST_SEEN_FOOD_FACT_EPOCH_DAY] = epochDay
        }
    }

    suspend fun getCachedFoodFactDeepDive(factId: String, language: AppLanguage): FoodFactDeepDive? {
        val raw = dataStore.data.first()[Keys.CACHED_FOOD_FACT_DEEP_DIVE] ?: return null
        val cached = runCatching { deepDiveJson.decodeFromString<FoodFactDeepDive>(raw) }.getOrNull()
        return cached?.takeIf { it.factId == factId && it.languageCode == language.code }
    }

    suspend fun saveCachedFoodFactDeepDive(deepDive: FoodFactDeepDive) {
        dataStore.edit { prefs ->
            prefs[Keys.CACHED_FOOD_FACT_DEEP_DIVE] = deepDiveJson.encodeToString(deepDive)
        }
    }

    companion object {
        private val deepDiveJson = Json { ignoreUnknownKeys = true; isLenient = true }
    }
}
