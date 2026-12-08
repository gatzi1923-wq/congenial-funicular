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

class QuickLogBarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            NutriLearnWidgetTheme {
                QuickLogBarContent(context = context)
            }
        }
    }
}

class QuickLogBarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuickLogBarWidget()
}

@Composable
private fun QuickLogBarContent(context: Context) {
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
                label = "Search",
                route = WidgetIntents.ROUTE_LOG_FOOD,
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(GlanceModifier.width(8.dp))
            WidgetBigActionTile(
                context = context,
                iconRes = R.drawable.ic_widget_barcode,
                label = "Scan",
                route = WidgetIntents.ROUTE_BARCODE_SCANNER,
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(GlanceModifier.width(8.dp))
            WidgetBigActionTile(
                context = context,
                iconRes = R.drawable.ic_widget_camera,
                label = "Photo",
                route = WidgetIntents.ROUTE_MEAL_VISION,
                modifier = GlanceModifier.defaultWeight(),
                emphasize = true
            )
        }
    }
}
