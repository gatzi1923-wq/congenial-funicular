package com.nutrilearn.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.model.AiSpeedMode
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.ThemeMode
import com.nutrilearn.app.domain.model.UserProfile
import com.nutrilearn.app.domain.repository.LearningRepository
import com.nutrilearn.app.domain.repository.MealLogRepository
import com.nutrilearn.app.domain.repository.MealVisionRepository
import com.nutrilearn.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val targets: DailyTargets = DailyTargets(),
    val masteredNutrients: Int = 0,
    val totalNutrients: Int = 24,
    val isLiveGeminiConfigured: Boolean = false,
    val snackbarMessage: String? = null
)

class ProfileViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val mealLogRepository: MealLogRepository,
    private val learningRepository: LearningRepository,
    private val mealVisionRepository: MealVisionRepository
) : ViewModel() {

    private val snackbar = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ProfileUiState> = combine(
        userPreferencesRepository.observeUserProfile(),
        mealLogRepository.observeDailyTargets(),
        learningRepository.observeProgress(),
        snackbar
    ) { profile, targets, progress, msg ->
        ProfileUiState(
            profile = profile,
            targets = targets,
            masteredNutrients = progress.values.count { it.isMastered },
            totalNutrients = learningRepository.getAllArticles().size,
            isLiveGeminiConfigured = profile.geminiApiKey.isNotBlank() || mealVisionRepository.isBuildApiConfigured(),
            snackbarMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState(
            isLiveGeminiConfigured = mealVisionRepository.isBuildApiConfigured()
        )
    )

    fun saveProfileAndRecalculate(profile: UserProfile) {
        viewModelScope.launch {
            userPreferencesRepository.updateUserProfile(profile)
            val recalculated = NutritionCalculator.calculateDailyTargets(profile)
            mealLogRepository.saveDailyTargets(recalculated)
            snackbar.value = "Updated profile & recalculated daily targets"
        }
    }

    fun saveCustomMacroTargets(kcal: Double, proteinG: Double, carbsG: Double, fatG: Double) {
        viewModelScope.launch {
            val current = uiState.value.targets
            mealLogRepository.saveDailyTargets(
                current.copy(
                    kcal = kcal.coerceAtLeast(1000.0),
                    proteinG = proteinG.coerceAtLeast(30.0),
                    carbsG = carbsG.coerceAtLeast(20.0),
                    fatG = fatG.coerceAtLeast(20.0)
                )
            )
            snackbar.value = "Saved custom daily macro targets"
        }
    }

    fun updateTheme(themeMode: ThemeMode, useDynamicColor: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateTheme(themeMode, useDynamicColor)
        }
    }

    fun updateForceDemoVision(forceDemo: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateForceDemoVision(forceDemo)
        }
    }

    fun saveGeminiApiKey(apiKey: String) {
        viewModelScope.launch {
            val cleaned = apiKey.trim()
            userPreferencesRepository.updateGeminiApiKey(cleaned)
            snackbar.value = if (cleaned.isNotBlank()) {
                "Saved Gemini API Key — Meal Vision & AI Meal Suggestions are now live!"
            } else {
                "Cleared in-app Gemini API Key"
            }
        }
    }

    fun updateAiSpeedMode(mode: AiSpeedMode) {
        viewModelScope.launch {
            userPreferencesRepository.updateAiSpeedMode(mode)
            snackbar.value = "AI model set to ${mode.label}"
        }
    }

    fun consumeSnackbar() {
        snackbar.value = null
    }

    class Factory(
        private val userPreferencesRepository: UserPreferencesRepository,
        private val mealLogRepository: MealLogRepository,
        private val learningRepository: LearningRepository,
        private val mealVisionRepository: MealVisionRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ProfileViewModel(
                userPreferencesRepository,
                mealLogRepository,
                learningRepository,
                mealVisionRepository
            ) as T
    }
}
