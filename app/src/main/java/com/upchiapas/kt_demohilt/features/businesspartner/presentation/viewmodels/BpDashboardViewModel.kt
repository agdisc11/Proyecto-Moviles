package com.upchiapas.kt_demohilt.features.businesspartner.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.features.auth.presentation.viewmodels.toUserMessage
import com.upchiapas.kt_demohilt.features.businesspartner.domain.entities.PartnerMetrics
import com.upchiapas.kt_demohilt.features.businesspartner.domain.usecases.ObserveMetricsUseCase
import com.upchiapas.kt_demohilt.features.businesspartner.domain.usecases.ObserveOffersUseCase
import com.upchiapas.kt_demohilt.features.businesspartner.domain.usecases.RefreshPartnerDataUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BpDashboardUiState(
    val offers: List<Offer> = emptyList(),
    val metrics: PartnerMetrics = PartnerMetrics(0, 0),
    val isLoading: Boolean = false,
    /** Error al sincronizar; la lista en caché se sigue mostrando si existe. */
    val error: String? = null,
)

private data class SyncState(val isLoading: Boolean = false, val error: String? = null)

@HiltViewModel
class BpDashboardViewModel @Inject constructor(
    observeOffers: ObserveOffersUseCase,
    observeMetrics: ObserveMetricsUseCase,
    private val refreshPartnerData: RefreshPartnerDataUseCase,
) : ViewModel() {

    private val sync = MutableStateFlow(SyncState())

    val uiState: StateFlow<BpDashboardUiState> = combine(
        observeOffers(),
        observeMetrics(),
        sync,
    ) { offers, metrics, sync ->
        BpDashboardUiState(offers = offers, metrics = metrics, isLoading = sync.isLoading, error = sync.error)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BpDashboardUiState(isLoading = true))

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            sync.value = SyncState(isLoading = true)
            sync.value = refreshPartnerData().fold(
                onSuccess = { SyncState() },
                onFailure = { SyncState(error = it.toUserMessage()) },
            )
        }
    }
}
