package com.upchiapas.kt_demohilt.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.upchiapas.kt_demohilt.features.auth.presentation.screens.LoginScreen
import com.upchiapas.kt_demohilt.features.auth.presentation.screens.RegisterScreen
import com.upchiapas.kt_demohilt.features.auth.presentation.viewmodels.SessionViewModel
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.DashboardScreen
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.DiscoverScreen
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.HistoryScreen
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.LiveMapScreen
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.PermissionsScreen
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.ProfileScreen
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.RouteSummaryScreen
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.SavePlaceScreen
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.StatsScreen
import com.upchiapas.kt_demohilt.features.contact.presentation.screens.ContactScreen
import com.upchiapas.kt_demohilt.features.businesspartner.presentation.screens.BpDashboardScreen
import com.upchiapas.kt_demohilt.features.businesspartner.presentation.screens.CreateOfferScreen

@Composable
fun AppNavHost(
    sessionViewModel: SessionViewModel = hiltViewModel(),
) {
    val navController = rememberNavController()
    val session by sessionViewModel.session.collectAsStateWithLifecycle()

    // Redirección por sesión: logout/401 -> Login; sesión activa en pantalla de auth -> Dashboard.
    LaunchedEffect(session) {
        val route = navController.currentBackStackEntry?.destination?.route ?: return@LaunchedEffect
        when {
            session == null && route != Routes.LOGIN && route != Routes.REGISTER -> {
                navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
            }
            session != null && (route == Routes.LOGIN || route == Routes.REGISTER) -> {
                navController.navigate(Routes.PERMISSIONS) { popUpTo(0) { inclusive = true } }
            }
        }
    }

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
        composable(Routes.REGISTER) {
            RegisterScreen(
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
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
        composable(Routes.CONTACT) {
            ContactScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.BP_DASHBOARD) {
            BpDashboardScreen(onNavigate = { route -> navController.navigate(route) })
        }
        composable(Routes.CREATE_OFFER) {
            CreateOfferScreen(onBack = { navController.popBackStack() })
        }
    }
}
