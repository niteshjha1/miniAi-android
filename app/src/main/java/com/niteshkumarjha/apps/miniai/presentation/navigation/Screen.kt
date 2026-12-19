package com.niteshkumarjha.apps.miniai.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    data object Models : Screen("models", "Models", Icons.Default.Memory)
    data object Playground : Screen("playground", "Playground", Icons.Default.PlayArrow)
    data object History : Screen("history", "History", Icons.Default.History)
    data object Comparison : Screen("comparison", "Compare", Icons.Default.Compare)
    data object Settings : Screen("settings", "Settings", Icons.Default.Settings)

    companion object {
        val bottomNavItems get() = listOf(Dashboard, Models, Playground, History, Comparison, Settings)
    }
}
