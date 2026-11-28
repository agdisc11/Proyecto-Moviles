package com.upchiapas.kt_demohilt.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.DashboardScreen
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.DiscoverScreen
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.HistoryScreen
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.LiveMapScreen
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.LoginScreen
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.PermissionsScreen
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.ProfileScreen
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.RouteSummaryScreen
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.SavePlaceScreen
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.StatsScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.PERMISSIONS) {
            PermissionsScreen(
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.DASHBOARD) {
            DashboardScreen(onNavigate = { route -> navController.navigate(route) })
        }
        composable(Routes.DISCOVER) {
            DiscoverScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.LIVE_MAP) {
            LiveMapScreen(onNavigate = { route -> navController.navigate(route) })
        }
        composable(
            route = Routes.ROUTE_SUMMARY,
            arguments = listOf(navArgument("routeId") { type = NavType.LongType }),
        ) {
            RouteSummaryScreen(
                onNavigate = { route ->
                    navController.navigate(route) { popUpTo(Routes.DASHBOARD) }
                },
            )
        }
        composable(Routes.SAVE_PLACE) {
            SavePlaceScreen(onNavigate = { route -> navController.navigate(route) })
        }
        composable(Routes.HISTORY) {
            HistoryScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.STATS) {
            StatsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onNavigate = { route -> navController.navigate(route) },
                onBack = { navController.popBackStack() },
            )
        }
    }
}
