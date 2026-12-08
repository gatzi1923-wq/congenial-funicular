package com.nutrilearn.app.ui.widget

import android.content.Context
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.material3.ColorProviders
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.nutrilearn.app.domain.i18n.t
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.ui.theme.AmberOnTertiary
import com.nutrilearn.app.ui.theme.AmberOnTertiaryContainer
import com.nutrilearn.app.ui.theme.AmberTertiary
import com.nutrilearn.app.ui.theme.AmberTertiaryContainer
import com.nutrilearn.app.ui.theme.DarkBackground
import com.nutrilearn.app.ui.theme.DarkOnPrimary
import com.nutrilearn.app.ui.theme.DarkOnPrimaryContainer
import com.nutrilearn.app.ui.theme.DarkOnSecondary
import com.nutrilearn.app.ui.theme.DarkOnSecondaryContainer
import com.nutrilearn.app.ui.theme.DarkOnSurface
import com.nutrilearn.app.ui.theme.DarkOnSurfaceVariant
import com.nutrilearn.app.ui.theme.DarkOnTertiary
import com.nutrilearn.app.ui.theme.DarkOnTertiaryContainer
import com.nutrilearn.app.ui.theme.DarkOutline
import com.nutrilearn.app.ui.theme.DarkPrimary
import com.nutrilearn.app.ui.theme.DarkPrimaryContainer
import com.nutrilearn.app.ui.theme.DarkSecondary
import com.nutrilearn.app.ui.theme.DarkSecondaryContainer
import com.nutrilearn.app.ui.theme.DarkSurface
import com.nutrilearn.app.ui.theme.DarkSurfaceVariant
import com.nutrilearn.app.ui.theme.DarkTertiary
import com.nutrilearn.app.ui.theme.DarkTertiaryContainer
import com.nutrilearn.app.ui.theme.EmeraldOnPrimary
import com.nutrilearn.app.ui.theme.EmeraldOnPrimaryContainer
import com.nutrilearn.app.ui.theme.EmeraldPrimary
import com.nutrilearn.app.ui.theme.EmeraldPrimaryContainer
import com.nutrilearn.app.ui.theme.LightBackground
import com.nutrilearn.app.ui.theme.LightOnSurface
import com.nutrilearn.app.ui.theme.LightOnSurfaceVariant
import com.nutrilearn.app.ui.theme.LightOutline
import com.nutrilearn.app.ui.theme.LightSurface
import com.nutrilearn.app.ui.theme.LightSurfaceVariant
import com.nutrilearn.app.ui.theme.TealOnSecondary
import com.nutrilearn.app.ui.theme.TealOnSecondaryContainer
import com.nutrilearn.app.ui.theme.TealSecondary
import com.nutrilearn.app.ui.theme.TealSecondaryContainer
import java.text.NumberFormat
import java.util.Locale

private val WidgetLightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = EmeraldOnPrimaryContainer,
    secondary = TealSecondary,
    onSecondary = TealOnSecondary,
    secondaryContainer = TealSecondaryContainer,
    onSecondaryContainer = TealOnSecondaryContainer,
    tertiary = AmberTertiary,
    onTertiary = AmberOnTertiary,
    tertiaryContainer = AmberTertiaryContainer,
    onTertiaryContainer = AmberOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline
)

private val WidgetDarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline
)

private val NutriLearnWidgetFallbackColors = ColorProviders(
    light = WidgetLightColors,
    dark = WidgetDarkColors
)

object WidgetSemanticColors {
    val protein = ColorProvider(day = Color(0xFF2563EB), night = Color(0xFF60A5FA))
    val carbs = ColorProvider(day = Color(0xFFD97706), night = Color(0xFFFBBF24))
    val fat = ColorProvider(day = Color(0xFF9333EA), night = Color(0xFFC084FC))

    val statusLow = ColorProvider(day = Color(0xFFD97706), night = Color(0xFFFBBF24))
    val statusLowBg = ColorProvider(day = Color(0xFFFEF3C7), night = Color(0xFF452B08))

    val statusOptimal = ColorProvider(day = Color(0xFF16A34A), night = Color(0xFF4ADE80))
    val statusOptimalBg = ColorProvider(day = Color(0xFFDCFCE7), night = Color(0xFF113922))

    val statusHigh = ColorProvider(day = Color(0xFFDC2626), night = Color(0xFFF87171))
    val statusHighBg = ColorProvider(day = Color(0xFFFEE2E2), night = Color(0xFF4C1D1D))

    val trackBg = ColorProvider(day = Color(0xFFD5E2DC), night = Color(0xFF2B3A34))

    fun forStatus(status: NutrientStatus) = when (status) {
        NutrientStatus.LOW -> statusLow
        NutrientStatus.OPTIMAL -> statusOptimal
        NutrientStatus.HIGH -> statusHigh
    }

    fun bgForStatus(status: NutrientStatus) = when (status) {
        NutrientStatus.LOW -> statusLowBg
        NutrientStatus.OPTIMAL -> statusOptimalBg
        NutrientStatus.HIGH -> statusHighBg
    }
}

@Composable
fun NutriLearnWidgetTheme(content: @Composable () -> Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        GlanceTheme(content = content)
    } else {
        GlanceTheme(colors = NutriLearnWidgetFallbackColors, content = content)
    }
}

@Composable
fun WidgetCardContainer(
    context: Context,
    route: String = WidgetIntents.ROUTE_TODAY,
    contentPadding: Dp = 16.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .background(GlanceTheme.colors.widgetBackground)
            .clickable(actionStartActivity(WidgetIntents.createLaunchIntent(context, route)))
            .padding(contentPadding)
    ) {
        content()
    }
}

@Composable
fun WidgetFallbackCard(context: Context) {
    WidgetCardContainer(context = context, route = WidgetIntents.ROUTE_TODAY) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "NutriLearn",
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(GlanceModifier.height(4.dp))
            Text(
                text = "Tap to open",
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 14.sp
                )
            )
        }
    }
}

@Composable
fun WidgetBigActionTile(
    context: Context,
    @DrawableRes iconRes: Int,
    label: String,
    route: String,
    modifier: GlanceModifier = GlanceModifier,
    emphasize: Boolean = false
) {
    val bgColor = if (emphasize) {
        GlanceTheme.colors.primaryContainer
    } else {
        GlanceTheme.colors.secondaryContainer
    }
    val fgColor = if (emphasize) {
        GlanceTheme.colors.onPrimaryContainer
    } else {
        GlanceTheme.colors.onSecondaryContainer
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .cornerRadius(18.dp)
            .background(bgColor)
            .clickable(actionStartActivity(WidgetIntents.createLaunchIntent(context, route)))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            provider = ImageProvider(iconRes),
            contentDescription = label,
            modifier = GlanceModifier.size(26.dp),
            colorFilter = ColorFilter.tint(fgColor)
        )
        Spacer(GlanceModifier.height(4.dp))
        Text(
            text = label,
            style = TextStyle(
                color = fgColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
    }
}

fun formatWholeNumber(value: Int): String {
    return NumberFormat.getIntegerInstance(Locale.US).format(value)
}

fun formatRemainingKcalLabel(
    remainingKcal: Int,
    language: AppLanguage = AppLanguage.ENGLISH
): String {
    return if (remainingKcal >= 0) {
        "${formatWholeNumber(remainingKcal)} ${language.t("left", "übrig")}"
    } else {
        "+${formatWholeNumber(-remainingKcal)} ${language.t("over", "drüber")}"
    }
}
