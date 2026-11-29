package com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.GeoPoint
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Route
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.SavedPlace
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.distanceMetersTo
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveRouteHistoryUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveRoutePointsUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveSavedPlacesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

private const val VISITED_RADIUS_METERS = 100f

data class RouteSummaryUiState(
    val route: Route? = null,
    val points: List<GeoPoint> = emptyList(),
    val visitedPlaces: List<SavedPlace> = emptyList(),
)

@HiltViewModel
class RouteSummaryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeRouteHistory: ObserveRouteHistoryUseCase,
    observeRoutePoints: ObserveRoutePointsUseCase,
    observeSavedPlaces: ObserveSavedPlacesUseCase,
) : ViewModel() {

    // El argumento de navegación es Long; se acepta también como String por seguridad.
    private val routeId: Long =
        savedStateHandle.get<Any>("routeId")?.toString()?.toLongOrNull() ?: -1L

    val uiState: StateFlow<RouteSummaryUiState> = combine(
        observeRouteHistory(),
        observeRoutePoints(routeId),
        observeSavedPlaces(),
    ) { routes, routePoints, places ->
        val points = routePoints.map { GeoPoint(it.latitude, it.longitude) }
        val visited = places.filter { place ->
            val spot = GeoPoint(place.latitude, place.longitude)
            points.any { spot.distanceMetersTo(it) <= VISITED_RADIUS_METERS }
        }
        RouteSummaryUiState(
            route = routes.firstOrNull { it.id == routeId },
            points = points,
            visitedPlaces = visited,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RouteSummaryUiState())
}