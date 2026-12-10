package com.nutrilearn.app.domain.model

data class CloudAccountSession(
    val userId: String,
    val email: String,
    val accessToken: String,
    val refreshToken: String,
    val expiresAtEpochSeconds: Long
) {
    fun isExpiringSoon(nowEpochSeconds: Long = System.currentTimeMillis() / 1000L): Boolean =
        nowEpochSeconds >= (expiresAtEpochSeconds - 60L)
}

data class CloudSyncState(
    val isConfigured: Boolean = false,
    val isSignedIn: Boolean = false,
    val userEmail: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncedAtMillis: Long? = null,
    val lastError: String? = null,
    val pendingEmailConfirmation: String? = null
)

data class CloudSyncSummary(
    val mealsPushed: Int = 0,
    val mealsPulled: Int = 0,
    val mealsDeleted: Int = 0,
    val foodsSynced: Int = 0,
    val progressSynced: Int = 0
)

sealed class SignUpOutcome {
    data class SignedIn(val email: String, val summary: CloudSyncSummary) : SignUpOutcome()
    data class ConfirmationEmailSent(val email: String) : SignUpOutcome()
}
