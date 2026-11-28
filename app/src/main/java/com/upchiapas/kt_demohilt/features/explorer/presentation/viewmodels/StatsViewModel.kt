package com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.RouteStatus
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveRouteHistoryUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveSavedPlacesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class StatsUiState(
    val totalRoutes: Int = 0,
    val totalDistanceKm: Float = 0f,
    val totalSteps: Int = 0,
    val totalPlaces: Int = 0,
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    observeRouteHistory: ObserveRouteHistoryUseCase,
    observeSavedPlaces: ObserveSavedPlacesUseCase,
) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = combine(
        observeRouteHistory(),
        observeSavedPlaces(),
    ) { routes, places ->
        val completed = routes.filter { it.status == RouteStatus.COMPLETED }
        StatsUiState(
            totalRoutes = completed.size,
            totalDistanceKm = completed.sumOf { it.totalDistanceMeters.toDouble() }.toFloat() / 1_000f,
            totalSteps = completed.sumOf { it.totalSteps },
            totalPlaces = places.size,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())
}
