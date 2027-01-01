package com.nutrilearn.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.nutrilearn.app.domain.model.UserProfile
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.navigation.NutriLearnAppShell
import com.nutrilearn.app.ui.onboarding.OnboardingScreen
import com.nutrilearn.app.ui.theme.NutriLearnTheme
import com.nutrilearn.app.ui.widget.WidgetIntents
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var pendingWidgetRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingWidgetRoute = WidgetIntents.extractWidgetRoute(intent)

        val appContainer = (application as NutriLearnApplication).container

        setContent {
            val profile by appContainer.userPreferencesRepository
                .observeUserProfile()
                .collectAsStateWithLifecycle(initialValue = null)
            val scope = rememberCoroutineScope()

            val currentProfile = profile ?: UserProfile()
            CompositionLocalProvider(LocalAppLanguage provides currentProfile.language) {
                NutriLearnTheme(
                    themeMode = currentProfile.themeMode,
                    dynamicColor = currentProfile.useDynamicColor,
                    experimentalUiV2 = currentProfile.experimentalUiV2
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = androidx.compose.material3.MaterialTheme.colorScheme.background
                    ) {
                        if (profile != null) {
                            if (!currentProfile.onboardingCompleted) {
                                OnboardingScreen(
                                    initialProfile = currentProfile,
                                    onComplete = { completedProfile ->
                                        scope.launch {
                                            appContainer.userPreferencesRepository.completeOnboarding(completedProfile)
                                        }
                                    }
                                )
                            } else {
                                NutriLearnAppShell(
                                    appContainer = appContainer,
                                    pendingWidgetRoute = pendingWidgetRoute,
                                    onConsumeWidgetRoute = { pendingWidgetRoute = null }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val container = (application as? NutriLearnApplication)?.container ?: return
        container.cloudSyncRepository.syncIfStale()
        lifecycleScope.launch {
            container.healthConnectRepository.refreshConnectionState()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        WidgetIntents.extractWidgetRoute(intent)?.let { route ->
            pendingWidgetRoute = route
        }
    }
}
