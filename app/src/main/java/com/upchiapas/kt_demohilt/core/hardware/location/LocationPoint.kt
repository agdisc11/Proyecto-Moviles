package com.upchiapas.kt_demohilt.core.hardware.location

/**
 * Punto de ubicación agnóstico de framework emitido por [LocationDataSource].
 */
data class LocationPoint(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val speedMps: Float,
    val timestampMillis: Long,
)

fun android.location.Location.toLocationPoint(): LocationPoint =
    LocationPoint(
        latitude = latitude,
        longitude = longitude,
        accuracyMeters = accuracy,
        speedMps = speed,
        timestampMillis = time,
    )
