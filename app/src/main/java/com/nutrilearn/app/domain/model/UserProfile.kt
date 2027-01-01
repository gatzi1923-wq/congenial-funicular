package com.nutrilearn.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class BiologicalSex(val label: String) {
    MALE("Male"),
    FEMALE("Female")
}

@Serializable
enum class ActivityLevel(val label: String, val multiplier: Double) {
    SEDENTARY("Sedentary", 1.2),
    LIGHT("Light (1–3x/wk)", 1.375),
    MODERATE("Moderate (3–5x/wk)", 1.55),
    ACTIVE("Active (6–7x/wk)", 1.725),
    ATHLETE("Athlete (2x/day)", 1.9)
}

@Serializable
enum class NutritionGoal(val label: String, val calorieDelta: Double) {
    LOSE("Fat Loss (-400 kcal)", -400.0),
    MAINTAIN("Maintain Weight", 0.0),
    GAIN("Lean Gain (+300 kcal)", 300.0)
}

@Serializable
enum class AppLanguage(val nativeLabel: String, val code: String) {
    ENGLISH("English", "en"),
    GERMAN("Deutsch", "de")
}

@Serializable
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

@Serializable
enum class AiSpeedMode(
    val label: String,
    val modelId: String,
    val thinkingLevel: String
) {
    BALANCED(
        label = "Gemini 4 Hydrogen (Fast)",
        modelId = "gemini-4-hydrogen",
        thinkingLevel = "low"
    ),
    ULTRA_FAST(
        label = "Gemini 3.5 Flash-Lite (Ultra-Fast)",
        modelId = "gemini-3.5-flash-lite",
        thinkingLevel = "minimal"
    )
}

data class UserProfile(
    val name: String = "Explorer",
    val age: Int = 26,
    val biologicalSex: BiologicalSex = BiologicalSex.MALE,
    val weightKg: Double = 75.0,
    val heightCm: Double = 178.0,
    val activityLevel: ActivityLevel = ActivityLevel.MODERATE,
    val goal: NutritionGoal = NutritionGoal.MAINTAIN,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = true,
    val forceDemoVision: Boolean = false,
    val geminiApiKey: String = "",
    val aiSpeedMode: AiSpeedMode = AiSpeedMode.BALANCED,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val addActiveBurnToTarget: Boolean = false,
    val showHealthCardOnToday: Boolean = true,
    val showDailyFoodFactPopup: Boolean = true,
    val lastSeenFoodFactEpochDay: Long? = null,
    val experimentalUiV2: Boolean = true,
    val shakeForAiVision: Boolean = true,
    val laborWunderUnlocked: Boolean = false,
    val lastExactKcalConfettiEpochDay: Long? = null,
    val eveningNudgeEnabled: Boolean = false,
    val onboardingCompleted: Boolean = false
)

@Serializable
data class DailyTargets(
    val kcal: Double = 2400.0,
    val proteinG: Double = 150.0,
    val carbsG: Double = 270.0,
    val fatG: Double = 75.0,
    val fiberG: Double = 32.0,
    val micronutrientRdas: Map<NutrientType, Double> = NutrientType.entries.associateWith { it.defaultMaleRda }
) {
    fun rdaFor(type: NutrientType): Double =
        micronutrientRdas[type] ?: type.defaultMaleRda
}
