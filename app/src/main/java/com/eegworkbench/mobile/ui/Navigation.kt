package com.eegworkbench.mobile.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.eegworkbench.mobile.ui.screens.HomeScreen
import com.eegworkbench.mobile.ui.screens.MonitorScreen
import com.eegworkbench.mobile.ui.screens.ValidationScreen

/**
 * Navigation routes for the app.
 */
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Monitor : Screen("monitor")
    object Validation : Screen("validation")
}

/**
 * Main navigation host for the app.
 */
@Composable
fun EEGWorkbenchNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToMonitor = {
                    navController.navigate(Screen.Monitor.route)
                }
            )
        }

        composable(Screen.Monitor.route) {
            MonitorScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToValidation = {
                    navController.navigate(Screen.Validation.route)
                }
            )
        }

        composable(Screen.Validation.route) {
            ValidationScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
