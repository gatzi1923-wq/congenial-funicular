package com.nutrilearn.app.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import com.nutrilearn.app.ui.components.LocalV2NavScrollConnection
import com.nutrilearn.app.ui.components.V2FloatingNavBar
import com.nutrilearn.app.ui.components.V2FloatingNavItem
import com.nutrilearn.app.ui.sensors.ShakeToAiVisionEffect
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nutrilearn.app.data.local.seed.FoodFactCatalog
import com.nutrilearn.app.di.AppContainer
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.FoodFactDeepDive
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.ui.components.DailyFoodFactDialog
import com.nutrilearn.app.ui.components.rememberReducedMotionEnabled
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.theme.LocalExperimentalUiV2
import kotlinx.coroutines.launch
import com.nutrilearn.app.ui.learn.LearnScreen
import com.nutrilearn.app.ui.learn.LearnViewModel
import com.nutrilearn.app.ui.learn.NutrientDetailScreen
import com.nutrilearn.app.ui.learn.NutrientDetailViewModel
import com.nutrilearn.app.ui.logfood.LogFoodScreen
import com.nutrilearn.app.ui.logfood.LogFoodViewModel
import com.nutrilearn.app.ui.logfood.barcode.BarcodeScannerScreen
import com.nutrilearn.app.ui.logfood.barcode.BarcodeScannerViewModel
import com.nutrilearn.app.ui.logfood.vision.MealVisionScreen
import com.nutrilearn.app.ui.logfood.vision.MealVisionViewModel
import com.nutrilearn.app.ui.profile.ProfileScreen
import com.nutrilearn.app.ui.profile.ProfileViewModel
import com.nutrilearn.app.ui.today.TodayScreen
import com.nutrilearn.app.ui.today.TodayViewModel
import com.nutrilearn.app.ui.trends.TrendsScreen
import com.nutrilearn.app.ui.trends.TrendsViewModel
import com.nutrilearn.app.ui.widget.WidgetIntents
import java.time.LocalDate

private enum class BottomTab(
    val route: String,
    val labelEn: String,
    val labelDe: String,
    val icon: ImageVector
) {
    TODAY("today", "Today", "Heute", Icons.Filled.Today),
    LOG_FOOD("log_food", "Log", "Erfassen", Icons.Filled.AddCircle),
    TRENDS("trends", "Trends", "Trends", Icons.Filled.ShowChart),
    LEARN("learn", "Learn", "Lernen", Icons.Filled.MenuBook);

    fun label(language: AppLanguage): String =
        if (language == AppLanguage.GERMAN) labelDe else labelEn
}

object Routes {
    const val PROFILE = "profile"
    const val BARCODE_SCANNER = "barcode_scanner"
    const val MEAL_VISION = "meal_vision"
    const val NUTRIENT_DETAIL = "nutrient_detail/{nutrientId}"
    fun nutrientDetail(type: NutrientType): String = "nutrient_detail/${type.name}"
}

@Composable
fun NutriLearnAppShell(
    appContainer: AppContainer,
    pendingWidgetRoute: String? = null,
    onConsumeWidgetRoute: () -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = BottomTab.entries.any { it.route == currentRoute }
    var openSuggestionsTrigger by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val profile by appContainer.userPreferencesRepository
        .observeUserProfile()
        .collectAsStateWithLifecycle(initialValue = null)
    val todayEpochDay = remember { LocalDate.now().toEpochDay() }
    var popupDismissedLocally by remember(todayEpochDay) { mutableStateOf(false) }
    var launchedViaQuickShortcut by remember { mutableStateOf(false) }
    var popupDeepDive by remember(todayEpochDay) { mutableStateOf<FoodFactDeepDive?>(null) }
    var popupDeepDiveLoading by remember(todayEpochDay) { mutableStateOf(false) }
    var popupDeepDiveError by remember(todayEpochDay) { mutableStateOf<String?>(null) }

    LaunchedEffect(pendingWidgetRoute) {
        val target = pendingWidgetRoute ?: return@LaunchedEffect
        if (target != WidgetIntents.ROUTE_TODAY) {
            launchedViaQuickShortcut = true
        }
        appContainer.selectedDayStore.selectDay(LocalDate.now().toEpochDay())
        when {
            target == WidgetIntents.ROUTE_TODAY -> {
                navController.navigate(BottomTab.TODAY.route) {
                    popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                    launchSingleTop = true
                }
            }
            target == WidgetIntents.ROUTE_LEARN -> {
                navController.navigate(BottomTab.LEARN.route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            target == WidgetIntents.ROUTE_TODAY_SUGGESTIONS -> {
                navController.navigate(BottomTab.TODAY.route) {
                    popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                    launchSingleTop = true
                }
                openSuggestionsTrigger += 1
            }
            target == WidgetIntents.ROUTE_LOG_FOOD -> {
                navController.navigate(BottomTab.LOG_FOOD.route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            target == WidgetIntents.ROUTE_BARCODE_SCANNER -> {
                navController.navigate(Routes.BARCODE_SCANNER) {
                    launchSingleTop = true
                }
            }
            target == WidgetIntents.ROUTE_MEAL_VISION -> {
                navController.navigate(Routes.MEAL_VISION) {
                    launchSingleTop = true
                }
            }
            target.startsWith(WidgetIntents.ROUTE_NUTRIENT_PREFIX) -> {
                val nutrientName = target.removePrefix(WidgetIntents.ROUTE_NUTRIENT_PREFIX)
                val nutrientType = runCatching { NutrientType.valueOf(nutrientName) }.getOrNull()
                if (nutrientType != null) {
                    navController.navigate(Routes.nutrientDetail(nutrientType)) {
                        launchSingleTop = true
                    }
                }
            }
        }
        onConsumeWidgetRoute()
    }

    val isV2 = LocalExperimentalUiV2.current
    val reducedMotion = rememberReducedMotionEnabled()
    var floatingNavMinimized by remember { mutableStateOf(false) }

    // Restore floating nav cleanly whenever switching tabs
    LaunchedEffect(currentRoute) {
        floatingNavMinimized = false
    }

    // Only react to direct finger drag (UserInput), ignoring fling momentum (SideEffect)
    val navScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    if (available.y < -8f) {
                        floatingNavMinimized = true
                    } else if (available.y > 8f) {
                        floatingNavMinimized = false
                    }
                }
                return Offset.Zero
            }
        }
    }

    // Foreground-only calibrated Shake-to-Open AI Meal Vision (suppressed inside camera/scanner screens)
    val isCameraOrScannerRoute = currentRoute == Routes.MEAL_VISION || currentRoute == Routes.BARCODE_SCANNER
    ShakeToAiVisionEffect(
        enabled = profile?.shakeForAiVision == true && profile?.onboardingCompleted == true,
        suppressed = isCameraOrScannerRoute,
        onShakeTriggered = {
            navController.navigate(Routes.MEAL_VISION) {
                launchSingleTop = true
            }
        }
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showBottomBar && !isV2) {
                    val lang = LocalAppLanguage.current
                    NavigationBar {
                        val currentDestination = backStackEntry?.destination
                        BottomTab.entries.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            val tabLabel = tab.label(lang)
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = tabLabel) },
                                label = { Text(tabLabel) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            CompositionLocalProvider(
                LocalV2NavScrollConnection provides if (isV2 && showBottomBar) navScrollConnection else null
            ) {
                NavHost(
                    navController = navController,
                    startDestination = BottomTab.TODAY.route,
                    enterTransition = {
                        if (isV2 && !reducedMotion) {
                            fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                                scaleIn(initialScale = 0.97f, animationSpec = tween(200, easing = FastOutSlowInEasing))
                        } else if (isV2) {
                            fadeIn(tween(120))
                        } else {
                            EnterTransition.None
                        }
                    },
                    exitTransition = {
                        if (isV2 && !reducedMotion) {
                            fadeOut(tween(150, easing = FastOutSlowInEasing))
                        } else if (isV2) {
                            fadeOut(tween(100))
                        } else {
                            ExitTransition.None
                        }
                    },
                    popEnterTransition = {
                        if (isV2 && !reducedMotion) {
                            fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                                scaleIn(initialScale = 0.98f, animationSpec = tween(200, easing = FastOutSlowInEasing))
                        } else if (isV2) {
                            fadeIn(tween(120))
                        } else {
                            EnterTransition.None
                        }
                    },
                    popExitTransition = {
                        if (isV2 && !reducedMotion) {
                            fadeOut(tween(160, easing = FastOutSlowInEasing)) +
                                scaleOut(targetScale = 0.97f, animationSpec = tween(160, easing = FastOutSlowInEasing))
                        } else if (isV2) {
                            fadeOut(tween(100))
                        } else {
                            ExitTransition.None
                        }
                    },
                    modifier = Modifier
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                ) {
            composable(BottomTab.TODAY.route) {
                val vm: TodayViewModel = viewModel(
                    factory = TodayViewModel.Factory(
                        appContainer.mealLogRepository,
                        appContainer.foodRepository,
                        appContainer.aiMealSuggestionRepository,
                        appContainer.userPreferencesRepository,
                        appContainer.mealVisionRepository,
                        appContainer.healthConnectRepository,
                        appContainer.selectedDayStore
                    )
                )
                TodayScreen(
                    viewModel = vm,
                    openSuggestionsTrigger = openSuggestionsTrigger,
                    onSuggestionsTriggerConsumed = { openSuggestionsTrigger = 0 },
                    onNutrientClick = { type -> navController.navigate(Routes.nutrientDetail(type)) },
                    onQuickLogClick = {
                        navController.navigate(BottomTab.LOG_FOOD.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenBarcodeScanner = { navController.navigate(Routes.BARCODE_SCANNER) },
                    onOpenMealVision = { navController.navigate(Routes.MEAL_VISION) },
                    onOpenProfile = {
                        navController.navigate(Routes.PROFILE) {
                            launchSingleTop = true
                        }
                    },
                    onOpenTrends = {
                        navController.navigate(BottomTab.TRENDS.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(BottomTab.TRENDS.route) {
                val vm: TrendsViewModel = viewModel(
                    factory = TrendsViewModel.Factory(
                        appContainer.mealLogRepository,
                        appContainer.learningRepository
                    )
                )
                TrendsScreen(
                    viewModel = vm,
                    onOpenNutrient = { type -> navController.navigate(Routes.nutrientDetail(type)) },
                    onOpenSmartMeals = {
                        appContainer.selectedDayStore.selectDay(LocalDate.now().toEpochDay())
                        navController.navigate(BottomTab.TODAY.route) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                            launchSingleTop = true
                        }
                        openSuggestionsTrigger += 1
                    },
                    onOpenProfile = {
                        navController.navigate(Routes.PROFILE) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(BottomTab.LOG_FOOD.route) {
                val vm: LogFoodViewModel = viewModel(
                    factory = LogFoodViewModel.Factory(
                        appContainer.foodRepository,
                        appContainer.mealLogRepository,
                        appContainer.selectedDayStore
                    )
                )
                LogFoodScreen(
                    viewModel = vm,
                    onOpenBarcodeScanner = { navController.navigate(Routes.BARCODE_SCANNER) },
                    onOpenMealVision = { navController.navigate(Routes.MEAL_VISION) },
                    onOpenProfile = {
                        navController.navigate(Routes.PROFILE) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Routes.BARCODE_SCANNER) {
                val vm: BarcodeScannerViewModel = viewModel(
                    factory = BarcodeScannerViewModel.Factory(
                        appContainer.barcodeRepository,
                        appContainer.foodRepository,
                        appContainer.mealLogRepository,
                        appContainer.selectedDayStore
                    )
                )
                BarcodeScannerScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.MEAL_VISION) {
                val vm: MealVisionViewModel = viewModel(
                    factory = MealVisionViewModel.Factory(
                        appContainer.mealVisionRepository,
                        appContainer.mealLogRepository,
                        appContainer.userPreferencesRepository,
                        appContainer.selectedDayStore
                    )
                )
                MealVisionScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onMealLogged = {
                        navController.navigate(BottomTab.TODAY.route) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(BottomTab.LEARN.route) {
                val vm: LearnViewModel = viewModel(
                    factory = LearnViewModel.Factory(
                        learningRepository = appContainer.learningRepository,
                        mealLogRepository = appContainer.mealLogRepository,
                        userPreferencesRepository = appContainer.userPreferencesRepository,
                        foodFactDeepDiveRepository = appContainer.foodFactDeepDiveRepository,
                        selectedDayStore = appContainer.selectedDayStore
                    )
                )
                LearnScreen(
                    viewModel = vm,
                    onOpenNutrient = { type -> navController.navigate(Routes.nutrientDetail(type)) },
                    onOpenProfile = {
                        navController.navigate(Routes.PROFILE) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(
                route = Routes.NUTRIENT_DETAIL,
                arguments = listOf(navArgument("nutrientId") { type = NavType.StringType })
            ) { entry ->
                val rawId = entry.arguments?.getString("nutrientId")
                val nutrientType = rawId?.let { runCatching { NutrientType.valueOf(it) }.getOrNull() }
                    ?: NutrientType.VITAMIN_C
                val vm: NutrientDetailViewModel = viewModel(
                    key = "detail_${nutrientType.name}",
                    factory = NutrientDetailViewModel.Factory(
                        nutrientType = nutrientType,
                        learningRepository = appContainer.learningRepository,
                        foodRepository = appContainer.foodRepository,
                        mealLogRepository = appContainer.mealLogRepository,
                        selectedDayStore = appContainer.selectedDayStore
                    )
                )
                NutrientDetailScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.PROFILE) {
                val vm: ProfileViewModel = viewModel(
                    factory = ProfileViewModel.Factory(
                        appContainer.userPreferencesRepository,
                        appContainer.mealLogRepository,
                        appContainer.learningRepository,
                        appContainer.mealVisionRepository,
                        appContainer.backupRepository,
                        appContainer.cloudSyncRepository,
                        appContainer.healthConnectRepository
                    )
                )
                ProfileScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }
        }
            }
        }

        if (showBottomBar && isV2) {
            val lang = LocalAppLanguage.current
            val currentDestination = backStackEntry?.destination
            val navItems = remember(lang) {
                BottomTab.entries.map { tab ->
                    V2FloatingNavItem(
                        route = tab.route,
                        label = tab.label(lang),
                        icon = tab.icon
                    )
                }
            }
            val selectedTabIndex = BottomTab.entries.indexOfFirst { tab ->
                currentDestination?.hierarchy?.any { it.route == tab.route } == true
            }.coerceAtLeast(0)
            V2FloatingNavBar(
                items = navItems,
                selectedIndex = selectedTabIndex,
                minimized = floatingNavMinimized,
                onSelect = { item ->
                    floatingNavMinimized = false
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    // Once-per-day Daily Food Fact popup on normal app open (never interrupts onboarding or quick-action widget shortcuts)
    val loadedProfile = profile
    val shouldShowDailyFactPopup = loadedProfile != null &&
        loadedProfile.onboardingCompleted &&
        loadedProfile.showDailyFoodFactPopup &&
        loadedProfile.lastSeenFoodFactEpochDay != todayEpochDay &&
        !popupDismissedLocally &&
        !launchedViaQuickShortcut &&
        pendingWidgetRoute == null &&
        currentRoute == BottomTab.TODAY.route

    if (shouldShowDailyFactPopup && loadedProfile != null) {
        val factLang = loadedProfile.language
        val todaysFact = remember(todayEpochDay, factLang) {
            FoodFactCatalog.factForEpochDay(todayEpochDay, factLang)
        }
        LaunchedEffect(todaysFact.id, factLang) {
            popupDeepDive = appContainer.foodFactDeepDiveRepository.getCached(todaysFact.id, factLang)
        }
        DailyFoodFactDialog(
            fact = todaysFact,
            deepDive = popupDeepDive?.takeIf { it.factId == todaysFact.id && it.languageCode == factLang.code },
            isDeepDiveLoading = popupDeepDiveLoading,
            deepDiveError = popupDeepDiveError,
            onRequestDeepDive = {
                if (popupDeepDiveLoading) return@DailyFoodFactDialog
                popupDeepDiveLoading = true
                popupDeepDiveError = null
                scope.launch {
                    appContainer.foodFactDeepDiveRepository.generateDeepDive(todaysFact, factLang).fold(
                        onSuccess = { dd ->
                            popupDeepDive = dd
                            popupDeepDiveLoading = false
                        },
                        onFailure = { err ->
                            popupDeepDiveLoading = false
                            popupDeepDiveError = if (factLang == AppLanguage.GERMAN) {
                                "Vertiefung fehlgeschlagen: ${err.localizedMessage ?: "Netzwerkfehler"}"
                            } else {
                                "Deep-dive failed: ${err.localizedMessage ?: "network error"}"
                            }
                        }
                    )
                }
            },
            onOpenNutrient = { type ->
                navController.navigate(Routes.nutrientDetail(type)) {
                    launchSingleTop = true
                }
            },
            onDismiss = {
                popupDismissedLocally = true
                scope.launch {
                    appContainer.userPreferencesRepository.markFoodFactSeenForDay(todayEpochDay)
                }
            }
        )
    }
}
