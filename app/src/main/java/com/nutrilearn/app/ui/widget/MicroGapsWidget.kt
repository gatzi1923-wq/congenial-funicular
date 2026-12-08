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
    WidgetCardContainer(context = context, route = WidgetIntents.ROUTE_TODAY) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            // Header with score + Fill Gaps action
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = "Micronutrient Gaps",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = "${snapshot.optimalCount}/${snapshot.totalMicronutrients} Optimal • ${snapshot.lowCount} Low",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 10.sp
                        ),
                        maxLines = 1
                    )
                }

                // Fill Gaps -> opens Smart Complete Meals sheet directly!
                Row(
                    modifier = GlanceModifier
                        .cornerRadius(12.dp)
                        .background(GlanceTheme.colors.primaryContainer)
                        .clickable(
                            actionStartActivity(
                                WidgetIntents.createLaunchIntent(
                                    context,
                                    WidgetIntents.ROUTE_TODAY_SUGGESTIONS
                                )
                            )
                        )
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_sparkle),
                        contentDescription = "Fill Gaps",
                        modifier = GlanceModifier.size(13.dp),
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimaryContainer)
                    )
                    Spacer(GlanceModifier.width(4.dp))
                    Text(
                        text = "Fill Gaps",
                        style = TextStyle(
                            color = GlanceTheme.colors.onPrimaryContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }

            Spacer(GlanceModifier.height(8.dp))

            val gaps = snapshot.topMissingMicros.take(4)
            if (gaps.isEmpty()) {
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "All 24 micronutrients are optimal today!",
                        style = TextStyle(
                            color = WidgetSemanticColors.statusOptimal,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 2
                    )
                }
            } else {
                // 2x2 grid of Top 4 Missing Micronutrients
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight()
                ) {
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        MicroGapCell(
                            context = context,
                            intake = gaps[0],
                            modifier = GlanceModifier.defaultWeight()
                        )
                        Spacer(GlanceModifier.width(8.dp))
                        if (gaps.size > 1) {
                            MicroGapCell(
                                context = context,
                                intake = gaps[1],
                                modifier = GlanceModifier.defaultWeight()
                            )
                        } else {
                            Spacer(GlanceModifier.defaultWeight())
                        }
                    }
                    if (gaps.size > 2) {
                        Spacer(GlanceModifier.height(6.dp))
                        Row(modifier = GlanceModifier.fillMaxWidth()) {
                            MicroGapCell(
                                context = context,
                                intake = gaps[2],
                                modifier = GlanceModifier.defaultWeight()
                            )
                            Spacer(GlanceModifier.width(8.dp))
                            if (gaps.size > 3) {
                                MicroGapCell(
                                    context = context,
                                    intake = gaps[3],
                                    modifier = GlanceModifier.defaultWeight()
                                )
                            } else {
                                Spacer(GlanceModifier.defaultWeight())
                            }
                        }
                    }
                }
            }

            if (snapshot.highShieldMicros.isNotEmpty()) {
                Spacer(GlanceModifier.height(6.dp))
                val shieldNames = snapshot.highShieldMicros.take(3).joinToString(", ") { it.shortCode }
                val extra = if (snapshot.highShieldMicros.size > 3) " +${snapshot.highShieldMicros.size - 3}" else ""
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .cornerRadius(8.dp)
                        .background(WidgetSemanticColors.shieldBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "High Shield (Avoided): $shieldNames$extra",
                        style = TextStyle(
                            color = WidgetSemanticColors.shieldText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun MicroGapCell(
    context: Context,
    intake: MicronutrientIntake,
    modifier: GlanceModifier = GlanceModifier
) {
    Column(
        modifier = modifier
            .cornerRadius(10.dp)
            .background(GlanceTheme.colors.surfaceVariant)
            .clickable(
                actionStartActivity(
                    WidgetIntents.createLaunchIntent(
                        context,
                        WidgetIntents.routeNutrientDetail(intake.type)
                    )
                )
            )
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = intake.type.shortCode,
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
                    color = WidgetSemanticColors.statusLow,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
        }
        Spacer(GlanceModifier.height(3.dp))
        LinearProgressIndicator(
            progress = (intake.percentOfRda / 100f).coerceIn(0f, 1f),
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(4.dp)
                .cornerRadius(2.dp),
            color = WidgetSemanticColors.statusLow,
            backgroundColor = WidgetSemanticColors.trackBg
        )
    }
}
