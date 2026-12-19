package com.niteshkumarjha.apps.miniai.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.niteshkumarjha.apps.miniai.data.inference.OnnxInferenceEngine
import com.niteshkumarjha.apps.miniai.domain.repositories.ExperimentRepository
import com.niteshkumarjha.apps.miniai.domain.repositories.ModelRepository
import com.niteshkumarjha.apps.miniai.presentation.components.AppBottomBar
import com.niteshkumarjha.apps.miniai.presentation.components.AppTopBar
import com.niteshkumarjha.apps.miniai.presentation.screens.comparison.ModelComparisonScreen
import com.niteshkumarjha.apps.miniai.presentation.screens.comparison.ModelComparisonViewModel
import com.niteshkumarjha.apps.miniai.presentation.screens.dashboard.DashboardScreen
import com.niteshkumarjha.apps.miniai.presentation.screens.dashboard.DashboardViewModel
import com.niteshkumarjha.apps.miniai.presentation.screens.history.HistoryScreen
import com.niteshkumarjha.apps.miniai.presentation.screens.history.HistoryViewModel
import com.niteshkumarjha.apps.miniai.presentation.screens.models.ModelManagerScreen
import com.niteshkumarjha.apps.miniai.presentation.screens.models.ModelManagerViewModel
import com.niteshkumarjha.apps.miniai.presentation.screens.playground.PlaygroundScreen
import com.niteshkumarjha.apps.miniai.presentation.screens.playground.PlaygroundViewModel
import com.niteshkumarjha.apps.miniai.presentation.screens.settings.SettingsScreen

@Composable
fun AppNavigation(
    modelRepository: ModelRepository,
    experimentRepository: ExperimentRepository,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val currentScreenTitle = when (currentRoute) {
        Screen.Dashboard.route -> "Dashboard"
        Screen.Models.route -> "Model Manager"
        Screen.Playground.route -> "Model Playground"
        Screen.History.route -> "Experiment History"
        Screen.Comparison.route -> "Model Comparison"
        Screen.Settings.route -> "Settings"
        else -> "MiniAI Lab"
    }

    Scaffold(
        topBar = { AppTopBar(title = currentScreenTitle) },
        bottomBar = {
            AppBottomBar(
                currentRoute = currentRoute,
                onNavigate = { screen ->
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                val viewModel = DashboardViewModel(modelRepository, experimentRepository)
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigate = { screen ->
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Screen.Models.route) {
                val viewModel = ModelManagerViewModel(modelRepository)
                ModelManagerScreen(viewModel = viewModel)
            }

            composable(Screen.Playground.route) {
                val inferenceEngine = OnnxInferenceEngine()
                val viewModel = PlaygroundViewModel(modelRepository, experimentRepository, inferenceEngine)
                PlaygroundScreen(viewModel = viewModel)
            }

            composable(Screen.History.route) {
                val viewModel = HistoryViewModel(experimentRepository)
                HistoryScreen(viewModel = viewModel)
            }

            composable(Screen.Comparison.route) {
                val viewModel = ModelComparisonViewModel(modelRepository)
                ModelComparisonScreen(viewModel = viewModel)
            }

            composable(Screen.Settings.route) {
                SettingsScreen()
            }
        }
    }
}
