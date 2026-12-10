package com.nutrilearn.app.data.repository

import com.nutrilearn.app.data.local.dao.DailyTargetDao
import com.nutrilearn.app.data.local.dao.MealLogDao
import com.nutrilearn.app.data.local.entity.DailyTargetEntity
import com.nutrilearn.app.data.local.entity.MealLogEntity
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.repository.MealLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MealLogRepositoryImpl(
    private val mealLogDao: MealLogDao,
    private val dailyTargetDao: DailyTargetDao,
    private val onDataChanged: suspend () -> Unit = {},
    private val onMealUpserted: suspend (MealLogEntry) -> Unit = {},
    private val onMealDeleted: suspend (MealLogEntry) -> Unit = {},
    private val onTargetsChanged: suspend () -> Unit = {}
) : MealLogRepository {

    override fun observeMealsForDay(epochDay: Long): Flow<List<MealLogEntry>> =
        mealLogDao.observeForDay(epochDay).map { list -> list.map { it.toDomain() } }

    override fun observeMealsForRange(startEpochDay: Long, endEpochDay: Long): Flow<List<MealLogEntry>> =
        mealLogDao.observeForDayRange(startEpochDay, endEpochDay).map { list -> list.map { it.toDomain() } }

    override suspend fun logMeal(entry: MealLogEntry): Long {
        val id = mealLogDao.insert(MealLogEntity.fromDomain(entry))
        onMealUpserted(entry.copy(id = id))
        onDataChanged()
        return id
    }

    override suspend fun logMeals(entries: List<MealLogEntry>) {
        if (entries.isNotEmpty()) {
            mealLogDao.insertAll(entries.map { MealLogEntity.fromDomain(it) })
            entries.forEach { onMealUpserted(it) }
            onDataChanged()
        }
    }

    override suspend fun updateMeal(entry: MealLogEntry) {
        mealLogDao.update(MealLogEntity.fromDomain(entry))
        onMealUpserted(entry)
        onDataChanged()
    }

    override suspend fun deleteMeal(entryId: Long) {
        val existing = mealLogDao.getById(entryId)?.toDomain()
        mealLogDao.deleteById(entryId)
        if (existing != null) {
            onMealDeleted(existing)
        }
        onDataChanged()
    }

    override fun observeDailyTargets(): Flow<DailyTargets> =
        dailyTargetDao.observe().map { entity -> entity?.targets ?: DailyTargets() }

    override suspend fun saveDailyTargets(targets: DailyTargets) {
        dailyTargetDao.upsert(DailyTargetEntity(targets = targets))
        onTargetsChanged()
        onDataChanged()
    }
}
