package com.nutrilearn.app

import com.nutrilearn.app.data.backup.BackupFoodItemDto
import com.nutrilearn.app.data.backup.BackupMealLogDto
import com.nutrilearn.app.data.backup.BackupNutrientProgressDto
import com.nutrilearn.app.data.backup.BackupScannedProductDto
import com.nutrilearn.app.data.backup.BackupSerializer
import com.nutrilearn.app.data.backup.BackupUserProfileDto
import com.nutrilearn.app.data.backup.NutriLearnBackupPayload
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupSerializerTest {

    @Test
    fun `round-trips complete backup payload and excludes sensitive Gemini API key`() {
        val originalProfile = UserProfile(
            name = "Matti",
            age = 24,
            weightKg = 78.0,
            heightCm = 182.0,
            geminiApiKey = "AIzaSuperSecretKey12345",
            language = AppLanguage.GERMAN,
            onboardingCompleted = true
        )

        val payload = NutriLearnBackupPayload(
            exportedAtMillis = 1796740000000L,
            profile = BackupUserProfileDto.from(originalProfile),
            dailyTargets = DailyTargets(kcal = 2500.0, proteinG = 160.0),
            mealLogs = listOf(
                BackupMealLogDto(
                    epochDay = 20025L,
                    loggedAtMillis = 1796740001000L,
                    mealSlot = MealSlot.DINNER,
                    foodName = "Atlantic Salmon (Baked)",
                    gramsOrMl = 160.0,
                    unit = "g",
                    nutrients = NutrientProfile(
                        kcal = 330.0,
                        proteinG = 35.0,
                        micronutrients = mapOf(NutrientType.VITAMIN_D to 21.0, NutrientType.SELENIUM to 66.0)
                    )
                )
            ),
            customFoods = listOf(
                BackupFoodItemDto(
                    name = "Homemade Protein Quark",
                    category = "Custom Foods",
                    source = FoodSource.CUSTOM,
                    nutrientsPer100 = NutrientProfile(kcal = 110.0, proteinG = 16.0)
                )
            ),
            scannedProducts = listOf(
                BackupScannedProductDto(
                    barcode = "4008400404127",
                    name = "Bio Hafermilch",
                    nutrientsPer100 = NutrientProfile(
                        kcal = 46.0,
                        micronutrients = mapOf(NutrientType.CALCIUM to 120.0)
                    )
                )
            ),
            learningProgress = listOf(
                BackupNutrientProgressDto(NutrientType.VITAMIN_D, isMastered = true, lastReviewedAtMillis = 1796740000000L)
            )
        )

        val encoded = BackupSerializer.encode(payload)
        assertFalse("Exported JSON must never leak the Gemini API key", encoded.contains("AIzaSuperSecretKey12345"))

        val decoded = BackupSerializer.decode(encoded)
        assertEquals("NutriLearn", decoded.app)
        assertEquals(AppLanguage.GERMAN, decoded.profile.language)
        assertEquals(2500.0, decoded.dailyTargets.kcal, 0.01)
        assertEquals(1, decoded.mealLogs.size)
        assertEquals(21.0, decoded.mealLogs.first().nutrients.amountOf(NutrientType.VITAMIN_D), 0.01)
        assertEquals(1, decoded.customFoods.size)
        assertEquals(1, decoded.scannedProducts.size)
        assertEquals(1, decoded.learningProgress.size)

        // Restoring preserves the existing API key on device
        val restoredProfile = decoded.profile.toUserProfilePreservingKey("AIzaExistingDeviceKey")
        assertEquals("AIzaExistingDeviceKey", restoredProfile.geminiApiKey)
        assertTrue(restoredProfile.onboardingCompleted)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects non-NutriLearn JSON payloads`() {
        BackupSerializer.decode("""{"app":"OtherApp","schemaVersion":1}""")
    }

    @Test
    fun `meal dedupe key is stable across re-imports`() {
        val meal = BackupMealLogDto(
            epochDay = 20025L,
            loggedAtMillis = 123456789L,
            mealSlot = MealSlot.LUNCH,
            foodName = "Spinach (Raw)",
            gramsOrMl = 100.0,
            nutrients = NutrientProfile(kcal = 23.0)
        )
        assertEquals(meal.dedupeKey(), meal.copy(foodName = "spinach (raw)").dedupeKey())
    }
}
