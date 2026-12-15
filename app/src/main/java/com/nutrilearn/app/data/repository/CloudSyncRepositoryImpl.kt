package com.nutrilearn.app.data.repository

import com.nutrilearn.app.BuildConfig
import com.nutrilearn.app.data.local.dao.DailyTargetDao
import com.nutrilearn.app.data.local.dao.FoodDao
import com.nutrilearn.app.data.local.dao.LearningProgressDao
import com.nutrilearn.app.data.local.dao.MealLogDao
import com.nutrilearn.app.data.local.dao.ScannedProductDao
import com.nutrilearn.app.data.local.datastore.CloudSyncDataStore
import com.nutrilearn.app.data.local.datastore.UserPreferencesDataStore
import com.nutrilearn.app.data.local.entity.DailyTargetEntity
import com.nutrilearn.app.data.local.entity.FoodItemEntity
import com.nutrilearn.app.data.local.entity.MealLogEntity
import com.nutrilearn.app.data.local.entity.NutrientProgressEntity
import com.nutrilearn.app.data.local.entity.ScannedProductEntity
import com.nutrilearn.app.data.remote.supabase.SupabaseAuthApi
import com.nutrilearn.app.data.remote.supabase.SupabaseCredentialsRequest
import com.nutrilearn.app.data.remote.supabase.SupabaseErrorFormatter
import com.nutrilearn.app.data.remote.supabase.SupabaseRefreshTokenRequest
import com.nutrilearn.app.data.remote.supabase.SupabaseResendRequest
import com.nutrilearn.app.data.remote.supabase.SupabaseSyncApi
import com.nutrilearn.app.data.remote.supabase.SupabaseTokenResponse
import com.nutrilearn.app.data.sync.CloudSyncEngine
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.CloudAccountSession
import com.nutrilearn.app.domain.model.CloudSyncState
import com.nutrilearn.app.domain.model.CloudSyncSummary
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.SignUpOutcome
import com.nutrilearn.app.domain.repository.CloudSyncRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import retrofit2.Response

class CloudSyncRepositoryImpl(
    private val authApi: SupabaseAuthApi,
    private val syncApi: SupabaseSyncApi,
    private val syncDataStore: CloudSyncDataStore,
    private val userPreferencesDataStore: UserPreferencesDataStore,
    private val mealLogDao: MealLogDao,
    private val foodDao: FoodDao,
    private val scannedProductDao: ScannedProductDao,
    private val dailyTargetDao: DailyTargetDao,
    private val learningProgressDao: LearningProgressDao,
    private val onRemoteDataApplied: suspend () -> Unit = {},
    private val supabaseUrl: String = BuildConfig.SUPABASE_URL,
    private val supabaseKey: String = BuildConfig.SUPABASE_PUBLISHABLE_KEY
) : CloudSyncRepository {

    private val isConfigured: Boolean = supabaseUrl.isNotBlank() && supabaseKey.isNotBlank()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val syncMutex = Mutex()
    private var debouncedSyncJob: Job? = null

    private val _syncState = MutableStateFlow(CloudSyncState(isConfigured = isConfigured))
    override fun observeSyncState(): StateFlow<CloudSyncState> = _syncState.asStateFlow()

    init {
        scope.launch {
            syncDataStore.metadataFlow.collect { meta ->
                _syncState.update { current ->
                    current.copy(
                        isConfigured = isConfigured,
                        isSignedIn = meta.session != null,
                        userEmail = meta.session?.email,
                        lastSyncedAtMillis = meta.lastSyncedAtMillis
                    )
                }
            }
        }
    }

    override suspend fun signUp(email: String, password: String): Result<SignUpOutcome> = withContext(Dispatchers.IO) {
        val lang = currentLanguage()
        runCatching {
            requireConfigured()
            val cleanedEmail = email.trim().lowercase()
            require(cleanedEmail.contains("@") && cleanedEmail.contains(".")) {
                if (lang == AppLanguage.GERMAN) "Bitte gib eine gültige E-Mail-Adresse ein." else "Please enter a valid email address."
            }
            require(password.length >= 6) {
                if (lang == AppLanguage.GERMAN) "Das Passwort muss mindestens 6 Zeichen lang sein." else "Password must be at least 6 characters long."
            }

            _syncState.update { it.copy(isSyncing = true, lastError = null) }
            val response = authApi.signUp(
                apiKey = supabaseKey,
                request = SupabaseCredentialsRequest(email = cleanedEmail, password = password)
            )

            val session = response.toSessionOrNull(cleanedEmail)
            if (session != null) {
                syncDataStore.saveSession(session)
                _syncState.update {
                    it.copy(
                        isSignedIn = true,
                        userEmail = session.email,
                        pendingEmailConfirmation = null
                    )
                }
                val summary = performSyncInternal(session)
                SignUpOutcome.SignedIn(email = session.email, summary = summary)
            } else {
                _syncState.update {
                    it.copy(
                        isSyncing = false,
                        pendingEmailConfirmation = cleanedEmail,
                        lastError = null
                    )
                }
                SignUpOutcome.ConfirmationEmailSent(email = cleanedEmail)
            }
        }.onFailure { err ->
            val msg = SupabaseErrorFormatter.format(err, lang)
            _syncState.update { it.copy(isSyncing = false, lastError = msg) }
        }
    }

    override suspend fun signIn(email: String, password: String): Result<CloudSyncSummary> = withContext(Dispatchers.IO) {
        val lang = currentLanguage()
        runCatching {
            requireConfigured()
            val cleanedEmail = email.trim().lowercase()
            require(cleanedEmail.isNotBlank() && password.isNotBlank()) {
                if (lang == AppLanguage.GERMAN) "Bitte E-Mail und Passwort eingeben." else "Please enter your email and password."
            }

            _syncState.update { it.copy(isSyncing = true, lastError = null) }
            val response = authApi.signInWithPassword(
                apiKey = supabaseKey,
                request = SupabaseCredentialsRequest(email = cleanedEmail, password = password)
            )
            val session = response.toSessionOrNull(cleanedEmail)
                ?: error(if (lang == AppLanguage.GERMAN) "Anmeldung fehlgeschlagen: keine Sitzung erhalten." else "Sign-in failed: missing session.")

            syncDataStore.saveSession(session)
            _syncState.update {
                it.copy(
                    isSignedIn = true,
                    userEmail = session.email,
                    pendingEmailConfirmation = null,
                    lastError = null
                )
            }
            performSyncInternal(session)
        }.onFailure { err ->
            val msg = SupabaseErrorFormatter.format(err, lang)
            _syncState.update { it.copy(isSyncing = false, lastError = msg) }
        }
    }

    override suspend fun resendConfirmationEmail(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        val lang = currentLanguage()
        runCatching {
            requireConfigured()
            val cleanedEmail = email.trim().lowercase()
            require(cleanedEmail.contains("@")) {
                if (lang == AppLanguage.GERMAN) "Bitte gib zuerst deine E-Mail-Adresse ein." else "Please enter your email address first."
            }
            val response = authApi.resendConfirmation(
                apiKey = supabaseKey,
                request = SupabaseResendRequest(type = "signup", email = cleanedEmail)
            )
            ensureSuccess(response)
        }.onFailure { err ->
            val msg = SupabaseErrorFormatter.format(err, lang)
            _syncState.update { it.copy(lastError = msg) }
        }
    }

    override suspend fun signOut(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            debouncedSyncJob?.cancel()
            val currentSession = syncDataStore.getMetadata().session
            if (currentSession != null && isConfigured) {
                runCatching {
                    authApi.signOut(
                        apiKey = supabaseKey,
                        authorization = "Bearer ${currentSession.accessToken}"
                    )
                }
            }
            syncDataStore.clearSession()
            _syncState.update {
                it.copy(
                    isSignedIn = false,
                    userEmail = null,
                    isSyncing = false,
                    lastSyncedAtMillis = null,
                    lastError = null,
                    pendingEmailConfirmation = null
                )
            }
        }
    }

    override suspend fun syncNow(): Result<CloudSyncSummary> = withContext(Dispatchers.IO) {
        val lang = currentLanguage()
        runCatching {
            requireConfigured()
            val session = syncDataStore.getMetadata().session
                ?: error(if (lang == AppLanguage.GERMAN) "Nicht angemeldet." else "Not signed in.")
            performSyncInternal(session)
        }.onFailure { err ->
            val msg = SupabaseErrorFormatter.format(err, lang)
            _syncState.update { it.copy(isSyncing = false, lastError = msg) }
        }
    }

    override fun scheduleBackgroundSync() {
        if (!isConfigured) return
        debouncedSyncJob?.cancel()
        debouncedSyncJob = scope.launch {
            delay(1500L)
            val meta = syncDataStore.getMetadata()
            if (meta.session != null) {
                runCatching { performSyncInternal(meta.session) }
                    .onFailure { _syncState.update { it.copy(isSyncing = false) } }
            }
        }
    }

    override fun syncIfStale(minIntervalMillis: Long) {
        if (!isConfigured) return
        scope.launch {
            val meta = syncDataStore.getMetadata()
            val session = meta.session ?: return@launch
            val lastSync = meta.lastSyncedAtMillis ?: 0L
            if (System.currentTimeMillis() - lastSync >= minIntervalMillis) {
                runCatching { performSyncInternal(session) }
                    .onFailure { _syncState.update { it.copy(isSyncing = false) } }
            }
        }
    }

    override suspend fun onLocalMealUpserted(entry: MealLogEntry) {
        val key = CloudSyncEngine.mealClientKey(entry)
        syncDataStore.recordMealEdit(key, System.currentTimeMillis())
        scheduleBackgroundSync()
    }

    override suspend fun onLocalMealDeleted(entry: MealLogEntry) {
        val key = CloudSyncEngine.mealClientKey(entry)
        syncDataStore.recordMealDelete(key, System.currentTimeMillis())
        scheduleBackgroundSync()
    }

    override suspend fun onLocalProfileOrTargetsChanged() {
        syncDataStore.setProfileUpdatedAt(System.currentTimeMillis())
        scheduleBackgroundSync()
    }

    override suspend fun onLocalFoodsOrProgressChanged() {
        scheduleBackgroundSync()
    }

    private suspend fun performSyncInternal(initialSession: CloudAccountSession): CloudSyncSummary = syncMutex.withLock {
        _syncState.update { it.copy(isSyncing = true, lastError = null) }
        val activeSession = ensureFreshSession(initialSession)
        val summary = try {
            executeFullSync(activeSession)
        } catch (http: HttpException) {
            if (http.code() == 401) {
                val refreshed = refreshSession(activeSession)
                executeFullSync(refreshed)
            } else {
                throw http
            }
        }
        val syncedAt = System.currentTimeMillis()
        syncDataStore.setLastSyncedAt(syncedAt)
        _syncState.update {
            it.copy(
                isSyncing = false,
                lastSyncedAtMillis = syncedAt,
                lastError = null
            )
        }
        summary
    }

    private suspend fun executeFullSync(session: CloudAccountSession): CloudSyncSummary {
        val authHeader = "Bearer ${session.accessToken}"
        val userFilter = "eq.${session.userId}"
        val now = System.currentTimeMillis()
        val metadata = syncDataStore.getMetadata()
        var remoteChangedLocal = false

        // 1. Sync Profile & Daily Targets (Gemini API key NEVER leaves the device)
        val localMeals = mealLogDao.getAllSnapshot().map { it.toDomain() }
        val localProfile = userPreferencesDataStore.userProfileFlow.first()
        val localTargets = dailyTargetDao.observe().first()?.targets ?: DailyTargets()
        val remoteProfiles = syncApi.getProfile(
            apiKey = supabaseKey,
            authorization = authHeader,
            userIdFilter = userFilter
        )
        val profilePlan = CloudSyncEngine.planProfileSync(
            userId = session.userId,
            localProfile = localProfile,
            localTargets = localTargets,
            localProfileUpdatedAtMillis = metadata.profileUpdatedAtMillis,
            remoteProfile = remoteProfiles.firstOrNull(),
            nowMillis = now,
            preferRemoteOnInitialSync = metadata.lastSyncedAtMillis == null && localMeals.isEmpty()
        )
        profilePlan.applyRemoteProfile?.let { remoteProf ->
            userPreferencesDataStore.saveProfile(remoteProf)
            remoteChangedLocal = true
        }
        profilePlan.applyRemoteTargets?.let { remoteTargets ->
            dailyTargetDao.upsert(DailyTargetEntity(targets = remoteTargets))
            remoteChangedLocal = true
        }
        profilePlan.remoteUpdatedAtMillis?.let { ts ->
            syncDataStore.setProfileUpdatedAt(ts)
        }
        profilePlan.pushToRemote?.let { dto ->
            ensureSuccess(
                syncApi.upsertProfile(
                    apiKey = supabaseKey,
                    authorization = authHeader,
                    body = listOf(dto)
                )
            )
            if (metadata.profileUpdatedAtMillis == 0L) {
                syncDataStore.setProfileUpdatedAt(dto.updatedAtMillis)
            }
        }

        // 2. Sync Logged Meals (per-meal merge + edit resolution + soft-delete tombstones)
        val remoteMeals = syncApi.getMealLogs(
            apiKey = supabaseKey,
            authorization = authHeader,
            userIdFilter = userFilter
        )
        val mealPlan = CloudSyncEngine.planMealSync(
            userId = session.userId,
            localMeals = localMeals,
            remoteMeals = remoteMeals,
            localEditTimestamps = metadata.mealEditTimestamps,
            localDeleteTombstones = metadata.mealDeleteTombstones
        )
        if (mealPlan.toInsertLocally.isNotEmpty()) {
            mealLogDao.insertAll(mealPlan.toInsertLocally.map { MealLogEntity.fromDomain(it) })
            remoteChangedLocal = true
        }
        mealPlan.toUpdateLocally.forEach { updated ->
            mealLogDao.update(MealLogEntity.fromDomain(updated))
            remoteChangedLocal = true
        }
        mealPlan.toDeleteLocalIds.forEach { localId ->
            mealLogDao.deleteById(localId)
            remoteChangedLocal = true
        }
        if (mealPlan.toPushRemotely.isNotEmpty()) {
            mealPlan.toPushRemotely.chunked(UPSERT_BATCH_SIZE).forEach { chunk ->
                ensureSuccess(
                    syncApi.upsertMealLogs(
                        apiKey = supabaseKey,
                        authorization = authHeader,
                        body = chunk
                    )
                )
            }
        }

        // 3. Sync Custom & Scanned Foods
        val localFoods = foodDao.getAllSnapshot().map { it.toDomain() }
        val remoteFoods = syncApi.getFoods(
            apiKey = supabaseKey,
            authorization = authHeader,
            userIdFilter = userFilter
        )
        val foodPlan = CloudSyncEngine.planFoodSync(
            userId = session.userId,
            localFoods = localFoods,
            remoteFoods = remoteFoods,
            nowMillis = now
        )
        if (foodPlan.toInsertLocally.isNotEmpty()) {
            foodDao.insertAll(foodPlan.toInsertLocally.map { FoodItemEntity.fromDomain(it) })
            foodPlan.toInsertLocally
                .filter { it.source == FoodSource.OPEN_FOOD_FACTS && !it.barcode.isNullOrBlank() }
                .forEach { scanned ->
                    scannedProductDao.upsert(
                        ScannedProductEntity(
                            barcode = scanned.barcode!!,
                            name = scanned.name,
                            brand = scanned.brand,
                            servingLabel = scanned.defaultServingLabel,
                            servingGrams = scanned.defaultServingGrams,
                            per100Unit = scanned.per100Unit,
                            source = scanned.source,
                            nutrientsPer100 = scanned.nutrientsPer100,
                            cachedAtMillis = now
                        )
                    )
                }
            remoteChangedLocal = true
        }
        if (foodPlan.toPushRemotely.isNotEmpty()) {
            foodPlan.toPushRemotely.chunked(UPSERT_BATCH_SIZE).forEach { chunk ->
                ensureSuccess(
                    syncApi.upsertFoods(
                        apiKey = supabaseKey,
                        authorization = authHeader,
                        body = chunk
                    )
                )
            }
        }

        // 4. Sync Encyclopedia Learning Progress (union merge)
        val localProgress = learningProgressDao.getAllSnapshot()
            .associate { it.nutrientType to it.toDomain() }
        val remoteProgress = syncApi.getLearningProgress(
            apiKey = supabaseKey,
            authorization = authHeader,
            userIdFilter = userFilter
        )
        val progressPlan = CloudSyncEngine.planLearningProgressSync(
            userId = session.userId,
            localProgress = localProgress,
            remoteProgress = remoteProgress
        )
        progressPlan.toUpsertLocally.forEach { progress ->
            learningProgressDao.upsert(
                NutrientProgressEntity(
                    nutrientType = progress.type,
                    isMastered = progress.isMastered,
                    lastReviewedAtMillis = progress.lastReviewedAtMillis
                )
            )
            remoteChangedLocal = true
        }
        if (progressPlan.toPushRemotely.isNotEmpty()) {
            ensureSuccess(
                syncApi.upsertLearningProgress(
                    apiKey = supabaseKey,
                    authorization = authHeader,
                    body = progressPlan.toPushRemotely
                )
            )
        }

        if (remoteChangedLocal) {
            onRemoteDataApplied()
        }

        return CloudSyncSummary(
            mealsPushed = mealPlan.toPushRemotely.size,
            mealsPulled = mealPlan.toInsertLocally.size + mealPlan.toUpdateLocally.size,
            mealsDeleted = mealPlan.toDeleteLocalIds.size,
            foodsSynced = foodPlan.toInsertLocally.size + foodPlan.toPushRemotely.size,
            progressSynced = progressPlan.toUpsertLocally.size + progressPlan.toPushRemotely.size
        )
    }

    private suspend fun ensureFreshSession(session: CloudAccountSession): CloudAccountSession {
        return if (session.isExpiringSoon()) refreshSession(session) else session
    }

    private suspend fun refreshSession(session: CloudAccountSession): CloudAccountSession {
        return try {
            val response = authApi.refreshToken(
                apiKey = supabaseKey,
                request = SupabaseRefreshTokenRequest(refreshToken = session.refreshToken)
            )
            val refreshed = response.toSessionOrNull(session.email)
                ?: throw IllegalStateException("Session expired — please sign in again.")
            syncDataStore.saveSession(refreshed)
            refreshed
        } catch (err: Throwable) {
            val isTerminalAuthError = (err is HttpException && err.code() in listOf(400, 401, 403)) ||
                SupabaseErrorFormatter.isInvalidRefreshTokenError(err)
            if (isTerminalAuthError) {
                val expiredMsg = SupabaseErrorFormatter.sessionExpiredMessage(currentLanguage())
                syncDataStore.clearSession()
                _syncState.update {
                    it.copy(
                        isSignedIn = false,
                        userEmail = null,
                        isSyncing = false,
                        lastSyncedAtMillis = null,
                        lastError = expiredMsg
                    )
                }
                throw IllegalStateException(expiredMsg, err)
            }
            throw err
        }
    }

    private suspend fun currentLanguage(): AppLanguage =
        runCatching { userPreferencesDataStore.userProfileFlow.first().language }.getOrDefault(AppLanguage.ENGLISH)

    private fun requireConfigured() {
        check(isConfigured) { "Cloud sync is not configured in this build." }
    }

    private fun ensureSuccess(response: Response<Unit>) {
        if (!response.isSuccessful) {
            throw HttpException(response)
        }
    }

    private fun SupabaseTokenResponse.toSessionOrNull(fallbackEmail: String): CloudAccountSession? {
        val token = accessToken?.takeIf { it.isNotBlank() } ?: return null
        val refresh = refreshToken?.takeIf { it.isNotBlank() } ?: return null
        val uid = user?.id?.takeIf { it.isNotBlank() } ?: id?.takeIf { it.isNotBlank() } ?: return null
        val resolvedEmail = user?.email?.takeIf { it.isNotBlank() }
            ?: email?.takeIf { it.isNotBlank() }
            ?: fallbackEmail
        val expiry = expiresAt ?: ((System.currentTimeMillis() / 1000L) + expiresIn)
        return CloudAccountSession(
            userId = uid,
            email = resolvedEmail,
            accessToken = token,
            refreshToken = refresh,
            expiresAtEpochSeconds = expiry
        )
    }

    companion object {
        private const val UPSERT_BATCH_SIZE = 100
    }
}
