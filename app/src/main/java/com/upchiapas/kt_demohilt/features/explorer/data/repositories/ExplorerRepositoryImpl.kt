package com.upchiapas.kt_demohilt.features.explorer.data.repositories

import com.upchiapas.kt_demohilt.core.hardware.actuator.HapticActuator
import com.upchiapas.kt_demohilt.core.hardware.actuator.SoundActuator
import com.upchiapas.kt_demohilt.core.hardware.location.LocationDataSource
import com.upchiapas.kt_demohilt.core.hardware.sensor.SensorDataSource
import com.upchiapas.kt_demohilt.core.network.NetworkMonitor
import com.upchiapas.kt_demohilt.core.session.SessionManager
import com.upchiapas.kt_demohilt.core.session.UserRole
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.api.ExplorerApi
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.mapper.toEntity as remoteToEntity
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.mapper.toRequest
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao.OfferDao
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao.RouteDao
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao.RoutePointDao
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao.SavedPlaceDao
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.RouteEntity
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.RoutePointEntity
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.mapper.toDomain
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.mapper.toEntity
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.GeoPoint
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.ProximityAlert
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Route
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.RoutePoint
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.RouteStatus
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.SavedPlace
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.distanceMetersTo
import com.upchiapas.kt_demohilt.features.explorer.domain.repositories.ExplorerRepository
import jakarta.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map as flowMap
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@Singleton
class ExplorerRepositoryImpl @Inject constructor(
    private val locationDataSource: LocationDataSource,
    private val sensorDataSource: SensorDataSource,
    private val hapticActuator: HapticActuator,
    private val soundActuator: SoundActuator,
    private val routeDao: RouteDao,
    private val routePointDao: RoutePointDao,
    private val savedPlaceDao: SavedPlaceDao,
    private val offerDao: OfferDao,
    private val explorerApi: ExplorerApi,
    private val sessionManager: SessionManager,
    private val networkMonitor: NetworkMonitor,
) : ExplorerRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _activeRoute = MutableStateFlow<Route?>(null)
    private val _steps = MutableStateFlow(0)

    // Estado interno del tracking en memoria.
    private var stepBaseline: Int? = null
    private var routeStartSteps: Int = 0
    private var lastPoint: GeoPoint? = null
    private val syncMutex = Mutex()

    init {
        scope.launch {
            _activeRoute.value = routeDao.observeActive().first()?.toDomain()
        }
        recordRoutePoints()
        recordSteps()
        observeSessionAndNetwork()
    }

    // ---- Ubicación / pasos ----

    override fun observeLocation(): Flow<GeoPoint> =
        locationDataSource.locationUpdates.map { GeoPoint(it.latitude, it.longitude) }

    override fun observeSteps(): Flow<Int> = _steps.asStateFlow()

    override suspend fun getCurrentLocation(): Result<GeoPoint> =
        locationDataSource.getCurrentLocation().map { GeoPoint(it.latitude, it.longitude) }

    // ---- Recorrido ----

    override fun observeActiveRoute(): Flow<Route?> = _activeRoute.asStateFlow()

    override fun observeRoutePoints(routeId: Long): Flow<List<RoutePoint>> =
        routePointDao.observeByRoute(routeId).map { list -> list.map { it.toDomain() } }

    override suspend fun startRoute(): Result<Route> = try {
        val existing = _activeRoute.value
        if (existing != null) {
            Result.success(existing)
        } else {
            routeStartSteps = _steps.value
            lastPoint = null
            val entity = RouteEntity(
                startTime = System.currentTimeMillis(),
                endTime = null,
                totalSteps = 0,
                totalDistanceMeters = 0f,
                status = RouteStatus.ACTIVE.name,
            )
            val id = routeDao.insert(entity)
            val route = entity.copy(id = id).toDomain()
            _activeRoute.value = route
            hapticActuator.confirm()
            Result.success(route)
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun pauseRoute(): Result<Route> = try {
        val route = _activeRoute.value
            ?: return Result.failure(Exception("No hay recorrido activo"))
        if (route.status != RouteStatus.ACTIVE) {
            Result.success(route)
        } else {
            val updated = route.copy(status = RouteStatus.PAUSED)
            routeDao.update(updated.toEntity())
            _activeRoute.value = updated
            Result.success(updated)
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun resumeRoute(): Result<Route> = try {
        val route = _activeRoute.value
            ?: return Result.failure(Exception("No hay recorrido pausado"))
        if (route.status != RouteStatus.PAUSED) {
            Result.success(route)
        } else {
            val updated = route.copy(status = RouteStatus.ACTIVE)
            routeDao.update(updated.toEntity())
            _activeRoute.value = updated
            Result.success(updated)
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun finishRoute(): Result<Route> = try {
        val route = _activeRoute.value
            ?: return Result.failure(Exception("No hay recorrido activo"))
        val updated = route.copy(
            status = RouteStatus.COMPLETED,
            endTime = System.currentTimeMillis(),
        )
        routeDao.update(updated.toEntity())
        _activeRoute.value = null
        lastPoint = null
        hapticActuator.confirm()
        soundActuator.confirm()
        scope.launch { runCatching { syncRoutes() } } // si no hay red, se sube al volver la conexión
        Result.success(updated)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // ---- Lugares ----

    override fun observeSavedPlaces(): Flow<List<SavedPlace>> =
        savedPlaceDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun savePlace(
        place: SavedPlace,
        withFeedback: Boolean,
    ): Result<SavedPlace> = try {
        val id = savedPlaceDao.insert(place.toEntity())
        val saved = place.copy(id = id)
        if (withFeedback) {
            hapticActuator.confirm()
            soundActuator.confirm()
        }
        scope.launch { runCatching { syncPlaces() } }
        Result.success(saved)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // ---- Historial / ofertas / proximidad ----

    override fun observeRouteHistory(): Flow<List<Route>> =
        routeDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeOffers(): Flow<List<Offer>> =
        offerDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeProximityAlerts(): Flow<ProximityAlert> = channelFlow {
        val placesFlow = savedPlaceDao.observeAll().map { list -> list.map { it.toDomain() } }
        val offersFlow = offerDao.observeAll().map { list -> list.map { it.toDomain() } }

        combine(locationDataSource.locationUpdates, placesFlow, offersFlow) { loc, places, offers ->
            val here = GeoPoint(loc.latitude, loc.longitude)
            val nearbyPlace = places.firstOrNull {
                here.distanceMetersTo(GeoPoint(it.latitude, it.longitude)) <= PLACE_RADIUS_METERS
            }
            if (nearbyPlace != null) {
                ProximityAlert(
                    place = nearbyPlace,
                    distanceMeters = here.distanceMetersTo(
                        GeoPoint(nearbyPlace.latitude, nearbyPlace.longitude),
                    ),
                )
            } else {
                val nearbyOffer = offers.firstOrNull {
                    here.distanceMetersTo(GeoPoint(it.latitude, it.longitude)) <= it.radiusMeters.toFloat()
                }
                nearbyOffer?.let {
                    ProximityAlert(
                        offer = it,
                        distanceMeters = here.distanceMetersTo(GeoPoint(it.latitude, it.longitude)),
                    )
                }
            }
        }.distinctUntilChangedBy { alert ->
            alert?.place?.id?.let { "place:$it" } ?: alert?.offer?.id?.let { "offer:$it" }
        }.collect { alert ->
            if (alert != null) {
                send(alert)
                launch {
                    hapticActuator.proximityAlert()
                    soundActuator.proximityAlert()
                }
            }
        }
    }

    // ---- Tracking interno ----

    private fun recordRoutePoints() {
        locationDataSource.locationUpdates
            .onEach { location ->
                val route = _activeRoute.value
                if (route == null || route.status != RouteStatus.ACTIVE) {
                    lastPoint = null
                    return@onEach
                }
                val point = GeoPoint(location.latitude, location.longitude)
                val prev = lastPoint
                if (prev == null) {
                    lastPoint = point
                    return@onEach
                }
                val distance = prev.distanceMetersTo(point)
                if (distance < MIN_DISTANCE_METERS) return@onEach
                lastPoint = point
                routePointDao.insert(
                    RoutePointEntity(
                        routeId = route.id,
                        latitude = point.latitude,
                        longitude = point.longitude,
                        speedMps = location.speedMps,
                        timestampMillis = location.timestampMillis,
                    ),
                )
                val updated = route.copy(totalDistanceMeters = route.totalDistanceMeters + distance)
                routeDao.update(updated.toEntity())
                _activeRoute.value = updated
            }
            .launchIn(scope)
    }

    private fun recordSteps() {
        sensorDataSource.stepCount
            .onEach { sample ->
                val baseline = stepBaseline
                if (baseline == null) {
                    stepBaseline = sample.steps
                    return@onEach
                }
                _steps.value = (sample.steps - baseline).coerceAtLeast(0)
                val route = _activeRoute.value
                if (route != null && route.status == RouteStatus.ACTIVE) {
                    val updated = route.copy(
                        totalSteps = (_steps.value - routeStartSteps).coerceAtLeast(0),
                    )
                    routeDao.update(updated.toEntity())
                    _activeRoute.value = updated
                }
            }
            .launchIn(scope)
    }

    // ---- Sincronización con la API ----

    override suspend fun refresh(): Result<Unit> = runCatching {
        syncMutex.withLock {
            offerDao.replaceAll(explorerApi.getOffers().map { it.remoteToEntity() })
            if (sessionManager.session.first()?.role == UserRole.EXPLORER) {
                syncRoutes()
                syncPlaces()
                pullRoutes()
                pullPlaces()
            }
        }
    }

    override suspend fun registerOfferView(offerId: Long): Result<Unit> = runCatching {
        explorerApi.registerView(offerId)
    }

    /** Sube los recorridos terminados que solo existen en el teléfono. */
    private suspend fun syncRoutes() {
        routeDao.getUnsynced().forEach { route ->
            val created = explorerApi.createRoute(route.toRequest(routePointDao.getByRoute(route.id)))
            routeDao.setRemoteId(route.id, created.id)
        }
    }

    private suspend fun syncPlaces() {
        savedPlaceDao.getUnsynced().forEach { place ->
            val created = explorerApi.createPlace(place.toRequest())
            savedPlaceDao.setRemoteId(place.id, created.id)
        }
    }

    /** Descarga lo que está en la API y no en el teléfono (p. ej. al reinstalar). */
    private suspend fun pullRoutes() {
        val known = routeDao.getRemoteIds().toSet()
        explorerApi.getRoutes().filter { it.id !in known && it.status == RouteStatus.COMPLETED.name }.forEach { dto ->
            val full = explorerApi.getRoute(dto.id)
            val localId = routeDao.insert(full.remoteToEntity())
            routePointDao.insertAll(full.points.orEmpty().map { it.remoteToEntity(localId) })
        }
    }

    private suspend fun pullPlaces() {
        val known = savedPlaceDao.getRemoteIds().toSet()
        explorerApi.getPlaces().filter { it.id !in known }.forEach { savedPlaceDao.insert(it.remoteToEntity()) }
    }

    /**
     * Al iniciar sesión o recuperar la red se sincroniza con la API; al cerrar sesión
     * se borran los datos locales para que otro usuario no los vea.
     */
    private fun observeSessionAndNetwork() {
        sessionManager.session
            .flowMap { it?.userId }
            .distinctUntilChanged()
            .onEach { userId ->
                if (userId == null) {
                    _activeRoute.value = null
                    routeDao.deleteAll()
                    savedPlaceDao.deleteAll()
                    offerDao.deleteAll()
                }
            }
            .launchIn(scope)

        combine(networkMonitor.isOnline, sessionManager.session.flowMap { it != null }) { online, logged -> online && logged }
            .distinctUntilChanged()
            .filter { it }
            .onEach { refresh() }
            .launchIn(scope)
    }

    private companion object {
        const val PLACE_RADIUS_METERS = 100f
        const val MIN_DISTANCE_METERS = 2f
    }
}
