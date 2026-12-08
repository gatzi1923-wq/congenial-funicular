package com.nutrilearn.app.domain.repository

import com.nutrilearn.app.data.backup.BackupImportSummary

interface BackupRepository {
    suspend fun exportBackupJson(): Result<String>
    suspend fun importBackupJson(rawJson: String): Result<BackupImportSummary>
}
