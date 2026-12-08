package com.nutrilearn.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nutrilearn.app.di.AppContainer
import com.nutrilearn.app.domain.model.NutrientType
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

private enum class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    TODAY("today", "Today", Icons.Filled.Today),
    LOG_FOOD("log_food", "Log Food", Icons.Filled.AddCircle),
    LEARN("learn", "Learn", Icons.Filled.MenuBook),
    PROFILE("profile", "Profile", Icons.Filled.Person)
}

object Routes {
    const val BARCODE_SCANNER = "barcode_scanner"
    const val MEAL_VISION = "meal_vision"
    const val NUTRIENT_DETAIL = "nutrient_detail/{nutrientId}"
    fun nutrientDetail(type: NutrientType): String = "nutrient_detail/${type.name}"
}

@Composable
fun NutriLearnAppShell(appContainer: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = BottomTab.entries.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    val currentDestination = backStackEntry?.destination
                    BottomTab.entries.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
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
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomTab.TODAY.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomTab.TODAY.route) {
                val vm: TodayViewModel = viewModel(
                    factory = TodayViewModel.Factory(
                        appContainer.mealLogRepository,
                        appContainer.foodRepository,
                        appContainer.aiMealSuggestionRepository,
                        appContainer.userPreferencesRepository,
                        appContainer.mealVisionRepository,
                        appContainer.selectedDayStore
                    )
                )
                TodayScreen(
                    viewModel = vm,
                    onNutrientClick = { type -> navController.navigate(Routes.nutrientDetail(type)) },
                    onQuickLogClick = {
                        navController.navigate(BottomTab.LOG_FOOD.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenProfile = {
                        navController.navigate(BottomTab.PROFILE.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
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
                    onOpenMealVision = { navController.navigate(Routes.MEAL_VISION) }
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
                        appContainer.learningRepository,
                        appContainer.mealLogRepository,
                        appContainer.selectedDayStore
                    )
                )
                LearnScreen(
                    viewModel = vm,
                    onOpenNutrient = { type -> navController.navigate(Routes.nutrientDetail(type)) }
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

            composable(BottomTab.PROFILE.route) {
                val vm: ProfileViewModel = viewModel(
                    factory = ProfileViewModel.Factory(
                        appContainer.userPreferencesRepository,
                        appContainer.mealLogRepository,
                        appContainer.learningRepository,
                        appContainer.mealVisionRepository
                    )
                )
                ProfileScreen(viewModel = vm)
            }
        }
    }
}
