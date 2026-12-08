package com.nutrilearn.app.domain.repository

import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.MealLogEntry
import kotlinx.coroutines.flow.Flow

interface MealLogRepository {
    fun observeMealsForDay(epochDay: Long): Flow<List<MealLogEntry>>
    fun observeMealsForRange(startEpochDay: Long, endEpochDay: Long): Flow<List<MealLogEntry>>
    suspend fun logMeal(entry: MealLogEntry): Long
    suspend fun logMeals(entries: List<MealLogEntry>)
    suspend fun updateMeal(entry: MealLogEntry)
    suspend fun deleteMeal(entryId: Long)

    fun observeDailyTargets(): Flow<DailyTargets>
    suspend fun saveDailyTargets(targets: DailyTargets)
}
