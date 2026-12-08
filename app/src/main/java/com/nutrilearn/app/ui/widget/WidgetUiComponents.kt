package com.nutrilearn.app.ui.widget

import android.content.Context
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.material3.ColorProviders
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.nutrilearn.app.domain.model.MicronutrientIntake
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
import java.util.Locale
import kotlin.math.roundToInt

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
    val statusOptimal = ColorProvider(day = Color(0xFF16A34A), night = Color(0xFF4ADE80))
    val statusHigh = ColorProvider(day = Color(0xFFDC2626), night = Color(0xFFF87171))

    val shieldBg = ColorProvider(day = Color(0xFFFEE2E2), night = Color(0xFF4C1D1D))
    val shieldText = ColorProvider(day = Color(0xFFB91C1C), night = Color(0xFFFCA5A5))

    val trackBg = ColorProvider(day = Color(0xFFDDE7E2), night = Color(0xFF293832))

    fun forStatus(status: NutrientStatus) = when (status) {
        NutrientStatus.LOW -> statusLow
        NutrientStatus.OPTIMAL -> statusOptimal
        NutrientStatus.HIGH -> statusHigh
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
    content: @Composable () -> Unit
) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(20.dp)
            .background(GlanceTheme.colors.widgetBackground)
            .clickable(actionStartActivity(WidgetIntents.createLaunchIntent(context, route)))
            .padding(12.dp)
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
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(GlanceModifier.height(4.dp))
            Text(
                text = "Tap to load today's nutrition",
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 12.sp
                )
            )
        }
    }
}

@Composable
fun WidgetMacroBarRow(
    label: String,
    consumedG: Int,
    targetG: Int,
    progress: Float,
    barColor: androidx.glance.unit.ColorProvider
) {
    Column(modifier = GlanceModifier.fillMaxWidth()) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            )
            Spacer(GlanceModifier.defaultWeight())
            Text(
                text = "${consumedG}/${targetG}g",
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Spacer(GlanceModifier.height(2.dp))
        LinearProgressIndicator(
            progress = progress.coerceIn(0f, 1f),
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(5.dp)
                .cornerRadius(3.dp),
            color = barColor,
            backgroundColor = WidgetSemanticColors.trackBg
        )
    }
}

@Composable
fun WidgetQuickActionButton(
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

    Row(
        modifier = modifier
            .cornerRadius(12.dp)
            .background(bgColor)
            .clickable(actionStartActivity(WidgetIntents.createLaunchIntent(context, route)))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            provider = ImageProvider(iconRes),
            contentDescription = label,
            modifier = GlanceModifier.size(14.dp),
            colorFilter = ColorFilter.tint(fgColor)
        )
        Spacer(GlanceModifier.width(4.dp))
        Text(
            text = label,
            style = TextStyle(
                color = fgColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
    }
}

fun formatWidgetAmount(intake: MicronutrientIntake): String {
    val value = intake.consumed
    val formatted = when {
        value >= 100.0 -> value.roundToInt().toString()
        value >= 10.0 -> String.format(Locale.US, "%.1f", value)
        else -> String.format(Locale.US, "%.1f", value)
    }
    val targetFormatted = if (intake.targetRda % 1.0 == 0.0) {
        intake.targetRda.roundToInt().toString()
    } else {
        String.format(Locale.US, "%.1f", intake.targetRda)
    }
    return "$formatted/$targetFormatted ${intake.type.unit.symbol}"
}

fun formatRemainingKcalLabel(remainingKcal: Int): String {
    return if (remainingKcal >= 0) {
        "$remainingKcal left"
    } else {
        "+${-remainingKcal} over"
    }
}
