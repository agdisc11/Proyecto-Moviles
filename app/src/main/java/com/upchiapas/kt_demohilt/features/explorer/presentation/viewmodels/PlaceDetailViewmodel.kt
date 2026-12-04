package com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.core.navigation.Routes
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.GeoPoint
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.distanceMetersTo
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.GetCurrentLocationUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveOffersUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveSavedPlacesUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.RefreshExplorerDataUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.RegisterOfferViewUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PlaceDetail(
    val isOffer: Boolean,
    val name: String,
    /** Título de la oferta, o la nota del lugar guardado. */
    val headline: String,
    val description: String,
    val photoUri: String?,
    val latitude: Double,
    val longitude: Double,
    val distanceMeters: Float?,
    val radiusMeters: Double?,
)

data class PlaceDetailState(
    val loading: Boolean = true,
    val detail: PlaceDetail? = null,
)

@HiltViewModel
class PlaceDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeOffers: ObserveOffersUseCase,
    observeSavedPlaces: ObserveSavedPlacesUseCase,
    private val getCurrentLocation: GetCurrentLocationUseCase,
    private val refreshExplorerData: RefreshExplorerDataUseCase,
    private val registerOfferView: RegisterOfferViewUseCase,
) : ViewModel() {

    private val kind: String = savedStateHandle.get<String>("kind").orEmpty()
    private val id: Long = savedStateHandle.get<Any>("id")?.toString()?.toLongOrNull() ?: -1L
    private val location = MutableStateFlow<GeoPoint?>(null)

    val uiState: StateFlow<PlaceDetailState> = combine(
        observeOffers(),
        observeSavedPlaces(),
        location,
    ) { offers, places, loc ->
        fun distanceTo(lat: Double, lng: Double) = loc?.distanceMetersTo(GeoPoint(lat, lng))
        val detail = if (kind == Routes.KIND_OFFER) {
            offers.firstOrNull { it.id == id }?.let {
                PlaceDetail(
                    isOffer = true, name = it.businessName, headline = it.title, description = it.description,
                    photoUri = it.photoUrl, latitude = it.latitude, longitude = it.longitude,
                    distanceMeters = distanceTo(it.latitude, it.longitude), radiusMeters = it.radiusMeters,
                )
            }
        } else {
            places.firstOrNull { it.id == id }?.let {
                PlaceDetail(
                    isOffer = false, name = it.name, headline = it.note, description = "",
                    photoUri = it.photoUri, latitude = it.latitude, longitude = it.longitude,
                    distanceMeters = distanceTo(it.latitude, it.longitude), radiusMeters = null,
                )
            }
        }
        PlaceDetailState(loading = false, detail = detail)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlaceDetailState())

    init {
        viewModelScope.launch { getCurrentLocation().onSuccess { location.value = it } }
        if (kind == Routes.KIND_OFFER) {
            viewModelScope.launch {
                // Si llegó por push puede no estar aún en la caché local.
                if (uiState.value.detail == null) refreshExplorerData()
                registerOfferView(id) // métrica "vistas" del Business Partner (403 si no es Explorer)
            }
        }
    }
}