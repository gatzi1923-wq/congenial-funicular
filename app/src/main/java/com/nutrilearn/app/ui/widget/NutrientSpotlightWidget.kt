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
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import kotlin.math.roundToInt

class NutrientSpotlightWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = runCatching { WidgetDataLoader.loadTodaySnapshot(context) }.getOrNull()
        provideContent {
            NutriLearnWidgetTheme {
                if (snapshot != null) {
                    NutrientSpotlightContent(context = context, snapshot = snapshot)
                } else {
                    WidgetFallbackCard(context = context)
                }
            }
        }
    }
}

class NutrientSpotlightWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NutrientSpotlightWidget()
}

@Composable
private fun NutrientSpotlightContent(
    context: Context,
    snapshot: WidgetDashboardSnapshot
) {
    WidgetCardContainer(context = context, route = WidgetIntents.ROUTE_TODAY) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Focus Micros",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Spacer(GlanceModifier.defaultWeight())
                Text(
                    text = "${snapshot.optimalCount}/${snapshot.totalMicronutrients}",
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }

            Spacer(GlanceModifier.height(8.dp))

            snapshot.spotlightMicros.forEachIndexed { index, intake ->
                val statusColor = WidgetSemanticColors.forStatus(intake.status)
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .cornerRadius(6.dp)
                        .clickable(
                            actionStartActivity(
                                WidgetIntents.createLaunchIntent(
                                    context,
                                    WidgetIntents.routeNutrientDetail(intake.type)
                                )
                            )
                        )
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = intake.type.displayName,
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurface,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                        Spacer(GlanceModifier.defaultWeight())
                        Text(
                            text = "${intake.percentOfRda.roundToInt()}%",
                            style = TextStyle(
                                color = statusColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                    Text(
                        text = formatWidgetAmount(intake),
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 9.sp
                        ),
                        maxLines = 1
                    )
                    Spacer(GlanceModifier.height(2.dp))
                    LinearProgressIndicator(
                        progress = (intake.percentOfRda / 100f).coerceIn(0f, 1f),
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .cornerRadius(2.dp),
                        color = statusColor,
                        backgroundColor = WidgetSemanticColors.trackBg
                    )
                }
                if (index < snapshot.spotlightMicros.lastIndex) {
                    Spacer(GlanceModifier.height(6.dp))
                }
            }
        }
    }
}
