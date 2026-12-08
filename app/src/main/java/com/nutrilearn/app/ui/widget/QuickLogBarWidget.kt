package com.nutrilearn.app.ui.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.nutrilearn.app.R

class QuickLogBarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = runCatching { WidgetDataLoader.loadTodaySnapshot(context) }.getOrNull()
        provideContent {
            NutriLearnWidgetTheme {
                if (snapshot != null) {
                    QuickLogBarContent(context = context, snapshot = snapshot)
                } else {
                    WidgetFallbackCard(context = context)
                }
            }
        }
    }
}

class QuickLogBarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuickLogBarWidget()
}

@Composable
private fun QuickLogBarContent(
    context: Context,
    snapshot: WidgetDashboardSnapshot
) {
    WidgetCardContainer(context = context, route = WidgetIntents.ROUTE_TODAY) {
        Row(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Remaining kcal pill -> Today
            Column(
                modifier = GlanceModifier
                    .cornerRadius(12.dp)
                    .background(GlanceTheme.colors.surfaceVariant)
                    .clickable(
                        actionStartActivity(
                            WidgetIntents.createLaunchIntent(context, WidgetIntents.ROUTE_TODAY)
                        )
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (snapshot.remainingKcal >= 0) "${snapshot.remainingKcal}" else "+${-snapshot.remainingKcal}",
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Text(
                    text = if (snapshot.remainingKcal >= 0) "kcal left" else "kcal over",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1
                )
            }

            Spacer(GlanceModifier.width(8.dp))

            WidgetQuickActionButton(
                context = context,
                iconRes = R.drawable.ic_widget_search,
                label = "Search",
                route = WidgetIntents.ROUTE_LOG_FOOD,
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(GlanceModifier.width(6.dp))
            WidgetQuickActionButton(
                context = context,
                iconRes = R.drawable.ic_widget_barcode,
                label = "Scan",
                route = WidgetIntents.ROUTE_BARCODE_SCANNER,
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(GlanceModifier.width(6.dp))
            WidgetQuickActionButton(
                context = context,
                iconRes = R.drawable.ic_widget_camera,
                label = "Snap",
                route = WidgetIntents.ROUTE_MEAL_VISION,
                modifier = GlanceModifier.defaultWeight(),
                emphasize = true
            )
        }
    }
}
