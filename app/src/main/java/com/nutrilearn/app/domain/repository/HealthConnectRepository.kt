package com.nutrilearn.app.domain.repository

import com.nutrilearn.app.domain.model.DailyHealthActivity
import com.nutrilearn.app.domain.model.HealthConnectConnectionState
import com.nutrilearn.app.domain.model.MealLogEntry
import kotlinx.coroutines.flow.StateFlow

interface HealthConnectRepository {
    val requiredPermissions: Set<String>
    fun observeConnectionState(): StateFlow<HealthConnectConnectionState>
    suspend fun refreshConnectionState(): HealthConnectConnectionState
    suspend fun readDailyActivity(epochDay: Long): DailyHealthActivity?
    suspend fun writeMeal(entry: MealLogEntry)
    suspend fun writeMeals(entries: List<MealLogEntry>): Result<Int>
    suspend fun deleteMeal(entry: MealLogEntry)
}
