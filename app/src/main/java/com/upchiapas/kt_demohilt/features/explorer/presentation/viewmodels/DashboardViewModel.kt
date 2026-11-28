package com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Route
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveActiveRouteUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveStepsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val steps: Int = 0,
    val activeRoute: Route? = null,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    observeSteps: ObserveStepsUseCase,
    observeActiveRoute: ObserveActiveRouteUseCase,
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        observeSteps(),
        observeActiveRoute(),
    ) { steps, route ->
        DashboardUiState(steps = steps, activeRoute = route)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())
}
