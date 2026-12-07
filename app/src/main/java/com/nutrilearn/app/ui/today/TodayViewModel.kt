package com.nutrilearn.app.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nutrilearn.app.domain.calculator.MealSuggestionEngine
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.model.CompleteMealSuggestion
import com.nutrilearn.app.domain.model.DailyNutritionSummary
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.MealSuggestionResult
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.domain.repository.FoodRepository
import com.nutrilearn.app.domain.repository.MealLogRepository
import com.nutrilearn.app.ui.state.SelectedDayStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TodayUiState(
    val selectedEpochDay: Long,
    val summary: DailyNutritionSummary,
    val statusFilter: NutrientStatus? = null,
    val mealSuggestionResult: MealSuggestionResult = MealSuggestionResult(
        missingNutrients = emptyList(),
        avoidedHighNutrients = emptyList(),
        suggestions = emptyList()
    ),
    val snackbarMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModel(
    private val mealLogRepository: MealLogRepository,
    private val foodRepository: FoodRepository,
    private val selectedDayStore: SelectedDayStore
) : ViewModel() {

    private val statusFilter = MutableStateFlow<NutrientStatus?>(null)
    private val snackbarMessage = MutableStateFlow<String?>(null)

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

    val uiState: StateFlow<TodayUiState> = combine(
        summaryFlow,
        foodRepository.observeAllFoods(),
        statusFilter,
        snackbarMessage
    ) { summary, allFoods, filter, msg ->
        val suggestions = MealSuggestionEngine.suggestCompleteMeals(
            summary = summary,
            availableFoods = allFoods,
            maxResults = 4
        )
        TodayUiState(
            selectedEpochDay = summary.epochDay,
            summary = summary,
            statusFilter = filter,
            mealSuggestionResult = suggestions,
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
            )
        )
    )

    fun selectDay(epochDay: Long) {
        selectedDayStore.selectDay(epochDay)
    }

    fun setStatusFilter(filter: NutrientStatus?) {
        statusFilter.value = filter
    }

    fun deleteMeal(entryId: Long) {
        viewModelScope.launch {
            mealLogRepository.deleteMeal(entryId)
        }
    }

    fun logCompleteSuggestedMeal(suggestion: CompleteMealSuggestion, slot: MealSlot) {
        viewModelScope.launch {
            val epochDay = selectedDayStore.selectedEpochDay.value
            val now = System.currentTimeMillis()
            val entries = suggestion.ingredients.mapIndexed { idx, ing ->
                MealLogEntry(
                    epochDay = epochDay,
                    loggedAtMillis = now + idx,
                    mealSlot = slot,
                    foodName = ing.food.name,
                    foodId = ing.food.id.takeIf { it > 0L },
                    gramsOrMl = ing.grams,
                    unit = ing.food.per100Unit,
                    mixSummary = "Smart Meal: ${suggestion.title}",
                    nutrients = ing.nutrients
                )
            }
            mealLogRepository.logMeals(entries)
            snackbarMessage.value = "Logged ${suggestion.title} (${entries.size} items)"
        }
    }

    fun consumeSnackbar() {
        snackbarMessage.value = null
    }

    class Factory(
        private val mealLogRepository: MealLogRepository,
        private val foodRepository: FoodRepository,
        private val selectedDayStore: SelectedDayStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            TodayViewModel(mealLogRepository, foodRepository, selectedDayStore) as T
    }
}
