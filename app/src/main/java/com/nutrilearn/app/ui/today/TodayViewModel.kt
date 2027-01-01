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
import com.nutrilearn.app.domain.util.ActionIdempotencyGuard
import com.nutrilearn.app.ui.state.SelectedDayStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.nutrilearn.app.domain.i18n.t
import java.time.LocalDate

data class PendingMealDelete(
    val entry: MealLogEntry,
    val token: Long
)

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
    val laborWunderUnlocked: Boolean = false,
    val lastExactKcalConfettiEpochDay: Long? = null,
    val healthConnectConnected: Boolean = false,
    val showHealthCardOnToday: Boolean = true,
    val healthActivity: DailyHealthActivity? = null,
    val energyBalance: DailyEnergyBalance? = null,
    val isRefreshingHealth: Boolean = false,
    val aiMealState: AiMealSuggestionState = AiMealSuggestionState(),
    val pendingMealDelete: PendingMealDelete? = null,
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
    private val healthActivityCache = MutableStateFlow<Map<Long, DailyHealthActivity>>(emptyMap())
    private val isRefreshingHealth = MutableStateFlow(false)
    private val optimisticDeletedIds = MutableStateFlow<Set<Long>>(emptySet())
    private val optimisticEditedById = MutableStateFlow<Map<Long, MealLogEntry>>(emptyMap())
    private val pendingMealDelete = MutableStateFlow<PendingMealDelete?>(null)
    private var pendingDeleteCommitJob: Job? = null
    private val idempotencyGuard = ActionIdempotencyGuard()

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
                        // Stale-while-revalidate: keep cached day visible immediately while refreshing silently
                        isRefreshingHealth.value = true
                        try {
                            val fresh = healthConnectRepository.readDailyActivity(epochDay)
                            if (fresh != null) {
                                healthActivityCache.value = healthActivityCache.value + (epochDay to fresh)
                            }
                            // Prefetch previous day quietly so swiping left in date strip feels instant
                            val prevDay = epochDay - 1L
                            if (prevDay !in healthActivityCache.value) {
                                launch {
                                    runCatching { healthConnectRepository.readDailyActivity(prevDay) }
                                        .getOrNull()
                                        ?.let { prevActivity ->
                                            healthActivityCache.value = healthActivityCache.value + (prevDay to prevActivity)
                                        }
                                }
                            }
                        } finally {
                            isRefreshingHealth.value = false
                        }
                    } else {
                        healthActivityCache.value = emptyMap()
                        isRefreshingHealth.value = false
                    }
                }
        }
    }

    private val entriesForDay = selectedDayStore.selectedEpochDay.flatMapLatest { epochDay ->
        combine(
            mealLogRepository.observeMealsForDay(epochDay),
            optimisticDeletedIds,
            optimisticEditedById
        ) { rawEntries, deletedIds, editedMap ->
            rawEntries
                .filterNot { it.id in deletedIds }
                .map { entry -> editedMap[entry.id] ?: entry }
        }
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
            isGeminiConfigured = hasGemini,
            laborWunderUnlocked = profile.laborWunderUnlocked,
            lastExactKcalConfettiEpochDay = profile.lastExactKcalConfettiEpochDay
        )
    }

    private val healthBundleFlow = combine(
        healthConnectRepository.observeConnectionState(),
        healthActivityCache,
        isRefreshingHealth,
        userPreferencesRepository.observeUserProfile()
    ) { hcState, activityMap, refreshing, profile ->
        HealthBundle(
            hasReadPermission = hcState.hasAnyReadPermission,
            activityByDay = activityMap,
            refreshing = refreshing,
            goal = profile.goal,
            addActiveBurnToTarget = profile.addActiveBurnToTarget,
            showHealthCard = profile.showHealthCardOnToday,
            language = profile.language
        )
    }

    private data class HealthBundle(
        val hasReadPermission: Boolean,
        val activityByDay: Map<Long, DailyHealthActivity>,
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
        pendingMealDelete,
        snackbarMessage
    ) { base, health, aiState, pendingDel, msg ->
        currentLanguage = health.language
        val dayActivity = health.activityByDay[base.selectedEpochDay]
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
            pendingMealDelete = pendingDel,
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
            val day = selectedDayStore.selectedEpochDay.value
            isRefreshingHealth.value = true
            try {
                val fresh = healthConnectRepository.readDailyActivity(day)
                if (fresh != null) {
                    healthActivityCache.value = healthActivityCache.value + (day to fresh)
                }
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
        // Optimistic update: reflect edited meal immediately in ring, macros, and nutrient grid
        optimisticEditedById.value = optimisticEditedById.value + (updatedEntry.id to updatedEntry)
        viewModelScope.launch {
            runCatching {
                mealLogRepository.updateMeal(updatedEntry)
            }.onFailure {
                optimisticEditedById.value = optimisticEditedById.value - updatedEntry.id
                snackbarMessage.value = currentLanguage.t(
                    "Could not save edit — reverted",
                    "Änderung konnte nicht gespeichert werden"
                )
            }.onSuccess {
                optimisticEditedById.value = optimisticEditedById.value - updatedEntry.id
            }
        }
    }

    fun deleteMeal(entryId: Long) {
        val entry = uiState.value.summary.entries.firstOrNull { it.id == entryId }
        if (entry == null) {
            viewModelScope.launch { mealLogRepository.deleteMeal(entryId) }
            return
        }
        // Flush any previous pending delete immediately before starting a new 5s Undo window
        commitPendingDeleteImmediately()

        val token = System.currentTimeMillis()
        optimisticDeletedIds.value = optimisticDeletedIds.value + entry.id
        pendingMealDelete.value = PendingMealDelete(entry = entry, token = token)
        pendingDeleteCommitJob = viewModelScope.launch {
            delay(5_000L)
            if (pendingMealDelete.value?.token == token) {
                pendingMealDelete.value = null
                runCatching {
                    mealLogRepository.deleteMeal(entry.id)
                }.onFailure {
                    optimisticDeletedIds.value = optimisticDeletedIds.value - entry.id
                    snackbarMessage.value = currentLanguage.t(
                        "Delete failed — restored ${entry.foodName}",
                        "Löschen fehlgeschlagen — ${entry.foodName} wiederhergestellt"
                    )
                }.onSuccess {
                    optimisticDeletedIds.value = optimisticDeletedIds.value - entry.id
                }
            }
        }
    }

    fun undoPendingMealDelete() {
        val pending = pendingMealDelete.value ?: return
        pendingDeleteCommitJob?.cancel()
        pendingDeleteCommitJob = null
        pendingMealDelete.value = null
        optimisticDeletedIds.value = optimisticDeletedIds.value - pending.entry.id
    }

    fun commitPendingDeleteImmediately() {
        val pending = pendingMealDelete.value ?: return
        pendingDeleteCommitJob?.cancel()
        pendingDeleteCommitJob = null
        pendingMealDelete.value = null
        val entryId = pending.entry.id
        viewModelScope.launch {
            withContext(NonCancellable) {
                runCatching { mealLogRepository.deleteMeal(entryId) }
                optimisticDeletedIds.value = optimisticDeletedIds.value - entryId
            }
        }
    }

    override fun onCleared() {
        commitPendingDeleteImmediately()
        super.onCleared()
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
        val targetDay = selectedDayStore.selectedEpochDay.value
        val actionKey = "copy_prev_$targetDay"
        viewModelScope.launch {
            idempotencyGuard.runIdempotent(actionKey, dedupeWindowMs = 2_000L) {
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
    }

    fun generateAiSmartMeals(preferredSlot: MealSlot, userNote: String) {
        val current = uiState.value
        val result = current.mealSuggestionResult
        val key = "ai_chef_${current.selectedEpochDay}_${preferredSlot.name}_${userNote.trim()}"
        if (!idempotencyGuard.tryAcquire(key, dedupeWindowMs = 2_500L)) return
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
                    idempotencyGuard.markCompleted(key)
                    aiMealState.value = AiMealSuggestionState(
                        isLoading = false,
                        meals = meals,
                        errorMessage = if (meals.isEmpty()) "Gemini returned no meal ideas. Try again." else null
                    )
                },
                onFailure = { error ->
                    idempotencyGuard.releaseOnError(key)
                    aiMealState.value = aiMealState.value.copy(
                        isLoading = false,
                        errorMessage = GeminiVisionParser.formatApiError(error)
                    )
                }
            )
        }
    }

    fun logCompleteSuggestedMeal(suggestion: CompleteMealSuggestion, slot: MealSlot) {
        val epochDay = selectedDayStore.selectedEpochDay.value
        val key = "log_suggested_${epochDay}_${suggestion.id}_${slot.name}"
        viewModelScope.launch {
            idempotencyGuard.runIdempotent(key, dedupeWindowMs = 2_000L) {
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
    }

    fun consumeSnackbar() {
        snackbarMessage.value = null
    }

    fun unlockLaborWunder() {
        viewModelScope.launch {
            userPreferencesRepository.unlockLaborWunder()
        }
    }

    fun markExactKcalConfettiShown(epochDay: Long) {
        viewModelScope.launch {
            userPreferencesRepository.markExactKcalConfettiShown(epochDay)
        }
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
