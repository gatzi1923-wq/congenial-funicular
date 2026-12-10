package com.nutrilearn.app.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nutrilearn.app.domain.model.CloudAccountSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.cloudSyncPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nutrilearn_cloud_sync_prefs"
)

data class CloudSyncLocalMetadata(
    val session: CloudAccountSession? = null,
    val lastSyncedAtMillis: Long? = null,
    val profileUpdatedAtMillis: Long = 0L,
    val mealEditTimestamps: Map<String, Long> = emptyMap(),
    val mealDeleteTombstones: Map<String, Long> = emptyMap()
)

class CloudSyncDataStore(context: Context) {
    private val dataStore = context.applicationContext.cloudSyncPrefsDataStore
    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val USER_ID = stringPreferencesKey("user_id")
        val EMAIL = stringPreferencesKey("email")
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val EXPIRES_AT_EPOCH_SEC = longPreferencesKey("expires_at_epoch_sec")
        val LAST_SYNCED_AT = longPreferencesKey("last_synced_at_millis")
        val PROFILE_UPDATED_AT = longPreferencesKey("profile_updated_at_millis")
        val MEAL_EDIT_TIMESTAMPS = stringPreferencesKey("meal_edit_timestamps_json")
        val MEAL_DELETE_TOMBSTONES = stringPreferencesKey("meal_delete_tombstones_json")
    }

    val metadataFlow: Flow<CloudSyncLocalMetadata> = dataStore.data.map { prefs ->
        val userId = prefs[Keys.USER_ID]
        val email = prefs[Keys.EMAIL]
        val accessToken = prefs[Keys.ACCESS_TOKEN]
        val refreshToken = prefs[Keys.REFRESH_TOKEN]
        val expiresAt = prefs[Keys.EXPIRES_AT_EPOCH_SEC] ?: 0L

        val session = if (!userId.isNullOrBlank() && !email.isNullOrBlank() && !accessToken.isNullOrBlank() && !refreshToken.isNullOrBlank()) {
            CloudAccountSession(
                userId = userId,
                email = email,
                accessToken = accessToken,
                refreshToken = refreshToken,
                expiresAtEpochSeconds = expiresAt
            )
        } else {
            null
        }

        CloudSyncLocalMetadata(
            session = session,
            lastSyncedAtMillis = prefs[Keys.LAST_SYNCED_AT]?.takeIf { it > 0L },
            profileUpdatedAtMillis = prefs[Keys.PROFILE_UPDATED_AT] ?: 0L,
            mealEditTimestamps = decodeLongMap(prefs[Keys.MEAL_EDIT_TIMESTAMPS]),
            mealDeleteTombstones = decodeLongMap(prefs[Keys.MEAL_DELETE_TOMBSTONES])
        )
    }

    suspend fun getMetadata(): CloudSyncLocalMetadata = metadataFlow.first()

    suspend fun saveSession(session: CloudAccountSession) {
        dataStore.edit { prefs ->
            prefs[Keys.USER_ID] = session.userId
            prefs[Keys.EMAIL] = session.email
            prefs[Keys.ACCESS_TOKEN] = session.accessToken
            prefs[Keys.REFRESH_TOKEN] = session.refreshToken
            prefs[Keys.EXPIRES_AT_EPOCH_SEC] = session.expiresAtEpochSeconds
        }
    }

    suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.USER_ID)
            prefs.remove(Keys.EMAIL)
            prefs.remove(Keys.ACCESS_TOKEN)
            prefs.remove(Keys.REFRESH_TOKEN)
            prefs.remove(Keys.EXPIRES_AT_EPOCH_SEC)
            prefs.remove(Keys.LAST_SYNCED_AT)
        }
    }

    suspend fun setLastSyncedAt(millis: Long) {
        dataStore.edit { prefs ->
            prefs[Keys.LAST_SYNCED_AT] = millis
        }
    }

    suspend fun setProfileUpdatedAt(millis: Long) {
        dataStore.edit { prefs ->
            prefs[Keys.PROFILE_UPDATED_AT] = millis
        }
    }

    suspend fun recordMealEdit(clientKey: String, updatedAtMillis: Long) {
        dataStore.edit { prefs ->
            val edits = decodeLongMap(prefs[Keys.MEAL_EDIT_TIMESTAMPS]).toMutableMap()
            edits[clientKey] = updatedAtMillis
            prefs[Keys.MEAL_EDIT_TIMESTAMPS] = json.encodeToString(pruneOldEntries(edits))

            val tombstones = decodeLongMap(prefs[Keys.MEAL_DELETE_TOMBSTONES]).toMutableMap()
            if (tombstones.remove(clientKey) != null) {
                prefs[Keys.MEAL_DELETE_TOMBSTONES] = json.encodeToString(tombstones)
            }
        }
    }

    suspend fun recordMealDelete(clientKey: String, deletedAtMillis: Long) {
        dataStore.edit { prefs ->
            val tombstones = decodeLongMap(prefs[Keys.MEAL_DELETE_TOMBSTONES]).toMutableMap()
            tombstones[clientKey] = deletedAtMillis
            prefs[Keys.MEAL_DELETE_TOMBSTONES] = json.encodeToString(pruneOldEntries(tombstones))

            val edits = decodeLongMap(prefs[Keys.MEAL_EDIT_TIMESTAMPS]).toMutableMap()
            if (edits.remove(clientKey) != null) {
                prefs[Keys.MEAL_EDIT_TIMESTAMPS] = json.encodeToString(edits)
            }
        }
    }

    private fun decodeLongMap(raw: String?): Map<String, Long> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching { json.decodeFromString<Map<String, Long>>(raw) }.getOrDefault(emptyMap())
    }

    private fun pruneOldEntries(map: Map<String, Long>): Map<String, Long> {
        val cutoff = System.currentTimeMillis() - SIXTY_DAYS_MILLIS
        val recent = map.filterValues { it >= cutoff }
        return if (recent.size <= MAX_METADATA_ENTRIES) {
            recent
        } else {
            recent.entries.sortedByDescending { it.value }.take(MAX_METADATA_ENTRIES).associate { it.toPair() }
        }
    }

    companion object {
        private const val SIXTY_DAYS_MILLIS = 60L * 24L * 60L * 60L * 1000L
        private const val MAX_METADATA_ENTRIES = 1000
    }
}
