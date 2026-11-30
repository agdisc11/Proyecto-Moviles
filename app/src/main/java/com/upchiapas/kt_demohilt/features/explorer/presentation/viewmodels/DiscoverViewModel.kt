package com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels

import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.RefreshExplorerDataUseCase
import com.upchiapas.kt_demohilt.features.auth.presentation.viewmodels.toUserMessage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.GeoPoint
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.distanceMetersTo
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.GetCurrentLocationUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveOffersUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveSavedPlacesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class DiscoverFilter(val label: String) {
    ALL("Todo"),
    OFFERS("Ofertas"),
    SAVED("Guardados"),
}

data class DiscoverItem(
    val id: String,
    val name: String,
    val detail: String,
    val latitude: Double,
    val longitude: Double,
    val isOffer: Boolean,
    val distanceMeters: Float?,
)

data class DiscoverUiState(
    val query: String = "",
    val filter: DiscoverFilter = DiscoverFilter.ALL,
    val items: List<DiscoverItem> = emptyList(),
    val selectedId: String? = null,
    val userLocation: GeoPoint? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
) {
    val selected: DiscoverItem? get() = items.firstOrNull { it.id == selectedId }
}

@HiltViewModel
class DiscoverViewModel @Inject constructor(
    observeOffers: ObserveOffersUseCase,
    observeSavedPlaces: ObserveSavedPlacesUseCase,
    private val getCurrentLocation: GetCurrentLocationUseCase,
    private val refreshExplorerData: RefreshExplorerDataUseCase,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(DiscoverFilter.ALL)
    private val selectedId = MutableStateFlow<String?>(null)
    private val location = MutableStateFlow<GeoPoint?>(null)

    private val allItems = combine(observeOffers(), observeSavedPlaces(), location) { offers, places, loc ->
        fun distanceTo(lat: Double, lng: Double) = loc?.distanceMetersTo(GeoPoint(lat, lng))
        offers.map {
            DiscoverItem(
                id = "offer-${it.id}", name = it.businessName, detail = it.title,
                latitude = it.latitude, longitude = it.longitude, isOffer = true,
                distanceMeters = distanceTo(it.latitude, it.longitude),
            )
        } + places.map {
            DiscoverItem(
                id = "place-${it.id}", name = it.name, detail = it.note,
                latitude = it.latitude, longitude = it.longitude, isOffer = false,
                distanceMeters = distanceTo(it.latitude, it.longitude),
            )
        }
    }

    private val sync = MutableStateFlow<Pair<Boolean, String?>>(true to null)

    private val baseState = combine(
        allItems, query, filter, selectedId, location,
    ) { items, q, f, selected, loc ->
        val visible = items
            .filter { item ->
                when (f) {
                    DiscoverFilter.ALL -> true
                    DiscoverFilter.OFFERS -> item.isOffer
                    DiscoverFilter.SAVED -> !item.isOffer
                }
            }
            .filter { q.isBlank() || it.name.contains(q, ignoreCase = true) || it.detail.contains(q, ignoreCase = true) }
            .sortedBy { it.distanceMeters ?: Float.MAX_VALUE }
        DiscoverUiState(
            query = q,
            filter = f,
            items = visible,
            selectedId = selected?.takeIf { id -> visible.any { it.id == id } },
            userLocation = loc,
        )
    }

    val uiState: StateFlow<DiscoverUiState> = combine(baseState, sync) { state, (loading, error) ->
        state.copy(isLoading = loading, error = error)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DiscoverUiState(isLoading = true))

    init {
        viewModelScope.launch { getCurrentLocation().onSuccess { location.value = it } }
        refresh()
    }

    /** Descarga las ofertas de la API; si falla, Room sigue mostrando las guardadas. */
    fun refresh() {
        viewModelScope.launch {
            sync.value = true to null
            sync.value = refreshExplorerData().fold({ false to null }, { false to it.toUserMessage() })
        }
    }

    fun onQueryChange(value: String) { query.value = value }
    fun onFilterChange(value: DiscoverFilter) { filter.value = value }
    fun onSelect(id: String?) { selectedId.value = id }
}