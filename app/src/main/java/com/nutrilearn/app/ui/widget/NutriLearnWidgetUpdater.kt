package com.nutrilearn.app.ui.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object NutriLearnWidgetUpdater {
    suspend fun updateAll(context: Context) = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        runCatching { AllInOneHubWidget().updateAll(appContext) }
        runCatching { QuickLogBarWidget().updateAll(appContext) }
        runCatching { MicroGapsWidget().updateAll(appContext) }
        runCatching { DailyMacrosWidget().updateAll(appContext) }
        runCatching { DailyTipWidget().updateAll(appContext) }
        runCatching { NutrientSpotlightWidget().updateAll(appContext) }
    }
}
