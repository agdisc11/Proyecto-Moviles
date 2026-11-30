package com.upchiapas.kt_demohilt.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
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
import com.upchiapas.kt_demohilt.ui.components.navigation.AndaraBottomBar
import com.upchiapas.kt_demohilt.ui.components.navigation.AndaraTab
import com.upchiapas.kt_demohilt.ui.theme.Spacing
import com.upchiapas.kt_demohilt.features.explorer.presentation.screens.PlaceDetailScreen



private val TAB_BY_ROUTE = mapOf(
    Routes.DASHBOARD to AndaraTab.Home,
    Routes.DISCOVER to AndaraTab.Discover,
    Routes.STATS to AndaraTab.Stats,
    Routes.PROFILE to AndaraTab.Profile,
)

private fun AndaraTab.route(): String = when (this) {
    AndaraTab.Home -> Routes.DASHBOARD
    AndaraTab.Discover -> Routes.DISCOVER
    AndaraTab.Stats -> Routes.STATS
    AndaraTab.Profile -> Routes.PROFILE
}

@Composable
fun AppNavHost(
    pendingOfferId: Long? = null,
    onOfferOpened: () -> Unit = {},
    sessionViewModel: SessionViewModel = hiltViewModel(),
) {
    val navController = rememberNavController()
    val session by sessionViewModel.session.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val selectedTab = TAB_BY_ROUTE[backStackEntry?.destination?.route]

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

    // Push de oferta: con sesión iniciada se abre el detalle de la oferta tocada.
    // Espera a salir de Login/Registro/Permisos para no competir con la redirección de sesión.
    val currentRoute = backStackEntry?.destination?.route
    LaunchedEffect(pendingOfferId, session, currentRoute) {
        val offerId = pendingOfferId ?: return@LaunchedEffect
        if (session == null || currentRoute in setOf(null, Routes.LOGIN, Routes.REGISTER, Routes.PERMISSIONS)) return@LaunchedEffect
        navController.navigate(Routes.placeDetail(Routes.KIND_OFFER, offerId))
        onOfferOpened()
    }

    // Con barra visible se reserva espacio abajo para que no tape el contenido.
    val navHostModifier = if (selectedTab != null) {
        Modifier.navigationBarsPadding().padding(bottom = Spacing.bottomBarClearance)
    } else {
        Modifier
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Routes.LOGIN,
                modifier = navHostModifier,
            ) {
                composable(Routes.LOGIN) {
                    LoginScreen(
                        onNavigate = { route ->
                            navController.navigate(route) {
                                // Registro se apila sobre Login para que Atrás regrese aquí.
                                if (route != Routes.REGISTER) popUpTo(Routes.LOGIN) { inclusive = true }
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
                    DiscoverScreen(
                        onBack = { navController.popBackStack() },
                        onNavigate = { route -> navController.navigate(route) },
                    )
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
                    SavePlaceScreen(
                        // Se saca Guardar lugar de la pila: si no, al volver reabre Historial en bucle.
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(Routes.SAVE_PLACE) { inclusive = true }
                            }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(Routes.HISTORY) {
                    HistoryScreen(
                        onBack = { navController.popBackStack() },
                        onNavigate = { route -> navController.navigate(route) },
                    )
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
                composable(
                    route = Routes.PLACE_DETAIL,
                    arguments = listOf(
                        navArgument("kind") { type = NavType.StringType },
                        navArgument("id") { type = NavType.LongType },
                    ),
                ) {
                    PlaceDetailScreen(onBack = { navController.popBackStack() })
                }
            }

            if (selectedTab != null) {
                AndaraBottomBar(
                    selected = selectedTab,
                    onTabSelected = { tab ->
                        navController.navigate(tab.route()) {
                            popUpTo(Routes.DASHBOARD) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onRouteButtonClick = { navController.navigate(Routes.LIVE_MAP) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp),
                )
            }
        }
    }
}