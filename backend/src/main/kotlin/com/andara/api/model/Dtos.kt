package com.andara.api.model

import kotlinx.serialization.Serializable

/** Contratos JSON de la API. Los nombres coinciden con los DTOs de la app Android. */

enum class Role { EXPLORER, BUSINESS_PARTNER }

// ---- Auth / usuarios ----
@Serializable data class RegisterRequest(val name: String, val email: String, val password: String, val role: String = "EXPLORER")
@Serializable data class LoginRequest(val email: String, val password: String)
@Serializable data class UserDto(val id: String, val name: String, val email: String, val role: String)
@Serializable data class AuthResponse(val token: String, val user: UserDto)

// ---- Contacto ----
@Serializable data class ContactRequest(val name: String, val email: String, val subject: String = "", val message: String)
@Serializable data class ContactResponse(val ok: Boolean, val message: String)

// ---- Dispositivos (FCM) ----
@Serializable data class DeviceRequest(val token: String, val platform: String = "android")

// ---- Ofertas ----
@Serializable data class OfferRequest(
    val businessName: String,
    val title: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Double = 150.0,
    val active: Boolean = true,
)
@Serializable data class OfferDto(
    val id: Long,
    val ownerId: String,
    val businessName: String,
    val title: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Double,
    val views: Long,
    val active: Boolean,
    val createdAt: Long,
    val photoUrl: String? = null,
)
@Serializable data class PartnerMetricsDto(val totalOffers: Int, val activeOffers: Int, val totalViews: Long)

// ---- Recorridos ----
@Serializable data class RoutePointDto(val latitude: Double, val longitude: Double, val speedMps: Double = 0.0, val timestampMillis: Long)
@Serializable data class RouteRequest(
    val name: String = "Recorrido",
    val startTime: Long,
    val endTime: Long? = null,
    val totalSteps: Int = 0,
    val totalDistanceMeters: Double = 0.0,
    val status: String = "COMPLETED",
    val points: List<RoutePointDto> = emptyList(),
)
@Serializable data class RouteDto(
    val id: Long,
    val name: String,
    val startTime: Long,
    val endTime: Long? = null,
    val totalSteps: Int,
    val totalDistanceMeters: Double,
    val status: String,
    val points: List<RoutePointDto>? = null,
)

// ---- Lugares ----
@Serializable data class PlaceRequest(
    val name: String,
    val note: String = "",
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String? = null,
    val createdAt: Long? = null,
)
@Serializable data class PlaceDto(
    val id: Long,
    val name: String,
    val note: String,
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String? = null,
    val createdAt: Long,
)

// ---- Errores ----
@Serializable data class ErrorBody(val code: String, val message: String)
@Serializable data class ErrorResponse(val error: ErrorBody)
