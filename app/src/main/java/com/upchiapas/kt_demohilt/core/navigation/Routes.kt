package com.upchiapas.kt_demohilt.core.navigation

/** Rutas de navegación de Andara (Explorer). */
object Routes {
    const val LOGIN = "login"
    const val PERMISSIONS = "permissions"
    const val DASHBOARD = "dashboard"
    const val DISCOVER = "discover"
    const val LIVE_MAP = "live_map"
    const val ROUTE_SUMMARY = "route_summary/{routeId}"
    const val SAVE_PLACE = "save_place"
    const val HISTORY = "history"
    const val STATS = "stats"
    const val PROFILE = "profile"

    fun routeSummary(routeId: Long): String = "route_summary/$routeId"
}
