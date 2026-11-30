package com.upchiapas.kt_demohilt.features.explorer.domain.repositories

import com.upchiapas.kt_demohilt.features.explorer.domain.entities.GeoPoint
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.ProximityAlert
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Route
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.RoutePoint
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.SavedPlace
import kotlinx.coroutines.flow.Flow

/**
 * Contrato del dominio para el flujo Explorer. La implementación vive en la
 * capa de datos y consume los `*DataSource` / actuadores de hardware.
 */
interface ExplorerRepository {

    fun observeLocation(): Flow<GeoPoint>
    fun observeSteps(): Flow<Int>
    suspend fun getCurrentLocation(): Result<GeoPoint>

    fun observeActiveRoute(): Flow<Route?>
    fun observeRoutePoints(routeId: Long): Flow<List<RoutePoint>>
    suspend fun startRoute(): Result<Route>
    suspend fun pauseRoute(): Result<Route>
    suspend fun resumeRoute(): Result<Route>
    suspend fun finishRoute(): Result<Route>

    fun observeSavedPlaces(): Flow<List<SavedPlace>>
    suspend fun savePlace(place: SavedPlace, withFeedback: Boolean = true): Result<SavedPlace>

    fun observeRouteHistory(): Flow<List<Route>>
    fun observeOffers(): Flow<List<Offer>>
    fun observeProximityAlerts(): Flow<ProximityAlert>

    /** Descarga ofertas y sincroniza recorridos/lugares con la API (Room queda como caché). */
    suspend fun refresh(): Result<Unit>

    /** Registra en la API que el Explorer vio el detalle de una oferta. */
    suspend fun registerOfferView(offerId: Long): Result<Unit>
}
