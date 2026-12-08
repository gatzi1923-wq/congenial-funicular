package com.nutrilearn.app.ui.widget

import android.content.Context
import com.nutrilearn.app.NutriLearnApplication
import com.nutrilearn.app.data.local.NutriLearnDatabase
import com.nutrilearn.app.data.local.datastore.UserPreferencesDataStore
import com.nutrilearn.app.data.local.seed.NutrientEncyclopediaData
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.DailyTargets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.LocalDate

object WidgetDataLoader {
    suspend fun loadLanguage(context: Context): AppLanguage = withContext(Dispatchers.IO) {
        val app = context.applicationContext as? NutriLearnApplication
        runCatching {
            if (app != null) {
                app.container.userPreferencesRepository.observeUserProfile().first().language
            } else {
                UserPreferencesDataStore(context.applicationContext).userProfileFlow.first().language
            }
        }.getOrDefault(AppLanguage.ENGLISH)
    }

    suspend fun loadTodaySnapshot(context: Context): WidgetDashboardSnapshot = withContext(Dispatchers.IO) {
        val today = LocalDate.now().toEpochDay()
        val app = context.applicationContext as? NutriLearnApplication
        val language = loadLanguage(context)

        val (entries, targets, progressMap) = if (app != null) {
            val container = app.container
            val dayEntries = container.mealLogRepository.observeMealsForDay(today).first()
            val dayTargets = container.mealLogRepository.observeDailyTargets().first()
            val progress = container.learningRepository.observeProgress().first()
            Triple(dayEntries, dayTargets, progress)
        } else {
            val db = NutriLearnDatabase.build(context.applicationContext)
            val dayEntries = db.mealLogDao().observeForDay(today).first().map { it.toDomain() }
            val dayTargets = db.dailyTargetDao().observe().first()?.targets ?: DailyTargets()
            val progress = db.learningProgressDao().observeAll().first()
                .associate { it.nutrientType to it.toDomain() }
            Triple(dayEntries, dayTargets, progress)
        }

        val summary = NutritionCalculator.aggregateDay(
            epochDay = today,
            entries = entries,
            targets = targets
        )

        WidgetSnapshotBuilder.build(
            summary = summary,
            progressMap = progressMap,
            articles = NutrientEncyclopediaData.articles(language),
            epochDay = today,
            language = language
        )
    }
}
