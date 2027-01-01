package com.nutrilearn.app.ui.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.nutrilearn.app.domain.i18n.localizedName
import com.nutrilearn.app.domain.model.AppLanguage

class DailyTipWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = runCatching { WidgetDataLoader.loadTodaySnapshot(context) }.getOrNull()
        provideContent {
            NutriLearnWidgetTheme {
                if (snapshot != null) {
                    DailyTipContent(context = context, snapshot = snapshot)
                } else {
                    WidgetFallbackCard(context = context)
                }
            }
        }
    }
}

class DailyTipWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DailyTipWidget()
}

@Composable
private fun DailyTipContent(
    context: Context,
    snapshot: WidgetDashboardSnapshot
) {
    val lang = snapshot.language
    val fact = snapshot.dailyFoodFact
    val route = WidgetIntents.ROUTE_LEARN
    val headerLabel = if (lang == AppLanguage.GERMAN) "Täglicher Food-Fact" else "Daily Food Fact"

    WidgetCardContainer(context = context, route = route, contentPadding = 16.dp) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            // Header: Daily Food Fact label + Linked Nutrient Pill
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = headerLabel,
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = GlanceModifier.defaultWeight(),
                    maxLines = 1
                )
                Spacer(GlanceModifier.width(8.dp))
                Row(
                    modifier = GlanceModifier
                        .cornerRadius(12.dp)
                        .background(GlanceTheme.colors.primaryContainer)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = fact.relatedNutrient.localizedName(lang),
                        style = TextStyle(
                            color = GlanceTheme.colors.onPrimaryContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }

            Spacer(GlanceModifier.height(6.dp))

            Text(
                text = fact.title,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 2
            )

            Spacer(GlanceModifier.height(6.dp))

            Text(
                text = fact.body,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 13.sp
                ),
                modifier = GlanceModifier.defaultWeight(),
                maxLines = 4
            )
        }
    }
}
