package com.nutrilearn.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.i18n.localizedLabel
import com.nutrilearn.app.domain.i18n.t
import com.nutrilearn.app.domain.model.AiSpeedMode
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.CloudSyncState
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.HealthConnectConnectionState
import com.nutrilearn.app.domain.model.SignUpOutcome
import com.nutrilearn.app.domain.model.ThemeMode
import com.nutrilearn.app.domain.model.UserProfile
import com.nutrilearn.app.domain.repository.BackupRepository
import com.nutrilearn.app.domain.repository.CloudSyncRepository
import com.nutrilearn.app.domain.repository.HealthConnectRepository
import com.nutrilearn.app.domain.repository.LearningRepository
import com.nutrilearn.app.domain.repository.MealLogRepository
import com.nutrilearn.app.domain.repository.MealVisionRepository
import com.nutrilearn.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val targets: DailyTargets = DailyTargets(),
    val masteredNutrients: Int = 0,
    val totalNutrients: Int = 24,
    val isLiveGeminiConfigured: Boolean = false,
    val cloudSync: CloudSyncState = CloudSyncState(),
    val healthConnect: HealthConnectConnectionState = HealthConnectConnectionState(),
    val snackbarMessage: String? = null
)

class ProfileViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val mealLogRepository: MealLogRepository,
    private val learningRepository: LearningRepository,
    private val mealVisionRepository: MealVisionRepository,
    private val backupRepository: BackupRepository,
    private val cloudSyncRepository: CloudSyncRepository,
    private val healthConnectRepository: HealthConnectRepository
) : ViewModel() {

    val healthConnectPermissions: Set<String> = healthConnectRepository.requiredPermissions

    private val snackbar = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            healthConnectRepository.refreshConnectionState()
        }
    }

    private val coreFlow = combine(
        userPreferencesRepository.observeUserProfile(),
        mealLogRepository.observeDailyTargets(),
        learningRepository.observeProgress(),
        cloudSyncRepository.observeSyncState()
    ) { profile, targets, progress, cloudSync ->
        ProfileUiState(
            profile = profile,
            targets = targets,
            masteredNutrients = progress.values.count { it.isMastered },
            totalNutrients = learningRepository.getAllArticles().size,
            isLiveGeminiConfigured = profile.geminiApiKey.isNotBlank() || mealVisionRepository.isBuildApiConfigured(),
            cloudSync = cloudSync
        )
    }

    val uiState: StateFlow<ProfileUiState> = combine(
        coreFlow,
        healthConnectRepository.observeConnectionState(),
        snackbar
    ) { core, hcState, msg ->
        core.copy(
            healthConnect = hcState,
            snackbarMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState(
            isLiveGeminiConfigured = mealVisionRepository.isBuildApiConfigured(),
            cloudSync = cloudSyncRepository.observeSyncState().value,
            healthConnect = healthConnectRepository.observeConnectionState().value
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

    fun updateShowDailyFoodFactPopup(show: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateShowDailyFoodFactPopup(show)
        }
    }

    fun updateExperimentalUiV2(enabled: Boolean) {
        viewModelScope.launch {
            val lang = uiState.value.profile.language
            userPreferencesRepository.updateExperimentalUiV2(enabled)
            snackbar.value = if (enabled) {
                lang.t(
                    "Switched to Experimental Design (V2)",
                    "Experimentelles Design (V2) aktiviert"
                )
            } else {
                lang.t(
                    "Switched back to Classic Design (V1)",
                    "Zurück zum klassischen Design (V1)"
                )
            }
        }
    }

    fun updateEveningNudgeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateEveningNudgeEnabled(enabled)
        }
    }

    fun updateShakeForAiVision(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateShakeForAiVision(enabled)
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

    fun signUpCloudAccount(email: String, password: String) {
        viewModelScope.launch {
            val lang = uiState.value.profile.language
            cloudSyncRepository.signUp(email, password).fold(
                onSuccess = { outcome ->
                    snackbar.value = when (outcome) {
                        is SignUpOutcome.ConfirmationEmailSent -> lang.t(
                            "Confirmation email sent to ${outcome.email}! Tap the link in your inbox, then sign in.",
                            "Bestätigungs-E-Mail an ${outcome.email} gesendet! Klicke auf den Link im Postfach und melde dich danach an."
                        )
                        is SignUpOutcome.SignedIn -> lang.t(
                            "Account created & synced (${outcome.summary.mealsPushed} meals uploaded)!",
                            "Konto erstellt & synchronisiert (${outcome.summary.mealsPushed} Mahlzeiten hochgeladen)!"
                        )
                    }
                },
                onFailure = {
                    snackbar.value = uiState.value.cloudSync.lastError ?: lang.t("Sign-up failed", "Registrierung fehlgeschlagen")
                }
            )
        }
    }

    fun signInCloudAccount(email: String, password: String) {
        viewModelScope.launch {
            val lang = uiState.value.profile.language
            cloudSyncRepository.signIn(email, password).fold(
                onSuccess = { summary ->
                    snackbar.value = lang.t(
                        "Signed in & synced! Pulled ${summary.mealsPulled}, uploaded ${summary.mealsPushed} meals.",
                        "Angemeldet & synchronisiert! ${summary.mealsPulled} geladen, ${summary.mealsPushed} hochgeladen."
                    )
                },
                onFailure = {
                    snackbar.value = uiState.value.cloudSync.lastError ?: lang.t("Sign-in failed", "Anmeldung fehlgeschlagen")
                }
            )
        }
    }

    fun resendConfirmationEmail(email: String) {
        viewModelScope.launch {
            val lang = uiState.value.profile.language
            cloudSyncRepository.resendConfirmationEmail(email).fold(
                onSuccess = {
                    snackbar.value = lang.t(
                        "Confirmation email re-sent! Check your inbox and spam folder.",
                        "Bestätigungs-E-Mail erneut gesendet! Prüfe dein Postfach und den Spam-Ordner."
                    )
                },
                onFailure = {
                    snackbar.value = uiState.value.cloudSync.lastError ?: lang.t("Could not resend email", "E-Mail konnte nicht gesendet werden")
                }
            )
        }
    }

    fun syncCloudNow() {
        viewModelScope.launch {
            val lang = uiState.value.profile.language
            cloudSyncRepository.syncNow().fold(
                onSuccess = { summary ->
                    val changes = summary.mealsPulled + summary.mealsPushed + summary.mealsDeleted + summary.foodsSynced
                    snackbar.value = if (changes == 0) {
                        lang.t("Already up to date!", "Alles bereits auf dem neuesten Stand!")
                    } else {
                        lang.t(
                            "Synced! ${summary.mealsPulled} pulled, ${summary.mealsPushed} uploaded.",
                            "Synchronisiert! ${summary.mealsPulled} geladen, ${summary.mealsPushed} hochgeladen."
                        )
                    }
                },
                onFailure = {
                    snackbar.value = uiState.value.cloudSync.lastError ?: lang.t("Sync failed", "Synchronisierung fehlgeschlagen")
                }
            )
        }
    }

    fun signOutCloudAccount() {
        viewModelScope.launch {
            val lang = uiState.value.profile.language
            cloudSyncRepository.signOut()
            snackbar.value = lang.t(
                "Signed out (your local meals remain safely on this device).",
                "Abgemeldet (deine lokalen Mahlzeiten bleiben sicher auf diesem Gerät)."
            )
        }
    }

    fun onHealthConnectPermissionsResult() {
        viewModelScope.launch {
            val lang = uiState.value.profile.language
            val next = healthConnectRepository.refreshConnectionState()
            if (next.isConnected) {
                if (next.hasWriteNutritionPermission) {
                    val todayMeals = mealLogRepository.observeMealsForDay(LocalDate.now().toEpochDay()).first()
                    healthConnectRepository.writeMeals(todayMeals)
                }
                snackbar.value = lang.t(
                    "Health Connect linked! Today's activity & meals will now sync two-way.",
                    "Health Connect verbunden! Heutige Aktivität & Mahlzeiten werden nun beidseitig synchronisiert."
                )
            } else {
                snackbar.value = lang.t(
                    "No Health Connect permissions were granted.",
                    "Es wurden keine Health-Connect-Berechtigungen erteilt."
                )
            }
        }
    }

    fun syncTodayMealsToHealthConnect() {
        viewModelScope.launch {
            val lang = uiState.value.profile.language
            val todayMeals = mealLogRepository.observeMealsForDay(LocalDate.now().toEpochDay()).first()
            healthConnectRepository.writeMeals(todayMeals).fold(
                onSuccess = { count ->
                    snackbar.value = lang.t(
                        "Synced $count meals from today to Health Connect!",
                        "$count heutige Mahlzeiten an Health Connect übertragen!"
                    )
                },
                onFailure = { err ->
                    snackbar.value = lang.t(
                        "Could not write meals to Health Connect: ${err.localizedMessage ?: "error"}",
                        "Mahlzeiten konnten nicht an Health Connect übertragen werden: ${err.localizedMessage ?: "Fehler"}"
                    )
                }
            )
        }
    }

    fun updateAddActiveBurnToTarget(enabled: Boolean) {
        viewModelScope.launch {
            val lang = uiState.value.profile.language
            userPreferencesRepository.updateAddActiveBurnToTarget(enabled)
            snackbar.value = if (enabled) {
                lang.t(
                    "Active calories burned will be added to your daily calorie target.",
                    "Aktiv verbrannte Kalorien werden zu deinem täglichen Kalorienziel addiert."
                )
            } else {
                lang.t(
                    "Switched back to comparison-only mode (static daily calorie target).",
                    "Zurück im Vergleichsmodus (festes tägliches Kalorienziel)."
                )
            }
        }
    }

    fun updateShowHealthCardOnToday(show: Boolean) {
        viewModelScope.launch {
            val lang = uiState.value.profile.language
            userPreferencesRepository.updateShowHealthCardOnToday(show)
            snackbar.value = if (show) {
                lang.t(
                    "Energy Balance card will appear expanded on Today.",
                    "Energiebilanz-Karte wird auf Heute ausgeklappt angezeigt."
                )
            } else {
                lang.t(
                    "Energy Balance card will start folded on Today (tap to unfold anytime).",
                    "Energiebilanz-Karte startet eingeklappt auf Heute (jederzeit per Tipp aufklappbar)."
                )
            }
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
        private val backupRepository: BackupRepository,
        private val cloudSyncRepository: CloudSyncRepository,
        private val healthConnectRepository: HealthConnectRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ProfileViewModel(
                userPreferencesRepository,
                mealLogRepository,
                learningRepository,
                mealVisionRepository,
                backupRepository,
                cloudSyncRepository,
                healthConnectRepository
            ) as T
    }
}
