package com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Route
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.SavedPlace
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveRouteHistoryUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveSavedPlacesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HistoryUiState(
    val routes: List<Route> = emptyList(),
    val places: List<SavedPlace> = emptyList(),
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    observeRouteHistory: ObserveRouteHistoryUseCase,
    observeSavedPlaces: ObserveSavedPlacesUseCase,
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = combine(
        observeRouteHistory(),
        observeSavedPlaces(),
    ) { routes, places ->
        HistoryUiState(routes = routes, places = places)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())
}
