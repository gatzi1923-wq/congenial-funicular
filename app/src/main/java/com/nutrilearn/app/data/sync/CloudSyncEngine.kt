package com.nutrilearn.app.data.sync

import com.nutrilearn.app.data.backup.BackupFoodItemDto
import com.nutrilearn.app.data.backup.BackupUserProfileDto
import com.nutrilearn.app.data.remote.supabase.RemoteFoodDto
import com.nutrilearn.app.data.remote.supabase.RemoteLearningProgressDto
import com.nutrilearn.app.data.remote.supabase.RemoteMealLogDto
import com.nutrilearn.app.data.remote.supabase.RemoteProfileDto
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientProgress
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.UserProfile
import kotlin.math.abs
import kotlin.math.max

data class MealSyncPlan(
    val toInsertLocally: List<MealLogEntry> = emptyList(),
    val toUpdateLocally: List<MealLogEntry> = emptyList(),
    val toDeleteLocalIds: List<Long> = emptyList(),
    val toPushRemotely: List<RemoteMealLogDto> = emptyList()
)

data class FoodSyncPlan(
    val toInsertLocally: List<FoodItem> = emptyList(),
    val toPushRemotely: List<RemoteFoodDto> = emptyList()
)

data class ProgressSyncPlan(
    val toUpsertLocally: List<NutrientProgress> = emptyList(),
    val toPushRemotely: List<RemoteLearningProgressDto> = emptyList()
)

data class ProfileSyncPlan(
    val applyRemoteProfile: UserProfile? = null,
    val applyRemoteTargets: DailyTargets? = null,
    val remoteUpdatedAtMillis: Long? = null,
    val pushToRemote: RemoteProfileDto? = null
)

/**
 * Pure Kotlin deterministic multi-device merge engine (no Android/Room dependencies).
 * Designed so logging, editing, or deleting meals on Device A and Device B merge cleanly
 * without overwriting each other, while keeping Room at version = 1 (zero data loss).
 */
object CloudSyncEngine {

    fun mealClientKey(epochDay: Long, loggedAtMillis: Long): String = "${epochDay}_${loggedAtMillis}"

    fun mealClientKey(entry: MealLogEntry): String = mealClientKey(entry.epochDay, entry.loggedAtMillis)

    fun foodSyncKey(food: FoodItem): String {
        val barcode = food.barcode?.trim().orEmpty()
        if (barcode.isNotEmpty()) return "barcode:$barcode"
        return "${food.source.name.lowercase()}:${food.name.trim().lowercase()}"
    }

    fun planMealSync(
        userId: String,
        localMeals: List<MealLogEntry>,
        remoteMeals: List<RemoteMealLogDto>,
        localEditTimestamps: Map<String, Long>,
        localDeleteTombstones: Map<String, Long>
    ): MealSyncPlan {
        val localByKey = localMeals.associateBy { mealClientKey(it) }
        val remoteByKey = remoteMeals.associateBy { it.clientKey }
        val allKeys = (localByKey.keys + remoteByKey.keys + localDeleteTombstones.keys).toSet()

        val toInsertLocally = mutableListOf<MealLogEntry>()
        val toUpdateLocally = mutableListOf<MealLogEntry>()
        val toDeleteLocalIds = mutableListOf<Long>()
        val toPushRemotely = mutableListOf<RemoteMealLogDto>()

        for (key in allKeys) {
            val local = localByKey[key]
            val remote = remoteByKey[key]
            val localDeletedAt = localDeleteTombstones[key]
            val localUpdatedAt = local?.let { max(it.loggedAtMillis, localEditTimestamps[key] ?: 0L) } ?: 0L

            // 1. Remote tombstone wins if remote deletion is at least as recent as local edit
            if (remote?.deletedAtMillis != null) {
                val remoteDeleteTs = max(remote.updatedAtMillis, remote.deletedAtMillis)
                if (local != null && remoteDeleteTs >= localUpdatedAt) {
                    toDeleteLocalIds.add(local.id)
                    continue
                }
                if (local == null) {
                    continue
                }
                // Local meal was edited *after* remote delete -> resurrect on remote
                toPushRemotely.add(local.toRemoteDto(userId = userId, clientKey = key, updatedAtMillis = localUpdatedAt))
                continue
            }

            // 2. Local delete tombstone wins if local delete is at least as recent as remote row
            if (local == null && localDeletedAt != null) {
                if (remote != null && localDeletedAt >= remote.updatedAtMillis) {
                    toPushRemotely.add(
                        remote.copy(
                            updatedAtMillis = localDeletedAt,
                            deletedAtMillis = localDeletedAt
                        )
                    )
                }
                continue
            }

            // 3. Only exists locally -> push to cloud
            if (local != null && remote == null) {
                toPushRemotely.add(local.toRemoteDto(userId = userId, clientKey = key, updatedAtMillis = localUpdatedAt))
                continue
            }

            // 4. Only exists remotely -> insert into local DB
            if (local == null && remote != null) {
                toInsertLocally.add(remote.toDomainMeal())
                continue
            }

            // 5. Exists in both -> reconcile edits via updatedAtMillis
            if (local != null && remote != null) {
                if (remote.updatedAtMillis > localUpdatedAt && mealsDiffer(local, remote)) {
                    toUpdateLocally.add(
                        remote.toDomainMeal().copy(
                            id = local.id,
                            foodId = local.foodId,
                            photoUri = local.photoUri
                        )
                    )
                } else if (localUpdatedAt > remote.updatedAtMillis && mealsDiffer(local, remote)) {
                    toPushRemotely.add(local.toRemoteDto(userId = userId, clientKey = key, updatedAtMillis = localUpdatedAt))
                }
            }
        }

        return MealSyncPlan(
            toInsertLocally = toInsertLocally,
            toUpdateLocally = toUpdateLocally,
            toDeleteLocalIds = toDeleteLocalIds,
            toPushRemotely = toPushRemotely
        )
    }

    fun planFoodSync(
        userId: String,
        localFoods: List<FoodItem>,
        remoteFoods: List<RemoteFoodDto>,
        nowMillis: Long
    ): FoodSyncPlan {
        val syncableLocal = localFoods.filter { it.source != FoodSource.SEEDED }
        val localByKey = syncableLocal.associateBy { foodSyncKey(it) }
        val remoteByKey = remoteFoods.associateBy { it.foodKey }

        val toInsertLocally = mutableListOf<FoodItem>()
        val toPushRemotely = mutableListOf<RemoteFoodDto>()

        for ((key, local) in localByKey) {
            if (key !in remoteByKey) {
                toPushRemotely.add(
                    RemoteFoodDto(
                        userId = userId,
                        foodKey = key,
                        barcode = local.barcode,
                        name = local.name,
                        brand = local.brand,
                        category = local.category,
                        source = local.source.name,
                        foodJson = BackupFoodItemDto.from(local),
                        updatedAtMillis = nowMillis
                    )
                )
            }
        }

        for ((key, remote) in remoteByKey) {
            if (key !in localByKey) {
                toInsertLocally.add(remote.foodJson.toDomain())
            }
        }

        return FoodSyncPlan(
            toInsertLocally = toInsertLocally,
            toPushRemotely = toPushRemotely
        )
    }

    fun planLearningProgressSync(
        userId: String,
        localProgress: Map<NutrientType, NutrientProgress>,
        remoteProgress: List<RemoteLearningProgressDto>
    ): ProgressSyncPlan {
        val remoteByType = remoteProgress.mapNotNull { dto ->
            runCatching { NutrientType.valueOf(dto.nutrientType) }.getOrNull()?.let { it to dto }
        }.toMap()

        val allTypes = (localProgress.keys + remoteByType.keys).toSet()
        val toUpsertLocally = mutableListOf<NutrientProgress>()
        val toPushRemotely = mutableListOf<RemoteLearningProgressDto>()

        for (type in allTypes) {
            val local = localProgress[type]
            val remote = remoteByType[type]

            val mergedMastered = (local?.isMastered == true) || (remote?.isMastered == true)
            val mergedReviewedAt = max(local?.lastReviewedAtMillis ?: 0L, remote?.lastReviewedAtMillis ?: 0L)
            val mergedReviewedOrNull = mergedReviewedAt.takeIf { it > 0L }

            if (local == null || local.isMastered != mergedMastered || (local.lastReviewedAtMillis ?: 0L) != mergedReviewedAt) {
                toUpsertLocally.add(
                    NutrientProgress(
                        type = type,
                        isMastered = mergedMastered,
                        lastReviewedAtMillis = mergedReviewedOrNull
                    )
                )
            }
            if (remote == null || remote.isMastered != mergedMastered || remote.lastReviewedAtMillis != mergedReviewedAt) {
                toPushRemotely.add(
                    RemoteLearningProgressDto(
                        userId = userId,
                        nutrientType = type.name,
                        isMastered = mergedMastered,
                        lastReviewedAtMillis = mergedReviewedAt
                    )
                )
            }
        }

        return ProgressSyncPlan(
            toUpsertLocally = toUpsertLocally,
            toPushRemotely = toPushRemotely
        )
    }

    fun planProfileSync(
        userId: String,
        localProfile: UserProfile,
        localTargets: DailyTargets,
        localProfileUpdatedAtMillis: Long,
        remoteProfile: RemoteProfileDto?,
        nowMillis: Long,
        preferRemoteOnInitialSync: Boolean = false
    ): ProfileSyncPlan {
        if (remoteProfile == null) {
            val ts = if (localProfileUpdatedAtMillis > 0L) localProfileUpdatedAtMillis else nowMillis
            return ProfileSyncPlan(
                pushToRemote = RemoteProfileDto(
                    userId = userId,
                    profileJson = BackupUserProfileDto.from(localProfile),
                    targetsJson = localTargets,
                    updatedAtMillis = ts
                )
            )
        }

        val shouldPullRemote = preferRemoteOnInitialSync ||
            remoteProfile.updatedAtMillis > localProfileUpdatedAtMillis

        return if (shouldPullRemote) {
            // Preserve local Gemini API key strictly on device!
            val mergedProfile = remoteProfile.profileJson.toUserProfilePreservingKey(localProfile.geminiApiKey)
            ProfileSyncPlan(
                applyRemoteProfile = mergedProfile,
                applyRemoteTargets = remoteProfile.targetsJson,
                remoteUpdatedAtMillis = remoteProfile.updatedAtMillis
            )
        } else if (localProfileUpdatedAtMillis > remoteProfile.updatedAtMillis) {
            ProfileSyncPlan(
                pushToRemote = RemoteProfileDto(
                    userId = userId,
                    profileJson = BackupUserProfileDto.from(localProfile),
                    targetsJson = localTargets,
                    updatedAtMillis = localProfileUpdatedAtMillis
                )
            )
        } else {
            ProfileSyncPlan()
        }
    }

    private fun mealsDiffer(local: MealLogEntry, remote: RemoteMealLogDto): Boolean {
        if (local.foodName != remote.foodName) return true
        if (local.mealSlot.name != remote.mealSlot) return true
        if (abs(local.gramsOrMl - remote.gramsOrMl) > 0.05) return true
        if (local.unit != remote.unit) return true
        if (abs(local.nutrients.kcal - remote.nutrientsJson.kcal) > 0.2) return true
        return false
    }

    private fun MealLogEntry.toRemoteDto(
        userId: String,
        clientKey: String,
        updatedAtMillis: Long
    ): RemoteMealLogDto = RemoteMealLogDto(
        userId = userId,
        clientKey = clientKey,
        epochDay = epochDay,
        loggedAtMillis = loggedAtMillis,
        mealSlot = mealSlot.name,
        foodName = foodName,
        gramsOrMl = gramsOrMl,
        unit = unit,
        mixSummary = mixSummary,
        nutrientsJson = nutrients,
        updatedAtMillis = updatedAtMillis,
        deletedAtMillis = null
    )

    private fun RemoteMealLogDto.toDomainMeal(): MealLogEntry = MealLogEntry(
        id = 0L,
        epochDay = epochDay,
        loggedAtMillis = loggedAtMillis,
        mealSlot = runCatching { MealSlot.valueOf(mealSlot) }.getOrDefault(MealSlot.SNACK),
        foodName = foodName,
        foodId = null,
        gramsOrMl = gramsOrMl,
        unit = unit,
        mixSummary = mixSummary,
        photoUri = null,
        nutrients = nutrientsJson
    )
}
