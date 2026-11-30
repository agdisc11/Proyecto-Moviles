package com.upchiapas.kt_demohilt.features.explorer.domain

import com.upchiapas.kt_demohilt.features.explorer.domain.entities.GeoPoint
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.ProximityAlert
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Route
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.RoutePoint
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.SavedPlace
import com.upchiapas.kt_demohilt.features.explorer.domain.repositories.ExplorerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

/** Fake del repositorio para pruebas de casos de uso y ViewModels. */
class FakeExplorerRepository : ExplorerRepository {

    val steps = MutableStateFlow(0)
    val activeRoute = MutableStateFlow<Route?>(null)
    var startRouteResult: Result<Route> = Result.failure(Exception("no configurado"))
    var currentLocationResult: Result<GeoPoint> = Result.failure(Exception("no configurado"))
    var savedPlaces = emptyList<SavedPlace>()
    var offers = emptyList<Offer>()
    var routeHistory = emptyList<Route>()
    var savedPlaceResult: Result<SavedPlace> = Result.failure(Exception("no configurado"))

    override fun observeLocation(): Flow<GeoPoint> = flowOf()
    override fun observeSteps(): Flow<Int> = steps
    override suspend fun getCurrentLocation(): Result<GeoPoint> = currentLocationResult
    override fun observeActiveRoute(): Flow<Route?> = activeRoute
    override fun observeRoutePoints(routeId: Long): Flow<List<RoutePoint>> = flowOf(emptyList())
    override suspend fun startRoute(): Result<Route> = startRouteResult
    override suspend fun pauseRoute(): Result<Route> = Result.failure(Exception("no configurado"))
    override suspend fun resumeRoute(): Result<Route> = Result.failure(Exception("no configurado"))
    override suspend fun finishRoute(): Result<Route> = Result.failure(Exception("no configurado"))
    override fun observeSavedPlaces(): Flow<List<SavedPlace>> = flowOf(savedPlaces)
    override suspend fun savePlace(place: SavedPlace, withFeedback: Boolean): Result<SavedPlace> =
        savedPlaceResult

    override fun observeRouteHistory(): Flow<List<Route>> = flowOf(routeHistory)
    override fun observeOffers(): Flow<List<Offer>> = flowOf(offers)
    override fun observeProximityAlerts(): Flow<ProximityAlert> = flowOf()
    var refreshResult: Result<Unit> = Result.success(Unit)
    override suspend fun refresh(): Result<Unit> = refreshResult
    override suspend fun registerOfferView(offerId: Long): Result<Unit> = Result.success(Unit)
}
