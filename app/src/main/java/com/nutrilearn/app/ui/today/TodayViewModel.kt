package com.nutrilearn.app.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.model.DailyNutritionSummary
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.NutrientStatus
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
    val statusFilter: NutrientStatus? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModel(
    private val mealLogRepository: MealLogRepository,
    private val selectedDayStore: SelectedDayStore
) : ViewModel() {

    private val statusFilter = MutableStateFlow<NutrientStatus?>(null)

    private val entriesForDay = selectedDayStore.selectedEpochDay.flatMapLatest { epochDay ->
        mealLogRepository.observeMealsForDay(epochDay)
    }

    val uiState: StateFlow<TodayUiState> = combine(
        selectedDayStore.selectedEpochDay,
        entriesForDay,
        mealLogRepository.observeDailyTargets(),
        statusFilter
    ) { epochDay, entries, targets, filter ->
        val summary = NutritionCalculator.aggregateDay(epochDay, entries, targets)
        TodayUiState(
            selectedEpochDay = epochDay,
            summary = summary,
            statusFilter = filter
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

    class Factory(
        private val mealLogRepository: MealLogRepository,
        private val selectedDayStore: SelectedDayStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            TodayViewModel(mealLogRepository, selectedDayStore) as T
    }
}
