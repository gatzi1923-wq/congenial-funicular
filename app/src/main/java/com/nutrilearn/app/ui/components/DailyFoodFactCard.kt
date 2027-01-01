package com.nutrilearn.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nutrilearn.app.domain.i18n.localizedName
import com.nutrilearn.app.domain.model.FoodFact
import com.nutrilearn.app.domain.model.FoodFactCategory
import com.nutrilearn.app.domain.model.FoodFactDeepDive
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr

private data class FactVisualPalette(
    val gradientStart: Color,
    val gradientEnd: Color,
    val accentLight: Color,
    val accentDark: Color
)

private fun paletteFor(category: FoodFactCategory): FactVisualPalette = when (category) {
    FoodFactCategory.FOOD_SYNERGY -> FactVisualPalette(
        gradientStart = Color(0xFF0E6B4A),
        gradientEnd = Color(0xFF1FA474),
        accentLight = Color(0xFF0E6B4A),
        accentDark = Color(0xFF6FE0B4)
    )
    FoodFactCategory.PREPARATION -> FactVisualPalette(
        gradientStart = Color(0xFFB45309),
        gradientEnd = Color(0xFFEA7A1E),
        accentLight = Color(0xFFB45309),
        accentDark = Color(0xFFFBBF77)
    )
    FoodFactCategory.ABSORPTION -> FactVisualPalette(
        gradientStart = Color(0xFF1D4ED8),
        gradientEnd = Color(0xFF3B82F6),
        accentLight = Color(0xFF1D4ED8),
        accentDark = Color(0xFF93C5FD)
    )
    FoodFactCategory.STORAGE_FRESHNESS -> FactVisualPalette(
        gradientStart = Color(0xFF0F766E),
        gradientEnd = Color(0xFF14B8A6),
        accentLight = Color(0xFF0F766E),
        accentDark = Color(0xFF5EEAD4)
    )
    FoodFactCategory.METABOLISM -> FactVisualPalette(
        gradientStart = Color(0xFF6D28D9),
        gradientEnd = Color(0xFF9333EA),
        accentLight = Color(0xFF6D28D9),
        accentDark = Color(0xFFD8B4FE)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyFoodFactCard(
    fact: FoodFact,
    deepDive: FoodFactDeepDive?,
    isDeepDiveLoading: Boolean,
    deepDiveError: String?,
    onRequestDeepDive: () -> Unit,
    onOpenNutrient: (NutrientType) -> Unit,
    isPopup: Boolean = false,
    isViewingTodaysFact: Boolean = true,
    onDismissPopup: (() -> Unit)? = null,
    onNextFact: (() -> Unit)? = null,
    onResetToTodayFact: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val uriHandler = LocalUriHandler.current
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f || isSystemInDarkTheme() && MaterialTheme.colorScheme.background.luminance() < 0.5f
    val palette = paletteFor(fact.category)
    val accentColor = if (isDarkSurface) palette.accentDark else palette.accentLight
    var showSourceDetails by remember(fact.id) { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(if (isPopup) 26.dp else 22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPopup) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        border = BorderStroke(
            width = if (isPopup) 1.5.dp else 1.25.dp,
            color = accentColor.copy(alpha = if (isDarkSurface) 0.45f else 0.30f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isPopup) 10.dp else 3.dp
        )
    ) {
        AnimatedContent(
            targetState = fact,
            transitionSpec = {
                (fadeIn(animationSpec = tween(260)) + slideInHorizontally(animationSpec = tween(260)) { it / 12 })
                    .togetherWith(
                        fadeOut(animationSpec = tween(180)) + slideOutHorizontally(animationSpec = tween(180)) { -it / 12 }
                    )
            },
            label = "daily_food_fact_content"
        ) { currentFact ->
            val currentPalette = paletteFor(currentFact.category)
            val currentAccent = if (isDarkSurface) currentPalette.accentDark else currentPalette.accentLight

            Column(modifier = Modifier.fillMaxWidth()) {
                // Category-colored Gradient Hero Banner with Food/Science Medallion
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(currentPalette.gradientStart, currentPalette.gradientEnd)
                            )
                        )
                        .padding(
                            horizontal = if (isPopup) 20.dp else 16.dp,
                            vertical = if (isPopup) 18.dp else 14.dp
                        )
                ) {
                    // Subtle decorative glow orb in the corner for visual depth
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 24.dp, y = (-22).dp)
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Expressive Food / Science Medallion
                        Box(
                            modifier = Modifier
                                .size(if (isPopup) 56.dp else 48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                                .border(1.5.dp, Color.White.copy(alpha = 0.48f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentFact.emoji,
                                fontSize = if (isPopup) 28.sp else 24.sp
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = if (isViewingTodaysFact) {
                                    tr("DAILY FOOD FACT", "TÄGLICHER FOOD-FACT")
                                } else {
                                    tr("FOOD SCIENCE", "FOOD-SCIENCE")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.1.sp,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.20f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f))
                            ) {
                                Text(
                                    text = currentFact.category.localizedLabel(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                // Editorial Content Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (isPopup) 20.dp else 16.dp,
                            vertical = if (isPopup) 18.dp else 15.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = currentFact.title,
                        style = if (isPopup) {
                            MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 28.sp
                            )
                        } else {
                            MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp,
                                lineHeight = 24.sp
                            )
                        },
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = currentFact.body,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.5.sp,
                            lineHeight = 21.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Sleek side-by-side compact pills: Related Nutrient + Scientific Source
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = currentAccent.copy(alpha = if (isDarkSurface) 0.18f else 0.11f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onOpenNutrient(currentFact.relatedNutrient) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = currentFact.relatedNutrient.localizedName(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = currentAccent,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = currentAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { showSourceDetails = !showSourceDetails }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Science,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = tr("Scientific Source", "Wissenschaftliche Quelle"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Icon(
                                    imageVector = if (showSourceDetails) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    // Expandable Scientific Source Citation Box
                    AnimatedVisibility(visible = showSourceDetails) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, currentAccent.copy(alpha = 0.20f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = currentFact.sourceOrganization,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = currentAccent
                                )
                                Text(
                                    text = currentFact.sourceTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                FilledTonalButton(
                                    onClick = {
                                        runCatching { uriHandler.openUri(currentFact.sourceUrl) }
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = currentAccent.copy(alpha = 0.14f),
                                        contentColor = currentAccent
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = tr("Open Source", "Quelle öffnen"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Category-Tinted Gemini Deep-Dive Button or Expanded Breakdown
                    if (deepDive != null && deepDive.factId == currentFact.id) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = currentAccent.copy(alpha = if (isDarkSurface) 0.15f else 0.08f),
                            border = BorderStroke(1.dp, currentAccent.copy(alpha = 0.26f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(13.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = currentAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = tr("Gemini Deep-Dive", "Gemini-Vertiefung"),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = currentAccent
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = tr("Why it works", "Warum es wirkt"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = deepDive.whyItWorks,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                if (deepDive.howToApply.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = tr("How to apply today", "So wendest du es heute an"),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        deepDive.howToApply.forEach { step ->
                                            Text(
                                                text = "• $step",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }

                                if (deepDive.keyNuance.isNotBlank()) {
                                    Text(
                                        text = "${tr("Good to know", "Wichtiger Hinweis")}: ${deepDive.keyNuance}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        FilledTonalButton(
                            onClick = onRequestDeepDive,
                            enabled = !isDeepDiveLoading,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = currentAccent.copy(alpha = if (isDarkSurface) 0.18f else 0.12f),
                                contentColor = currentAccent
                            )
                        ) {
                            if (isDeepDiveLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = currentAccent
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(tr("Asking Gemini…", "Frage Gemini…"), fontWeight = FontWeight.SemiBold)
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = tr("Deep-dive with Gemini", "Mit Gemini vertiefen"),
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (!deepDiveError.isNullOrBlank()) {
                        Text(
                            text = deepDiveError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    // Footer: High-contrast Primary CTA in Popup, or sleek Shuffle row in Learn
                    if (isPopup && onDismissPopup != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Button(
                            onClick = onDismissPopup,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = currentPalette.gradientStart,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = tr("Got it", "Verstanden"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (!isPopup && onNextFact != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!isViewingTodaysFact && onResetToTodayFact != null) {
                                TextButton(onClick = onResetToTodayFact) {
                                    Text(
                                        text = tr("Today's fact", "Heutiger Fact"),
                                        color = currentAccent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.width(1.dp))
                            }
                            TextButton(onClick = onNextFact) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    tint = currentAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = tr("Another fact", "Nächster Fact"),
                                    color = currentAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyFoodFactDialog(
    fact: FoodFact,
    deepDive: FoodFactDeepDive?,
    isDeepDiveLoading: Boolean,
    deepDiveError: String?,
    onRequestDeepDive: () -> Unit,
    onOpenNutrient: (NutrientType) -> Unit,
    onDismiss: () -> Unit
) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    val scale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.93f,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "food_fact_dialog_scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "food_fact_dialog_alpha"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .heightIn(max = 700.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                }
                .verticalScroll(rememberScrollState())
        ) {
            DailyFoodFactCard(
                fact = fact,
                deepDive = deepDive,
                isDeepDiveLoading = isDeepDiveLoading,
                deepDiveError = deepDiveError,
                onRequestDeepDive = onRequestDeepDive,
                onOpenNutrient = { type ->
                    onDismiss()
                    onOpenNutrient(type)
                },
                isPopup = true,
                isViewingTodaysFact = true,
                onDismissPopup = onDismiss
            )
        }
    }
}
