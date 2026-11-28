package com.upchiapas.kt_demohilt.core.hardware.location

import kotlinx.coroutines.flow.Flow

/**
 * Acceso directo al GPS (FusedLocationProviderClient). Vive en la capa de datos;
 * los `RepositoryImpl` son los únicos consumidores.
 */
interface LocationDataSource {

    /** Flujo compartido de ubicación en tiempo real (recorrido y proximidad). */
    val locationUpdates: Flow<LocationPoint>

    /** Ubicación puntual (check-in / guardar lugar). */
    suspend fun getCurrentLocation(): Result<LocationPoint>
}
