package com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.models

import kotlinx.serialization.Serializable

/** DTOs de la API de Andara. No salen de la capa data: se mapean a dominio/Room. */

@Serializable
data class OfferDto(
    val id: Long,
    val ownerId: String = "",
    val businessName: String,
    val title: String,
    val description: String = "",
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Double = 150.0,
    val views: Long = 0,
    val active: Boolean = true,
    val createdAt: Long = 0,
    /** Ruta relativa en la API, p. ej. /uploads/offers/1-ab.jpg */
    val photoUrl: String? = null,
)

@Serializable
data class OfferRequestDto(
    val businessName: String,
    val title: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Double,
    val active: Boolean = true,
)

@Serializable
data class RoutePointDto(
    val latitude: Double,
    val longitude: Double,
    val speedMps: Double = 0.0,
    val timestampMillis: Long,
)

@Serializable
data class RouteRequestDto(
    val name: String,
    val startTime: Long,
    val endTime: Long?,
    val totalSteps: Int,
    val totalDistanceMeters: Double,
    val status: String,
    val points: List<RoutePointDto>,
)

@Serializable
data class RouteDto(
    val id: Long,
    val name: String = "",
    val startTime: Long,
    val endTime: Long? = null,
    val totalSteps: Int = 0,
    val totalDistanceMeters: Double = 0.0,
    val status: String = "COMPLETED",
    val points: List<RoutePointDto>? = null,
)

@Serializable
data class PlaceRequestDto(
    val name: String,
    val note: String,
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String? = null,
    val createdAt: Long,
)

@Serializable
data class PlaceDto(
    val id: Long,
    val name: String,
    val note: String = "",
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String? = null,
    val createdAt: Long,
)
