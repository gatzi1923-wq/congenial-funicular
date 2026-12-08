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
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.nutrilearn.app.domain.i18n.t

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
    WidgetCardContainer(context = context, route = WidgetIntents.ROUTE_TODAY, contentPadding = 16.dp) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            // Top hero row: Big Calories + Remaining Pill
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = GlanceModifier.defaultWeight(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = formatWholeNumber(snapshot.consumedKcal),
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Spacer(GlanceModifier.width(4.dp))
                    Text(
                        text = "/ ${formatWholeNumber(snapshot.targetKcal)}",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                }

                Row(
                    modifier = GlanceModifier
                        .cornerRadius(12.dp)
                        .background(GlanceTheme.colors.primaryContainer)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatRemainingKcalLabel(snapshot.remainingKcal, snapshot.language),
                        style = TextStyle(
                            color = GlanceTheme.colors.onPrimaryContainer,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }

            Spacer(GlanceModifier.height(8.dp))

            LinearProgressIndicator(
                progress = snapshot.calorieProgress,
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .cornerRadius(5.dp),
                color = GlanceTheme.colors.primary,
                backgroundColor = WidgetSemanticColors.trackBg
            )

            Spacer(GlanceModifier.height(12.dp))

            // 3 Spacious Side-by-Side Macro Tiles
            val lang = snapshot.language
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MacroBigTile(
                    label = lang.t("Protein", "Eiweiß"),
                    grams = snapshot.proteinG,
                    progress = snapshot.proteinProgress,
                    accent = WidgetSemanticColors.protein,
                    modifier = GlanceModifier.defaultWeight()
                )
                Spacer(GlanceModifier.width(8.dp))
                MacroBigTile(
                    label = lang.t("Carbs", "Kohlenh."),
                    grams = snapshot.carbsG,
                    progress = snapshot.carbsProgress,
                    accent = WidgetSemanticColors.carbs,
                    modifier = GlanceModifier.defaultWeight()
                )
                Spacer(GlanceModifier.width(8.dp))
                MacroBigTile(
                    label = lang.t("Fat", "Fett"),
                    grams = snapshot.fatG,
                    progress = snapshot.fatProgress,
                    accent = WidgetSemanticColors.fat,
                    modifier = GlanceModifier.defaultWeight()
                )
            }
        }
    }
}

@Composable
private fun MacroBigTile(
    label: String,
    grams: Int,
    progress: Float,
    accent: ColorProvider,
    modifier: GlanceModifier = GlanceModifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .cornerRadius(16.dp)
            .background(GlanceTheme.colors.surfaceVariant)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = TextStyle(
                color = accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
        Spacer(GlanceModifier.height(2.dp))
        Text(
            text = "${grams}g",
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
        Spacer(GlanceModifier.height(6.dp))
        LinearProgressIndicator(
            progress = progress.coerceIn(0f, 1f),
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(7.dp)
                .cornerRadius(4.dp),
            color = accent,
            backgroundColor = WidgetSemanticColors.trackBg
        )
    }
}
