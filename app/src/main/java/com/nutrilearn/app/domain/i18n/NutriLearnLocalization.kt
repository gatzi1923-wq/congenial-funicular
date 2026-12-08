package com.nutrilearn.app.domain.i18n

import com.nutrilearn.app.domain.model.ActivityLevel
import com.nutrilearn.app.domain.model.AiSpeedMode
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.BiologicalSex
import com.nutrilearn.app.domain.model.DeficiencyRiskLevel
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientCategory
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.domain.model.NutrientStorageProfile
import com.nutrilearn.app.domain.model.NutrientTrendReport
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.NutritionGoal
import com.nutrilearn.app.domain.model.ThemeMode
import com.nutrilearn.app.domain.model.TrendWindow
import kotlin.math.roundToInt

fun AppLanguage.t(en: String, de: String): String =
    if (this == AppLanguage.GERMAN) de else en

fun NutrientType.localizedName(language: AppLanguage): String {
    if (language == AppLanguage.ENGLISH) return displayName
    return when (this) {
        NutrientType.VITAMIN_A -> "Vitamin A"
        NutrientType.VITAMIN_B1 -> "Vitamin B1 (Thiamin)"
        NutrientType.VITAMIN_B2 -> "Vitamin B2 (Riboflavin)"
        NutrientType.VITAMIN_B3 -> "Vitamin B3 (Niacin)"
        NutrientType.VITAMIN_B5 -> "Vitamin B5 (Pantothensäure)"
        NutrientType.VITAMIN_B6 -> "Vitamin B6 (Pyridoxin)"
        NutrientType.VITAMIN_B7 -> "Vitamin B7 (Biotin)"
        NutrientType.VITAMIN_B9 -> "Vitamin B9 (Folsäure)"
        NutrientType.VITAMIN_B12 -> "Vitamin B12 (Cobalamin)"
        NutrientType.VITAMIN_C -> "Vitamin C"
        NutrientType.VITAMIN_D -> "Vitamin D"
        NutrientType.VITAMIN_E -> "Vitamin E"
        NutrientType.VITAMIN_K -> "Vitamin K"
        NutrientType.CALCIUM -> "Kalzium"
        NutrientType.PHOSPHORUS -> "Phosphor"
        NutrientType.POTASSIUM -> "Kalium"
        NutrientType.SODIUM -> "Natrium"
        NutrientType.MAGNESIUM -> "Magnesium"
        NutrientType.IRON -> "Eisen"
        NutrientType.ZINC -> "Zink"
        NutrientType.IODINE -> "Jod"
        NutrientType.SELENIUM -> "Selen"
        NutrientType.COPPER -> "Kupfer"
        NutrientType.MANGANESE -> "Mangan"
    }
}

fun NutrientCategory.localizedLabel(language: AppLanguage): String =
    if (language == AppLanguage.ENGLISH) label else when (this) {
        NutrientCategory.VITAMINS -> "Vitamine"
        NutrientCategory.MINERALS_ELECTROLYTES -> "Mineralstoffe & Elektrolyte"
        NutrientCategory.TRACE_ELEMENTS -> "Spurenelemente"
    }

fun NutrientStatus.localizedLabel(language: AppLanguage): String =
    if (language == AppLanguage.ENGLISH) label else when (this) {
        NutrientStatus.LOW -> "Niedrig"
        NutrientStatus.OPTIMAL -> "Optimal"
        NutrientStatus.HIGH -> "Hoch"
    }

fun MealSlot.localizedLabel(language: AppLanguage): String =
    if (language == AppLanguage.ENGLISH) label else when (this) {
        MealSlot.BREAKFAST -> "Frühstück"
        MealSlot.LUNCH -> "Mittagessen"
        MealSlot.DINNER -> "Abendessen"
        MealSlot.SNACK -> "Snack"
    }

fun BiologicalSex.localizedLabel(language: AppLanguage): String =
    if (language == AppLanguage.ENGLISH) label else when (this) {
        BiologicalSex.MALE -> "Männlich"
        BiologicalSex.FEMALE -> "Weiblich"
    }

fun ActivityLevel.localizedLabel(language: AppLanguage): String =
    if (language == AppLanguage.ENGLISH) label else when (this) {
        ActivityLevel.SEDENTARY -> "Sitzend"
        ActivityLevel.LIGHT -> "Leicht (1–3×/Wo.)"
        ActivityLevel.MODERATE -> "Moderat (3–5×/Wo.)"
        ActivityLevel.ACTIVE -> "Aktiv (6–7×/Wo.)"
        ActivityLevel.ATHLETE -> "Sportler (2×/Tag)"
    }

fun NutritionGoal.localizedLabel(language: AppLanguage): String =
    if (language == AppLanguage.ENGLISH) label else when (this) {
        NutritionGoal.LOSE -> "Abnehmen (-400 kcal)"
        NutritionGoal.MAINTAIN -> "Gewicht halten"
        NutritionGoal.GAIN -> "Muskelaufbau (+300 kcal)"
    }

fun ThemeMode.localizedLabel(language: AppLanguage): String =
    if (language == AppLanguage.ENGLISH) label else when (this) {
        ThemeMode.SYSTEM -> "System"
        ThemeMode.LIGHT -> "Hell"
        ThemeMode.DARK -> "Dunkel"
    }

fun AiSpeedMode.localizedLabel(language: AppLanguage): String =
    if (language == AppLanguage.ENGLISH) label else when (this) {
        AiSpeedMode.BALANCED -> "Gemini 4 Hydrogen (Schnell)"
        AiSpeedMode.ULTRA_FAST -> "Gemini 3.5 Flash-Lite (Ultraschnell)"
    }

fun TrendWindow.localizedLabel(language: AppLanguage): String =
    if (language == AppLanguage.ENGLISH) label else when (this) {
        TrendWindow.DAYS_7 -> "7 Tage"
        TrendWindow.DAYS_14 -> "14 Tage"
        TrendWindow.DAYS_30 -> "30 Tage"
    }

fun DeficiencyRiskLevel.localizedLabel(language: AppLanguage): String =
    if (language == AppLanguage.ENGLISH) label else when (this) {
        DeficiencyRiskLevel.HIGH_RISK -> "Hohes Mangelrisiko"
        DeficiencyRiskLevel.PERSISTENT_DEFICIT -> "Anhaltendes Defizit"
        DeficiencyRiskLevel.WATCH -> "Beobachten"
        DeficiencyRiskLevel.HEALTHY -> "Gesunder Trend"
        DeficiencyRiskLevel.INSUFFICIENT_DATA -> "Basis wird gesammelt"
    }

fun NutrientStorageProfile.localizedLabel(language: AppLanguage): String =
    if (language == AppLanguage.ENGLISH) label else when (this) {
        NutrientStorageProfile.DAILY_WATER_SOLUBLE -> "Täglicher Bedarf (Wasserlöslich / Elektrolyt)"
        NutrientStorageProfile.MEDIUM_RESERVE -> "Mittlere Körperreserven"
        NutrientStorageProfile.LONG_TERM_STORED -> "Langzeitspeicher (Leber / Gewebe)"
    }

fun NutrientStorageProfile.localizedShortNote(language: AppLanguage): String =
    if (language == AppLanguage.ENGLISH) shortNote else when (this) {
        NutrientStorageProfile.DAILY_WATER_SOLUBLE ->
            "Begrenzte Speicherkapazität; Überschüsse werden schnell ausgeschieden, daher zählt eine konstante tägliche Zufuhr."
        NutrientStorageProfile.MEDIUM_RESERVE ->
            "Kurz- bis mittelfristige Reserven puffern einzelne Tage ab, aber 1–3 Wochen Defizit leeren die Speicher stetig."
        NutrientStorageProfile.LONG_TERM_STORED ->
            "Wöchentliche nährstoffreiche Mahlzeiten puffern Tagesschwankungen ab, aber mehrwöchige Defizite leeren still die Speicher."
    }

fun NutrientTrendReport.localizedSummaryReason(language: AppLanguage): String {
    if (language == AppLanguage.ENGLISH) return summaryReason
    val avg = adjustedAveragePercent.roundToInt()
    if (riskLevel == DeficiencyRiskLevel.INSUFFICIENT_DATA) {
        return "Erfasse mindestens 5 vollständige Tage, um chronische Defizite zuverlässig zu erkennen ($qualifiedDaysCount/5 bisher)."
    }
    val streakSuffix = if (currentLowStreak >= 3) " • $currentLowStreak Tage in Folge niedrig" else ""
    return when (riskLevel) {
        DeficiencyRiskLevel.HIGH_RISK ->
            "Durchschnitt $avg% Tagesbedarf — an $lowDaysCount von $qualifiedDaysCount erfassten Tagen niedrig$streakSuffix"
        DeficiencyRiskLevel.PERSISTENT_DEFICIT ->
            "Anhaltende Lücke ($avg% Ø) — an $lowDaysCount/$qualifiedDaysCount Tagen unter Ziel$streakSuffix"
        DeficiencyRiskLevel.WATCH ->
            "Grenzwertig ($avg% Ø) — an $lowDaysCount/$qualifiedDaysCount Tagen niedrig"
        DeficiencyRiskLevel.HEALTHY ->
            "Konstant ausreichend ($avg% Ø über $qualifiedDaysCount erfasste Tage)"
        DeficiencyRiskLevel.INSUFFICIENT_DATA -> ""
    }
}

fun NutrientTrendReport.localizedContextNote(language: AppLanguage): String? {
    if (language == AppLanguage.ENGLISH) return contextNote
    return when (type) {
        NutrientType.VITAMIN_D ->
            "Hinweis zum Ernährungsmuster: Sonnenlicht bildet Vitamin D in der Haut; nur ein 25(OH)D-Bluttest bestätigt den tatsächlichen Status."
        NutrientType.SODIUM ->
            "Erfassungshinweis: Koch- und Speisesalz wird oft nicht mitgetrackt; niedrige Werte bedeuten nur bei salzarmer Kost ein echtes Defizit."
        NutrientType.VITAMIN_B12 ->
            "Speicherhinweis: Leberspeicher für B12 reichen Monate bis Jahre, weshalb chronisch niedrige Zufuhr zu stiller Entleerung führt."
        else -> null
    }
}
