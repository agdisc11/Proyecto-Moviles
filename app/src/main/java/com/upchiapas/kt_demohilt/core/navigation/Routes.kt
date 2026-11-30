package com.upchiapas.kt_demohilt.core.navigation

/** Rutas de navegación de Andara (Explorer). */
object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val PERMISSIONS = "permissions"
    const val DASHBOARD = "dashboard"
    const val DISCOVER = "discover"
    const val LIVE_MAP = "live_map"
    const val ROUTE_SUMMARY = "route_summary/{routeId}"
    const val SAVE_PLACE = "save_place"
    const val HISTORY = "history"
    const val STATS = "stats"
    const val PROFILE = "profile"
    const val CONTACT = "contact"
    const val BP_DASHBOARD = "bp_dashboard"
    const val CREATE_OFFER = "create_offer"

    const val PLACE_DETAIL = "place_detail/{kind}/{id}"
    const val KIND_OFFER = "offer"
    const val KIND_PLACE = "place"

    fun placeDetail(kind: String, id: Long): String = "place_detail/$kind/$id"

    fun routeSummary(routeId: Long): String = "route_summary/$routeId"
}
