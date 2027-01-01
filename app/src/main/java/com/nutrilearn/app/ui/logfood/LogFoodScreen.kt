package com.nutrilearn.app.ui.logfood

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nutrilearn.app.domain.i18n.FoodGermanCatalog
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.ui.components.FadingHorizontalChipRow
import com.nutrilearn.app.ui.components.ProfileCornerButton
import com.nutrilearn.app.ui.components.V2Card
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr
import com.nutrilearn.app.ui.theme.LocalExperimentalUiV2
import com.nutrilearn.app.ui.theme.LocalNutriV2Colors
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogFoodScreen(
    viewModel: LogFoodViewModel,
    onOpenBarcodeScanner: () -> Unit,
    onOpenMealVision: () -> Unit,
    onOpenProfile: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lang = LocalAppLanguage.current
    val isV2 = LocalExperimentalUiV2.current
    val v2 = LocalNutriV2Colors.current
    val selectedFood by viewModel.selectedFoodForLog.collectAsStateWithLifecycle()
    var showCreateCustomSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val fabExpanded by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 60
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    ProfileCornerButton(onClick = onOpenProfile)
                },
                title = { Text(tr("Log Food", "Lebensmittel erfassen"), fontWeight = FontWeight.Bold) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (isV2) {
                ExtendedFloatingActionButton(
                    onClick = { showCreateCustomSheet = true },
                    expanded = fabExpanded,
                    icon = {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = tr("Create Custom Food", "Eigenes Lebensmittel erstellen")
                        )
                    },
                    text = { Text(tr("Custom", "Eigenes")) },
                    containerColor = v2.brandForest,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                FloatingActionButton(onClick = { showCreateCustomSheet = true }) {
                    Icon(Icons.Filled.Add, contentDescription = tr("Create Custom Food", "Eigenes Lebensmittel erstellen"))
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top 3 Fast Multi-Modal Input Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FastInputTile(
                    icon = Icons.Filled.Search,
                    title = tr("Search", "Suchen"),
                    subtitle = tr("${state.foods.size} foods", "${state.foods.size} Einträge"),
                    highlighted = true,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
                FastInputTile(
                    icon = Icons.Filled.QrCodeScanner,
                    title = tr("Scan Barcode", "Barcode"),
                    subtitle = "OpenFoodFacts",
                    highlighted = false,
                    onClick = onOpenBarcodeScanner,
                    modifier = Modifier.weight(1f)
                )
                FastInputTile(
                    icon = Icons.Filled.CameraAlt,
                    title = tr("AI Meal", "KI-Mahlzeit"),
                    subtitle = tr("Photo & Text", "Foto & Text"),
                    highlighted = false,
                    onClick = onOpenMealVision,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Search bar
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::onQueryChange,
                placeholder = {
                    Text(
                        text = tr(
                            "Search foods, drinks, or brands...",
                            "Lebensmittel oder Marken suchen..."
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = tr("Clear search", "Suche leeren"))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            // Category filter strip
            if (isV2) {
                FadingHorizontalChipRow(
                    fadeColor = v2.canvas,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = state.selectedCategory == null,
                            onClick = { viewModel.onSelectCategory(null) },
                            label = { Text(tr("All", "Alle")) }
                        )
                    }
                    items(state.categories) { category ->
                        FilterChip(
                            selected = state.selectedCategory == category,
                            onClick = { viewModel.onSelectCategory(category) },
                            label = { Text(FoodGermanCatalog.localizeCategory(category, lang)) }
                        )
                    }
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = state.selectedCategory == null,
                            onClick = { viewModel.onSelectCategory(null) },
                            label = { Text(tr("All", "Alle")) }
                        )
                    }
                    items(state.categories) { category ->
                        FilterChip(
                            selected = state.selectedCategory == category,
                            onClick = { viewModel.onSelectCategory(category) },
                            label = { Text(FoodGermanCatalog.localizeCategory(category, lang)) }
                        )
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = if (isV2) 116.dp else 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.foods, key = { "${it.id}_${it.name}" }) { food ->
                    FoodListRow(
                        food = food,
                        onClick = { viewModel.openLogSheet(food) }
                    )
                }
            }
        }
    }

    selectedFood?.let { food ->
        PortionLogSheet(
            food = food,
            onDismiss = viewModel::dismissLogSheet,
            onLogStandard = { grams, slot -> viewModel.logStandardPortion(food, grams, slot) },
            onLogCustomMix = { totalMl, ratio, salt, slot ->
                viewModel.logCustomMix(food, totalMl, ratio, salt, slot)
            }
        )
    }

    if (showCreateCustomSheet) {
        CreateCustomFoodSheet(
            onDismiss = { showCreateCustomSheet = false },
            onSave = { customFood ->
                showCreateCustomSheet = false
                viewModel.saveCustomFood(customFood, openPortionImmediately = true)
            }
        )
    }
}

@Composable
private fun FastInputTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FoodListRow(
    food: FoodItem,
    onClick: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val isV2 = LocalExperimentalUiV2.current
    val rowContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = FoodGermanCatalog.localizeFoodName(food.name, lang),
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "${FoodGermanCatalog.localizeCategory(food.category, lang)} • ${cleanServingLabel(food.defaultServingLabel)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${tr("P", "E")} ${food.nutrientsPer100.proteinG.roundToInt()}g  •  " +
                        "${tr("C", "KH")} ${food.nutrientsPer100.carbsG.roundToInt()}g  •  " +
                        "F ${food.nutrientsPer100.fatG.roundToInt()}g  (${tr("per", "pro")} 100${food.per100Unit})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${food.nutrientsPer100.kcal.roundToInt()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "kcal/100${food.per100Unit}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (isV2) {
        V2Card(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(16.dp)
        ) {
            rowContent()
        }
    } else {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(14.dp),
            tonalElevation = 1.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            rowContent()
        }
    }
}

private val TrailingZeroServingRegex = Regex("""(\d+)\.0+\s*(g|ml|kg|l)\b""", RegexOption.IGNORE_CASE)
private val MissingSpaceUnitRegex = Regex("""(\d)(g|ml)\b""", RegexOption.IGNORE_CASE)

private fun cleanServingLabel(raw: String): String =
    raw.trim()
        .replace(TrailingZeroServingRegex) { m -> "${m.groupValues[1]} ${m.groupValues[2].lowercase()}" }
        .replace(MissingSpaceUnitRegex) { m -> "${m.groupValues[1]} ${m.groupValues[2].lowercase()}" }
