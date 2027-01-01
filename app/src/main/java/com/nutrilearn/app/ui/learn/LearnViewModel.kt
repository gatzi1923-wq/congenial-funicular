package com.nutrilearn.app.ui.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nutrilearn.app.data.local.seed.FoodFactCatalog
import com.nutrilearn.app.data.local.seed.NutrientEncyclopediaData
import com.nutrilearn.app.data.remote.gemini.FoodFactDeepDiveRepository
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.i18n.localizedName
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.FoodFact
import com.nutrilearn.app.domain.model.FoodFactDeepDive
import com.nutrilearn.app.domain.model.MicronutrientIntake
import com.nutrilearn.app.domain.model.NutrientArticle
import com.nutrilearn.app.domain.model.NutrientCategory
import com.nutrilearn.app.domain.model.NutrientProgress
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.repository.LearningRepository
import com.nutrilearn.app.domain.repository.MealLogRepository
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
    val masteredTypes: Set<NutrientType> = emptySet(),
    val items: List<LearnCardItem> = emptyList(),
    val currentFact: FoodFact = FoodFactCatalog.factForEpochDay(LocalDate.now().toEpochDay(), AppLanguage.ENGLISH),
    val currentFactNutrientMastered: Boolean = false,
    val isViewingTodaysFact: Boolean = true,
    val laborWunderUnlocked: Boolean = false,
    val deepDive: FoodFactDeepDive? = null,
    val isDeepDiveLoading: Boolean = false,
    val deepDiveError: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class LearnViewModel(
    private val learningRepository: LearningRepository,
    private val mealLogRepository: MealLogRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val foodFactDeepDiveRepository: FoodFactDeepDiveRepository,
    selectedDayStore: SelectedDayStore
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(LearnFilter.ALL)
    private val customFactId = MutableStateFlow<String?>(null)
    private val deepDiveState = MutableStateFlow<Triple<FoodFactDeepDive?, Boolean, String?>>(Triple(null, false, null))
    private val optimisticMasteredTypes = MutableStateFlow<Set<NutrientType>>(emptySet())
    private val prefetchedDeepDives = mutableMapOf<String, FoodFactDeepDive>()
    private var activeLanguage: AppLanguage = AppLanguage.ENGLISH
    private var latestLoggedFoodNames: List<String> = emptyList()

    private val entriesForDay = selectedDayStore.selectedEpochDay.flatMapLatest { day ->
        mealLogRepository.observeMealsForDay(day)
    }

    private val articlesFlow = combine(
        query,
        filter,
        learningRepository.observeProgress(),
        entriesForDay,
        mealLogRepository.observeDailyTargets()
    ) { q, activeFilter, progressMap, entries, targets ->
        val summary = NutritionCalculator.aggregateDay(0L, entries, targets)
        latestLoggedFoodNames = entries.map { it.foodName }.distinct().take(6)
        val allArticles = learningRepository.getAllArticles()
        val combined = allArticles.map { article ->
            LearnCardItem(
                article = article,
                progress = progressMap[article.type] ?: NutrientProgress(article.type),
                todayIntake = summary.statusFor(article.type)
            )
        }
        val masteredTypes = combined.filter { it.progress.isMastered }.map { it.article.type }.toSet()
        val masteredCount = masteredTypes.size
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
            masteredTypes = masteredTypes,
            items = filtered
        )
    }

    val uiState: StateFlow<LearnUiState> = combine(
        articlesFlow,
        userPreferencesRepository.observeUserProfile(),
        customFactId,
        deepDiveState,
        optimisticMasteredTypes
    ) { base, profile, overrideFactId, dd, optimisticMastered ->
        val lang = profile.language
        activeLanguage = lang
        val todayFact = FoodFactCatalog.factForEpochDay(LocalDate.now().toEpochDay(), lang)
        val shownFact = overrideFactId?.let { FoodFactCatalog.getById(it, lang) } ?: todayFact
        val validDeepDive = dd.first?.takeIf { it.factId == shownFact.id && it.languageCode == lang.code }
        val mergedMastered = base.masteredTypes + optimisticMastered
        val factMastered = shownFact.relatedNutrient in mergedMastered
        val mergedItems = if (optimisticMastered.isEmpty()) {
            base.items
        } else {
            base.items.map { item ->
                if (item.article.type in optimisticMastered && !item.progress.isMastered) {
                    item.copy(progress = item.progress.copy(isMastered = true))
                } else {
                    item
                }
            }
        }
        base.copy(
            masteredCount = mergedMastered.size,
            masteredTypes = mergedMastered,
            items = mergedItems,
            currentFact = shownFact,
            currentFactNutrientMastered = factMastered,
            isViewingTodaysFact = shownFact.id == todayFact.id,
            laborWunderUnlocked = profile.laborWunderUnlocked,
            deepDive = validDeepDive,
            isDeepDiveLoading = dd.second,
            deepDiveError = dd.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LearnUiState()
    )

    init {
        loadCachedDeepDiveForCurrentFact()
    }

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
    }

    fun onFilterSelect(newFilter: LearnFilter) {
        filter.value = newFilter
    }

    fun showNextFact() {
        val currentId = uiState.value.currentFact.id
        val next = FoodFactCatalog.nextAfter(currentId, activeLanguage)
        customFactId.value = next.id
        deepDiveState.value = Triple(null, false, null)
        loadCachedDeepDiveFor(next.id)
    }

    fun resetToTodaysFact() {
        customFactId.value = null
        deepDiveState.value = Triple(null, false, null)
        loadCachedDeepDiveForCurrentFact()
    }

    fun requestDeepDive(customAngle: String? = null) {
        val fact = uiState.value.currentFact
        val lang = activeLanguage
        if (deepDiveState.value.second) return
        deepDiveState.value = Triple(null, true, null)
        val mealsCtx = latestLoggedFoodNames.takeIf { it.isNotEmpty() }?.joinToString(", ")
        viewModelScope.launch {
            foodFactDeepDiveRepository.generateDeepDive(
                fact = fact,
                language = lang,
                customAngle = customAngle,
                todayMealsContext = mealsCtx
            ).fold(
                onSuccess = { dd ->
                    deepDiveState.value = Triple(dd, false, null)
                },
                onFailure = { err ->
                    val fallbackMsg = if (lang == AppLanguage.GERMAN) {
                        "Vertiefung konnte nicht geladen werden: ${err.localizedMessage ?: "Netzwerkfehler"}"
                    } else {
                        "Could not load deep-dive: ${err.localizedMessage ?: "network error"}"
                    }
                    deepDiveState.value = Triple(null, false, fallbackMsg)
                }
            )
        }
    }

    fun markFactNutrientMastered(type: NutrientType) {
        // Optimistic update: increment X / 24 and unlock immediately, rolling back on DB error
        optimisticMasteredTypes.value = optimisticMasteredTypes.value + type
        viewModelScope.launch {
            runCatching {
                learningRepository.markMastered(type, true)
            }.onFailure {
                optimisticMasteredTypes.value = optimisticMasteredTypes.value - type
            }.onSuccess {
                optimisticMasteredTypes.value = optimisticMasteredTypes.value - type
            }
        }
    }

    private fun loadCachedDeepDiveForCurrentFact() {
        val todayId = FoodFactCatalog.factForEpochDay(LocalDate.now().toEpochDay(), activeLanguage).id
        loadCachedDeepDiveFor(customFactId.value ?: todayId)
    }

    private fun loadCachedDeepDiveFor(factId: String) {
        val cacheKey = "${factId}_${activeLanguage.code}"
        prefetchedDeepDives[cacheKey]?.let { warm ->
            deepDiveState.value = Triple(warm, false, null)
            return
        }
        viewModelScope.launch {
            val cached = foodFactDeepDiveRepository.getCached(factId, activeLanguage)
            if (cached != null) {
                prefetchedDeepDives[cacheKey] = cached
                deepDiveState.value = Triple(cached, false, null)
            }
            // Quietly warm up next Food-Fact cache so "Another fact" transitions instantly
            val nextFact = FoodFactCatalog.nextAfter(factId, activeLanguage)
            val nextKey = "${nextFact.id}_${activeLanguage.code}"
            if (nextKey !in prefetchedDeepDives) {
                foodFactDeepDiveRepository.getCached(nextFact.id, activeLanguage)?.let { nextCached ->
                    prefetchedDeepDives[nextKey] = nextCached
                }
            }
        }
    }

    class Factory(
        private val learningRepository: LearningRepository,
        private val mealLogRepository: MealLogRepository,
        private val userPreferencesRepository: UserPreferencesRepository,
        private val foodFactDeepDiveRepository: FoodFactDeepDiveRepository,
        private val selectedDayStore: SelectedDayStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LearnViewModel(
                learningRepository = learningRepository,
                mealLogRepository = mealLogRepository,
                userPreferencesRepository = userPreferencesRepository,
                foodFactDeepDiveRepository = foodFactDeepDiveRepository,
                selectedDayStore = selectedDayStore
            ) as T
    }
}
