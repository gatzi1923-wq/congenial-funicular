package com.nutrilearn.app.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nutrilearn.app.data.local.seed.NutrientEncyclopediaData
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.i18n.localizedLabel
import com.nutrilearn.app.domain.i18n.localizedName
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MicronutrientIntake
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.ui.components.NutrientContributorsCard
import com.nutrilearn.app.ui.components.NutrientFormatters
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import com.nutrilearn.app.ui.components.V2CategoryCodeBadge
import com.nutrilearn.app.ui.components.V2Springs
import com.nutrilearn.app.ui.components.rememberReducedMotionEnabled
import com.nutrilearn.app.ui.components.tabularNumbers
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr
import com.nutrilearn.app.ui.theme.LocalNutriV2Colors
import kotlin.math.roundToInt

/**
 * V2 inline bottom sheet opened when tapping any tile in the compact micronutrient grid.
 * Surfaces today's 100% food contributors donut, absorption tip & synergy enhancers/inhibitors,
 * plus a 1-tap jump to the full encyclopedia article & mastery quiz.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NutrientQuickSheet(
    intake: MicronutrientIntake,
    dayEntries: List<MealLogEntry>,
    onDismiss: () -> Unit,
    onOpenFullEncyclopedia: (NutrientType) -> Unit
) {
    val lang = LocalAppLanguage.current
    val v2 = LocalNutriV2Colors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val article = remember(intake.type, lang) { NutrientEncyclopediaData.get(intake.type, lang) }
    val contributors = remember(intake.type, dayEntries, intake.targetRda) {
        NutritionCalculator.computeNutrientContributors(
            type = intake.type,
            entries = dayEntries,
            targetRda = intake.targetRda
        )
    }
    val statusColor = when (intake.status) {
        NutrientStatus.LOW -> v2.watch
        NutrientStatus.OPTIMAL -> v2.optimal
        NutrientStatus.HIGH -> v2.deficit
    }
    val statusBg = when (intake.status) {
        NutrientStatus.LOW -> v2.watchBg
        NutrientStatus.OPTIMAL -> v2.optimalBg
        NutrientStatus.HIGH -> v2.deficitBg
    }

    val reducedMotion = rememberReducedMotionEnabled()
    var lifted by remember { mutableStateOf(false) }
    LaunchedEffect(intake.type) { lifted = true }
    val cardLiftScale by animateFloatAsState(
        targetValue = if (lifted || reducedMotion) 1f else 0.92f,
        animationSpec = if (reducedMotion) snap() else V2Springs.criticallyDampedFloat,
        label = "nutrient_sheet_lift_scale"
    )
    val cardLiftAlpha by animateFloatAsState(
        targetValue = if (lifted || reducedMotion) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else V2Springs.criticallyDampedFloat,
        label = "nutrient_sheet_lift_alpha"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = v2.cardSurface,
        modifier = Modifier.statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = cardLiftScale
                    scaleY = cardLiftScale
                    alpha = cardLiftAlpha
                }
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    V2CategoryCodeBadge(
                        shortCode = intake.type.shortCode,
                        category = intake.type.category
                    )
                    Column {
                        Text(
                            text = intake.type.localizedName(lang),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = intake.type.category.localizedLabel(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = statusBg
                ) {
                    Text(
                        text = "${intake.percentOfRda.roundToInt()}% • ${intake.status.localizedLabel(lang)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Intake progress bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${NutrientFormatters.formatNumber(intake.consumed)} / ${NutrientFormatters.formatNumber(intake.targetRda)} ${intake.type.unit.symbol}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    intake.type.upperLimit?.let { ul ->
                        Text(
                            text = "${tr("UL", "Limit")}: ${NutrientFormatters.formatNumber(ul)} ${intake.type.unit.symbol}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { (intake.percentOfRda / 100f).coerceIn(0f, 1f) },
                    color = statusColor,
                    trackColor = v2.chartTrack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }

            // Today's 100% Contributors Donut
            NutrientContributorsCard(
                nutrientType = intake.type,
                intake = intake,
                contributors = contributors
            )

            // Science & Absorption Tip Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = v2.cardSubtleSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Science,
                            contentDescription = null,
                            tint = v2.brandForest,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = tr("Absorption & Synergy", "Aufnahme & Synergie"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = article.absorptionTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (article.absorptionEnhancers.isNotEmpty()) {
                        Text(
                            text = tr("Boosts uptake", "Fördert Aufnahme"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = v2.optimal
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            article.absorptionEnhancers.take(4).forEach { enhancer ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(v2.optimalBg)
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "+ $enhancer",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = v2.optimal,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    if (article.absorptionInhibitors.isNotEmpty()) {
                        Text(
                            text = tr("Watch out for", "Hemmt Aufnahme"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = v2.watch
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            article.absorptionInhibitors.take(3).forEach { inhibitor ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(v2.watchBg)
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "− $inhibitor",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = v2.watch,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { onOpenFullEncyclopedia(intake.type) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(tr("Open Full Science & Quiz", "Wissen & Quiz öffnen"))
            }
        }
    }
}
