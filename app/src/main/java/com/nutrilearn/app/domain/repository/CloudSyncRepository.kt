package com.nutrilearn.app.domain.repository

import com.nutrilearn.app.domain.model.CloudSyncState
import com.nutrilearn.app.domain.model.CloudSyncSummary
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.SignUpOutcome
import kotlinx.coroutines.flow.StateFlow

interface CloudSyncRepository {
    fun observeSyncState(): StateFlow<CloudSyncState>
    suspend fun signUp(email: String, password: String): Result<SignUpOutcome>
    suspend fun signIn(email: String, password: String): Result<CloudSyncSummary>
    suspend fun resendConfirmationEmail(email: String): Result<Unit>
    suspend fun signOut(): Result<Unit>
    suspend fun syncNow(): Result<CloudSyncSummary>
    fun scheduleBackgroundSync()
    fun syncIfStale(minIntervalMillis: Long = 30_000L)
    suspend fun onLocalMealUpserted(entry: MealLogEntry)
    suspend fun onLocalMealDeleted(entry: MealLogEntry)
    suspend fun onLocalProfileOrTargetsChanged()
    suspend fun onLocalFoodsOrProgressChanged()
}
