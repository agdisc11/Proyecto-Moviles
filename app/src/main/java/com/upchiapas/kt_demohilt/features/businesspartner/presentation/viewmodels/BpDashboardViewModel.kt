package com.upchiapas.kt_demohilt.features.businesspartner.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.features.businesspartner.domain.entities.PartnerMetrics
import com.upchiapas.kt_demohilt.features.businesspartner.domain.usecases.ObserveMetricsUseCase
import com.upchiapas.kt_demohilt.features.businesspartner.domain.usecases.ObserveOffersUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class BpDashboardUiState(
    val offers: List<Offer> = emptyList(),
    val metrics: PartnerMetrics = PartnerMetrics(0, 0),
)

@HiltViewModel
class BpDashboardViewModel @Inject constructor(
    observeOffers: ObserveOffersUseCase,
    observeMetrics: ObserveMetricsUseCase,
) : ViewModel() {

    val uiState: StateFlow<BpDashboardUiState> = combine(
        observeOffers(),
        observeMetrics(),
    ) { offers, metrics ->
        BpDashboardUiState(offers = offers, metrics = metrics)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BpDashboardUiState())
}
