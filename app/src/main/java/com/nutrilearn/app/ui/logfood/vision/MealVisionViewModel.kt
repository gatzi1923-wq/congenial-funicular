package com.nutrilearn.app.ui.logfood.vision

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nutrilearn.app.data.remote.gemini.GeminiVisionParser
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.MealVisionAnalysis
import com.nutrilearn.app.domain.repository.MealLogRepository
import com.nutrilearn.app.domain.repository.MealVisionRepository
import com.nutrilearn.app.domain.repository.UserPreferencesRepository
import com.nutrilearn.app.domain.util.ActionIdempotencyGuard
import com.nutrilearn.app.ui.state.SelectedDayStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MealVisionUiState(
    val isLiveApiConfigured: Boolean = false,
    val isAnalyzing: Boolean = false,
    val contextNote: String = "",
    val lastPhotoUri: Uri? = null,
    val analysis: MealVisionAnalysis? = null,
    val selectedMealSlot: MealSlot = MealSlot.forNow(),
    val errorMessage: String? = null,
    val loggedSuccess: Boolean = false
)

class MealVisionViewModel(
    private val mealVisionRepository: MealVisionRepository,
    private val mealLogRepository: MealLogRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val selectedDayStore: SelectedDayStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MealVisionUiState(isLiveApiConfigured = mealVisionRepository.isBuildApiConfigured())
    )
    val uiState: StateFlow<MealVisionUiState> = _uiState.asStateFlow()

    private var demoCounter = 0
    private var hasManuallySelectedSlot = false
    private val idempotencyGuard = ActionIdempotencyGuard()

    init {
        viewModelScope.launch {
            userPreferencesRepository.observeUserProfile().collect { profile ->
                val configured = profile.geminiApiKey.isNotBlank() || mealVisionRepository.isBuildApiConfigured()
                _uiState.update {
                    it.copy(isLiveApiConfigured = configured && !profile.forceDemoVision)
                }
            }
        }
    }

    fun updateContextNote(note: String) {
        _uiState.update { it.copy(contextNote = note) }
    }

    fun appendDictatedText(spokenText: String) {
        _uiState.update { state ->
            state.copy(
                contextNote = mergeDictatedText(state.contextNote, spokenText),
                errorMessage = null
            )
        }
    }

    fun reportError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    fun analyzeDescription() {
        val currentContext = _uiState.value.contextNote.trim()
        if (currentContext.isBlank() || _uiState.value.isAnalyzing) return
        val key = "vision_text_$currentContext"
        if (!idempotencyGuard.tryAcquire(key, dedupeWindowMs = 2_000L)) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    lastPhotoUri = null,
                    isAnalyzing = true,
                    selectedMealSlot = if (hasManuallySelectedSlot) it.selectedMealSlot else MealSlot.forNow(),
                    errorMessage = null,
                    loggedSuccess = false
                )
            }
            val forceDemo = userPreferencesRepository.observeUserProfile().first().forceDemoVision
            val result = mealVisionRepository.analyzeMealDescription(
                description = currentContext,
                forceDemo = forceDemo
            )
            result.fold(
                onSuccess = { analysis ->
                    idempotencyGuard.markCompleted(key)
                    _uiState.update { it.copy(isAnalyzing = false, analysis = analysis) }
                },
                onFailure = { error ->
                    idempotencyGuard.releaseOnError(key)
                    _uiState.update {
                        it.copy(
                            isAnalyzing = false,
                            errorMessage = GeminiVisionParser.formatApiError(error)
                        )
                    }
                }
            )
        }
    }

    fun analyzeImage(uri: Uri) {
        if (_uiState.value.isAnalyzing) return
        val key = "vision_img_$uri"
        if (!idempotencyGuard.tryAcquire(key, dedupeWindowMs = 2_000L)) return
        viewModelScope.launch {
            val currentContext = _uiState.value.contextNote.trim()
            _uiState.update {
                it.copy(
                    lastPhotoUri = uri,
                    isAnalyzing = true,
                    selectedMealSlot = if (hasManuallySelectedSlot) it.selectedMealSlot else MealSlot.forNow(),
                    errorMessage = null,
                    loggedSuccess = false
                )
            }
            val forceDemo = userPreferencesRepository.observeUserProfile().first().forceDemoVision
            val result = mealVisionRepository.analyzeMealPhoto(
                imageUri = uri,
                userContext = currentContext,
                forceDemo = forceDemo
            )
            result.fold(
                onSuccess = { analysis ->
                    idempotencyGuard.markCompleted(key)
                    _uiState.update { it.copy(isAnalyzing = false, analysis = analysis) }
                },
                onFailure = { error ->
                    idempotencyGuard.releaseOnError(key)
                    _uiState.update {
                        it.copy(
                            isAnalyzing = false,
                            errorMessage = GeminiVisionParser.formatApiError(error)
                        )
                    }
                }
            )
        }
    }

    fun reanalyzeWithContext() {
        val uri = _uiState.value.lastPhotoUri
        if (uri != null) {
            analyzeImage(uri)
        } else {
            analyzeDescription()
        }
    }

    fun runInstantDemo() {
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true, errorMessage = null, loggedSuccess = false) }
            val demo = mealVisionRepository.runInstantDemo(sampleIndex = demoCounter++)
            _uiState.update { it.copy(isAnalyzing = false, analysis = demo) }
        }
    }

    fun selectMealSlot(slot: MealSlot) {
        hasManuallySelectedSlot = true
        _uiState.update { it.copy(selectedMealSlot = slot) }
    }

    fun toggleItemIncluded(itemId: String) {
        _uiState.update { state ->
            val current = state.analysis ?: return@update state
            val updated = current.items.map { item ->
                if (item.id == itemId) item.copy(included = !item.included) else item
            }
            state.copy(analysis = current.copy(items = updated))
        }
    }

    fun updateItemGrams(itemId: String, newGrams: Double) {
        val clamped = newGrams.coerceIn(5.0, 2000.0)
        _uiState.update { state ->
            val current = state.analysis ?: return@update state
            val updated = current.items.map { item ->
                if (item.id == itemId) item.copy(editedGrams = clamped) else item
            }
            state.copy(analysis = current.copy(items = updated))
        }
    }

    fun logReviewedMeal() {
        val state = _uiState.value
        val analysis = state.analysis ?: return
        val selectedItems = analysis.items.filter { it.included }
        if (selectedItems.isEmpty()) return

        val epochDay = selectedDayStore.selectedEpochDay.value
        val key = "vision_log_${epochDay}_${analysis.mealTitle}_${selectedItems.size}"
        viewModelScope.launch {
            idempotencyGuard.runIdempotent(key, dedupeWindowMs = 2_000L) {
                val now = System.currentTimeMillis()
                val sourceLabel = if (analysis.photoUri.isNullOrBlank()) "AI Meal Estimate" else "AI Meal Vision"
                val entries = selectedItems.mapIndexed { idx, item ->
                    MealLogEntry(
                        epochDay = epochDay,
                        loggedAtMillis = now + idx,
                        mealSlot = state.selectedMealSlot,
                        foodName = item.name,
                        gramsOrMl = item.editedGrams,
                        unit = "g",
                        mixSummary = "$sourceLabel • ${analysis.mealTitle}",
                        photoUri = analysis.photoUri,
                        nutrients = item.currentNutrients
                    )
                }
                mealLogRepository.logMeals(entries)
                _uiState.update { it.copy(loggedSuccess = true) }
            }
        }
    }

    fun clearAnalysis() {
        _uiState.update { it.copy(analysis = null, errorMessage = null, loggedSuccess = false) }
    }

    companion object {
        fun mergeDictatedText(existing: String, spoken: String): String {
            val cleanedSpoken = spoken.trim()
            if (cleanedSpoken.isEmpty()) return existing
            if (existing.isBlank()) return cleanedSpoken
            return if (existing.last().isWhitespace()) {
                existing + cleanedSpoken
            } else {
                "$existing $cleanedSpoken"
            }
        }
    }

    class Factory(
        private val mealVisionRepository: MealVisionRepository,
        private val mealLogRepository: MealLogRepository,
        private val userPreferencesRepository: UserPreferencesRepository,
        private val selectedDayStore: SelectedDayStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            MealVisionViewModel(
                mealVisionRepository,
                mealLogRepository,
                userPreferencesRepository,
                selectedDayStore
            ) as T
    }
}
