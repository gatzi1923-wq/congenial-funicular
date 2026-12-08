package com.nutrilearn.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.i18n.localizedLabel
import com.nutrilearn.app.domain.i18n.t
import com.nutrilearn.app.domain.model.AiSpeedMode
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.ThemeMode
import com.nutrilearn.app.domain.model.UserProfile
import com.nutrilearn.app.domain.repository.BackupRepository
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
    private val mealVisionRepository: MealVisionRepository,
    private val backupRepository: BackupRepository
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
            snackbar.value = profile.language.t(
                "Updated profile & recalculated daily targets",
                "Profil aktualisiert & Tagesziele neu berechnet"
            )
        }
    }

    fun saveCustomMacroTargets(kcal: Double, proteinG: Double, carbsG: Double, fatG: Double) {
        viewModelScope.launch {
            val current = uiState.value.targets
            val lang = uiState.value.profile.language
            mealLogRepository.saveDailyTargets(
                current.copy(
                    kcal = kcal.coerceAtLeast(1000.0),
                    proteinG = proteinG.coerceAtLeast(30.0),
                    carbsG = carbsG.coerceAtLeast(20.0),
                    fatG = fatG.coerceAtLeast(20.0)
                )
            )
            snackbar.value = lang.t(
                "Saved custom daily macro targets",
                "Eigene Makro-Tagesziele gespeichert"
            )
        }
    }

    fun updateTheme(themeMode: ThemeMode, useDynamicColor: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateTheme(themeMode, useDynamicColor)
        }
    }

    fun updateLanguage(language: AppLanguage) {
        viewModelScope.launch {
            userPreferencesRepository.updateLanguage(language)
            snackbar.value = language.t(
                "Language set to English",
                "Sprache auf Deutsch umgestellt"
            )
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
            val lang = uiState.value.profile.language
            userPreferencesRepository.updateGeminiApiKey(cleaned)
            snackbar.value = if (cleaned.isNotBlank()) {
                lang.t(
                    "Saved Gemini API Key — Meal Vision & AI Meal Suggestions are now live!",
                    "Gemini API-Schlüssel gespeichert — Foto-Analyse & KI-Rezepte sind aktiv!"
                )
            } else {
                lang.t(
                    "Cleared in-app Gemini API Key",
                    "Gemini API-Schlüssel entfernt"
                )
            }
        }
    }

    fun updateAiSpeedMode(mode: AiSpeedMode) {
        viewModelScope.launch {
            val lang = uiState.value.profile.language
            userPreferencesRepository.updateAiSpeedMode(mode)
            snackbar.value = lang.t(
                "AI model set to ${mode.localizedLabel(lang)}",
                "KI-Modell geändert auf ${mode.localizedLabel(lang)}"
            )
        }
    }

    fun exportBackup(onWrite: suspend (String) -> Unit) {
        viewModelScope.launch {
            val lang = uiState.value.profile.language
            backupRepository.exportBackupJson().fold(
                onSuccess = { json ->
                    runCatching { onWrite(json) }.fold(
                        onSuccess = {
                            snackbar.value = lang.t(
                                "Backup exported successfully!",
                                "Backup erfolgreich exportiert!"
                            )
                        },
                        onFailure = { err ->
                            snackbar.value = lang.t(
                                "Could not write backup file: ${err.localizedMessage ?: "error"}",
                                "Backup-Datei konnte nicht gespeichert werden: ${err.localizedMessage ?: "Fehler"}"
                            )
                        }
                    )
                },
                onFailure = { err ->
                    snackbar.value = lang.t(
                        "Export failed: ${err.localizedMessage ?: "error"}",
                        "Export fehlgeschlagen: ${err.localizedMessage ?: "Fehler"}"
                    )
                }
            )
        }
    }

    fun importBackup(rawJson: String) {
        viewModelScope.launch {
            val lang = uiState.value.profile.language
            backupRepository.importBackupJson(rawJson).fold(
                onSuccess = { summary ->
                    snackbar.value = lang.t(
                        "Restored ${summary.mealsRestored} meals, ${summary.customFoodsRestored} custom foods & ${summary.masteredNutrientsCount} mastered nutrients!",
                        "Wiederhergestellt: ${summary.mealsRestored} Mahlzeiten, ${summary.customFoodsRestored} eigene Lebensmittel & ${summary.masteredNutrientsCount} gemeisterte Nährstoffe!"
                    )
                },
                onFailure = { err ->
                    snackbar.value = lang.t(
                        "Invalid backup file: ${err.localizedMessage ?: "could not parse JSON"}",
                        "Ungültige Backup-Datei: ${err.localizedMessage ?: "JSON konnte nicht gelesen werden"}"
                    )
                }
            )
        }
    }

    fun showMessage(message: String) {
        snackbar.value = message
    }

    fun consumeSnackbar() {
        snackbar.value = null
    }

    class Factory(
        private val userPreferencesRepository: UserPreferencesRepository,
        private val mealLogRepository: MealLogRepository,
        private val learningRepository: LearningRepository,
        private val mealVisionRepository: MealVisionRepository,
        private val backupRepository: BackupRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ProfileViewModel(
                userPreferencesRepository,
                mealLogRepository,
                learningRepository,
                mealVisionRepository,
                backupRepository
            ) as T
    }
}
