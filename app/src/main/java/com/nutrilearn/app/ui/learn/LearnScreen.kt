package com.nutrilearn.app.ui.learn

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.nutrilearn.app.ui.components.LocalV2NavScrollConnection
import com.nutrilearn.app.ui.components.V2FloatingNavBottomClearance
import com.nutrilearn.app.ui.components.V2LaborWunderStickerBadge
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nutrilearn.app.data.local.seed.NutrientEncyclopediaData
import com.nutrilearn.app.domain.i18n.localizedLabel
import com.nutrilearn.app.domain.i18n.localizedName
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.ui.components.DailyFoodFactCard
import com.nutrilearn.app.ui.components.FadingHorizontalChipRow
import com.nutrilearn.app.ui.components.ProfileCornerButton
import com.nutrilearn.app.ui.components.V2Card
import com.nutrilearn.app.ui.components.V2CategoryCodeBadge
import com.nutrilearn.app.ui.components.color
import com.nutrilearn.app.ui.components.v2PressScale
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr
import com.nutrilearn.app.ui.theme.LocalExperimentalUiV2
import com.nutrilearn.app.ui.theme.LocalNutriV2Colors
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(
    viewModel: LearnViewModel,
    onOpenNutrient: (NutrientType) -> Unit,
    onOpenProfile: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isV2 = LocalExperimentalUiV2.current
    val v2 = LocalNutriV2Colors.current
    val navScrollConnection = LocalV2NavScrollConnection.current
    val listState = rememberLazyListState()
    val foilScrollShift by remember(listState) {
        derivedStateOf {
            (listState.firstVisibleItemIndex * 240f + listState.firstVisibleItemScrollOffset).toFloat()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    ProfileCornerButton(onClick = onOpenProfile)
                },
                title = { Text(tr("Learning Hub", "Wissens-Hub"), fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(
                    if (navScrollConnection != null) Modifier.nestedScroll(navScrollConnection) else Modifier
                ),
            contentPadding = PaddingValues(bottom = if (isV2) V2FloatingNavBottomClearance else 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Mastery banner
            item(key = "mastery_banner") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(tr("Micronutrient Mastery", "Mikronährstoff-Wissen"), style = MaterialTheme.typography.titleMedium)
                            }
                            Text(
                                text = "${state.masteredCount} / ${state.totalCount}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = {
                                if (state.totalCount > 0) state.masteredCount.toFloat() / state.totalCount.toFloat()
                                else 0f
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                        Text(
                            text = tr(
                                "Explore what each vitamin, mineral, and trace element does—and unlock synergy tips to maximize absorption.",
                                "Entdecke, wie jedes Vitamin, Mineral und Spurenelement wirkt – und nutze Synergie-Tipps für optimale Aufnahme."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isV2 && state.laborWunderUnlocked) {
                            V2LaborWunderStickerBadge()
                        }
                    }
                }
            }

            // Daily Food Fact featured card
            item(key = "daily_food_fact") {
                DailyFoodFactCard(
                    fact = state.currentFact,
                    deepDive = state.deepDive,
                    isDeepDiveLoading = state.isDeepDiveLoading,
                    deepDiveError = state.deepDiveError,
                    onRequestDeepDive = { viewModel.requestDeepDive() },
                    onOpenNutrient = onOpenNutrient,
                    isPopup = false,
                    isViewingTodaysFact = state.isViewingTodaysFact,
                    onNextFact = viewModel::showNextFact,
                    onResetToTodayFact = viewModel::resetToTodaysFact,
                    isRelatedNutrientMastered = state.currentFactNutrientMastered,
                    onMasterNutrient = viewModel::markFactNutrientMastered,
                    onRequestContextualDeepDive = { angle -> viewModel.requestDeepDive(customAngle = angle) },
                    foilScrollShift = foilScrollShift,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (isV2) {
                item(key = "collection_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr("Nutrient Collection", "Nährstoff-Sammlung"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tr(
                                "${state.masteredCount} of ${state.totalCount} unlocked",
                                "${state.masteredCount} von ${state.totalCount} freigeschaltet"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = v2.brandForest
                        )
                    }
                }
            }

            item(key = "search_bar") {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::onQueryChange,
                    placeholder = { Text(tr("Search vitamin, mineral, or synergy...", "Vitamin, Mineral oder Tipp suchen...")) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onQueryChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = tr("Clear", "Leeren"))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }

            item(key = "filter_chips") {
                if (isV2) {
                    FadingHorizontalChipRow(
                        fadeColor = v2.canvas,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(LearnFilter.entries) { filter ->
                            val filterLabel = when (filter) {
                                LearnFilter.ALL -> tr("All", "Alle")
                                LearnFilter.LOW_TODAY -> tr("Low Today", "Heute niedrig")
                                LearnFilter.VITAMINS -> tr("Vitamins", "Vitamine")
                                LearnFilter.MINERALS -> tr("Minerals", "Mineralstoffe")
                                LearnFilter.TRACE -> tr("Trace Elements", "Spurenelemente")
                                LearnFilter.UNLEARNED -> tr("Unlearned", "Offen")
                            }
                            FilterChip(
                                selected = state.selectedFilter == filter,
                                onClick = { viewModel.onFilterSelect(filter) },
                                label = { Text(filterLabel) }
                            )
                        }
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(LearnFilter.entries) { filter ->
                            val filterLabel = when (filter) {
                                LearnFilter.ALL -> tr("All", "Alle")
                                LearnFilter.LOW_TODAY -> tr("Low Today", "Heute niedrig")
                                LearnFilter.VITAMINS -> tr("Vitamins", "Vitamine")
                                LearnFilter.MINERALS -> tr("Minerals", "Mineralstoffe")
                                LearnFilter.TRACE -> tr("Trace Elements", "Spurenelemente")
                                LearnFilter.UNLEARNED -> tr("Unlearned", "Offen")
                            }
                            FilterChip(
                                selected = state.selectedFilter == filter,
                                onClick = { viewModel.onFilterSelect(filter) },
                                label = { Text(filterLabel) }
                            )
                        }
                    }
                }
            }

            items(state.items, key = { it.article.type.name }) { item ->
                LearnArticleCard(
                    item = item,
                    onClick = { onOpenNutrient(item.article.type) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun LearnArticleCard(
    item: LearnCardItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val isV2 = LocalExperimentalUiV2.current
    val localizedArticle = NutrientEncyclopediaData.get(item.article.type, lang)

    val cardInner: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (isV2) {
                        V2CategoryCodeBadge(
                            shortCode = item.article.type.shortCode,
                            category = item.article.type.category
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = item.article.type.shortCode,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                    Column {
                        Text(
                            text = item.article.type.localizedName(lang),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = item.article.type.category.localizedLabel(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item.todayIntake?.let { intake ->
                        val statusColor = intake.status.color()
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(statusColor.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${intake.percentOfRda.roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = statusColor
                            )
                        }
                    }
                    if (item.progress.isMastered) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = tr("Mastered", "Gemeistert"),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Text(
                text = localizedArticle.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (isV2) {
        val v2 = LocalNutriV2Colors.current
        val isUnlocked = item.progress.isMastered
        val interaction = remember { MutableInteractionSource() }
        V2Card(
            modifier = modifier
                .v2PressScale(interaction)
                .clip(RoundedCornerShape(16.dp))
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick
                ),
            shape = RoundedCornerShape(16.dp),
            containerColor = if (isUnlocked) v2.cardSurface else v2.cardSurface.copy(alpha = 0.85f),
            borderColor = if (isUnlocked) v2.brandForest.copy(alpha = 0.40f) else v2.hairlineBorder
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isUnlocked) {
                            V2CategoryCodeBadge(
                                shortCode = item.article.type.shortCode,
                                category = item.article.type.category
                            )
                        } else {
                            // Visually muted/outlined badge when unread in Nährstoff-Sammlung
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        width = 1.dp,
                                        color = v2.categoryTintFg(item.article.type.category).copy(alpha = 0.38f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = item.article.type.shortCode,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = v2.categoryTintFg(item.article.type.category).copy(alpha = 0.72f)
                                )
                            }
                        }
                        Column(modifier = Modifier.alpha(if (isUnlocked) 1f else 0.86f)) {
                            Text(
                                text = item.article.type.localizedName(lang),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = item.article.type.category.localizedLabel(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item.todayIntake?.let { intake ->
                            val pct = intake.percentOfRda.roundToInt()
                            val statusColor = when (intake.status) {
                                com.nutrilearn.app.domain.model.NutrientStatus.OPTIMAL -> v2.optimal
                                com.nutrilearn.app.domain.model.NutrientStatus.HIGH -> v2.deficit
                                com.nutrilearn.app.domain.model.NutrientStatus.LOW -> v2.watch
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(statusColor.copy(alpha = 0.14f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }
                        }
                        if (isUnlocked) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = tr("Unlocked", "Freigeschaltet"),
                                tint = v2.optimal,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.RadioButtonUnchecked,
                                contentDescription = tr("Unread", "Ungelesen"),
                                tint = v2.calmNeutral.copy(alpha = 0.55f),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                Text(
                    text = localizedArticle.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.alpha(if (isUnlocked) 1f else 0.82f)
                )
            }
        }
    } else {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 1.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            cardInner()
        }
    }
}
