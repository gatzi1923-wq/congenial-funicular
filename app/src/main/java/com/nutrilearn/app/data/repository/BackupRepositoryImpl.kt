package com.nutrilearn.app.data.repository

import com.nutrilearn.app.data.backup.BackupFoodItemDto
import com.nutrilearn.app.data.backup.BackupImportSummary
import com.nutrilearn.app.data.backup.BackupMealLogDto
import com.nutrilearn.app.data.backup.BackupNutrientProgressDto
import com.nutrilearn.app.data.backup.BackupScannedProductDto
import com.nutrilearn.app.data.backup.BackupSerializer
import com.nutrilearn.app.data.backup.BackupUserProfileDto
import com.nutrilearn.app.data.backup.NutriLearnBackupPayload
import com.nutrilearn.app.data.local.dao.DailyTargetDao
import com.nutrilearn.app.data.local.dao.FoodDao
import com.nutrilearn.app.data.local.dao.LearningProgressDao
import com.nutrilearn.app.data.local.dao.MealLogDao
import com.nutrilearn.app.data.local.dao.ScannedProductDao
import com.nutrilearn.app.data.local.entity.DailyTargetEntity
import com.nutrilearn.app.data.local.entity.FoodItemEntity
import com.nutrilearn.app.data.local.entity.MealLogEntity
import com.nutrilearn.app.data.local.entity.NutrientProgressEntity
import com.nutrilearn.app.data.local.entity.ScannedProductEntity
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.repository.BackupRepository
import com.nutrilearn.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class BackupRepositoryImpl(
    private val mealLogDao: MealLogDao,
    private val foodDao: FoodDao,
    private val scannedProductDao: ScannedProductDao,
    private val dailyTargetDao: DailyTargetDao,
    private val learningProgressDao: LearningProgressDao,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val onRestored: suspend () -> Unit = {}
) : BackupRepository {

    override suspend fun exportBackupJson(): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val profile = userPreferencesRepository.observeUserProfile().first()
            val targets = dailyTargetDao.observe().first()?.targets ?: DailyTargets()
            val meals = mealLogDao.getAllSnapshot().map { BackupMealLogDto.from(it.toDomain()) }
            val customFoods = foodDao.getAllSnapshot()
                .filter { it.source != FoodSource.SEEDED }
                .map { BackupFoodItemDto.from(it.toDomain()) }
            val scanned = scannedProductDao.getAllSnapshot().map {
                BackupScannedProductDto(
                    barcode = it.barcode,
                    name = it.name,
                    brand = it.brand,
                    servingLabel = it.servingLabel,
                    servingGrams = it.servingGrams,
                    per100Unit = it.per100Unit,
                    source = it.source,
                    nutrientsPer100 = it.nutrientsPer100,
                    cachedAtMillis = it.cachedAtMillis
                )
            }
            val progress = learningProgressDao.getAllSnapshot().map {
                BackupNutrientProgressDto(
                    nutrientType = it.nutrientType,
                    isMastered = it.isMastered,
                    lastReviewedAtMillis = it.lastReviewedAtMillis
                )
            }

            val payload = NutriLearnBackupPayload(
                exportedAtMillis = System.currentTimeMillis(),
                profile = BackupUserProfileDto.from(profile),
                dailyTargets = targets,
                mealLogs = meals,
                customFoods = customFoods,
                scannedProducts = scanned,
                learningProgress = progress
            )
            BackupSerializer.encode(payload)
        }
    }

    override suspend fun importBackupJson(rawJson: String): Result<BackupImportSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = BackupSerializer.decode(rawJson)

            // Preserve user's existing Gemini API key so restoring a backup never wipes it
            val currentProfile = userPreferencesRepository.observeUserProfile().first()
            val restoredProfile = payload.profile.toUserProfilePreservingKey(currentProfile.geminiApiKey)
            userPreferencesRepository.updateUserProfile(restoredProfile)

            // Restore daily targets
            dailyTargetDao.upsert(DailyTargetEntity(targets = payload.dailyTargets))

            // Merge custom / non-seeded foods without duplicating existing foods
            val existingFoods = foodDao.getAllSnapshot()
            val existingFoodKeys = existingFoods.map {
                "${it.name.trim().lowercase()}|${it.barcode.orEmpty().trim()}"
            }.toMutableSet()

            var customFoodsRestored = 0
            val foodsToInsert = mutableListOf<FoodItemEntity>()
            payload.customFoods.forEach { dto ->
                val key = "${dto.name.trim().lowercase()}|${dto.barcode.orEmpty().trim()}"
                if (key !in existingFoodKeys) {
                    existingFoodKeys.add(key)
                    foodsToInsert.add(FoodItemEntity.fromDomain(dto.toDomain()))
                    customFoodsRestored++
                }
            }
            if (foodsToInsert.isNotEmpty()) {
                foodDao.insertAll(foodsToInsert)
            }

            // Restore scanned barcode cache entries
            var scannedRestored = 0
            payload.scannedProducts.forEach { dto ->
                if (dto.barcode.isNotBlank()) {
                    scannedProductDao.upsert(
                        ScannedProductEntity(
                            barcode = dto.barcode,
                            name = dto.name,
                            brand = dto.brand,
                            servingLabel = dto.servingLabel,
                            servingGrams = dto.servingGrams,
                            per100Unit = dto.per100Unit,
                            source = dto.source,
                            nutrientsPer100 = dto.nutrientsPer100,
                            cachedAtMillis = dto.cachedAtMillis
                        )
                    )
                    scannedRestored++
                }
            }

            // Deduplicate meal logs so re-importing the same backup never creates duplicates
            val existingMealKeys = mealLogDao.getAllSnapshot()
                .map { BackupMealLogDto.from(it.toDomain()).dedupeKey() }
                .toMutableSet()

            var mealsRestored = 0
            var mealsSkipped = 0
            val mealsToInsert = mutableListOf<MealLogEntity>()
            payload.mealLogs.forEach { dto ->
                val key = dto.dedupeKey()
                if (key !in existingMealKeys) {
                    existingMealKeys.add(key)
                    mealsToInsert.add(MealLogEntity.fromDomain(dto.toDomain()))
                    mealsRestored++
                } else {
                    mealsSkipped++
                }
            }
            if (mealsToInsert.isNotEmpty()) {
                mealLogDao.insertAll(mealsToInsert)
            }

            // Restore learning progress
            var masteredCount = 0
            payload.learningProgress.forEach { dto ->
                learningProgressDao.upsert(
                    NutrientProgressEntity(
                        nutrientType = dto.nutrientType,
                        isMastered = dto.isMastered,
                        lastReviewedAtMillis = dto.lastReviewedAtMillis
                    )
                )
                if (dto.isMastered) masteredCount++
            }

            onRestored()

            BackupImportSummary(
                mealsRestored = mealsRestored,
                mealsSkippedDuplicates = mealsSkipped,
                customFoodsRestored = customFoodsRestored,
                scannedProductsRestored = scannedRestored,
                masteredNutrientsCount = masteredCount
            )
        }
    }
}
