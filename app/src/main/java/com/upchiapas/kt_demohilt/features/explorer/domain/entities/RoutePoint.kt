package com.upchiapas.kt_demohilt.features.explorer.domain.entities

/** Punto de la ruta GPS registrado durante un recorrido. */
data class RoutePoint(
    val id: Long = 0,
    val routeId: Long,
    val latitude: Double,
    val longitude: Double,
    val speedMps: Float = 0f,
    val timestampMillis: Long,
)
