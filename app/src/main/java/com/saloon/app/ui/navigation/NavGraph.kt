package com.saloon.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.saloon.app.ui.screens.dashboard.DashboardScreen
import com.saloon.app.ui.screens.history.HistoryScreen
import com.saloon.app.ui.screens.home.HomeScreen
import com.saloon.app.ui.screens.manage.ManageScreen
import com.saloon.app.ui.screens.pin.PinScreen
import com.saloon.app.ui.screens.settings.SettingsScreen

@Composable
fun SaloonNavGraph() {
    val rootNavController = rememberNavController()

    NavHost(
        navController = rootNavController,
        startDestination = Screen.Pin.route
    ) {
        composable(Screen.Pin.route) {
            PinScreen(
                onUnlocked = {
                    rootNavController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Pin.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Main.route) {
            MainScaffold()
        }
    }
}

@Composable
private fun MainScaffold() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                BottomNavItem.entries.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primary,
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavItem.Home.route)      { HomeScreen() }
            composable(BottomNavItem.Manage.route)    { ManageScreen() }
            composable(BottomNavItem.Dashboard.route) { DashboardScreen() }
            composable(BottomNavItem.History.route)   { HistoryScreen() }
            composable(BottomNavItem.Settings.route)  { SettingsScreen() }
        }
    }
}
