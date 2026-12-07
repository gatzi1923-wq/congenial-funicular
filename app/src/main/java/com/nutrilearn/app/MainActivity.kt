package com.nutrilearn.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nutrilearn.app.domain.model.UserProfile
import com.nutrilearn.app.ui.navigation.NutriLearnAppShell
import com.nutrilearn.app.ui.onboarding.OnboardingScreen
import com.nutrilearn.app.ui.theme.NutriLearnTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as NutriLearnApplication).container

        setContent {
            val profile by appContainer.userPreferencesRepository
                .observeUserProfile()
                .collectAsStateWithLifecycle(initialValue = null)
            val scope = rememberCoroutineScope()

            val currentProfile = profile ?: UserProfile()
            NutriLearnTheme(
                themeMode = currentProfile.themeMode,
                dynamicColor = currentProfile.useDynamicColor
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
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
                            NutriLearnAppShell(appContainer = appContainer)
                        }
                    }
                }
            }
        }
    }
}
