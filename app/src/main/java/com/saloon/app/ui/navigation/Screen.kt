package com.saloon.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    object Pin  : Screen("pin")
    object Main : Screen("main")
}

enum class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    Home(
        route = "home",
        label = "Check-In",
        icon = Icons.Default.ContentCut
    ),
    Manage(
        route = "manage",
        label = "Manage",
        icon = Icons.Default.Inventory2
    ),
    Dashboard(
        route = "dashboard",
        label = "Dashboard",
        icon = Icons.AutoMirrored.Filled.ShowChart
    ),
    History(
        route = "history",
        label = "History",
        icon = Icons.Default.History
    ),
    Settings(
        route = "settings",
        label = "Settings",
        icon = Icons.Default.Settings
    )
}
