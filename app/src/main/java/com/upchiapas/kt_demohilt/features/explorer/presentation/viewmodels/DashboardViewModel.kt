package com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.core.settings.SettingsManager
import com.upchiapas.kt_demohilt.features.auth.domain.usecases.ObserveSessionUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Route
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveActiveRouteUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveOffersUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveStepsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

// Estimaciones estándar a partir de los pasos del día.
private const val STEP_LENGTH_METERS = 0.762
private const val KCAL_PER_STEP = 0.04

data class DashboardUiState(
    val userName: String = "",
    val steps: Int = 0,
    val stepGoal: Int = 10_000,
    val activeRoute: Route? = null,
    val offers: List<Offer> = emptyList(),
) {
    val estimatedDistanceMeters: Double get() = steps * STEP_LENGTH_METERS
    val estimatedCalories: Int get() = (steps * KCAL_PER_STEP).roundToInt()
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    observeSteps: ObserveStepsUseCase,
    observeActiveRoute: ObserveActiveRouteUseCase,
    observeOffers: ObserveOffersUseCase,
    observeSession: ObserveSessionUseCase,
    settingsManager: SettingsManager,
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        observeSteps(),
        observeActiveRoute(),
        observeOffers(),
        observeSession(),
        settingsManager.settings,
    ) { steps, route, offers, session, settings ->
        DashboardUiState(
            userName = session?.name.orEmpty(),
            steps = steps,
            stepGoal = settings.stepGoal,
            activeRoute = route,
            offers = offers,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())
}