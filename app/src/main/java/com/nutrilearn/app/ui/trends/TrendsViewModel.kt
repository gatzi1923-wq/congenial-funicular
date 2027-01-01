package com.nutrilearn.app.ui.trends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nutrilearn.app.domain.calculator.LongTermNutrientAnalyzer
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.DeficiencyRiskLevel
import com.nutrilearn.app.domain.model.LongTermNutritionReport
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.TrendWindow
import com.nutrilearn.app.domain.repository.LearningRepository
import com.nutrilearn.app.domain.repository.MealLogRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

enum class TrendRiskFilter(val label: String) {
    ALL("All"),
    AT_RISK("At Risk"),
    WATCH("Watch"),
    HEALTHY("Healthy")
}

data class TrendsUiState(
    val selectedWindow: TrendWindow = TrendWindow.DAYS_14,
    val selectedFilter: TrendRiskFilter = TrendRiskFilter.ALL,
    val report: LongTermNutritionReport = LongTermNutrientAnalyzer.analyze(
        window = TrendWindow.DAYS_14,
        endEpochDay = LocalDate.now().toEpochDay(),
        entries = emptyList(),
        targets = DailyTargets()
    ),
    val priorWindowDeltaByType: Map<NutrientType, Int> = emptyMap(),
    val hasLoaded: Boolean = false,
    val deficiencySignsByType: Map<NutrientType, List<String>> = emptyMap()
)

@OptIn(ExperimentalCoroutinesApi::class)
class TrendsViewModel(
    private val mealLogRepository: MealLogRepository,
    private val learningRepository: LearningRepository
) : ViewModel() {

    private val selectedWindow = MutableStateFlow(TrendWindow.DAYS_14)
    private val selectedFilter = MutableStateFlow(TrendRiskFilter.ALL)

    private val deficiencySignsMap: Map<NutrientType, List<String>> =
        learningRepository.getAllArticles().associate { it.type to it.deficiencySigns }

    private val entriesInDoubleWindow = selectedWindow.flatMapLatest { window ->
        val endDay = LocalDate.now().toEpochDay()
        val startDay = endDay - (window.days * 2L - 1L)
        mealLogRepository.observeMealsForRange(startDay, endDay)
    }

    val uiState: StateFlow<TrendsUiState> = combine(
        selectedWindow,
        selectedFilter,
        entriesInDoubleWindow,
        mealLogRepository.observeDailyTargets()
    ) { window, filter, entries, targets ->
        val endDay = LocalDate.now().toEpochDay()
        val report = LongTermNutrientAnalyzer.analyze(
            window = window,
            endEpochDay = endDay,
            entries = entries,
            targets = targets
        )
        val priorEndDay = endDay - window.days
        val priorReport = LongTermNutrientAnalyzer.analyze(
            window = window,
            endEpochDay = priorEndDay,
            entries = entries,
            targets = targets
        )
        val deltas = if (report.hasBaseline && priorReport.qualifiedDaysCount >= 3) {
            report.nutrientReports.mapNotNull { cur ->
                val prev = priorReport.reportFor(cur.type) ?: return@mapNotNull null
                val delta = kotlin.math.round(cur.adjustedAveragePercent - prev.adjustedAveragePercent).toInt()
                cur.type to delta
            }.toMap()
        } else {
            emptyMap()
        }
        TrendsUiState(
            selectedWindow = window,
            selectedFilter = filter,
            report = report,
            priorWindowDeltaByType = deltas,
            hasLoaded = true,
            deficiencySignsByType = deficiencySignsMap
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TrendsUiState(deficiencySignsByType = deficiencySignsMap)
    )

    fun selectWindow(window: TrendWindow) {
        selectedWindow.value = window
    }

    fun selectFilter(filter: TrendRiskFilter) {
        selectedFilter.value = filter
    }

    class Factory(
        private val mealLogRepository: MealLogRepository,
        private val learningRepository: LearningRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            TrendsViewModel(mealLogRepository, learningRepository) as T
    }
}

fun filterMatches(filter: TrendRiskFilter, level: DeficiencyRiskLevel): Boolean = when (filter) {
    TrendRiskFilter.ALL -> true
    TrendRiskFilter.AT_RISK ->
        level == DeficiencyRiskLevel.HIGH_RISK || level == DeficiencyRiskLevel.PERSISTENT_DEFICIT
    TrendRiskFilter.WATCH -> level == DeficiencyRiskLevel.WATCH
    TrendRiskFilter.HEALTHY -> level == DeficiencyRiskLevel.HEALTHY
}
