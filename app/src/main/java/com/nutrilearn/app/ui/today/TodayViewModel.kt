package com.nutrilearn.app.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nutrilearn.app.data.remote.gemini.GeminiVisionParser
import com.nutrilearn.app.domain.calculator.HabitStreakCalculator
import com.nutrilearn.app.domain.calculator.LongTermNutrientAnalyzer
import com.nutrilearn.app.domain.calculator.MealSuggestionEngine
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.calculator.StreakSummary
import com.nutrilearn.app.domain.model.CompleteMealSuggestion
import com.nutrilearn.app.domain.model.DailyEnergyBalance
import com.nutrilearn.app.domain.model.DailyHealthActivity
import com.nutrilearn.app.domain.model.DailyNutritionSummary
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.HealthBalanceCalculator
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.MealSuggestionResult
import com.nutrilearn.app.domain.model.MicronutrientIntake
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.domain.model.NutrientTrendReport
import com.nutrilearn.app.domain.model.TrendWindow
import com.nutrilearn.app.domain.repository.AiMealSuggestionRepository
import com.nutrilearn.app.domain.repository.FoodRepository
import com.nutrilearn.app.domain.repository.HealthConnectRepository
import com.nutrilearn.app.domain.repository.MealLogRepository
import com.nutrilearn.app.domain.repository.MealVisionRepository
import com.nutrilearn.app.domain.repository.UserPreferencesRepository
import com.nutrilearn.app.ui.state.SelectedDayStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.nutrilearn.app.domain.i18n.t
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
    val streakSummary: StreakSummary = StreakSummary(),
    val dayCompletionByEpochDay: Map<Long, Float> = emptyMap(),
    val dailyFocusNutrients: List<MicronutrientIntake> = emptyList(),
    val previousLoggedDayEntries: List<MealLogEntry> = emptyList(),
    val mealSuggestionResult: MealSuggestionResult = MealSuggestionResult(
        missingNutrients = emptyList(),
        avoidedHighNutrients = emptyList(),
        suggestions = emptyList()
    ),
    val isGeminiConfigured: Boolean = false,
    val healthConnectConnected: Boolean = false,
    val showHealthCardOnToday: Boolean = true,
    val healthActivity: DailyHealthActivity? = null,
    val energyBalance: DailyEnergyBalance? = null,
    val isRefreshingHealth: Boolean = false,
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
    private val healthConnectRepository: HealthConnectRepository,
    private val selectedDayStore: SelectedDayStore
) : ViewModel() {

    private val statusFilter = MutableStateFlow<NutrientStatus?>(null)
    private val snackbarMessage = MutableStateFlow<String?>(null)
    private val aiMealState = MutableStateFlow(AiMealSuggestionState())
    private val healthActivity = MutableStateFlow<DailyHealthActivity?>(null)
    private val isRefreshingHealth = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            combine(
                selectedDayStore.selectedEpochDay,
                healthConnectRepository.observeConnectionState()
            ) { epochDay, hcState ->
                epochDay to hcState.hasAnyReadPermission
            }
                .distinctUntilChanged()
                .collect { (epochDay, hasRead) ->
                    if (hasRead) {
                        isRefreshingHealth.value = true
                        try {
                            healthActivity.value = healthConnectRepository.readDailyActivity(epochDay)
                        } finally {
                            isRefreshingHealth.value = false
                        }
                    } else {
                        healthActivity.value = null
                        isRefreshingHealth.value = false
                    }
                }
        }
    }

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

    private data class HabitTrendBundle(
        val chronicShortfalls: List<NutrientTrendReport>,
        val streakSummary: StreakSummary,
        val dayCompletionByEpochDay: Map<Long, Float>,
        val previousLoggedDayEntries: List<MealLogEntry>
    )

    private val chronicShortfallsFlow = selectedDayStore.selectedEpochDay.flatMapLatest { selectedDay ->
        val today = LocalDate.now().toEpochDay()
        val endDay = maxOf(selectedDay, today)
        val startDay = endDay - 29L // 30-day window covers Trends 14d + Streak Freeze + DateStrip rings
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
            val entriesByDay = rangeEntries.groupBy { it.epochDay }
            val trackedDays = entriesByDay.keys
            val streakSummary = HabitStreakCalculator.calculateStreak(
                trackedEpochDays = trackedDays,
                todayEpochDay = today,
                freezesPerRollingWeek = 1
            )
            val safeTargetKcal = targets.kcal.coerceAtLeast(1.0)
            val completionMap = entriesByDay.mapValues { (_, dayMeals) ->
                val dayKcal = dayMeals.sumOf { it.nutrients.kcal }
                (dayKcal / safeTargetKcal).toFloat().coerceIn(0f, 1f)
            }
            val prevDay = rangeEntries
                .filter { it.epochDay < selectedDay }
                .maxOfOrNull { it.epochDay }
            val prevDayMeals = if (prevDay != null) {
                rangeEntries.filter { it.epochDay == prevDay }.sortedBy { it.loggedAtMillis }
            } else {
                emptyList()
            }
            HabitTrendBundle(
                chronicShortfalls = report.highRiskNutrients + report.persistentDeficitNutrients,
                streakSummary = streakSummary,
                dayCompletionByEpochDay = completionMap,
                previousLoggedDayEntries = prevDayMeals
            )
        }
    }

    private val baseFlow = combine(
        summaryFlow,
        foodRepository.observeAllFoods(),
        statusFilter,
        userPreferencesRepository.observeUserProfile(),
        chronicShortfallsFlow
    ) { summary, allFoods, filter, profile, bundle ->
        val suggestions = MealSuggestionEngine.suggestCompleteMeals(
            summary = summary,
            availableFoods = allFoods,
            maxResults = 4,
            chronicDeficitNutrients = bundle.chronicShortfalls.map { it.type }.toSet(),
            language = profile.language
        )
        val focusNutrients = HabitStreakCalculator.selectDailyFocusNutrients(
            summary = summary,
            chronicShortfalls = bundle.chronicShortfalls,
            count = 2
        )
        val hasGemini = profile.geminiApiKey.isNotBlank() || mealVisionRepository.isBuildApiConfigured()
        TodayUiState(
            selectedEpochDay = summary.epochDay,
            summary = summary,
            statusFilter = filter,
            chronicShortfalls = bundle.chronicShortfalls,
            streakSummary = bundle.streakSummary,
            dayCompletionByEpochDay = bundle.dayCompletionByEpochDay,
            dailyFocusNutrients = focusNutrients,
            previousLoggedDayEntries = bundle.previousLoggedDayEntries,
            mealSuggestionResult = suggestions,
            isGeminiConfigured = hasGemini
        )
    }

    private val healthBundleFlow = combine(
        healthConnectRepository.observeConnectionState(),
        healthActivity,
        isRefreshingHealth,
        userPreferencesRepository.observeUserProfile()
    ) { hcState, activity, refreshing, profile ->
        HealthBundle(
            hasReadPermission = hcState.hasAnyReadPermission,
            activity = activity,
            refreshing = refreshing,
            goal = profile.goal,
            addActiveBurnToTarget = profile.addActiveBurnToTarget,
            showHealthCard = profile.showHealthCardOnToday,
            language = profile.language
        )
    }

    private data class HealthBundle(
        val hasReadPermission: Boolean,
        val activity: DailyHealthActivity?,
        val refreshing: Boolean,
        val goal: com.nutrilearn.app.domain.model.NutritionGoal,
        val addActiveBurnToTarget: Boolean,
        val showHealthCard: Boolean,
        val language: com.nutrilearn.app.domain.model.AppLanguage
    )

    private var currentLanguage = com.nutrilearn.app.domain.model.AppLanguage.ENGLISH

    val uiState: StateFlow<TodayUiState> = combine(
        baseFlow,
        healthBundleFlow,
        aiMealState,
        snackbarMessage
    ) { base, health, aiState, msg ->
        currentLanguage = health.language
        val dayActivity = health.activity?.takeIf { it.epochDay == base.selectedEpochDay }
        val effectiveTargetKcal = HealthBalanceCalculator.effectiveCalorieTarget(
            baseTargetKcal = base.summary.targets.kcal,
            activity = dayActivity,
            addActiveBurnToTarget = health.addActiveBurnToTarget
        )
        val adjustedSummary = if (effectiveTargetKcal != base.summary.targets.kcal) {
            base.summary.copy(targets = base.summary.targets.copy(kcal = effectiveTargetKcal))
        } else {
            base.summary
        }
        val balance = if (health.hasReadPermission) {
            HealthBalanceCalculator.computeBalance(
                eatenKcal = adjustedSummary.totals.kcal,
                activity = dayActivity,
                goal = health.goal
            )
        } else {
            null
        }
        base.copy(
            summary = adjustedSummary,
            healthConnectConnected = health.hasReadPermission,
            showHealthCardOnToday = health.showHealthCard,
            healthActivity = dayActivity,
            energyBalance = balance,
            isRefreshingHealth = health.refreshing,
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

    fun refreshHealthActivity() {
        viewModelScope.launch {
            isRefreshingHealth.value = true
            try {
                healthActivity.value = healthConnectRepository.readDailyActivity(selectedDayStore.selectedEpochDay.value)
            } finally {
                isRefreshingHealth.value = false
            }
        }
    }

    fun toggleHealthCardExpanded() {
        viewModelScope.launch {
            val next = !uiState.value.showHealthCardOnToday
            userPreferencesRepository.updateShowHealthCardOnToday(next)
        }
    }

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

    fun copyPreviousDayMeals() {
        val sourceEntries = uiState.value.previousLoggedDayEntries
        if (sourceEntries.isEmpty()) {
            snackbarMessage.value = currentLanguage.t(
                "No recent meals found to copy yet",
                "Noch keine vorherigen Mahlzeiten zum Kopieren gefunden"
            )
            return
        }
        viewModelScope.launch {
            val targetDay = selectedDayStore.selectedEpochDay.value
            val now = System.currentTimeMillis()
            val cloned = sourceEntries.mapIndexed { idx, entry ->
                entry.copy(
                    id = 0L,
                    epochDay = targetDay,
                    loggedAtMillis = now + idx
                )
            }
            mealLogRepository.logMeals(cloned)
            snackbarMessage.value = currentLanguage.t(
                "Copied ${cloned.size} meal${if (cloned.size == 1) "" else "s"} from your last tracked day",
                "${cloned.size} Mahlzeit${if (cloned.size == 1) "" else "en"} vom letzten Tag übernommen"
            )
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
        private val healthConnectRepository: HealthConnectRepository,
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
                healthConnectRepository,
                selectedDayStore
            ) as T
    }
}
