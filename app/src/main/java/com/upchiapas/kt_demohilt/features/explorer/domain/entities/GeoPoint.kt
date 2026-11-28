package com.upchiapas.kt_demohilt.features.explorer.domain.entities

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Coordenada geográfica (agnóstica de framework). */
data class GeoPoint(
    val latitude: Double,
    val longitude: Double,
)

/** Distancia en metros entre dos puntos (fórmula de Haversine). */
fun GeoPoint.distanceMetersTo(other: GeoPoint): Float {
    val earthRadius = 6_371_000.0
    val dLat = Math.toRadians(other.latitude - latitude)
    val dLng = Math.toRadians(other.longitude - longitude)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(latitude)) * cos(Math.toRadians(other.latitude)) *
        sin(dLng / 2) * sin(dLng / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return (earthRadius * c).toFloat()
}
