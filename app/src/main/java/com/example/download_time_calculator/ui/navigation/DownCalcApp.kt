package com.example.download_time_calculator.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.download_time_calculator.domain.model.CalculationMode
import com.example.download_time_calculator.ui.components.SplashIntroOverlay
import com.example.download_time_calculator.ui.components.triggerIfEnabled
import com.example.download_time_calculator.ui.screens.CalculatorsHubScreen
import com.example.download_time_calculator.ui.screens.HistoryScreen
import com.example.download_time_calculator.ui.screens.HomeScreen
import com.example.download_time_calculator.ui.screens.SettingsScreen
import com.example.download_time_calculator.ui.screens.calculators.BatchCalculatorScreen
import com.example.download_time_calculator.ui.screens.calculators.CapacityFinderScreen
import com.example.download_time_calculator.ui.screens.calculators.DeadlineScreen
import com.example.download_time_calculator.ui.screens.calculators.PauseResumeScreen
import com.example.download_time_calculator.ui.screens.calculators.SpeedComparisonScreen
import com.example.download_time_calculator.ui.screens.calculators.SpeedConverterScreen
import com.example.download_time_calculator.ui.screens.calculators.SpeedFinderScreen
import com.example.download_time_calculator.ui.screens.calculators.SpeedRangeScreen
import com.example.download_time_calculator.ui.screens.calculators.SpeedSimulatorScreen
import com.example.download_time_calculator.ui.theme.DownCalcTheme
import com.example.download_time_calculator.ui.viewmodel.DownCalcViewModel

private object Routes {
    const val HOME = "home"
    const val CALCULATORS = "calculators"
    const val HISTORY = "history"
    const val SETTINGS = "settings"

    fun calculatorDetail(mode: CalculationMode): String = "calc/${mode.name}"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomTab(Routes.CALCULATORS, "Calculators", Icons.Filled.Calculate, Icons.Outlined.Calculate),
    BottomTab(Routes.HISTORY, "History", Icons.Filled.History, Icons.Outlined.History),
    BottomTab(Routes.SETTINGS, "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
)

@Composable
fun DownCalcApp(
    viewModel: DownCalcViewModel = viewModel()
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val haptics = LocalHapticFeedback.current
    var showSplash by rememberSaveable { mutableStateOf(true) }

    DownCalcTheme(darkTheme = prefs.darkTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                NavigationBar(
                    containerColor = DownCalcTheme.colors.secondaryBackground,
                    contentColor = DownCalcTheme.colors.primaryText
                ) {
                    bottomTabs.forEach { tab ->
                        val isCalcChild = tab.route == Routes.CALCULATORS &&
                            currentDestination?.route?.startsWith("calc/") == true
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true || isCalcChild

                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                                if (isCalcChild && tab.route == Routes.CALCULATORS) {
                                    navController.popBackStack(Routes.CALCULATORS, inclusive = false)
                                } else {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DownCalcTheme.colors.primaryAccent,
                                selectedTextColor = DownCalcTheme.colors.primaryAccent,
                                indicatorColor = DownCalcTheme.colors.primaryAccent.copy(alpha = 0.16f),
                                unselectedIconColor = DownCalcTheme.colors.secondaryText,
                                unselectedTextColor = DownCalcTheme.colors.secondaryText
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.HOME
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        viewModel = viewModel,
                        contentPadding = innerPadding,
                        onOpenSpeedRange = {
                            navController.navigate(Routes.calculatorDetail(CalculationMode.SPEED_RANGE))
                        }
                    )
                }
                composable(Routes.CALCULATORS) {
                    CalculatorsHubScreen(
                        contentPadding = innerPadding,
                        onSelectMode = { mode ->
                            navController.navigate(Routes.calculatorDetail(mode))
                        }
                    )
                }
                composable(Routes.HISTORY) {
                    HistoryScreen(
                        viewModel = viewModel,
                        contentPadding = innerPadding,
                        onReuseMode = { mode ->
                            if (mode == CalculationMode.DOWNLOAD_TIME) {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            } else {
                                navController.navigate(Routes.calculatorDetail(mode))
                            }
                        }
                    )
                }
                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        viewModel = viewModel,
                        contentPadding = innerPadding
                    )
                }

                composable(Routes.calculatorDetail(CalculationMode.SPEED_RANGE)) {
                    SpeedRangeScreen(
                        viewModel = viewModel,
                        contentPadding = innerPadding,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Routes.calculatorDetail(CalculationMode.SPEED_FINDER)) {
                    SpeedFinderScreen(
                        viewModel = viewModel,
                        contentPadding = innerPadding,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Routes.calculatorDetail(CalculationMode.TIME_FINDER)) {
                    CapacityFinderScreen(
                        viewModel = viewModel,
                        contentPadding = innerPadding,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Routes.calculatorDetail(CalculationMode.BATCH)) {
                    BatchCalculatorScreen(
                        viewModel = viewModel,
                        contentPadding = innerPadding,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Routes.calculatorDetail(CalculationMode.SIMULATOR)) {
                    SpeedSimulatorScreen(
                        viewModel = viewModel,
                        contentPadding = innerPadding,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Routes.calculatorDetail(CalculationMode.CONVERTER)) {
                    SpeedConverterScreen(
                        viewModel = viewModel,
                        contentPadding = innerPadding,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Routes.calculatorDetail(CalculationMode.PAUSE_RESUME)) {
                    PauseResumeScreen(
                        viewModel = viewModel,
                        contentPadding = innerPadding,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Routes.calculatorDetail(CalculationMode.DEADLINE)) {
                    DeadlineScreen(
                        viewModel = viewModel,
                        contentPadding = innerPadding,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Routes.calculatorDetail(CalculationMode.COMPARISON)) {
                    SpeedComparisonScreen(
                        viewModel = viewModel,
                        contentPadding = innerPadding,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }

            SplashIntroOverlay(
                visible = showSplash,
                onFinished = { showSplash = false }
            )
        }
    }
}
