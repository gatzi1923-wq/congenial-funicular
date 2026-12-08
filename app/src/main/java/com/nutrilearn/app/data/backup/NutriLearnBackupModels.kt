package com.nutrilearn.app.data.backup

import com.nutrilearn.app.domain.model.ActivityLevel
import com.nutrilearn.app.domain.model.AiSpeedMode
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.BiologicalSex
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientProgress
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.NutritionGoal
import com.nutrilearn.app.domain.model.ThemeMode
import com.nutrilearn.app.domain.model.UserProfile
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupUserProfileDto(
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
    val aiSpeedMode: AiSpeedMode = AiSpeedMode.BALANCED,
    val language: AppLanguage = AppLanguage.ENGLISH
) {
    fun toUserProfilePreservingKey(existingApiKey: String): UserProfile = UserProfile(
        name = name,
        age = age,
        biologicalSex = biologicalSex,
        weightKg = weightKg,
        heightCm = heightCm,
        activityLevel = activityLevel,
        goal = goal,
        themeMode = themeMode,
        useDynamicColor = useDynamicColor,
        forceDemoVision = forceDemoVision,
        geminiApiKey = existingApiKey,
        aiSpeedMode = aiSpeedMode,
        language = language,
        onboardingCompleted = true
    )

    companion object {
        fun from(profile: UserProfile): BackupUserProfileDto = BackupUserProfileDto(
            name = profile.name,
            age = profile.age,
            biologicalSex = profile.biologicalSex,
            weightKg = profile.weightKg,
            heightCm = profile.heightCm,
            activityLevel = profile.activityLevel,
            goal = profile.goal,
            themeMode = profile.themeMode,
            useDynamicColor = profile.useDynamicColor,
            forceDemoVision = profile.forceDemoVision,
            aiSpeedMode = profile.aiSpeedMode,
            language = profile.language
        )
    }
}

@Serializable
data class BackupFoodItemDto(
    val name: String,
    val brand: String? = null,
    val category: String = "Custom Foods",
    val per100Unit: String = "g",
    val defaultServingLabel: String = "100 g",
    val defaultServingGrams: Double = 100.0,
    val barcode: String? = null,
    val source: FoodSource = FoodSource.CUSTOM,
    val nutrientsPer100: NutrientProfile
) {
    fun toDomain(): FoodItem = FoodItem(
        id = 0L,
        name = name,
        brand = brand,
        category = category,
        per100Unit = per100Unit,
        defaultServingLabel = defaultServingLabel,
        defaultServingGrams = defaultServingGrams,
        barcode = barcode,
        source = source,
        nutrientsPer100 = nutrientsPer100
    )

    companion object {
        fun from(item: FoodItem): BackupFoodItemDto = BackupFoodItemDto(
            name = item.name,
            brand = item.brand,
            category = item.category,
            per100Unit = item.per100Unit,
            defaultServingLabel = item.defaultServingLabel,
            defaultServingGrams = item.defaultServingGrams,
            barcode = item.barcode,
            source = item.source,
            nutrientsPer100 = item.nutrientsPer100
        )
    }
}

@Serializable
data class BackupMealLogDto(
    val epochDay: Long,
    val loggedAtMillis: Long,
    val mealSlot: MealSlot,
    val foodName: String,
    val gramsOrMl: Double,
    val unit: String = "g",
    val mixSummary: String? = null,
    val nutrients: NutrientProfile
) {
    fun toDomain(): MealLogEntry = MealLogEntry(
        id = 0L,
        epochDay = epochDay,
        loggedAtMillis = loggedAtMillis,
        mealSlot = mealSlot,
        foodName = foodName,
        foodId = null,
        gramsOrMl = gramsOrMl,
        unit = unit,
        mixSummary = mixSummary,
        photoUri = null,
        nutrients = nutrients
    )

    fun dedupeKey(): String = "$epochDay|$loggedAtMillis|${foodName.lowercase()}|${gramsOrMl.toLong()}"

    companion object {
        fun from(entry: MealLogEntry): BackupMealLogDto = BackupMealLogDto(
            epochDay = entry.epochDay,
            loggedAtMillis = entry.loggedAtMillis,
            mealSlot = entry.mealSlot,
            foodName = entry.foodName,
            gramsOrMl = entry.gramsOrMl,
            unit = entry.unit,
            mixSummary = entry.mixSummary,
            nutrients = entry.nutrients
        )
    }
}

@Serializable
data class BackupScannedProductDto(
    val barcode: String,
    val name: String,
    val brand: String? = null,
    val servingLabel: String = "100 g",
    val servingGrams: Double = 100.0,
    val per100Unit: String = "g",
    val source: FoodSource = FoodSource.OPEN_FOOD_FACTS,
    val nutrientsPer100: NutrientProfile,
    val cachedAtMillis: Long = System.currentTimeMillis()
)

@Serializable
data class BackupNutrientProgressDto(
    val nutrientType: NutrientType,
    val isMastered: Boolean = false,
    val lastReviewedAtMillis: Long? = null
) {
    fun toDomain(): NutrientProgress = NutrientProgress(
        type = nutrientType,
        isMastered = isMastered,
        lastReviewedAtMillis = lastReviewedAtMillis
    )
}

@Serializable
data class NutriLearnBackupPayload(
    val app: String = "NutriLearn",
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val profile: BackupUserProfileDto = BackupUserProfileDto(),
    val dailyTargets: DailyTargets = DailyTargets(),
    val mealLogs: List<BackupMealLogDto> = emptyList(),
    val customFoods: List<BackupFoodItemDto> = emptyList(),
    val scannedProducts: List<BackupScannedProductDto> = emptyList(),
    val learningProgress: List<BackupNutrientProgressDto> = emptyList()
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

data class BackupImportSummary(
    val mealsRestored: Int,
    val mealsSkippedDuplicates: Int,
    val customFoodsRestored: Int,
    val scannedProductsRestored: Int,
    val masteredNutrientsCount: Int
)

object BackupSerializer {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
    }

    fun encode(payload: NutriLearnBackupPayload): String = json.encodeToString(payload)

    fun decode(rawJson: String): NutriLearnBackupPayload {
        val cleaned = rawJson.trim()
        require(cleaned.isNotEmpty()) { "Backup file is empty" }
        val payload = json.decodeFromString<NutriLearnBackupPayload>(cleaned)
        require(payload.app == "NutriLearn") { "File is not a valid NutriLearn backup" }
        require(payload.schemaVersion >= 1) { "Unsupported backup schema version: ${payload.schemaVersion}" }
        return payload
    }
}
