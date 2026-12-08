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
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle

class DailyMacrosWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = runCatching { WidgetDataLoader.loadTodaySnapshot(context) }.getOrNull()
        provideContent {
            NutriLearnWidgetTheme {
                if (snapshot != null) {
                    DailyMacrosContent(context = context, snapshot = snapshot)
                } else {
                    WidgetFallbackCard(context = context)
                }
            }
        }
    }
}

class DailyMacrosWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DailyMacrosWidget()
}

@Composable
private fun DailyMacrosContent(
    context: Context,
    snapshot: WidgetDashboardSnapshot
) {
    WidgetCardContainer(context = context, route = WidgetIntents.ROUTE_TODAY) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            // Header: Calories + quick '+' log button
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = "${snapshot.consumedKcal} kcal",
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = "${formatRemainingKcalLabel(snapshot.remainingKcal)} • ${snapshot.targetKcal}",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 10.sp
                        ),
                        maxLines = 1
                    )
                }

                Box(
                    modifier = GlanceModifier
                        .size(28.dp)
                        .cornerRadius(14.dp)
                        .background(GlanceTheme.colors.primaryContainer)
                        .clickable(
                            actionStartActivity(
                                WidgetIntents.createLaunchIntent(context, WidgetIntents.ROUTE_LOG_FOOD)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+",
                        style = TextStyle(
                            color = GlanceTheme.colors.onPrimaryContainer,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(GlanceModifier.height(6.dp))
            LinearProgressIndicator(
                progress = snapshot.calorieProgress,
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .cornerRadius(3.dp),
                color = GlanceTheme.colors.primary,
                backgroundColor = WidgetSemanticColors.trackBg
            )

            Spacer(GlanceModifier.defaultWeight())

            WidgetMacroBarRow(
                label = "P",
                consumedG = snapshot.proteinG,
                targetG = snapshot.targetProteinG,
                progress = snapshot.proteinProgress,
                barColor = WidgetSemanticColors.protein
            )
            Spacer(GlanceModifier.height(4.dp))
            WidgetMacroBarRow(
                label = "C",
                consumedG = snapshot.carbsG,
                targetG = snapshot.targetCarbsG,
                progress = snapshot.carbsProgress,
                barColor = WidgetSemanticColors.carbs
            )
            Spacer(GlanceModifier.height(4.dp))
            WidgetMacroBarRow(
                label = "F",
                consumedG = snapshot.fatG,
                targetG = snapshot.targetFatG,
                progress = snapshot.fatProgress,
                barColor = WidgetSemanticColors.fat
            )
        }
    }
}
