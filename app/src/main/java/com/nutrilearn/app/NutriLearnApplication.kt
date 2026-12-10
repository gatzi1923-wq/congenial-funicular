package com.nutrilearn.app

import android.app.Application
import com.nutrilearn.app.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NutriLearnApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.foodRepository.ensureSeeded()
            container.cloudSyncRepository.syncIfStale(minIntervalMillis = 0L)
        }
    }
}
