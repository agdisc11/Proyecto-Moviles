package com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.SavedPlace
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveOffersUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveSavedPlacesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DiscoverUiState(
    val offers: List<Offer> = emptyList(),
    val places: List<SavedPlace> = emptyList(),
)

@HiltViewModel
class DiscoverViewModel @Inject constructor(
    observeOffers: ObserveOffersUseCase,
    observeSavedPlaces: ObserveSavedPlacesUseCase,
) : ViewModel() {

    val uiState: StateFlow<DiscoverUiState> = combine(
        observeOffers(),
        observeSavedPlaces(),
    ) { offers, places ->
        DiscoverUiState(offers = offers, places = places)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DiscoverUiState())
}
