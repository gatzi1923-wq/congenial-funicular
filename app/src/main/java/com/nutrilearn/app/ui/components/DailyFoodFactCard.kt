package com.nutrilearn.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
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
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.WaterDrop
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nutrilearn.app.data.local.seed.NutrientEncyclopediaData
import com.nutrilearn.app.domain.i18n.localizedName
import com.nutrilearn.app.domain.model.FoodFact
import com.nutrilearn.app.domain.model.FoodFactCategory
import com.nutrilearn.app.domain.model.FoodFactDeepDive
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr
import com.nutrilearn.app.ui.theme.LocalExperimentalUiV2
import com.nutrilearn.app.ui.theme.LocalNutriV2Colors

private data class FactVisualPalette(
    val gradientStart: Color,
    val gradientEnd: Color,
    val darkGradientStart: Color,
    val darkGradientEnd: Color,
    val accentLight: Color,
    val accentDark: Color,
    val motifIcon: ImageVector
)

private fun paletteFor(category: FoodFactCategory): FactVisualPalette = when (category) {
    FoodFactCategory.FOOD_SYNERGY -> FactVisualPalette(
        gradientStart = Color(0xFF0E6B4A),
        gradientEnd = Color(0xFF1FA474),
        darkGradientStart = Color(0xFF0A4A33),
        darkGradientEnd = Color(0xFF146E4E),
        accentLight = Color(0xFF0E6B4A),
        accentDark = Color(0xFF6FE0B4),
        motifIcon = Icons.Filled.Eco
    )
    FoodFactCategory.PREPARATION -> FactVisualPalette(
        gradientStart = Color(0xFFB45309),
        gradientEnd = Color(0xFFEA7A1E),
        darkGradientStart = Color(0xFF6E3507),
        darkGradientEnd = Color(0xFF9C5114),
        accentLight = Color(0xFFB45309),
        accentDark = Color(0xFFFBBF77),
        motifIcon = Icons.Filled.LocalFireDepartment
    )
    FoodFactCategory.ABSORPTION -> FactVisualPalette(
        gradientStart = Color(0xFF1D4ED8),
        gradientEnd = Color(0xFF3B82F6),
        darkGradientStart = Color(0xFF15347F),
        darkGradientEnd = Color(0xFF2352A8),
        accentLight = Color(0xFF1D4ED8),
        accentDark = Color(0xFF93C5FD),
        motifIcon = Icons.Filled.WaterDrop
    )
    FoodFactCategory.STORAGE_FRESHNESS -> FactVisualPalette(
        gradientStart = Color(0xFF0F766E),
        gradientEnd = Color(0xFF14B8A6),
        darkGradientStart = Color(0xFF0B4E49),
        darkGradientEnd = Color(0xFF12756D),
        accentLight = Color(0xFF0F766E),
        accentDark = Color(0xFF5EEAD4),
        motifIcon = Icons.Filled.AcUnit
    )
    FoodFactCategory.METABOLISM -> FactVisualPalette(
        gradientStart = Color(0xFF6D28D9),
        gradientEnd = Color(0xFF9333EA),
        darkGradientStart = Color(0xFF451C87),
        darkGradientEnd = Color(0xFF6428A8),
        accentLight = Color(0xFF6D28D9),
        accentDark = Color(0xFFD8B4FE),
        motifIcon = Icons.Filled.Bolt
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
    isRelatedNutrientMastered: Boolean = false,
    onMasterNutrient: ((NutrientType) -> Unit)? = null,
    onRequestContextualDeepDive: ((String) -> Unit)? = null,
    foilScrollShift: Float = 0f,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val isV2 = LocalExperimentalUiV2.current
    val v2 = LocalNutriV2Colors.current
    val reducedMotion = rememberReducedMotionEnabled()
    val density = LocalDensity.current.density
    val haptic = LocalHapticFeedback.current
    val uriHandler = LocalUriHandler.current
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f || isSystemInDarkTheme() && MaterialTheme.colorScheme.background.luminance() < 0.5f
    val palette = paletteFor(fact.category)
    val accentColor = if (isDarkSurface) palette.accentDark else palette.accentLight
    var showSourceDetails by remember(fact.id) { mutableStateOf(false) }
    var isFlippedToQuiz by remember(fact.id) { mutableStateOf(false) }
    var selectedQuizOption by remember(fact.id) { mutableStateOf<Int?>(null) }

    val flipRotation by animateFloatAsState(
        targetValue = if (isV2 && !isPopup && isFlippedToQuiz) 180f else 0f,
        animationSpec = if (reducedMotion) snap() else V2Springs.criticallyDampedFloat,
        label = "food_fact_3d_flip"
    )
    val showingQuizBack = isV2 && !isPopup && flipRotation > 90f

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isV2 && !isPopup && !reducedMotion) {
                    Modifier.graphicsLayer {
                        rotationY = flipRotation
                        cameraDistance = 14f * density
                    }
                } else {
                    Modifier
                }
            ),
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
            val bannerStart = if (isV2 && isDarkSurface) currentPalette.darkGradientStart else currentPalette.gradientStart
            val bannerEnd = if (isV2 && isDarkSurface) currentPalette.darkGradientEnd else currentPalette.gradientEnd

            if (showingQuizBack && onMasterNutrient != null) {
                // Physical 3D Back Face: Daily Micro-Quiz (counter-rotated 180° so text reads cleanly)
                val linkedArticle = remember(currentFact.relatedNutrient, lang) {
                    NutrientEncyclopediaData.get(currentFact.relatedNutrient, lang)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            if (!reducedMotion) rotationY = 180f
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(colors = listOf(bannerStart, bannerEnd)))
                            .padding(horizontal = 16.dp, vertical = 14.dp)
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
                                Icon(
                                    imageVector = if (isRelatedNutrientMastered) Icons.Filled.CheckCircle else Icons.Filled.Quiz,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = tr("DAILY MICRO-QUIZ", "TAGES-QUIZ"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.1.sp,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                    Text(
                                        text = currentFact.relatedNutrient.localizedName(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.22f),
                                modifier = Modifier
                                    .v2MinTouchTarget()
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { isFlippedToQuiz = false }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = tr("Fact", "Fact"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = linkedArticle.quizQuestion,
                            style = MaterialTheme.typography.titleSmall.balancedHeadline(),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        linkedArticle.quizOptions.forEachIndexed { idx, option ->
                            val isSelected = selectedQuizOption == idx
                            val isCorrect = idx == linkedArticle.correctOptionIndex
                            val answered = selectedQuizOption != null
                            val optionBg = when {
                                !answered -> v2.cardSubtleSurface
                                isCorrect -> v2.optimalBg
                                isSelected -> v2.watchBg
                                else -> v2.cardSubtleSurface
                            }
                            val optionBorder = when {
                                !answered -> v2.hairlineBorder
                                isCorrect -> v2.optimal
                                isSelected -> v2.watch
                                else -> v2.hairlineBorder
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = optionBg,
                                border = BorderStroke(1.dp, optionBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .v2PointerDownScale()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        selectedQuizOption = idx
                                        if (isCorrect) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onMasterNutrient(currentFact.relatedNutrient)
                                        }
                                    }
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isSelected || (answered && isCorrect)) FontWeight.Bold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                        if (selectedQuizOption != null) {
                            val gotRight = selectedQuizOption == linkedArticle.correctOptionIndex
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (gotRight) v2.optimalBg else v2.watchBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = (if (gotRight) tr("Spot on! ", "Genau richtig! ") else tr("Close — ", "Fast — ")) +
                                        linkedArticle.quizExplanation,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (gotRight) v2.optimal else v2.watch,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        TextButton(
                            onClick = { isFlippedToQuiz = false },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = currentAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = tr("Back to Food Fact", "Zurück zum Fact"),
                                color = currentAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Category-colored Gradient Hero Banner with Food/Science Medallion, V2 Motif & Foil Specular Sheen
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(bannerStart, bannerEnd)
                            )
                        )
                        .drawWithContent {
                            drawContent()
                            // Whisper-subtle diagonal specular foil sheen shifting with scroll in V2
                            if (isV2 && !reducedMotion) {
                                val normalizedShift = ((foilScrollShift % 360f) / 360f)
                                val sweepCenter = size.width * (0.25f + normalizedShift * 0.65f)
                                val bandHalf = size.width * 0.22f
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            v2.foilSheen,
                                            Color.Transparent
                                        ),
                                        start = Offset(sweepCenter - bandHalf, 0f),
                                        end = Offset(sweepCenter + bandHalf, size.height)
                                    )
                                )
                            }
                        }
                        .padding(
                            horizontal = if (isPopup) 20.dp else 16.dp,
                            vertical = if (isPopup) 18.dp else 14.dp
                        )
                ) {
                    // Subtle decorative glow orb + topic vector motif in the corner
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 24.dp, y = (-22).dp)
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                    )
                    if (isV2) {
                        Icon(
                            imageVector = currentPalette.motifIcon,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .offset(x = (-4).dp)
                                .size(54.dp)
                        )
                    }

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
                        style = (if (isPopup) {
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
                        }).let { base -> if (isV2) base.balancedHeadline() else base },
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
                    } else if (isV2 && isDeepDiveLoading) {
                        V2ContentSkeletonCard(lines = 3)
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

                    // Phase 3 V2: Contextual Gemini prompt chips (tailored angles passed to Gemini)
                    if (isV2 && !isPopup && onRequestContextualDeepDive != null) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val pairLabel = tr("Pair with my menu", "Mit meinem Menü kombinieren")
                            val recipeLabel = tr("Quick recipe idea", "Schnelles Rezept dazu")
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = v2.cardSubtleSurface,
                                border = BorderStroke(1.dp, v2.hairlineBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(enabled = !isDeepDiveLoading) {
                                        onRequestContextualDeepDive(pairLabel)
                                    }
                            ) {
                                Text(
                                    text = "✨ $pairLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = currentAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = v2.cardSubtleSurface,
                                border = BorderStroke(1.dp, v2.hairlineBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(enabled = !isDeepDiveLoading) {
                                        onRequestContextualDeepDive(recipeLabel)
                                    }
                            ) {
                                Text(
                                    text = "🍳 $recipeLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = currentAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Commit 3 V2: 3D Flip trigger to Daily Micro-Quiz back face (credits X / 24 mastery!)
                    if (isV2 && !isPopup && onMasterNutrient != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isRelatedNutrientMastered) v2.optimalBg else v2.cardSubtleSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isRelatedNutrientMastered) v2.optimal.copy(alpha = 0.4f) else v2.hairlineBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .v2PointerDownScale()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isFlippedToQuiz = true
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isRelatedNutrientMastered) Icons.Filled.CheckCircle else Icons.Filled.Quiz,
                                        contentDescription = null,
                                        tint = if (isRelatedNutrientMastered) v2.optimal else currentAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (isRelatedNutrientMastered) {
                                            tr("Daily Micro-Quiz • Mastered ✓", "Tages-Quiz • Gemeistert ✓")
                                        } else {
                                            tr("Flip for Daily Micro-Quiz • +1", "Umdrehen für Tages-Quiz • +1")
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isRelatedNutrientMastered) v2.optimal else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = if (isRelatedNutrientMastered) v2.optimal else currentAccent,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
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
