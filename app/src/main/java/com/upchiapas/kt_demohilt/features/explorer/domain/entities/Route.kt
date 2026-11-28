package com.upchiapas.kt_demohilt.features.explorer.domain.entities

enum class RouteStatus { ACTIVE, PAUSED, COMPLETED }

/** Recorrido de caminata registrado por el Explorer. */
data class Route(
    val id: Long = 0,
    val startTime: Long,
    val endTime: Long? = null,
    val totalSteps: Int = 0,
    val totalDistanceMeters: Float = 0f,
    val status: RouteStatus = RouteStatus.ACTIVE,
)
