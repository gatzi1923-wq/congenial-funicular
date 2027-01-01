package com.nutrilearn.app.di

import android.content.Context
import com.nutrilearn.app.BuildConfig
import com.nutrilearn.app.data.local.NutriLearnDatabase
import com.nutrilearn.app.data.local.datastore.CloudSyncDataStore
import com.nutrilearn.app.data.local.datastore.UserPreferencesDataStore
import com.nutrilearn.app.data.remote.gemini.FoodFactDeepDiveRepository
import com.nutrilearn.app.data.remote.gemini.GeminiInteractionsApi
import com.nutrilearn.app.data.remote.gemini.GeminiMicroEstimator
import com.nutrilearn.app.data.remote.gemini.ImageCompressor
import com.nutrilearn.app.data.remote.openfoodfacts.OpenFoodFactsApi
import com.nutrilearn.app.data.remote.supabase.SupabaseAuthApi
import com.nutrilearn.app.data.remote.supabase.SupabaseSyncApi
import com.nutrilearn.app.data.repository.AiMealSuggestionRepositoryImpl
import com.nutrilearn.app.data.repository.BackupRepositoryImpl
import com.nutrilearn.app.data.repository.BarcodeRepositoryImpl
import com.nutrilearn.app.data.repository.CloudSyncRepositoryImpl
import com.nutrilearn.app.data.repository.FoodRepositoryImpl
import com.nutrilearn.app.data.repository.HealthConnectRepositoryImpl
import com.nutrilearn.app.data.repository.LearningRepositoryImpl
import com.nutrilearn.app.data.repository.MealLogRepositoryImpl
import com.nutrilearn.app.data.repository.MealVisionRepositoryImpl
import com.nutrilearn.app.data.repository.UserPreferencesRepositoryImpl
import com.nutrilearn.app.domain.repository.AiMealSuggestionRepository
import com.nutrilearn.app.domain.repository.BackupRepository
import com.nutrilearn.app.domain.repository.BarcodeRepository
import com.nutrilearn.app.domain.repository.CloudSyncRepository
import com.nutrilearn.app.domain.repository.FoodRepository
import com.nutrilearn.app.domain.repository.HealthConnectRepository
import com.nutrilearn.app.domain.repository.LearningRepository
import com.nutrilearn.app.domain.repository.MealLogRepository
import com.nutrilearn.app.domain.repository.MealVisionRepository
import com.nutrilearn.app.domain.repository.UserPreferencesRepository
import com.nutrilearn.app.ui.state.SelectedDayStore
import com.nutrilearn.app.ui.widget.NutriLearnWidgetUpdater
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    @OptIn(ExperimentalSerializationApi::class)
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        encodeDefaults = true
        explicitNulls = false
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logger = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .callTimeout(150, TimeUnit.SECONDS)
            .addInterceptor(logger)
            .build()
    }

    private val contentType = "application/json".toMediaType()

    private val openFoodFactsApi: OpenFoodFactsApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://world.openfoodfacts.org/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(OpenFoodFactsApi::class.java)
    }

    private val geminiApi: GeminiInteractionsApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(GeminiInteractionsApi::class.java)
    }

    private val supabaseJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        encodeDefaults = true
    }

    private val supabaseRetrofit: Retrofit by lazy {
        val rawUrl = BuildConfig.SUPABASE_URL.trim().ifBlank { "https://localhost/" }
        val normalizedUrl = if (rawUrl.endsWith("/")) rawUrl else "$rawUrl/"
        Retrofit.Builder()
            .baseUrl(normalizedUrl)
            .client(okHttpClient)
            .addConverterFactory(supabaseJson.asConverterFactory(contentType))
            .build()
    }

    private val supabaseAuthApi: SupabaseAuthApi by lazy {
        supabaseRetrofit.create(SupabaseAuthApi::class.java)
    }

    private val supabaseSyncApi: SupabaseSyncApi by lazy {
        supabaseRetrofit.create(SupabaseSyncApi::class.java)
    }

    private val database: NutriLearnDatabase by lazy {
        NutriLearnDatabase.build(appContext)
    }

    private val userPreferencesDataStore: UserPreferencesDataStore by lazy {
        UserPreferencesDataStore(appContext)
    }

    private val cloudSyncDataStore: CloudSyncDataStore by lazy {
        CloudSyncDataStore(appContext)
    }

    val selectedDayStore: SelectedDayStore = SelectedDayStore()

    val healthConnectRepository: HealthConnectRepository by lazy {
        HealthConnectRepositoryImpl(appContext)
    }

    val cloudSyncRepository: CloudSyncRepository by lazy {
        CloudSyncRepositoryImpl(
            authApi = supabaseAuthApi,
            syncApi = supabaseSyncApi,
            syncDataStore = cloudSyncDataStore,
            userPreferencesDataStore = userPreferencesDataStore,
            mealLogDao = database.mealLogDao(),
            foodDao = database.foodDao(),
            scannedProductDao = database.scannedProductDao(),
            dailyTargetDao = database.dailyTargetDao(),
            learningProgressDao = database.learningProgressDao(),
            onRemoteDataApplied = { NutriLearnWidgetUpdater.updateAll(appContext) }
        )
    }

    val foodRepository: FoodRepository by lazy {
        FoodRepositoryImpl(
            foodDao = database.foodDao(),
            onFoodSaved = { cloudSyncRepository.onLocalFoodsOrProgressChanged() }
        )
    }

    val mealLogRepository: MealLogRepository by lazy {
        MealLogRepositoryImpl(
            mealLogDao = database.mealLogDao(),
            dailyTargetDao = database.dailyTargetDao(),
            onDataChanged = { NutriLearnWidgetUpdater.updateAll(appContext) },
            onMealUpserted = { entry ->
                cloudSyncRepository.onLocalMealUpserted(entry)
                healthConnectRepository.writeMeal(entry)
            },
            onMealDeleted = { entry ->
                cloudSyncRepository.onLocalMealDeleted(entry)
                healthConnectRepository.deleteMeal(entry)
            },
            onTargetsChanged = { cloudSyncRepository.onLocalProfileOrTargetsChanged() }
        )
    }

    private val geminiMicroEstimator: GeminiMicroEstimator by lazy {
        GeminiMicroEstimator(
            geminiApi = geminiApi,
            userPreferencesRepository = userPreferencesRepository
        )
    }

    val barcodeRepository: BarcodeRepository by lazy {
        BarcodeRepositoryImpl(
            openFoodFactsApi = openFoodFactsApi,
            scannedProductDao = database.scannedProductDao(),
            foodDao = database.foodDao(),
            geminiMicroEstimator = geminiMicroEstimator
        )
    }

    val mealVisionRepository: MealVisionRepository by lazy {
        MealVisionRepositoryImpl(
            geminiApi = geminiApi,
            imageCompressor = ImageCompressor(appContext),
            userPreferencesRepository = userPreferencesRepository
        )
    }

    val aiMealSuggestionRepository: AiMealSuggestionRepository by lazy {
        AiMealSuggestionRepositoryImpl(
            geminiApi = geminiApi,
            userPreferencesRepository = userPreferencesRepository
        )
    }

    val foodFactDeepDiveRepository: FoodFactDeepDiveRepository by lazy {
        FoodFactDeepDiveRepository(
            geminiApi = geminiApi,
            userPreferencesRepository = userPreferencesRepository
        )
    }

    val learningRepository: LearningRepository by lazy {
        LearningRepositoryImpl(
            progressDao = database.learningProgressDao(),
            onProgressChanged = {
                NutriLearnWidgetUpdater.updateAll(appContext)
                cloudSyncRepository.onLocalFoodsOrProgressChanged()
            }
        )
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepositoryImpl(
            dataStore = userPreferencesDataStore,
            mealLogRepository = mealLogRepository,
            onLanguageChanged = { NutriLearnWidgetUpdater.updateAll(appContext) },
            onProfileChanged = { cloudSyncRepository.onLocalProfileOrTargetsChanged() }
        )
    }

    val backupRepository: BackupRepository by lazy {
        BackupRepositoryImpl(
            mealLogDao = database.mealLogDao(),
            foodDao = database.foodDao(),
            scannedProductDao = database.scannedProductDao(),
            dailyTargetDao = database.dailyTargetDao(),
            learningProgressDao = database.learningProgressDao(),
            userPreferencesRepository = userPreferencesRepository,
            onRestored = {
                NutriLearnWidgetUpdater.updateAll(appContext)
                cloudSyncRepository.scheduleBackgroundSync()
            }
        )
    }
}
