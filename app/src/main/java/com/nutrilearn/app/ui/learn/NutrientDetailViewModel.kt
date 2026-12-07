package com.nutrilearn.app.ui.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.MicronutrientIntake
import com.nutrilearn.app.domain.model.NutrientArticle
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.repository.FoodRepository
import com.nutrilearn.app.domain.repository.LearningRepository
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

data class NutrientDetailUiState(
    val article: NutrientArticle,
    val isMastered: Boolean = false,
    val todayIntake: MicronutrientIntake? = null,
    val topFoods: List<FoodItem> = emptyList(),
    val snackbarMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class NutrientDetailViewModel(
    private val nutrientType: NutrientType,
    private val learningRepository: LearningRepository,
    private val foodRepository: FoodRepository,
    private val mealLogRepository: MealLogRepository,
    private val selectedDayStore: SelectedDayStore
) : ViewModel() {

    private val topFoods = MutableStateFlow<List<FoodItem>>(emptyList())
    private val snackbarMessage = MutableStateFlow<String?>(null)

    private val entriesForDay = selectedDayStore.selectedEpochDay.flatMapLatest { day ->
        mealLogRepository.observeMealsForDay(day)
    }

    val uiState: StateFlow<NutrientDetailUiState> = combine(
        learningRepository.observeProgress(),
        entriesForDay,
        mealLogRepository.observeDailyTargets(),
        topFoods,
        snackbarMessage
    ) { progressMap, entries, targets, foods, msg ->
        val summary = NutritionCalculator.aggregateDay(selectedDayStore.selectedEpochDay.value, entries, targets)
        NutrientDetailUiState(
            article = learningRepository.getArticle(nutrientType),
            isMastered = progressMap[nutrientType]?.isMastered == true,
            todayIntake = summary.statusFor(nutrientType),
            topFoods = foods,
            snackbarMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NutrientDetailUiState(article = learningRepository.getArticle(nutrientType))
    )

    init {
        viewModelScope.launch {
            learningRepository.markReviewed(nutrientType)
            topFoods.value = foodRepository.getTopFoodsForNutrient(nutrientType, limit = 6)
        }
    }

    fun markMastered(mastered: Boolean) {
        viewModelScope.launch {
            learningRepository.markMastered(nutrientType, mastered)
        }
    }

    fun quickLogFood(food: FoodItem, gramsOrMl: Double, slot: MealSlot) {
        viewModelScope.launch {
            val scaled = NutritionCalculator.scalePer100(food.nutrientsPer100, gramsOrMl)
            mealLogRepository.logMeal(
                MealLogEntry(
                    epochDay = selectedDayStore.selectedEpochDay.value,
                    mealSlot = slot,
                    foodName = food.name,
                    foodId = food.id.takeIf { it > 0L },
                    gramsOrMl = gramsOrMl,
                    unit = food.per100Unit,
                    nutrients = scaled
                )
            )
            snackbarMessage.value = "Logged ${food.name} (${gramsOrMl.toInt()} ${food.per100Unit})"
        }
    }

    fun quickLogCustomMix(
        food: FoodItem,
        totalVolumeMl: Double,
        ratioPercent: Double,
        addedSaltGrams: Double,
        slot: MealSlot
    ) {
        viewModelScope.launch {
            val calc = NutritionCalculator.calculateCustomMix(food, totalVolumeMl, ratioPercent, addedSaltGrams)
            mealLogRepository.logMeal(
                MealLogEntry(
                    epochDay = selectedDayStore.selectedEpochDay.value,
                    mealSlot = slot,
                    foodName = "${food.name} Mix",
                    foodId = food.id.takeIf { it > 0L },
                    gramsOrMl = calc.totalVolumeMl,
                    unit = "ml",
                    mixSummary = calc.summaryLabel,
                    nutrients = calc.nutrients
                )
            )
            snackbarMessage.value = "Logged ${calc.summaryLabel}"
        }
    }

    fun consumeSnackbar() {
        snackbarMessage.value = null
    }

    class Factory(
        private val nutrientType: NutrientType,
        private val learningRepository: LearningRepository,
        private val foodRepository: FoodRepository,
        private val mealLogRepository: MealLogRepository,
        private val selectedDayStore: SelectedDayStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            NutrientDetailViewModel(
                nutrientType,
                learningRepository,
                foodRepository,
                mealLogRepository,
                selectedDayStore
            ) as T
    }
}
