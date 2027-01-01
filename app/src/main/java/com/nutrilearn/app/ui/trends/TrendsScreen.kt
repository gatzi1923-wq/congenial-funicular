package com.nutrilearn.app.ui.trends

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nutrilearn.app.data.local.seed.NutrientEncyclopediaData
import com.nutrilearn.app.domain.i18n.localizedContextNote
import com.nutrilearn.app.domain.i18n.localizedLabel
import com.nutrilearn.app.domain.i18n.localizedName
import com.nutrilearn.app.domain.i18n.localizedShortNote
import com.nutrilearn.app.domain.i18n.localizedSummaryReason
import com.nutrilearn.app.domain.model.LongTermNutritionReport
import com.nutrilearn.app.domain.model.NutrientTrendReport
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.TrendWindow
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.nutrilearn.app.ui.components.FadingHorizontalChipRow
import com.nutrilearn.app.ui.components.LocalV2NavScrollConnection
import com.nutrilearn.app.ui.components.V2FloatingNavBottomClearance
import com.nutrilearn.app.ui.components.NutrientFormatters
import com.nutrilearn.app.ui.components.NutrientTrendSparkline
import com.nutrilearn.app.ui.components.ProfileCornerButton
import com.nutrilearn.app.ui.components.V2Card
import com.nutrilearn.app.ui.components.V2CategoryCodeBadge
import com.nutrilearn.app.ui.components.V2ContentSkeletonCard
import com.nutrilearn.app.ui.components.balancedHeadline
import com.nutrilearn.app.ui.components.color
import com.nutrilearn.app.ui.components.tabularNumbers
import com.nutrilearn.app.ui.components.v2Color
import com.nutrilearn.app.ui.components.v2MinTouchTarget
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr
import com.nutrilearn.app.ui.theme.LocalExperimentalUiV2
import com.nutrilearn.app.ui.theme.LocalNutriV2Colors
import com.nutrilearn.app.ui.theme.StatusHighColor
import com.nutrilearn.app.ui.theme.StatusLowColor
import com.nutrilearn.app.ui.theme.StatusOptimalColor
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrendsScreen(
    viewModel: TrendsViewModel,
    onOpenNutrient: (NutrientType) -> Unit,
    onOpenSmartMeals: () -> Unit,
    onOpenProfile: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lang = LocalAppLanguage.current
    val isV2 = LocalExperimentalUiV2.current
    val v2 = LocalNutriV2Colors.current
    val navScrollConnection = LocalV2NavScrollConnection.current
    val report = state.report
    val filteredReports = remember(report.nutrientReports, state.selectedFilter) {
        report.nutrientReports.filter { filterMatches(state.selectedFilter, it.riskLevel) }
    }
    var expandedTypes by remember { mutableStateOf(setOf<NutrientType>()) }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    ProfileCornerButton(onClick = onOpenProfile)
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.ShowChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tr("Long-Term Trends", "Langzeit-Trends"), fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(
                    if (navScrollConnection != null) Modifier.nestedScroll(navScrollConnection) else Modifier
                ),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = if (isV2) V2FloatingNavBottomClearance else 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Window Selector (7d / 14d / 30d)
            item(key = "window_selector") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrendWindow.entries.forEach { window ->
                        FilterChip(
                            selected = state.selectedWindow == window,
                            onClick = { viewModel.selectWindow(window) },
                            label = { Text(window.localizedLabel(lang)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Summary / Baseline Card (or shimmering skeleton on cold open in V2)
            if (isV2 && !state.hasLoaded) {
                item(key = "trends_skeleton_1") { V2ContentSkeletonCard(lines = 3) }
                item(key = "trends_skeleton_2") { V2ContentSkeletonCard(lines = 2) }
                item(key = "trends_skeleton_3") { V2ContentSkeletonCard(lines = 2) }
            } else {
                item(key = "summary_card") {
                    TrendsSummaryCard(
                        report = report,
                        onOpenSmartMeals = onOpenSmartMeals
                    )
                }
            }

            // Risk Filter Chips (only meaningful once baseline exists)
            if (report.hasBaseline) {
                item(key = "risk_filters") {
                    val atRiskCount = report.highRiskNutrients.size + report.persistentDeficitNutrients.size
                    if (isV2) {
                        FadingHorizontalChipRow(
                            fadeColor = v2.canvas,
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(TrendRiskFilter.entries) { filter ->
                                val count = when (filter) {
                                    TrendRiskFilter.ALL -> report.nutrientReports.size
                                    TrendRiskFilter.AT_RISK -> atRiskCount
                                    TrendRiskFilter.WATCH -> report.watchCount
                                    TrendRiskFilter.HEALTHY -> report.healthyCount
                                }
                                val label = when (filter) {
                                    TrendRiskFilter.ALL -> tr("All", "Alle")
                                    TrendRiskFilter.AT_RISK -> tr("At Risk", "Defizit")
                                    TrendRiskFilter.WATCH -> tr("Watch", "Beobachten")
                                    TrendRiskFilter.HEALTHY -> tr("Healthy", "Gesund")
                                }
                                FilterChip(
                                    selected = state.selectedFilter == filter,
                                    onClick = { viewModel.selectFilter(filter) },
                                    label = { Text("$label ($count)") }
                                )
                            }
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(TrendRiskFilter.entries) { filter ->
                                val count = when (filter) {
                                    TrendRiskFilter.ALL -> report.nutrientReports.size
                                    TrendRiskFilter.AT_RISK -> atRiskCount
                                    TrendRiskFilter.WATCH -> report.watchCount
                                    TrendRiskFilter.HEALTHY -> report.healthyCount
                                }
                                val label = when (filter) {
                                    TrendRiskFilter.ALL -> tr("All", "Alle")
                                    TrendRiskFilter.AT_RISK -> tr("At Risk", "Defizit")
                                    TrendRiskFilter.WATCH -> tr("Watch", "Beobachten")
                                    TrendRiskFilter.HEALTHY -> tr("Healthy", "Gesund")
                                }
                                FilterChip(
                                    selected = state.selectedFilter == filter,
                                    onClick = { viewModel.selectFilter(filter) },
                                    label = { Text("$label ($count)") }
                                )
                            }
                        }
                    }
                }
            }

            // Legend for sparkline bars
            item(key = "sparkline_legend") {
                Text(
                    text = tr(
                        "Dashed line = 70% RDA adequacy • Muted dots = skipped/incomplete days",
                        "Gestrichelte Linie = 70 % Tagesbedarf • Graue Punkte = übersprungene/unvollständige Tage"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (filteredReports.isEmpty()) {
                item(key = "empty_filter") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        )
                    ) {
                        Text(
                            text = tr(
                                "No micronutrients in this category for the past ${report.window.label.lowercase()}.",
                                "Keine Mikronährstoffe in dieser Kategorie in den letzten ${report.window.localizedLabel(lang)}."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(filteredReports, key = { "trend_${it.type.name}" }) { item ->
                    val isExpanded = item.type in expandedTypes
                    val localizedSigns = NutrientEncyclopediaData.get(item.type, lang).deficiencySigns
                    NutrientTrendCard(
                        trend = item,
                        windowDays = report.window.days,
                        priorWindowDelta = state.priorWindowDeltaByType[item.type],
                        deficiencySigns = localizedSigns,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            expandedTypes = if (isExpanded) {
                                expandedTypes - item.type
                            } else {
                                expandedTypes + item.type
                            }
                        },
                        onOpenNutrient = { onOpenNutrient(item.type) },
                        onOpenSmartMeals = onOpenSmartMeals
                    )
                }
            }

            // Medical / Dietary Pattern Disclaimer
            item(key = "disclaimer") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = tr(
                                "Dietary Pattern Insight (Not a Medical Diagnosis): Trends track logged food intake across full days and adjust for water-soluble vs. stored reserves. Factors like sunlight (Vitamin D), supplements, and individual absorption affect true blood levels—consult a doctor for lab testing if a deficit persists.",
                                "Ernährungsmuster-Hinweis (keine ärztliche Diagnose): Trends werten vollständige Tracking-Tage aus und berücksichtigen wasserlösliche vs. gespeicherte Nährstoffe. Sonnenlicht (Vitamin D), Supplemente und individuelle Aufnahme beeinflussen echte Blutwerte – bei anhaltenden Lücken ärztlich testen lassen."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrendsSummaryCard(
    report: LongTermNutritionReport,
    onOpenSmartMeals: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val isV2 = LocalExperimentalUiV2.current
    val v2 = LocalNutriV2Colors.current
    val atRiskCount = report.highRiskNutrients.size + report.persistentDeficitNutrients.size

    if (isV2) {
        var showBasisInfo by remember { mutableStateOf(false) }
        val totalCount = report.nutrientReports.size.coerceAtLeast(1)
        val stableCount = (totalCount - atRiskCount).coerceAtLeast(0)

        V2Card(shape = RoundedCornerShape(20.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.HealthAndSafety,
                            contentDescription = null,
                            tint = if (!report.hasBaseline) v2.calmNeutral else v2.brandForest
                        )
                        Text(
                            text = when {
                                !report.hasBaseline -> tr(
                                    "Collecting Baseline (${report.qualifiedDaysCount}/${report.minRequiredDays})",
                                    "Basis sammeln (${report.qualifiedDaysCount}/${report.minRequiredDays})"
                                )
                                else -> tr(
                                    "$stableCount of $totalCount stable",
                                    "$stableCount von $totalCount stabil"
                                )
                            },
                            style = MaterialTheme.typography.titleMedium.balancedHeadline().tabularNumbers(),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    if (report.hasBaseline && atRiskCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = v2.deficitBg
                        ) {
                            Text(
                                text = tr(
                                    "$atRiskCount deficit${if (atRiskCount == 1) "" else "s"}",
                                    "$atRiskCount Defizit${if (atRiskCount == 1) "" else "e"}"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = v2.deficit,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                if (!report.hasBaseline) {
                    LinearProgressIndicator(
                        progress = { (report.qualifiedDaysCount.toFloat() / report.minRequiredDays.toFloat()).coerceIn(0f, 1f) },
                        color = v2.brandForest,
                        trackColor = v2.chartTrack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                    Text(
                        text = tr(
                            "Log at least ${report.minRequiredDays} full days (>= 40% kcal target) to distinguish real deficits from skipped days.",
                            "Erfasse mindestens ${report.minRequiredDays} vollständige Tage (≥ 40 % Kalorienziel), um echte Defizite von Pausen zu trennen."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    // Concise basis line + tappable (i) info tooltip with 48dp touch target
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .v2MinTouchTarget()
                            .clickable { showBasisInfo = !showBasisInfo }
                    ) {
                        Text(
                            text = tr(
                                "Basis: ${report.qualifiedDaysCount} full days",
                                "Basis: ${report.qualifiedDaysCount} vollständige Tage"
                            ),
                            style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = tr("Basis details", "Details zur Auswertung"),
                            tint = v2.brandForest,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    AnimatedVisibility(visible = showBasisInfo) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = v2.cardSubtleSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = tr(
                                    "${report.qualifiedDaysCount} full tracked days (>= 40% kcal target) analyzed; ${report.skippedIncompleteDays} incomplete or unlogged days ignored so pauses never cause false alarms.",
                                    "${report.qualifiedDaysCount} vollständige Tage (≥ 40 % Kalorienziel) ausgewertet; ${report.skippedIncompleteDays} unvollständige/fehlende Tage ignoriert, damit Pausen keine Fehlalarme auslösen."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    // Mini segmented horizontal health bar (Healthy / Watch / Deficit)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (report.healthyCount > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(report.healthyCount.toFloat())
                                    .height(10.dp)
                                    .background(v2.optimal)
                            )
                        }
                        if (report.watchCount > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(report.watchCount.toFloat())
                                    .height(10.dp)
                                    .background(v2.watch)
                            )
                        }
                        if (atRiskCount > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(atRiskCount.toFloat())
                                    .height(10.dp)
                                    .background(v2.deficit)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${tr("Healthy", "Gesund")} ${report.healthyCount}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = v2.optimal
                        )
                        Text(
                            text = "${tr("Watch", "Beobachten")} ${report.watchCount}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = v2.watch
                        )
                        Text(
                            text = "${tr("Deficit", "Defizit")} $atRiskCount",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (atRiskCount > 0) v2.deficit else v2.calmNeutral
                        )
                    }

                    if (atRiskCount > 0) {
                        Button(
                            onClick = onOpenSmartMeals,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr("Suggest Meals for Chronic Gaps", "Mahlzeiten für chronische Lücken"))
                        }
                    }
                }
            }
        }
        return
    }

    val containerColor = when {
        !report.hasBaseline -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        report.highRiskNutrients.isNotEmpty() -> StatusHighColor.copy(alpha = 0.12f)
        report.persistentDeficitNutrients.isNotEmpty() -> StatusLowColor.copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.HealthAndSafety,
                    contentDescription = null,
                    tint = when {
                        !report.hasBaseline -> MaterialTheme.colorScheme.secondary
                        report.highRiskNutrients.isNotEmpty() -> StatusHighColor
                        report.persistentDeficitNutrients.isNotEmpty() -> StatusLowColor
                        else -> StatusOptimalColor
                    }
                )
                Text(
                    text = when {
                        !report.hasBaseline -> tr(
                            "Collecting Baseline (${report.qualifiedDaysCount}/${report.minRequiredDays} Full Days)",
                            "Basis wird gesammelt (${report.qualifiedDaysCount}/${report.minRequiredDays} volle Tage)"
                        )
                        atRiskCount > 0 -> tr(
                            "$atRiskCount Chronic Shortfall${if (atRiskCount == 1) "" else "s"} Detected",
                            "$atRiskCount chronische${if (atRiskCount == 1) "s Defizit" else " Defizite"} erkannt"
                        )
                        else -> tr(
                            "Strong ${report.window.label} Micronutrient Trend",
                            "Starker ${report.window.localizedLabel(lang)}-Trend"
                        )
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (!report.hasBaseline) {
                LinearProgressIndicator(
                    progress = { (report.qualifiedDaysCount.toFloat() / report.minRequiredDays.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Text(
                    text = tr(
                        "Log at least ${report.minRequiredDays} full days (>= 40% of your calorie target) in the last ${report.window.label.lowercase()} so NutriLearn can reliably distinguish genuine multi-day shortfalls from skipped days.",
                        "Erfasse mindestens ${report.minRequiredDays} vollständige Tage (≥ 40 % deines Kalorienziels) in den letzten ${report.window.localizedLabel(lang)}, damit echte mehrtägige Defizite sicher von vergessenen Tagen getrennt werden."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = tr(
                        "Analyzed ${report.qualifiedDaysCount} full tracked days" +
                            if (report.skippedIncompleteDays > 0) " (${report.skippedIncompleteDays} incomplete/unlogged days ignored)." else ".",
                        "${report.qualifiedDaysCount} vollständige Tage ausgewertet" +
                            if (report.skippedIncompleteDays > 0) " (${report.skippedIncompleteDays} unvollständige/fehlende Tage ignoriert)." else "."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryStatPill(
                        label = tr("At Risk", "Defizit"),
                        count = atRiskCount,
                        tint = if (atRiskCount > 0) StatusHighColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatPill(
                        label = tr("Watch", "Beobachten"),
                        count = report.watchCount,
                        tint = StatusLowColor,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatPill(
                        label = tr("Healthy", "Gesund"),
                        count = report.healthyCount,
                        tint = StatusOptimalColor,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (atRiskCount > 0) {
                    Button(
                        onClick = onOpenSmartMeals,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr("Suggest Meals Prioritizing Chronic Gaps", "Mahlzeiten für chronische Lücken vorschlagen"))
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatPill(
    label: String,
    count: Int,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = tint
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NutrientTrendCard(
    trend: NutrientTrendReport,
    windowDays: Int,
    priorWindowDelta: Int?,
    deficiencySigns: List<String>,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenNutrient: () -> Unit,
    onOpenSmartMeals: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val isV2 = LocalExperimentalUiV2.current
    val v2 = LocalNutriV2Colors.current
    val riskColor = if (isV2) trend.riskLevel.v2Color() else trend.riskLevel.color()

    val cardInner: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isV2) {
                        V2CategoryCodeBadge(
                            shortCode = trend.type.shortCode,
                            category = trend.type.category
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = trend.type.localizedName(lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (trend.qualifiedDaysCount > 0) {
                                    "${NutrientFormatters.formatNumber(trend.averageConsumed)} / ${NutrientFormatters.formatNumber(trend.targetRda)} ${trend.type.unit.symbol} ${tr("daily avg", "Ø/Tag")}"
                                } else {
                                    tr("No full days logged yet", "Noch keine vollen Tage erfasst")
                                },
                                style = if (isV2) MaterialTheme.typography.bodySmall.tabularNumbers() else MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isV2 && priorWindowDelta != null && abs(priorWindowDelta) >= 2) {
                                val positive = priorWindowDelta > 0
                                val deltaColor = if (positive) v2.optimal else v2.watch
                                val deltaBg = if (positive) v2.optimalBg else v2.watchBg
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = deltaBg
                                ) {
                                    Text(
                                        text = if (positive) "↑ +$priorWindowDelta%" else "↓ $priorWindowDelta%",
                                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                        fontWeight = FontWeight.Bold,
                                        color = deltaColor,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = riskColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = if (trend.qualifiedDaysCount > 0) {
                                "${trend.adjustedAveragePercent.roundToInt()}% • ${trend.riskLevel.localizedLabel(lang)}"
                            } else {
                                trend.riskLevel.localizedLabel(lang)
                            },
                            style = if (isV2) MaterialTheme.typography.labelSmall.tabularNumbers() else MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = riskColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (isExpanded) tr("Collapse", "Zuklappen") else tr("Expand", "Aufklappen"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Multi-day bar sparkline
            NutrientTrendSparkline(
                points = trend.dailyPoints,
                height = 40.dp,
                windowDays = windowDays
            )

            Text(
                text = trend.localizedSummaryReason(lang),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isV2) v2.cardSubtleSurface else MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = trend.storageProfile.localizedLabel(lang),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = trend.storageProfile.localizedShortNote(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    trend.localizedContextNote(lang)?.let { note ->
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    if (trend.isChronicShortfall && deficiencySigns.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = tr("Possible signs of prolonged deficiency:", "Mögliche Anzeichen eines längeren Mangels:"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = riskColor
                            )
                            deficiencySigns.take(3).forEach { sign ->
                                Text(
                                    text = "• $sign",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onOpenNutrient,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr("Learn & Foods", "Wissen & Quellen"))
                        }
                        if (trend.isChronicShortfall) {
                            OutlinedButton(
                                onClick = onOpenSmartMeals,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("Fill Gaps", "Lücken füllen"))
                            }
                        }
                    }
                }
            }
        }
    }

    if (isV2) {
        V2Card(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onToggleExpand),
            shape = RoundedCornerShape(18.dp),
            borderColor = if (trend.isChronicShortfall) riskColor.copy(alpha = 0.45f) else v2.hairlineBorder
        ) {
            cardInner()
        }
    } else {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpand),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (trend.isChronicShortfall) {
                    riskColor.copy(alpha = 0.08f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                }
            )
        ) {
            cardInner()
        }
    }
}
