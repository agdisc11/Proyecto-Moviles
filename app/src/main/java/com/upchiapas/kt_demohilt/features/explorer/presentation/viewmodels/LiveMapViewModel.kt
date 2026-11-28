package com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.GeoPoint
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Route
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.RoutePoint
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.RouteStatus
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.FinishRouteUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveActiveRouteUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveLocationUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveRoutePointsUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.PauseRouteUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ResumeRouteUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.StartRouteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LiveMapUiState(
    val route: Route? = null,
    val routePoints: List<RoutePoint> = emptyList(),
    val currentLocation: GeoPoint? = null,
    val finishedRouteId: Long? = null,
    val error: String? = null,
) {
    val isRecording: Boolean get() = route?.status == RouteStatus.ACTIVE
    val isPaused: Boolean get() = route?.status == RouteStatus.PAUSED
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class LiveMapViewModel @Inject constructor(
    private val observeLocation: ObserveLocationUseCase,
    private val observeActiveRoute: ObserveActiveRouteUseCase,
    private val observeRoutePoints: ObserveRoutePointsUseCase,
    private val startRoute: StartRouteUseCase,
    private val pauseRoute: PauseRouteUseCase,
    private val resumeRoute: ResumeRouteUseCase,
    private val finishRoute: FinishRouteUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LiveMapUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeLocation().collect { location ->
                _uiState.update { it.copy(currentLocation = location) }
            }
        }
        viewModelScope.launch {
            observeActiveRoute().collect { route ->
                _uiState.update { it.copy(route = route) }
            }
        }
        viewModelScope.launch {
            observeActiveRoute()
                .flatMapLatest { route ->
                    if (route != null) observeRoutePoints(route.id) else flowOf(emptyList())
                }
                .collect { points -> _uiState.update { it.copy(routePoints = points) } }
        }
    }

    fun start() = viewModelScope.launch {
        startRoute().onFailure { e -> _uiState.update { it.copy(error = e.message) } }
    }

    fun pause() = viewModelScope.launch {
        pauseRoute().onFailure { e -> _uiState.update { it.copy(error = e.message) } }
    }

    fun resume() = viewModelScope.launch {
        resumeRoute().onFailure { e -> _uiState.update { it.copy(error = e.message) } }
    }

    fun finish() = viewModelScope.launch {
        finishRoute()
            .onSuccess { route -> _uiState.update { it.copy(finishedRouteId = route.id) } }
            .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
    }

    fun clearFinishedRoute() = _uiState.update { it.copy(finishedRouteId = null) }

    fun clearError() = _uiState.update { it.copy(error = null) }
}
