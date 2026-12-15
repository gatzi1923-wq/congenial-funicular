package com.nutrilearn.app

import com.nutrilearn.app.data.backup.BackupFoodItemDto
import com.nutrilearn.app.data.backup.BackupUserProfileDto
import com.nutrilearn.app.data.remote.supabase.RemoteFoodDto
import com.nutrilearn.app.data.remote.supabase.RemoteLearningProgressDto
import com.nutrilearn.app.data.remote.supabase.RemoteMealLogDto
import com.nutrilearn.app.data.remote.supabase.RemoteProfileDto
import com.nutrilearn.app.data.remote.supabase.SupabaseErrorFormatter
import com.nutrilearn.app.data.sync.CloudSyncEngine
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientProgress
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.UserProfile
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CloudSyncEngineTest {

    private val userId = "user-uuid-123"

    @Test
    fun planMealSync_mergesAdditionsEditsAndTombstonesAcrossTwoDevices() {
        val localOnly = MealLogEntry(
            id = 1L,
            epochDay = 20100L,
            loggedAtMillis = 1_000_000L,
            mealSlot = MealSlot.BREAKFAST,
            foodName = "Oats with Banana",
            gramsOrMl = 250.0,
            nutrients = NutrientProfile(kcal = 320.0)
        )
        val editedRemotelyLocalCopy = MealLogEntry(
            id = 2L,
            epochDay = 20100L,
            loggedAtMillis = 2_000_000L,
            mealSlot = MealSlot.LUNCH,
            foodName = "Salmon Bowl",
            gramsOrMl = 200.0,
            photoUri = "file:///local/salmon.jpg",
            nutrients = NutrientProfile(kcal = 450.0)
        )
        val deletedRemotelyLocalCopy = MealLogEntry(
            id = 3L,
            epochDay = 20100L,
            loggedAtMillis = 3_000_000L,
            mealSlot = MealSlot.SNACK,
            foodName = "Old Cookie",
            gramsOrMl = 40.0,
            nutrients = NutrientProfile(kcal = 190.0)
        )

        val remoteOnly = RemoteMealLogDto(
            userId = userId,
            clientKey = CloudSyncEngine.mealClientKey(20100L, 4_000_000L),
            epochDay = 20100L,
            loggedAtMillis = 4_000_000L,
            mealSlot = MealSlot.DINNER.name,
            foodName = "Lentil Soup",
            gramsOrMl = 350.0,
            nutrientsJson = NutrientProfile(kcal = 290.0),
            updatedAtMillis = 4_000_000L
        )
        val remoteEditedNewer = RemoteMealLogDto(
            userId = userId,
            clientKey = CloudSyncEngine.mealClientKey(20100L, 2_000_000L),
            epochDay = 20100L,
            loggedAtMillis = 2_000_000L,
            mealSlot = MealSlot.DINNER.name,
            foodName = "Salmon Bowl",
            gramsOrMl = 300.0,
            nutrientsJson = NutrientProfile(kcal = 675.0),
            updatedAtMillis = 5_000_000L
        )
        val remoteTombstone = RemoteMealLogDto(
            userId = userId,
            clientKey = CloudSyncEngine.mealClientKey(20100L, 3_000_000L),
            epochDay = 20100L,
            loggedAtMillis = 3_000_000L,
            mealSlot = MealSlot.SNACK.name,
            foodName = "Old Cookie",
            gramsOrMl = 40.0,
            nutrientsJson = NutrientProfile(kcal = 190.0),
            updatedAtMillis = 6_000_000L,
            deletedAtMillis = 6_000_000L
        )
        val remoteToDeleteLocally = RemoteMealLogDto(
            userId = userId,
            clientKey = CloudSyncEngine.mealClientKey(20100L, 5_000_000L),
            epochDay = 20100L,
            loggedAtMillis = 5_000_000L,
            mealSlot = MealSlot.SNACK.name,
            foodName = "Deleted Locally Apple",
            gramsOrMl = 150.0,
            nutrientsJson = NutrientProfile(kcal = 78.0),
            updatedAtMillis = 5_000_000L
        )

        val plan = CloudSyncEngine.planMealSync(
            userId = userId,
            localMeals = listOf(localOnly, editedRemotelyLocalCopy, deletedRemotelyLocalCopy),
            remoteMeals = listOf(remoteOnly, remoteEditedNewer, remoteTombstone, remoteToDeleteLocally),
            localEditTimestamps = emptyMap(),
            localDeleteTombstones = mapOf(
                CloudSyncEngine.mealClientKey(20100L, 5_000_000L) to 7_000_000L
            )
        )

        assertEquals(listOf("Lentil Soup"), plan.toInsertLocally.map { it.foodName })
        assertEquals(1, plan.toUpdateLocally.size)
        assertEquals(2L, plan.toUpdateLocally.first().id)
        assertEquals("file:///local/salmon.jpg", plan.toUpdateLocally.first().photoUri)
        assertEquals(300.0, plan.toUpdateLocally.first().gramsOrMl, 0.01)
        assertEquals(MealSlot.DINNER, plan.toUpdateLocally.first().mealSlot)
        assertEquals(listOf(3L), plan.toDeleteLocalIds)

        val pushedByKey = plan.toPushRemotely.associateBy { it.clientKey }
        assertTrue(CloudSyncEngine.mealClientKey(localOnly) in pushedByKey)
        assertNull(pushedByKey[CloudSyncEngine.mealClientKey(localOnly)]!!.deletedAtMillis)
        val deletedPush = pushedByKey[CloudSyncEngine.mealClientKey(20100L, 5_000_000L)]
        assertNotNull(deletedPush)
        assertEquals(7_000_000L, deletedPush!!.deletedAtMillis)
    }

    @Test
    fun planFoodAndProgressSync_excludesSeededFoodsAndUnionsMastery() {
        val seeded = FoodItem(
            id = 1L,
            name = "Rolled Oats",
            category = "Grains",
            source = FoodSource.SEEDED,
            nutrientsPer100 = NutrientProfile(kcal = 379.0)
        )
        val scannedLocal = FoodItem(
            id = 2L,
            name = "Bio Kokoswasser",
            category = "Scanned Products",
            barcode = "4008400999001",
            source = FoodSource.OPEN_FOOD_FACTS,
            nutrientsPer100 = NutrientProfile(kcal = 19.0)
        )
        val remoteCustom = RemoteFoodDto(
            userId = userId,
            foodKey = "custom:mom's chili",
            name = "Mom's Chili",
            category = "Custom Foods",
            source = FoodSource.CUSTOM.name,
            foodJson = BackupFoodItemDto(
                name = "Mom's Chili",
                category = "Custom Foods",
                source = FoodSource.CUSTOM,
                nutrientsPer100 = NutrientProfile(kcal = 140.0)
            ),
            updatedAtMillis = 1000L
        )

        val foodPlan = CloudSyncEngine.planFoodSync(
            userId = userId,
            localFoods = listOf(seeded, scannedLocal),
            remoteFoods = listOf(remoteCustom),
            nowMillis = 2000L
        )
        assertEquals(listOf("Mom's Chili"), foodPlan.toInsertLocally.map { it.name })
        assertEquals(listOf("barcode:4008400999001"), foodPlan.toPushRemotely.map { it.foodKey })

        val progressPlan = CloudSyncEngine.planLearningProgressSync(
            userId = userId,
            localProgress = mapOf(
                NutrientType.VITAMIN_D to NutrientProgress(NutrientType.VITAMIN_D, isMastered = true, lastReviewedAtMillis = 500L),
                NutrientType.IRON to NutrientProgress(NutrientType.IRON, isMastered = false, lastReviewedAtMillis = 100L)
            ),
            remoteProgress = listOf(
                RemoteLearningProgressDto(userId, NutrientType.IRON.name, isMastered = true, lastReviewedAtMillis = 900L),
                RemoteLearningProgressDto(userId, NutrientType.ZINC.name, isMastered = true, lastReviewedAtMillis = 800L)
            )
        )
        assertTrue(progressPlan.toUpsertLocally.any { it.type == NutrientType.IRON && it.isMastered })
        assertTrue(progressPlan.toUpsertLocally.any { it.type == NutrientType.ZINC && it.isMastered })
        assertTrue(progressPlan.toPushRemotely.any { it.nutrientType == NutrientType.VITAMIN_D.name && it.isMastered })
    }

    @Test
    fun planProfileSync_neverUploadsGeminiApiKeyAndPreservesLocalKeyOnPull() {
        val localProfile = UserProfile(
            name = "Matti",
            language = AppLanguage.GERMAN,
            geminiApiKey = "AIzaSecretLocalKey123",
            onboardingCompleted = true
        )
        val pushPlan = CloudSyncEngine.planProfileSync(
            userId = userId,
            localProfile = localProfile,
            localTargets = DailyTargets(kcal = 2500.0),
            localProfileUpdatedAtMillis = 1000L,
            remoteProfile = null,
            nowMillis = 1000L
        )
        assertNotNull(pushPlan.pushToRemote)
        val serialized = Json.encodeToString(pushPlan.pushToRemote)
        assertFalse("Gemini API key must never be serialized to Supabase", serialized.contains("AIzaSecretLocalKey123"))

        val remoteNewer = RemoteProfileDto(
            userId = userId,
            profileJson = BackupUserProfileDto(name = "Matti Updated", language = AppLanguage.ENGLISH),
            targetsJson = DailyTargets(kcal = 2700.0),
            updatedAtMillis = 5000L
        )
        val pullPlan = CloudSyncEngine.planProfileSync(
            userId = userId,
            localProfile = localProfile,
            localTargets = DailyTargets(kcal = 2500.0),
            localProfileUpdatedAtMillis = 1000L,
            remoteProfile = remoteNewer,
            nowMillis = 6000L
        )
        assertEquals("Matti Updated", pullPlan.applyRemoteProfile?.name)
        assertEquals("AIzaSecretLocalKey123", pullPlan.applyRemoteProfile?.geminiApiKey)
        assertEquals(2700.0, pullPlan.applyRemoteTargets?.kcal ?: 0.0, 0.01)

        // Fresh device completing onboarding (newer local timestamp, 0 meals) still pulls remote cloud profile
        val initialSignInPlan = CloudSyncEngine.planProfileSync(
            userId = userId,
            localProfile = localProfile.copy(name = "Fresh Device"),
            localTargets = DailyTargets(kcal = 2200.0),
            localProfileUpdatedAtMillis = 999_999L,
            remoteProfile = remoteNewer,
            nowMillis = 999_999L,
            preferRemoteOnInitialSync = true
        )
        assertEquals("Matti Updated", initialSignInPlan.applyRemoteProfile?.name)
        assertNull(initialSignInPlan.pushToRemote)

        // Expired refresh token error detection & friendly bilingual message
        val expiredErr = IllegalStateException("400: Invalid Refresh Token: refresh_token_not_found")
        assertTrue(SupabaseErrorFormatter.isInvalidRefreshTokenError(expiredErr))
        assertTrue(SupabaseErrorFormatter.format(expiredErr, AppLanguage.ENGLISH).contains("sign in again"))
        assertTrue(SupabaseErrorFormatter.format(expiredErr, AppLanguage.GERMAN).contains("erneut an"))
    }
}
