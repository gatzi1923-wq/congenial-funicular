package com.nutrilearn.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.i18n.FoodGermanCatalog
import com.nutrilearn.app.domain.i18n.localizedName
import com.nutrilearn.app.domain.model.MicronutrientIntake
import com.nutrilearn.app.domain.model.NutrientContributor
import com.nutrilearn.app.domain.model.NutrientContributorSlice
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr
import kotlin.math.roundToInt

private val ContributorSlicePalette = listOf(
    Color(0xFF157A56), // Emerald
    Color(0xFF2563EB), // Ocean Blue
    Color(0xFFD97706), // Warm Amber
    Color(0xFF9333EA), // Violet
    Color(0xFFE11D48)  // Coral Rose
)
private val OtherSliceColor = Color(0xFF64748B) // Neutral Slate

private fun sliceColorFor(colorIndex: Int): Color =
    if (colorIndex in ContributorSlicePalette.indices) ContributorSlicePalette[colorIndex] else OtherSliceColor

private fun formatContributorPercent(percent: Double): String = when {
    percent <= 0.0 -> "0%"
    percent < 1.0 -> "<1%"
    else -> "${percent.roundToInt()}%"
}

@Composable
fun NutrientContributorsCard(
    nutrientType: NutrientType,
    intake: MicronutrientIntake?,
    contributors: List<NutrientContributor>,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val slices = remember(contributors) {
        NutritionCalculator.buildDonutSlices(contributors, maxPrimarySlices = ContributorSlicePalette.size)
    }
    var selectedSliceIdx by remember(nutrientType, contributors) { mutableStateOf<Int?>(null) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr("Today's Sources", "Heutige Quellen"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                if (contributors.isNotEmpty()) {
                    Text(
                        text = if (contributors.size == 1) {
                            tr("1 food • 100%", "1 Lebensmittel • 100 %")
                        } else {
                            tr("${contributors.size} foods • 100%", "${contributors.size} Lebensmittel • 100 %")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (contributors.isEmpty()) {
                Text(
                    text = tr(
                        "No logged foods contributed ${nutrientType.localizedName(lang)} on this day yet. Scroll down to Top Food Sources to add one.",
                        "An diesem Tag hat noch kein eingetragenes Lebensmittel zu ${nutrientType.localizedName(lang)} beigetragen. Scrolle zu Top-Lebensmittelquellen, um eines hinzuzufügen."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                return@Column
            }

            val activeSlice: NutrientContributorSlice? = selectedSliceIdx?.let { slices.getOrNull(it) }
            val totalConsumed = intake?.consumed ?: contributors.sumOf { it.amount }
            val totalRdaPct = intake?.percentOfRda?.roundToInt() ?: 0

            // Centered 100% Donut Chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(CircleShape)
                        .clickable { selectedSliceIdx = null },
                    contentAlignment = Alignment.Center
                ) {
                    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                    Canvas(modifier = Modifier.size(172.dp)) {
                        val baseStrokePx = 22.dp.toPx()
                        val selectedStrokePx = 28.dp.toPx()
                        val inset = selectedStrokePx / 2f
                        val arcSize = Size(size.width - selectedStrokePx, size.height - selectedStrokePx)
                        val topLeft = Offset(inset, inset)

                        // Subtle background ring
                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = baseStrokePx)
                        )

                        val gapDeg = if (slices.size > 1) 2.2f else 0f
                        var currentAngle = -90f
                        slices.forEachIndexed { idx, slice ->
                            val rawSweep = (slice.sharePercent / 100f) * 360f
                            val sweep = (rawSweep - gapDeg).coerceAtLeast(if (rawSweep > 0f) 1.5f else 0f)
                            val isSelected = selectedSliceIdx == idx
                            val alpha = if (selectedSliceIdx == null || isSelected) 1f else 0.35f
                            val strokeW = if (isSelected) selectedStrokePx else baseStrokePx

                            drawArc(
                                color = sliceColorFor(slice.colorIndex).copy(alpha = alpha),
                                startAngle = currentAngle + (gapDeg / 2f),
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                            )
                            currentAngle += rawSweep
                        }
                    }

                    // Donut center readout
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 26.dp)
                    ) {
                        if (activeSlice != null) {
                            val label = if (activeSlice.isOther) {
                                tr("Other (${activeSlice.otherCount})", "Sonstige (${activeSlice.otherCount})")
                            } else {
                                FoodGermanCatalog.localizeFoodName(activeSlice.foodName.orEmpty(), lang)
                            }
                            Text(
                                text = formatContributorPercent(activeSlice.sharePercent.toDouble()),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = sliceColorFor(activeSlice.colorIndex)
                            )
                            Text(
                                text = NutrientFormatters.formatNutrientAmount(activeSlice.amount, nutrientType),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Text(
                                text = NutrientFormatters.formatNutrientAmount(totalConsumed, nutrientType),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "$totalRdaPct% ${tr("RDA", "Bedarf")}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = tr("Tap row to focus", "Antippen für Fokus"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Ranked contributor rows
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                contributors.forEachIndexed { idx, contributor ->
                    val mappedSliceIdx = if (idx < ContributorSlicePalette.size) idx else ContributorSlicePalette.size
                    val dotColor = if (idx < ContributorSlicePalette.size) {
                        ContributorSlicePalette[idx]
                    } else {
                        OtherSliceColor
                    }
                    val isHighlighted = selectedSliceIdx == mappedSliceIdx
                    val localizedName = FoodGermanCatalog.localizeFoodName(contributor.foodName, lang)
                    val portionText = buildString {
                        append("${NutrientFormatters.formatNumber(contributor.totalGramsOrMl)} ${contributor.unit}")
                        if (contributor.logCount > 1) {
                            append(" • ${contributor.logCount}×")
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isHighlighted) {
                            dotColor.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                selectedSliceIdx = if (selectedSliceIdx == mappedSliceIdx) null else mappedSliceIdx
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(11.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = localizedName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$portionText • ${NutrientFormatters.formatNutrientAmount(contributor.amount, nutrientType)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatContributorPercent(contributor.shareOfIntakePercent),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = dotColor
                                )
                                Text(
                                    text = "+${formatContributorPercent(contributor.percentOfRda)} ${tr("RDA", "Bedarf")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
