package com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Route
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveRouteHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.SavedStateHandle
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class RouteSummaryUiState(
    val route: Route? = null,
)

@HiltViewModel
class RouteSummaryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeRouteHistory: ObserveRouteHistoryUseCase,
) : ViewModel() {

    private val routeId: Long = savedStateHandle.get<String>("routeId")?.toLongOrNull() ?: -1L

    val uiState: StateFlow<RouteSummaryUiState> = observeRouteHistory()
        .map { routes -> routes.firstOrNull { it.id == routeId } }
        .map { route -> RouteSummaryUiState(route = route) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RouteSummaryUiState())
}
