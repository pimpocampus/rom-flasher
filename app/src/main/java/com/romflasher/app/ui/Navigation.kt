package com.romflasher.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.romflasher.app.ui.screens.*

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object RomBrowser : Screen("roms")
    object Flash : Screen("flash/{romId}") {
        fun createRoute(romId: String) = "flash/$romId"
    }
    object Recovery : Screen("recovery")
    object Root : Screen("root")
    object Backup : Screen("backup")
    object Settings : Screen("settings")
    object Premium : Screen("premium")
}

@Composable
fun RomFlasherNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToRoms = { navController.navigate(Screen.RomBrowser.route) },
                onNavigateToRecovery = { navController.navigate(Screen.Recovery.route) },
                onNavigateToRoot = { navController.navigate(Screen.Root.route) },
                onNavigateToBackup = { navController.navigate(Screen.Backup.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(Screen.RomBrowser.route) {
            RomBrowserScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToFlash = { romId ->
                    navController.navigate(Screen.Flash.createRoute(romId))
                },
                onNavigateToPremium = { navController.navigate(Screen.Premium.route) }
            )
        }

        composable(Screen.Flash.route) { backStackEntry ->
            val romId = backStackEntry.arguments?.getString("romId") ?: ""
            FlashScreen(
                romId = romId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Recovery.route) {
            RecoveryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Root.route) {
            RootScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Backup.route) {
            BackupScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPremium = { navController.navigate(Screen.Premium.route) }
            )
        }

        composable(Screen.Premium.route) {
            PremiumScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
