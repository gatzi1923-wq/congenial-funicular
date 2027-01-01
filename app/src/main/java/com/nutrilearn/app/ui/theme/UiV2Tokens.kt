package com.nutrilearn.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.nutrilearn.app.domain.model.NutrientCategory

/**
 * Live A/B toggle for NutriLearn Experimental UI Redesign (V2).
 * When false, all screens render their original V1 implementations and tokens intact.
 */
val LocalExperimentalUiV2 = compositionLocalOf { false }

@Immutable
data class NutriV2Colors(
    val isDark: Boolean,
    // Three-tier surface depth
    val canvas: Color,
    val cardSurface: Color,
    val cardSubtleSurface: Color,
    val hairlineBorder: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color,
    val heroSoftContainer: Color,
    // Brand & semantic macro colors (calibrated for Light & Dark WCAG AA contrast)
    val brandForest: Color,
    val brandForestSoft: Color,
    val proteinAccent: Color,
    val carbsAccent: Color,
    val fatAccent: Color,
    // Micronutrient category tints (scannable even at 0%)
    val vitaminsTintBg: Color,
    val vitaminsTintFg: Color,
    val mineralsTintBg: Color,
    val mineralsTintFg: Color,
    val traceTintBg: Color,
    val traceTintFg: Color,
    // Calm 0-state & status palette (red reserved strictly for genuine chronic deficits)
    val calmNeutral: Color,
    val calmNeutralBg: Color,
    val optimal: Color,
    val optimalBg: Color,
    val watch: Color,
    val watchBg: Color,
    val deficit: Color,
    val deficitBg: Color,
    // Sparkline & chart tokens
    val chartThresholdLine: Color,
    val chartAxisText: Color,
    val chartTrack: Color,
    // Commit 3: Floating glass nav, ring overflow, golden foil, micro-animations & toast tokens
    val glassNavSurface: Color,
    val glassNavRim: Color,
    val glassNavPill: Color,
    val glassNavPillBorder: Color,
    val ringOverflowStart: Color,
    val ringOverflowEnd: Color,
    val ringGlowTip: Color,
    val goldFoilStart: Color,
    val goldFoilMid: Color,
    val goldFoilEnd: Color,
    val goldFoilOnBg: Color,
    val flameBlueHot: Color,
    val flameWhiteHot: Color,
    val swipeEditBg: Color,
    val swipeDeleteBg: Color,
    val shimmerHighlight: Color,
    val foilSheen: Color,
    val toastSurface: Color,
    val toastText: Color,
    val toastSubtext: Color,
    val toastAccent: Color
) {
    fun categoryTintBg(category: NutrientCategory): Color = when (category) {
        NutrientCategory.VITAMINS -> vitaminsTintBg
        NutrientCategory.MINERALS_ELECTROLYTES -> mineralsTintBg
        NutrientCategory.TRACE_ELEMENTS -> traceTintBg
    }

    fun categoryTintFg(category: NutrientCategory): Color = when (category) {
        NutrientCategory.VITAMINS -> vitaminsTintFg
        NutrientCategory.MINERALS_ELECTROLYTES -> mineralsTintFg
        NutrientCategory.TRACE_ELEMENTS -> traceTintFg
    }
}

val NutriV2LightColors = NutriV2Colors(
    isDark = false,
    canvas = Color(0xFFF0F5F2),
    cardSurface = Color(0xFFFFFFFF),
    cardSubtleSurface = Color(0xFFE9F0EC),
    hairlineBorder = Color(0xFFCDE0D5),
    heroGradientStart = Color(0xFF0E6B4A),
    heroGradientEnd = Color(0xFF1D9468),
    heroSoftContainer = Color(0xFFE4F4EC),
    brandForest = Color(0xFF146C4B),
    brandForestSoft = Color(0xFFD8F2E6),
    proteinAccent = Color(0xFF0F766E), // Deep muted teal
    carbsAccent = Color(0xFFB4690E),   // Warm honey/amber
    fatAccent = Color(0xFFC2593F),     // Soft terracotta/coral
    vitaminsTintBg = Color(0xFFE4F5EC),
    vitaminsTintFg = Color(0xFF0F6544),
    mineralsTintBg = Color(0xFFE5F1F8),
    mineralsTintFg = Color(0xFF155B83),
    traceTintBg = Color(0xFFF3EBF7),
    traceTintFg = Color(0xFF6B3A82),
    calmNeutral = Color(0xFF51615A),
    calmNeutralBg = Color(0xFFE9EFEC),
    optimal = Color(0xFF15803D),
    optimalBg = Color(0xFFE3F5EA),
    watch = Color(0xFFB45309),
    watchBg = Color(0xFFFEF0DC),
    deficit = Color(0xFFC43232),
    deficitBg = Color(0xFFFDE9E9),
    chartThresholdLine = Color(0xFF3A5247),
    chartAxisText = Color(0xFF576961),
    chartTrack = Color(0xFFE4ECE7),
    glassNavSurface = Color(0xECFFFFFF),
    glassNavRim = Color(0xFFFFFFFF),
    glassNavPill = Color(0xFFD5EFE2),
    glassNavPillBorder = Color(0x4D146C4B),
    ringOverflowStart = Color(0xFFB45309),
    ringOverflowEnd = Color(0xFFC43232),
    ringGlowTip = Color(0xFF28B57D),
    goldFoilStart = Color(0xFFD99A1E),
    goldFoilMid = Color(0xFFF6D365),
    goldFoilEnd = Color(0xFFB8760B),
    goldFoilOnBg = Color(0xFF3A2200),
    flameBlueHot = Color(0xFF2563EB),
    flameWhiteHot = Color(0xFFF0F9FF),
    swipeEditBg = Color(0xFFD8F2E6),
    swipeDeleteBg = Color(0xFFFDE2E2),
    shimmerHighlight = Color(0xFFFFFFFF),
    foilSheen = Color(0x55FFFFFF),
    toastSurface = Color(0xFF16241E),
    toastText = Color(0xFFEFF6F2),
    toastSubtext = Color(0xFF9EB5AA),
    toastAccent = Color(0xFF6FE0B4)
)

val NutriV2DarkColors = NutriV2Colors(
    isDark = true,
    canvas = Color(0xFF0C120F),
    cardSurface = Color(0xFF151F1B),
    cardSubtleSurface = Color(0xFF1C2823),
    hairlineBorder = Color(0xFF26362F),
    heroGradientStart = Color(0xFF0B4E37),
    heroGradientEnd = Color(0xFF157351),
    heroSoftContainer = Color(0xFF112C22),
    brandForest = Color(0xFF63D4A6),
    brandForestSoft = Color(0xFF12372A),
    proteinAccent = Color(0xFF4FD1C5), // Calibrated muted teal
    carbsAccent = Color(0xFFF0B45A),   // Calibrated warm honey/amber
    fatAccent = Color(0xFFEA8B74),     // Calibrated soft terracotta/coral
    vitaminsTintBg = Color(0xFF133024),
    vitaminsTintFg = Color(0xFF7BE3B8),
    mineralsTintBg = Color(0xFF132A38),
    mineralsTintFg = Color(0xFF7DC6EE),
    traceTintBg = Color(0xFF291B31),
    traceTintFg = Color(0xFFD2A4E6),
    calmNeutral = Color(0xFFA0B3AA),
    calmNeutralBg = Color(0xFF1D2924),
    optimal = Color(0xFF5CD48D),
    optimalBg = Color(0xFF123020),
    watch = Color(0xFFF0B45A),
    watchBg = Color(0xFF332613),
    deficit = Color(0xFFF07B7B),
    deficitBg = Color(0xFF36191A),
    chartThresholdLine = Color(0xFF9CB4A9),
    chartAxisText = Color(0xFF91A69C),
    chartTrack = Color(0xFF212E28),
    glassNavSurface = Color(0xEA16221D),
    glassNavRim = Color(0x40A7E3C7),
    glassNavPill = Color(0xFF1F4234),
    glassNavPillBorder = Color(0x5963D4A6),
    ringOverflowStart = Color(0xFFE59A3E),
    ringOverflowEnd = Color(0xFFE86A5A),
    ringGlowTip = Color(0xFF7BE3B8),
    goldFoilStart = Color(0xFFC98C1A),
    goldFoilMid = Color(0xFFF3CC62),
    goldFoilEnd = Color(0xFFA66B0A),
    goldFoilOnBg = Color(0xFF261600),
    flameBlueHot = Color(0xFF60A5FA),
    flameWhiteHot = Color(0xFFE0F2FE),
    swipeEditBg = Color(0xFF143528),
    swipeDeleteBg = Color(0xFF3B1B1D),
    shimmerHighlight = Color(0xFF283A32),
    foilSheen = Color(0x38FFFFFF),
    toastSurface = Color(0xFF1F2D27),
    toastText = Color(0xFFEFF6F2),
    toastSubtext = Color(0xFF9EB5AA),
    toastAccent = Color(0xFF6FE0B4)
)

val LocalNutriV2Colors = staticCompositionLocalOf { NutriV2LightColors }

internal val V2LightColorScheme = lightColorScheme(
    primary = NutriV2LightColors.brandForest,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = NutriV2LightColors.heroSoftContainer,
    onPrimaryContainer = Color(0xFF073222),
    secondary = NutriV2LightColors.proteinAccent,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD5EFEA),
    onSecondaryContainer = Color(0xFF0A2E2B),
    tertiary = NutriV2LightColors.carbsAccent,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFCEBD2),
    onTertiaryContainer = Color(0xFF3C2002),
    background = NutriV2LightColors.canvas,
    onBackground = Color(0xFF111A16),
    surface = NutriV2LightColors.cardSurface,
    onSurface = Color(0xFF111A16),
    surfaceVariant = NutriV2LightColors.cardSubtleSurface,
    onSurfaceVariant = Color(0xFF475750),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7FAF8),
    surfaceContainer = Color(0xFFECF2EE),
    surfaceContainerHigh = Color(0xFFE3ECE6),
    surfaceContainerHighest = Color(0xFFD9E4DD),
    outline = Color(0xFF7B8E85),
    outlineVariant = NutriV2LightColors.hairlineBorder
)

internal val V2DarkColorScheme = darkColorScheme(
    primary = NutriV2DarkColors.brandForest,
    onPrimary = Color(0xFF042D1E),
    primaryContainer = NutriV2DarkColors.heroSoftContainer,
    onPrimaryContainer = Color(0xFFB3F2D6),
    secondary = NutriV2DarkColors.proteinAccent,
    onSecondary = Color(0xFF062C29),
    secondaryContainer = Color(0xFF133834),
    onSecondaryContainer = Color(0xFFB6ECE6),
    tertiary = NutriV2DarkColors.carbsAccent,
    onTertiary = Color(0xFF3D2404),
    tertiaryContainer = Color(0xFF3E2910),
    onTertiaryContainer = Color(0xFFFBE0B5),
    background = NutriV2DarkColors.canvas,
    onBackground = Color(0xFFE7F0EB),
    surface = NutriV2DarkColors.cardSurface,
    onSurface = Color(0xFFE7F0EB),
    surfaceVariant = NutriV2DarkColors.cardSubtleSurface,
    onSurfaceVariant = Color(0xFFA7B9B0),
    surfaceContainerLowest = Color(0xFF090E0C),
    surfaceContainerLow = Color(0xFF111916),
    surfaceContainer = NutriV2DarkColors.cardSurface,
    surfaceContainerHigh = NutriV2DarkColors.cardSubtleSurface,
    surfaceContainerHighest = Color(0xFF23322B),
    outline = Color(0xFF74887F),
    outlineVariant = NutriV2DarkColors.hairlineBorder
)

/**
 * Calibrated V2 typography with stronger contrast between hero metrics and crisp micro-labels.
 */
val NutriV2Typography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.75).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.25).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp
    )
)
