package com.nutrilearn.app.ui.logfood

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.i18n.FoodGermanCatalog
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.repository.FoodRepository
import com.nutrilearn.app.domain.repository.MealLogRepository
import com.nutrilearn.app.domain.util.ActionIdempotencyGuard
import com.nutrilearn.app.ui.state.SelectedDayStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class LogFoodUiState(
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val categories: List<String> = emptyList(),
    val foods: List<FoodItem> = emptyList(),
    val recentAndFavoriteFoods: List<FoodItem> = emptyList(),
    val snackbarMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class LogFoodViewModel(
    private val foodRepository: FoodRepository,
    private val mealLogRepository: MealLogRepository,
    private val selectedDayStore: SelectedDayStore
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<String?>(null)
    private val snackbarMessage = MutableStateFlow<String?>(null)
    private val idempotencyGuard = ActionIdempotencyGuard()

    private val recentLogsFlow = mealLogRepository.observeMealsForRange(
        startEpochDay = LocalDate.now().toEpochDay() - 30L,
        endEpochDay = LocalDate.now().toEpochDay()
    )

    val uiState: StateFlow<LogFoodUiState> = combine(
        query,
        selectedCategory,
        foodRepository.observeAllFoods(),
        recentLogsFlow,
        snackbarMessage
    ) { q, category, allFoods, recentLogs, msg ->
        val cats = allFoods.map { it.category }.distinct().sorted()
        val matched = if (q.isBlank()) {
            allFoods
        } else {
            allFoods.filter { FoodGermanCatalog.matchesQuery(it, q) }
        }
        val filtered = if (category == null) matched else matched.filter { it.category == category }

        // Rank recent & frequent logged foods for 1-tap quick-log strip
        val foodsById = allFoods.associateBy { it.id }
        val foodsByName = allFoods.associateBy { it.name.trim().lowercase() }
        val countsByFoodId = mutableMapOf<Long, Pair<Int, Long>>() // count to latestTimestamp
        for (log in recentLogs) {
            val matchedFood = log.foodId?.let { foodsById[it] }
                ?: foodsByName[log.foodName.trim().lowercase()]
                ?: continue
            val prev = countsByFoodId[matchedFood.id]
            val count = (prev?.first ?: 0) + 1
            val latest = maxOf(prev?.second ?: 0L, log.loggedAtMillis)
            countsByFoodId[matchedFood.id] = count to latest
        }
        val recentsAndFavorites = countsByFoodId.entries
            .sortedWith(compareByDescending<Map.Entry<Long, Pair<Int, Long>>> { it.value.first }.thenByDescending { it.value.second })
            .mapNotNull { foodsById[it.key] }
            .take(8)
            .ifEmpty { allFoods.take(6) }

        LogFoodUiState(
            searchQuery = q,
            selectedCategory = category,
            categories = cats,
            foods = filtered,
            recentAndFavoriteFoods = recentsAndFavorites,
            snackbarMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LogFoodUiState()
    )

    private val _selectedFoodForLog = MutableStateFlow<FoodItem?>(null)
    val selectedFoodForLog: StateFlow<FoodItem?> = _selectedFoodForLog.asStateFlow()

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
    }

    fun onSelectCategory(category: String?) {
        selectedCategory.value = if (selectedCategory.value == category) null else category
    }

    fun openLogSheet(food: FoodItem) {
        _selectedFoodForLog.value = food
    }

    fun dismissLogSheet() {
        _selectedFoodForLog.value = null
    }

    fun logStandardPortion(food: FoodItem, gramsOrMl: Double, mealSlot: MealSlot) {
        if (gramsOrMl <= 0.0) return
        val key = "log_${food.id}_${food.name}_${gramsOrMl.toInt()}_${mealSlot.name}"
        viewModelScope.launch {
            idempotencyGuard.runIdempotent(key, dedupeWindowMs = 1_500L) {
                val scaled = NutritionCalculator.scalePer100(food.nutrientsPer100, gramsOrMl)
                mealLogRepository.logMeal(
                    MealLogEntry(
                        epochDay = selectedDayStore.selectedEpochDay.value,
                        mealSlot = mealSlot,
                        foodName = food.name,
                        foodId = food.id.takeIf { it > 0L },
                        gramsOrMl = gramsOrMl,
                        unit = food.per100Unit,
                        nutrients = scaled
                    )
                )
                _selectedFoodForLog.value = null
                snackbarMessage.value = "Logged ${food.name} (${gramsOrMl.toInt()} ${food.per100Unit})"
            }
        }
    }

    fun quickLogDefaultServing(food: FoodItem) {
        val grams = food.defaultServingGrams.coerceAtLeast(1.0)
        logStandardPortion(food, grams, MealSlot.forNow())
    }

    fun logCustomMix(
        baseFood: FoodItem,
        totalVolumeMl: Double,
        ratioPercent: Double,
        addedSaltGrams: Double,
        mealSlot: MealSlot
    ) {
        if (totalVolumeMl <= 0.0) return
        val key = "mix_${baseFood.id}_${totalVolumeMl.toInt()}_${ratioPercent.toInt()}_${mealSlot.name}"
        viewModelScope.launch {
            idempotencyGuard.runIdempotent(key, dedupeWindowMs = 1_500L) {
                val calc = NutritionCalculator.calculateCustomMix(
                    baseFood = baseFood,
                    totalVolumeMl = totalVolumeMl,
                    baseRatioPercent = ratioPercent,
                    addedSaltGrams = addedSaltGrams
                )
                mealLogRepository.logMeal(
                    MealLogEntry(
                        epochDay = selectedDayStore.selectedEpochDay.value,
                        mealSlot = mealSlot,
                        foodName = "${baseFood.name} Mix",
                        foodId = baseFood.id.takeIf { it > 0L },
                        gramsOrMl = calc.totalVolumeMl,
                        unit = "ml",
                        mixSummary = calc.summaryLabel,
                        nutrients = calc.nutrients
                    )
                )
                _selectedFoodForLog.value = null
                snackbarMessage.value = "Logged ${calc.summaryLabel}"
            }
        }
    }

    fun saveCustomFood(food: FoodItem, openPortionImmediately: Boolean = true) {
        viewModelScope.launch {
            val newId = foodRepository.saveCustomFood(food)
            val saved = food.copy(id = newId)
            snackbarMessage.value = "Saved custom food: ${saved.name}"
            if (openPortionImmediately) {
                _selectedFoodForLog.value = saved
            }
        }
    }

    fun consumeSnackbar() {
        snackbarMessage.value = null
    }

    class Factory(
        private val foodRepository: FoodRepository,
        private val mealLogRepository: MealLogRepository,
        private val selectedDayStore: SelectedDayStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LogFoodViewModel(foodRepository, mealLogRepository, selectedDayStore) as T
    }
}
