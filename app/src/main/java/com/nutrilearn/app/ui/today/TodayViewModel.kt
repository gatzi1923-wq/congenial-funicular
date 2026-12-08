package com.nutrilearn.app.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nutrilearn.app.data.remote.gemini.GeminiVisionParser
import com.nutrilearn.app.domain.calculator.LongTermNutrientAnalyzer
import com.nutrilearn.app.domain.calculator.MealSuggestionEngine
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.model.CompleteMealSuggestion
import com.nutrilearn.app.domain.model.DailyNutritionSummary
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.MealSuggestionResult
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.domain.model.NutrientTrendReport
import com.nutrilearn.app.domain.model.TrendWindow
import com.nutrilearn.app.domain.repository.AiMealSuggestionRepository
import com.nutrilearn.app.domain.repository.FoodRepository
import com.nutrilearn.app.domain.repository.MealLogRepository
import com.nutrilearn.app.domain.repository.MealVisionRepository
import com.nutrilearn.app.domain.repository.UserPreferencesRepository
import com.nutrilearn.app.ui.state.SelectedDayStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class AiMealSuggestionState(
    val isLoading: Boolean = false,
    val meals: List<CompleteMealSuggestion> = emptyList(),
    val errorMessage: String? = null
)

data class TodayUiState(
    val selectedEpochDay: Long,
    val summary: DailyNutritionSummary,
    val statusFilter: NutrientStatus? = null,
    val chronicShortfalls: List<NutrientTrendReport> = emptyList(),
    val mealSuggestionResult: MealSuggestionResult = MealSuggestionResult(
        missingNutrients = emptyList(),
        avoidedHighNutrients = emptyList(),
        suggestions = emptyList()
    ),
    val isGeminiConfigured: Boolean = false,
    val aiMealState: AiMealSuggestionState = AiMealSuggestionState(),
    val snackbarMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModel(
    private val mealLogRepository: MealLogRepository,
    private val foodRepository: FoodRepository,
    private val aiMealSuggestionRepository: AiMealSuggestionRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val mealVisionRepository: MealVisionRepository,
    private val selectedDayStore: SelectedDayStore
) : ViewModel() {

    private val statusFilter = MutableStateFlow<NutrientStatus?>(null)
    private val snackbarMessage = MutableStateFlow<String?>(null)
    private val aiMealState = MutableStateFlow(AiMealSuggestionState())

    private val entriesForDay = selectedDayStore.selectedEpochDay.flatMapLatest { epochDay ->
        mealLogRepository.observeMealsForDay(epochDay)
    }

    private val summaryFlow = combine(
        selectedDayStore.selectedEpochDay,
        entriesForDay,
        mealLogRepository.observeDailyTargets()
    ) { epochDay, entries, targets ->
        NutritionCalculator.aggregateDay(epochDay, entries, targets)
    }

    private val chronicShortfallsFlow = selectedDayStore.selectedEpochDay.flatMapLatest { selectedDay ->
        val endDay = maxOf(selectedDay, LocalDate.now().toEpochDay())
        val startDay = endDay - (TrendWindow.DAYS_14.days - 1)
        combine(
            mealLogRepository.observeMealsForRange(startDay, endDay),
            mealLogRepository.observeDailyTargets()
        ) { rangeEntries, targets ->
            val report = LongTermNutrientAnalyzer.analyze(
                window = TrendWindow.DAYS_14,
                endEpochDay = endDay,
                entries = rangeEntries,
                targets = targets
            )
            report.highRiskNutrients + report.persistentDeficitNutrients
        }
    }

    private val baseFlow = combine(
        summaryFlow,
        foodRepository.observeAllFoods(),
        statusFilter,
        userPreferencesRepository.observeUserProfile(),
        chronicShortfallsFlow
    ) { summary, allFoods, filter, profile, chronicShortfalls ->
        val suggestions = MealSuggestionEngine.suggestCompleteMeals(
            summary = summary,
            availableFoods = allFoods,
            maxResults = 4,
            chronicDeficitNutrients = chronicShortfalls.map { it.type }.toSet(),
            language = profile.language
        )
        val hasGemini = profile.geminiApiKey.isNotBlank() || mealVisionRepository.isBuildApiConfigured()
        TodayUiState(
            selectedEpochDay = summary.epochDay,
            summary = summary,
            statusFilter = filter,
            chronicShortfalls = chronicShortfalls,
            mealSuggestionResult = suggestions,
            isGeminiConfigured = hasGemini
        )
    }

    val uiState: StateFlow<TodayUiState> = combine(
        baseFlow,
        aiMealState,
        snackbarMessage
    ) { base, aiState, msg ->
        base.copy(
            aiMealState = aiState,
            snackbarMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodayUiState(
            selectedEpochDay = selectedDayStore.selectedEpochDay.value,
            summary = NutritionCalculator.aggregateDay(
                selectedDayStore.selectedEpochDay.value,
                emptyList(),
                DailyTargets()
            ),
            isGeminiConfigured = mealVisionRepository.isBuildApiConfigured()
        )
    )

    fun selectDay(epochDay: Long) {
        selectedDayStore.selectDay(epochDay)
        aiMealState.value = AiMealSuggestionState()
    }

    fun setStatusFilter(filter: NutrientStatus?) {
        statusFilter.value = filter
    }

    fun updateMeal(updatedEntry: MealLogEntry) {
        viewModelScope.launch {
            mealLogRepository.updateMeal(updatedEntry)
        }
    }

    fun deleteMeal(entryId: Long) {
        viewModelScope.launch {
            mealLogRepository.deleteMeal(entryId)
        }
    }

    fun generateAiSmartMeals(preferredSlot: MealSlot, userNote: String) {
        val current = uiState.value
        val result = current.mealSuggestionResult
        aiMealState.value = aiMealState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            val generated = aiMealSuggestionRepository.generateSmartMeals(
                summary = current.summary,
                missingNutrients = result.missingNutrients,
                avoidedHighNutrients = result.avoidedHighNutrients,
                preferredSlot = preferredSlot,
                userNote = userNote,
                chronicDeficitNutrients = current.chronicShortfalls.map { it.type }
            )
            generated.fold(
                onSuccess = { meals ->
                    aiMealState.value = AiMealSuggestionState(
                        isLoading = false,
                        meals = meals,
                        errorMessage = if (meals.isEmpty()) "Gemini returned no meal ideas. Try again." else null
                    )
                },
                onFailure = { error ->
                    aiMealState.value = aiMealState.value.copy(
                        isLoading = false,
                        errorMessage = GeminiVisionParser.formatApiError(error)
                    )
                }
            )
        }
    }

    fun logCompleteSuggestedMeal(suggestion: CompleteMealSuggestion, slot: MealSlot) {
        viewModelScope.launch {
            val epochDay = selectedDayStore.selectedEpochDay.value
            val now = System.currentTimeMillis()
            val prefix = if (suggestion.isAiGenerated) "Gemini AI Meal" else "Smart Meal"
            val entries = suggestion.ingredients.mapIndexed { idx, ing ->
                MealLogEntry(
                    epochDay = epochDay,
                    loggedAtMillis = now + idx,
                    mealSlot = slot,
                    foodName = ing.food.name,
                    foodId = ing.food.id.takeIf { it > 0L },
                    gramsOrMl = ing.grams,
                    unit = ing.food.per100Unit,
                    mixSummary = "$prefix: ${suggestion.title}",
                    nutrients = ing.nutrients
                )
            }
            mealLogRepository.logMeals(entries)
            aiMealState.value = AiMealSuggestionState()
            snackbarMessage.value = "Logged ${suggestion.title} (${entries.size} items)"
        }
    }

    fun consumeSnackbar() {
        snackbarMessage.value = null
    }

    class Factory(
        private val mealLogRepository: MealLogRepository,
        private val foodRepository: FoodRepository,
        private val aiMealSuggestionRepository: AiMealSuggestionRepository,
        private val userPreferencesRepository: UserPreferencesRepository,
        private val mealVisionRepository: MealVisionRepository,
        private val selectedDayStore: SelectedDayStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            TodayViewModel(
                mealLogRepository,
                foodRepository,
                aiMealSuggestionRepository,
                userPreferencesRepository,
                mealVisionRepository,
                selectedDayStore
            ) as T
    }
}
