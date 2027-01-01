package com.nutrilearn.app.ui.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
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
import androidx.glance.color.ColorProvider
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
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.nutrilearn.app.domain.i18n.localizedName
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.FoodFactCategory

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

private fun categoryAccentProvider(category: FoodFactCategory) = when (category) {
    FoodFactCategory.FOOD_SYNERGY -> ColorProvider(day = Color(0xFF0E6B4A), night = Color(0xFF6FE0B4))
    FoodFactCategory.PREPARATION -> ColorProvider(day = Color(0xFFB45309), night = Color(0xFFFBBF77))
    FoodFactCategory.ABSORPTION -> ColorProvider(day = Color(0xFF1D4ED8), night = Color(0xFF93C5FD))
    FoodFactCategory.STORAGE_FRESHNESS -> ColorProvider(day = Color(0xFF0F766E), night = Color(0xFF5EEAD4))
    FoodFactCategory.METABOLISM -> ColorProvider(day = Color(0xFF6D28D9), night = Color(0xFFD8B4FE))
}

private fun categorySoftBgProvider(category: FoodFactCategory) = when (category) {
    FoodFactCategory.FOOD_SYNERGY -> ColorProvider(day = Color(0xFFE2F6EC), night = Color(0xFF113528))
    FoodFactCategory.PREPARATION -> ColorProvider(day = Color(0xFFFEF0DC), night = Color(0xFF3A2311))
    FoodFactCategory.ABSORPTION -> ColorProvider(day = Color(0xFFE4EEFD), night = Color(0xFF15284A))
    FoodFactCategory.STORAGE_FRESHNESS -> ColorProvider(day = Color(0xFFE0F7F5), night = Color(0xFF103432))
    FoodFactCategory.METABOLISM -> ColorProvider(day = Color(0xFFF1E8FD), night = Color(0xFF2D194A))
}

@Composable
private fun DailyTipContent(
    context: Context,
    snapshot: WidgetDashboardSnapshot
) {
    val lang = snapshot.language
    val fact = snapshot.dailyFoodFact
    val route = WidgetIntents.ROUTE_LEARN
    val accent = categoryAccentProvider(fact.category)
    val softBg = categorySoftBgProvider(fact.category)
    val headerLabel = if (lang == AppLanguage.GERMAN) "FOOD-FACT" else "FOOD FACT"

    WidgetCardContainer(context = context, route = route, contentPadding = 14.dp) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            // Top Category Accent Strip with Food Medallion + Nutrient Pill
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .cornerRadius(14.dp)
                    .background(softBg)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = GlanceModifier
                        .size(32.dp)
                        .cornerRadius(16.dp)
                        .background(GlanceTheme.colors.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = fact.emoji,
                        style = TextStyle(fontSize = 17.sp)
                    )
                }
                Spacer(GlanceModifier.width(8.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = headerLabel,
                        style = TextStyle(
                            color = accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = fact.category.localizedLabel(lang),
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurface,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
                Spacer(GlanceModifier.width(6.dp))
                Row(
                    modifier = GlanceModifier
                        .cornerRadius(10.dp)
                        .background(GlanceTheme.colors.surface)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = fact.relatedNutrient.localizedName(lang),
                        style = TextStyle(
                            color = accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }

            Spacer(GlanceModifier.height(8.dp))

            Text(
                text = fact.title,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 2
            )

            Spacer(GlanceModifier.height(4.dp))

            Text(
                text = fact.body,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 12.sp
                ),
                modifier = GlanceModifier.defaultWeight(),
                maxLines = 3
            )
        }
    }
}
