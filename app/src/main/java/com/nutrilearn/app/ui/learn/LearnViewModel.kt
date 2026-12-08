package com.nutrilearn.app.ui.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nutrilearn.app.data.local.seed.NutrientEncyclopediaData
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.i18n.localizedName
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.MicronutrientIntake
import com.nutrilearn.app.domain.model.NutrientArticle
import com.nutrilearn.app.domain.model.NutrientCategory
import com.nutrilearn.app.domain.model.NutrientProgress
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.domain.model.NutrientType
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

enum class LearnFilter(val label: String) {
    ALL("All"),
    LOW_TODAY("Low Today"),
    VITAMINS("Vitamins"),
    MINERALS("Minerals"),
    TRACE("Trace Elements"),
    UNLEARNED("Unlearned")
}

data class LearnCardItem(
    val article: NutrientArticle,
    val progress: NutrientProgress,
    val todayIntake: MicronutrientIntake?
)

data class LearnUiState(
    val searchQuery: String = "",
    val selectedFilter: LearnFilter = LearnFilter.ALL,
    val masteredCount: Int = 0,
    val totalCount: Int = NutrientType.entries.size,
    val items: List<LearnCardItem> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class LearnViewModel(
    private val learningRepository: LearningRepository,
    private val mealLogRepository: MealLogRepository,
    selectedDayStore: SelectedDayStore
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(LearnFilter.ALL)

    private val entriesForDay = selectedDayStore.selectedEpochDay.flatMapLatest { day ->
        mealLogRepository.observeMealsForDay(day)
    }

    val uiState: StateFlow<LearnUiState> = combine(
        query,
        filter,
        learningRepository.observeProgress(),
        entriesForDay,
        mealLogRepository.observeDailyTargets()
    ) { q, activeFilter, progressMap, entries, targets ->
        val summary = NutritionCalculator.aggregateDay(0L, entries, targets)
        val allArticles = learningRepository.getAllArticles()
        val combined = allArticles.map { article ->
            LearnCardItem(
                article = article,
                progress = progressMap[article.type] ?: NutrientProgress(article.type),
                todayIntake = summary.statusFor(article.type)
            )
        }
        val masteredCount = combined.count { it.progress.isMastered }
        val filtered = combined.filter { item ->
            val deArticle = NutrientEncyclopediaData.get(item.article.type, AppLanguage.GERMAN)
            val matchesQuery = q.isBlank() ||
                item.article.type.displayName.contains(q, ignoreCase = true) ||
                item.article.type.localizedName(AppLanguage.GERMAN).contains(q, ignoreCase = true) ||
                item.article.tagline.contains(q, ignoreCase = true) ||
                deArticle.tagline.contains(q, ignoreCase = true) ||
                item.article.absorptionTip.contains(q, ignoreCase = true) ||
                deArticle.absorptionTip.contains(q, ignoreCase = true)
            val matchesFilter = when (activeFilter) {
                LearnFilter.ALL -> true
                LearnFilter.LOW_TODAY -> item.todayIntake?.status == NutrientStatus.LOW
                LearnFilter.VITAMINS -> item.article.type.category == NutrientCategory.VITAMINS
                LearnFilter.MINERALS -> item.article.type.category == NutrientCategory.MINERALS_ELECTROLYTES
                LearnFilter.TRACE -> item.article.type.category == NutrientCategory.TRACE_ELEMENTS
                LearnFilter.UNLEARNED -> !item.progress.isMastered
            }
            matchesQuery && matchesFilter
        }
        LearnUiState(
            searchQuery = q,
            selectedFilter = activeFilter,
            masteredCount = masteredCount,
            totalCount = allArticles.size,
            items = filtered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LearnUiState()
    )

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
    }

    fun onFilterSelect(newFilter: LearnFilter) {
        filter.value = newFilter
    }

    class Factory(
        private val learningRepository: LearningRepository,
        private val mealLogRepository: MealLogRepository,
        private val selectedDayStore: SelectedDayStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LearnViewModel(learningRepository, mealLogRepository, selectedDayStore) as T
    }
}
