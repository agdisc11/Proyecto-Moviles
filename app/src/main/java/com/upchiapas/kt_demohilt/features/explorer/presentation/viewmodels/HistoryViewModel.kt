package com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Route
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.RouteStatus
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.SavedPlace
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveRouteHistoryUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveSavedPlacesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class HistoryTab(val label: String) {
    PLACES("Lugares guardados"),
    ROUTES("Recorridos"),
}

enum class HistoryRange(val label: String) {
    TODAY("Hoy"),
    WEEK("Semana"),
    MONTH("Mes"),
    ALL("Todo"),
}

data class HistoryUiState(
    val tab: HistoryTab = HistoryTab.ROUTES,
    val range: HistoryRange = HistoryRange.WEEK,
    val routes: List<Route> = emptyList(),
    val places: List<SavedPlace> = emptyList(),
    /** Totales sin filtrar, para distinguir "no hay nada" de "no hay nada en este periodo". */
    val totalRoutes: Int = 0,
    val totalPlaces: Int = 0,
)

private fun inRange(millis: Long, range: HistoryRange, today: LocalDate): Boolean {
    val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    return when (range) {
        HistoryRange.TODAY -> date == today
        HistoryRange.WEEK -> !date.isBefore(today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)))
        HistoryRange.MONTH -> date.year == today.year && date.month == today.month
        HistoryRange.ALL -> true
    }
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    observeRouteHistory: ObserveRouteHistoryUseCase,
    observeSavedPlaces: ObserveSavedPlacesUseCase,
) : ViewModel() {

    private val tab = MutableStateFlow(HistoryTab.ROUTES)
    private val range = MutableStateFlow(HistoryRange.WEEK)

    val uiState: StateFlow<HistoryUiState> = combine(
        observeRouteHistory(),
        observeSavedPlaces(),
        tab,
        range,
    ) { routes, places, t, r ->
        val today = LocalDate.now()
        val completed = routes.filter { it.status == RouteStatus.COMPLETED }
        HistoryUiState(
            tab = t,
            range = r,
            routes = completed.filter { inRange(it.startTime, r, today) }.sortedByDescending { it.startTime },
            places = places.filter { inRange(it.createdAt, r, today) }.sortedByDescending { it.createdAt },
            totalRoutes = completed.size,
            totalPlaces = places.size,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun onTabChange(value: HistoryTab) { tab.value = value }
    fun onRangeChange(value: HistoryRange) { range.value = value }
}