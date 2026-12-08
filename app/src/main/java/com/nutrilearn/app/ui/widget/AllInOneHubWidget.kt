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
import com.nutrilearn.app.R
import kotlin.math.roundToInt

class AllInOneHubWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = runCatching { WidgetDataLoader.loadTodaySnapshot(context) }.getOrNull()
        provideContent {
            NutriLearnWidgetTheme {
                if (snapshot != null) {
                    AllInOneHubContent(context = context, snapshot = snapshot)
                } else {
                    WidgetFallbackCard(context = context)
                }
            }
        }
    }
}

class AllInOneHubWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AllInOneHubWidget()
}

@Composable
private fun AllInOneHubContent(
    context: Context,
    snapshot: WidgetDashboardSnapshot
) {
    WidgetCardContainer(context = context, route = WidgetIntents.ROUTE_TODAY) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            // Top two-column body: Left = Calories & Macros, Right = Micro Gaps & Shield
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight(),
                verticalAlignment = Alignment.Top
            ) {
                // Left column: Calories + Macros
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "${snapshot.consumedKcal}",
                            style = TextStyle(
                                color = GlanceTheme.colors.primary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                        Spacer(GlanceModifier.width(3.dp))
                        Text(
                            text = "/ ${snapshot.targetKcal} kcal",
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurfaceVariant,
                                fontSize = 11.sp
                            ),
                            maxLines = 1
                        )
                    }
                    Text(
                        text = formatRemainingKcalLabel(snapshot.remainingKcal),
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                    Spacer(GlanceModifier.height(6.dp))
                    WidgetMacroBarRow(
                        label = "Protein",
                        consumedG = snapshot.proteinG,
                        targetG = snapshot.targetProteinG,
                        progress = snapshot.proteinProgress,
                        barColor = WidgetSemanticColors.protein
                    )
                    Spacer(GlanceModifier.height(4.dp))
                    WidgetMacroBarRow(
                        label = "Carbs",
                        consumedG = snapshot.carbsG,
                        targetG = snapshot.targetCarbsG,
                        progress = snapshot.carbsProgress,
                        barColor = WidgetSemanticColors.carbs
                    )
                    Spacer(GlanceModifier.height(4.dp))
                    WidgetMacroBarRow(
                        label = "Fat",
                        consumedG = snapshot.fatG,
                        targetG = snapshot.targetFatG,
                        progress = snapshot.fatProgress,
                        barColor = WidgetSemanticColors.fat
                    )
                }

                Spacer(GlanceModifier.width(10.dp))

                // Right column: Top 3 Missing Micros + Shield
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Micro Gaps",
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurface,
                                fontSize = 12.sp,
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
                    Spacer(GlanceModifier.height(5.dp))

                    val top3 = snapshot.topMissingMicros.take(3)
                    if (top3.isEmpty()) {
                        Text(
                            text = "All 24 micros on track!",
                            style = TextStyle(
                                color = WidgetSemanticColors.statusOptimal,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 2
                        )
                    } else {
                        top3.forEachIndexed { index, intake ->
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
                                        text = intake.type.shortCode,
                                        style = TextStyle(
                                            color = GlanceTheme.colors.onSurface,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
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
                                Spacer(GlanceModifier.height(2.dp))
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
                            if (index < top3.lastIndex) {
                                Spacer(GlanceModifier.height(4.dp))
                            }
                        }
                    }

                    if (snapshot.highShieldMicros.isNotEmpty()) {
                        Spacer(GlanceModifier.height(5.dp))
                        val shieldText = snapshot.highShieldMicros.take(2).joinToString(", ") { it.shortCode }
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .cornerRadius(6.dp)
                                .background(WidgetSemanticColors.shieldBg)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "High: $shieldText",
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

            Spacer(GlanceModifier.height(8.dp))

            // Bottom quick-log action bar
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
}
