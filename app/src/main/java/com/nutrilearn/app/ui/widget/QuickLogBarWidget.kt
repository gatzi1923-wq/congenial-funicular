package com.nutrilearn.app.ui.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.width
import com.nutrilearn.app.R
import com.nutrilearn.app.domain.i18n.t
import com.nutrilearn.app.domain.model.AppLanguage

class QuickLogBarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val language = WidgetDataLoader.loadLanguage(context)
        provideContent {
            NutriLearnWidgetTheme {
                QuickLogBarContent(context = context, language = language)
            }
        }
    }
}

class QuickLogBarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuickLogBarWidget()
}

@Composable
private fun QuickLogBarContent(context: Context, language: AppLanguage) {
    WidgetCardContainer(
        context = context,
        route = WidgetIntents.ROUTE_LOG_FOOD,
        contentPadding = 10.dp
    ) {
        Row(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WidgetBigActionTile(
                context = context,
                iconRes = R.drawable.ic_widget_search,
                label = language.t("Search", "Suchen"),
                route = WidgetIntents.ROUTE_LOG_FOOD,
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(GlanceModifier.width(8.dp))
            WidgetBigActionTile(
                context = context,
                iconRes = R.drawable.ic_widget_barcode,
                label = language.t("Scan", "Scannen"),
                route = WidgetIntents.ROUTE_BARCODE_SCANNER,
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(GlanceModifier.width(8.dp))
            WidgetBigActionTile(
                context = context,
                iconRes = R.drawable.ic_widget_camera,
                label = language.t("Photo", "Foto"),
                route = WidgetIntents.ROUTE_MEAL_VISION,
                modifier = GlanceModifier.defaultWeight(),
                emphasize = true
            )
        }
    }
}
