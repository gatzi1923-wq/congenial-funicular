package com.nutrilearn.app.data.repository

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.MealType
import androidx.health.connect.client.records.NutritionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.Energy
import androidx.health.connect.client.units.Mass
import com.nutrilearn.app.domain.model.DailyHealthActivity
import com.nutrilearn.app.domain.model.HealthBalanceCalculator
import com.nutrilearn.app.domain.model.HealthConnectAvailability
import com.nutrilearn.app.domain.model.HealthConnectConnectionState
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.repository.HealthConnectRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class HealthConnectRepositoryImpl(
    context: Context
) : HealthConnectRepository {

    private val appContext = context.applicationContext

    private val permReadTotalCal = HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class)
    private val permReadActiveCal = HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class)
    private val permReadSteps = HealthPermission.getReadPermission(StepsRecord::class)
    private val permReadExercise = HealthPermission.getReadPermission(ExerciseSessionRecord::class)
    private val permWriteNutrition = HealthPermission.getWritePermission(NutritionRecord::class)

    override val requiredPermissions: Set<String> = setOf(
        permReadTotalCal,
        permReadActiveCal,
        permReadSteps,
        permReadExercise,
        permWriteNutrition
    )

    private val _connectionState = MutableStateFlow(
        HealthConnectConnectionState(availability = checkAvailability())
    )
    override fun observeConnectionState(): StateFlow<HealthConnectConnectionState> = _connectionState.asStateFlow()

    private fun checkAvailability(): HealthConnectAvailability {
        val status = runCatching {
            HealthConnectClient.getSdkStatus(appContext, PROVIDER_PACKAGE_NAME)
        }.getOrDefault(HealthConnectClient.SDK_UNAVAILABLE)

        return when (status) {
            HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectAvailability.PROVIDER_UPDATE_REQUIRED
            else -> HealthConnectAvailability.NOT_SUPPORTED
        }
    }

    private fun getClientOrNull(): HealthConnectClient? {
        if (checkAvailability() != HealthConnectAvailability.AVAILABLE) return null
        return runCatching { HealthConnectClient.getOrCreate(appContext) }.getOrNull()
    }

    override suspend fun refreshConnectionState(): HealthConnectConnectionState = withContext(Dispatchers.IO) {
        val availability = checkAvailability()
        if (availability != HealthConnectAvailability.AVAILABLE) {
            val state = HealthConnectConnectionState(availability = availability)
            _connectionState.value = state
            return@withContext state
        }

        val client = getClientOrNull()
        if (client == null) {
            val state = HealthConnectConnectionState(availability = HealthConnectAvailability.NOT_SUPPORTED)
            _connectionState.value = state
            return@withContext state
        }

        val granted = runCatching {
            client.permissionController.getGrantedPermissions()
        }.getOrDefault(emptySet())

        val next = _connectionState.value.copy(
            availability = HealthConnectAvailability.AVAILABLE,
            hasReadCaloriesPermission = permReadTotalCal in granted,
            hasReadActiveCaloriesPermission = permReadActiveCal in granted,
            hasReadStepsPermission = permReadSteps in granted,
            hasReadExercisePermission = permReadExercise in granted,
            hasWriteNutritionPermission = permWriteNutrition in granted,
            errorMessage = null
        )
        _connectionState.value = next
        next
    }

    override suspend fun readDailyActivity(epochDay: Long): DailyHealthActivity? = withContext(Dispatchers.IO) {
        val state = refreshConnectionState()
        if (!state.hasAnyReadPermission) return@withContext null
        val client = getClientOrNull() ?: return@withContext null

        val zone = ZoneId.systemDefault()
        val window = HealthBalanceCalculator.dayTimeWindow(
            epochDay = epochDay,
            now = Instant.now(),
            zone = zone
        ) ?: return@withContext DailyHealthActivity(epochDay = epochDay)
        val range = TimeRangeFilter.between(window.first, window.second)

        _connectionState.update { it.copy(isSyncing = true, errorMessage = null) }

        runCatching {
            val totalKcal = if (state.hasReadCaloriesPermission) {
                runCatching {
                    val res = client.aggregate(
                        AggregateRequest(
                            metrics = setOf(TotalCaloriesBurnedRecord.ENERGY_TOTAL),
                            timeRangeFilter = range
                        )
                    )
                    val combined = res[TotalCaloriesBurnedRecord.ENERGY_TOTAL]?.inKilocalories
                    if (res.dataOrigins.size > 1) {
                        val perOrigin = buildMap {
                            for (origin in res.dataOrigins) {
                                val originVal = runCatching {
                                    client.aggregate(
                                        AggregateRequest(
                                            metrics = setOf(TotalCaloriesBurnedRecord.ENERGY_TOTAL),
                                            timeRangeFilter = range,
                                            dataOriginFilter = setOf(origin)
                                        )
                                    )[TotalCaloriesBurnedRecord.ENERGY_TOTAL]?.inKilocalories
                                }.getOrNull()
                                if (originVal != null && originVal > 0.0) {
                                    put(origin.packageName, originVal)
                                }
                            }
                        }
                        HealthBalanceCalculator.selectAuthoritativeCalories(combined, perOrigin)
                    } else {
                        combined
                    }
                }.getOrNull()
            } else null

            val activeKcal = if (state.hasReadActiveCaloriesPermission) {
                runCatching {
                    val res = client.aggregate(
                        AggregateRequest(
                            metrics = setOf(ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL),
                            timeRangeFilter = range
                        )
                    )
                    val combined = res[ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL]?.inKilocalories
                    if (res.dataOrigins.size > 1) {
                        val perOrigin = buildMap {
                            for (origin in res.dataOrigins) {
                                val originVal = runCatching {
                                    client.aggregate(
                                        AggregateRequest(
                                            metrics = setOf(ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL),
                                            timeRangeFilter = range,
                                            dataOriginFilter = setOf(origin)
                                        )
                                    )[ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL]?.inKilocalories
                                }.getOrNull()
                                if (originVal != null && originVal > 0.0) {
                                    put(origin.packageName, originVal)
                                }
                            }
                        }
                        HealthBalanceCalculator.selectAuthoritativeCalories(combined, perOrigin)
                    } else {
                        combined
                    }
                }.getOrNull()
            } else null

            val steps = if (state.hasReadStepsPermission) {
                runCatching {
                    val res = client.aggregate(
                        AggregateRequest(
                            metrics = setOf(StepsRecord.COUNT_TOTAL),
                            timeRangeFilter = range
                        )
                    )
                    res[StepsRecord.COUNT_TOTAL]
                }.getOrNull()
            } else null

            val exerciseMinutes = if (state.hasReadExercisePermission) {
                runCatching {
                    val res = client.aggregate(
                        AggregateRequest(
                            metrics = setOf(ExerciseSessionRecord.EXERCISE_DURATION_TOTAL),
                            timeRangeFilter = range
                        )
                    )
                    res[ExerciseSessionRecord.EXERCISE_DURATION_TOTAL]?.toMinutes()
                }.getOrNull()
            } else null

            _connectionState.update {
                it.copy(
                    isSyncing = false,
                    lastSyncedAtMillis = System.currentTimeMillis(),
                    errorMessage = null
                )
            }

            DailyHealthActivity(
                epochDay = epochDay,
                totalCaloriesBurnedKcal = totalKcal,
                activeCaloriesBurnedKcal = activeKcal,
                steps = steps,
                exerciseMinutes = exerciseMinutes
            )
        }.onFailure { err ->
            _connectionState.update {
                it.copy(isSyncing = false, errorMessage = err.localizedMessage)
            }
        }.getOrNull()
    }

    override suspend fun writeMeal(entry: MealLogEntry) {
        writeMeals(listOf(entry))
    }

    override suspend fun writeMeals(entries: List<MealLogEntry>): Result<Int> = withContext(Dispatchers.IO) {
        if (entries.isEmpty()) return@withContext Result.success(0)
        val state = refreshConnectionState()
        if (!state.hasWriteNutritionPermission) return@withContext Result.success(0)
        val client = getClientOrNull() ?: return@withContext Result.success(0)

        runCatching {
            val records = entries.map { it.toHealthConnectNutritionRecord() }
            client.insertRecords(records)
            _connectionState.update { it.copy(lastSyncedAtMillis = System.currentTimeMillis()) }
            records.size
        }
    }

    override suspend fun deleteMeal(entry: MealLogEntry) {
        withContext(Dispatchers.IO) {
            val state = refreshConnectionState()
            if (!state.hasWriteNutritionPermission) return@withContext
            val client = getClientOrNull() ?: return@withContext
            val clientRecordId = HealthBalanceCalculator.healthConnectClientRecordId(entry)
            runCatching {
                client.deleteRecords(
                    recordType = NutritionRecord::class,
                    recordIdsList = emptyList(),
                    clientRecordIdsList = listOf(clientRecordId)
                )
            }
        }
    }

    private fun MealLogEntry.toHealthConnectNutritionRecord(): NutritionRecord {
        val zone = ZoneId.systemDefault()
        val loggedTime = Instant.ofEpochMilli(loggedAtMillis).atZone(zone).toLocalTime()
        val anchoredStart = LocalDate.ofEpochDay(epochDay).atTime(loggedTime).atZone(zone)
        val startInstant = anchoredStart.toInstant()
        val endInstant = startInstant.plusSeconds(60)
        val offset = anchoredStart.offset

        val n = nutrients
        fun mg(type: NutrientType): Mass? = n.amountOf(type).takeIf { it > 0.0 }?.coerceAtMost(100_000.0)?.let { Mass.milligrams(it) }
        fun mcg(type: NutrientType): Mass? = n.amountOf(type).takeIf { it > 0.0 }?.coerceAtMost(100_000_000.0)?.let { Mass.micrograms(it) }
        fun grams(value: Double): Mass? = value.takeIf { it > 0.0 }?.coerceAtMost(100_000.0)?.let { Mass.grams(it) }

        val hcMealType = when (mealSlot) {
            MealSlot.BREAKFAST -> MealType.MEAL_TYPE_BREAKFAST
            MealSlot.LUNCH -> MealType.MEAL_TYPE_LUNCH
            MealSlot.DINNER -> MealType.MEAL_TYPE_DINNER
            MealSlot.SNACK -> MealType.MEAL_TYPE_SNACK
        }

        return NutritionRecord(
            startTime = startInstant,
            startZoneOffset = offset,
            endTime = endInstant,
            endZoneOffset = offset,
            mealType = hcMealType,
            name = foodName.take(120),
            energy = n.kcal.takeIf { it > 0.0 }?.coerceAtMost(100_000.0)?.let { Energy.kilocalories(it) },
            protein = grams(n.proteinG),
            totalCarbohydrate = grams(n.carbsG),
            totalFat = grams(n.fatG),
            dietaryFiber = grams(n.fiberG),
            vitaminA = mcg(NutrientType.VITAMIN_A),
            thiamin = mg(NutrientType.VITAMIN_B1),
            riboflavin = mg(NutrientType.VITAMIN_B2),
            niacin = mg(NutrientType.VITAMIN_B3),
            pantothenicAcid = mg(NutrientType.VITAMIN_B5),
            vitaminB6 = mg(NutrientType.VITAMIN_B6),
            biotin = mcg(NutrientType.VITAMIN_B7),
            folate = mcg(NutrientType.VITAMIN_B9),
            vitaminB12 = mcg(NutrientType.VITAMIN_B12),
            vitaminC = mg(NutrientType.VITAMIN_C),
            vitaminD = mcg(NutrientType.VITAMIN_D),
            vitaminE = mg(NutrientType.VITAMIN_E),
            vitaminK = mcg(NutrientType.VITAMIN_K),
            calcium = mg(NutrientType.CALCIUM),
            phosphorus = mg(NutrientType.PHOSPHORUS),
            potassium = mg(NutrientType.POTASSIUM),
            sodium = mg(NutrientType.SODIUM),
            magnesium = mg(NutrientType.MAGNESIUM),
            iron = mg(NutrientType.IRON),
            zinc = mg(NutrientType.ZINC),
            iodine = mcg(NutrientType.IODINE),
            selenium = mcg(NutrientType.SELENIUM),
            copper = mg(NutrientType.COPPER),
            manganese = mg(NutrientType.MANGANESE),
            metadata = Metadata(
                clientRecordId = HealthBalanceCalculator.healthConnectClientRecordId(this),
                clientRecordVersion = System.currentTimeMillis()
            )
        )
    }

    companion object {
        const val PROVIDER_PACKAGE_NAME = "com.google.android.apps.healthdata"
    }
}
