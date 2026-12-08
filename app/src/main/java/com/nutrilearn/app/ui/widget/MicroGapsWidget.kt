package com.nutrilearn.app.ui.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.action.actionStartActivity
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
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.nutrilearn.app.R
import com.nutrilearn.app.domain.i18n.t
import com.nutrilearn.app.domain.model.MicronutrientIntake
import kotlin.math.roundToInt

class MicroGapsWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = runCatching { WidgetDataLoader.loadTodaySnapshot(context) }.getOrNull()
        provideContent {
            NutriLearnWidgetTheme {
                if (snapshot != null) {
                    MicroGapsContent(context = context, snapshot = snapshot)
                } else {
                    WidgetFallbackCard(context = context)
                }
            }
        }
    }
}

class MicroGapsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MicroGapsWidget()
}

@Composable
private fun MicroGapsContent(
    context: Context,
    snapshot: WidgetDashboardSnapshot
) {
    val lang = snapshot.language
    WidgetCardContainer(context = context, route = WidgetIntents.ROUTE_TODAY, contentPadding = 16.dp) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            // Top header: Score + optional High tag + Big Fill Gaps button
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = GlanceModifier.defaultWeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${snapshot.optimalCount}/${snapshot.totalMicronutrients}",
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Spacer(GlanceModifier.width(6.dp))
                    if (snapshot.highShieldMicros.isNotEmpty()) {
                        val firstHigh = snapshot.highShieldMicros.first().shortCode
                        Row(
                            modifier = GlanceModifier
                                .cornerRadius(10.dp)
                                .background(WidgetSemanticColors.statusHighBg)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "$firstHigh ${lang.t("High", "Hoch")}",
                                style = TextStyle(
                                    color = WidgetSemanticColors.statusHigh,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }
                    } else {
                        Text(
                            text = "Optimal",
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurfaceVariant,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }
                }

                // Chunky thumb-friendly Fill Gaps button
                Row(
                    modifier = GlanceModifier
                        .cornerRadius(16.dp)
                        .background(GlanceTheme.colors.primaryContainer)
                        .clickable(
                            actionStartActivity(
                                WidgetIntents.createLaunchIntent(
                                    context,
                                    WidgetIntents.ROUTE_TODAY_SUGGESTIONS
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_sparkle),
                        contentDescription = lang.t("Fill Gaps", "Lücken füllen"),
                        modifier = GlanceModifier.size(18.dp),
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimaryContainer)
                    )
                    Spacer(GlanceModifier.width(6.dp))
                    Text(
                        text = lang.t("Fill Gaps", "Lücken"),
                        style = TextStyle(
                            color = GlanceTheme.colors.onPrimaryContainer,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }

            Spacer(GlanceModifier.height(12.dp))

            // Bottom row: Top 3 Missing Micronutrients as big clean tiles
            val top3 = snapshot.topMissingMicros.take(3)
            if (top3.isEmpty()) {
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight()
                        .cornerRadius(16.dp)
                        .background(WidgetSemanticColors.statusOptimalBg),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = lang.t("All 24 Optimal!", "Alle 24 optimal!"),
                        style = TextStyle(
                            color = WidgetSemanticColors.statusOptimal,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            } else {
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    top3.forEachIndexed { index, intake ->
                        MicroBigGapTile(
                            context = context,
                            intake = intake,
                            modifier = GlanceModifier.defaultWeight()
                        )
                        if (index < top3.lastIndex) {
                            Spacer(GlanceModifier.width(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MicroBigGapTile(
    context: Context,
    intake: MicronutrientIntake,
    modifier: GlanceModifier = GlanceModifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .cornerRadius(16.dp)
            .background(GlanceTheme.colors.surfaceVariant)
            .clickable(
                actionStartActivity(
                    WidgetIntents.createLaunchIntent(
                        context,
                        WidgetIntents.routeNutrientDetail(intake.type)
                    )
                )
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = intake.type.shortCode,
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
        Spacer(GlanceModifier.height(2.dp))
        Text(
            text = "${intake.percentOfRda.roundToInt()}%",
            style = TextStyle(
                color = WidgetSemanticColors.statusLow,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
        Spacer(GlanceModifier.height(6.dp))
        LinearProgressIndicator(
            progress = (intake.percentOfRda / 100f).coerceIn(0f, 1f),
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(7.dp)
                .cornerRadius(4.dp),
            color = WidgetSemanticColors.statusLow,
            backgroundColor = WidgetSemanticColors.trackBg
        )
    }
}
