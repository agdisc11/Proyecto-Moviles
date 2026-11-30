package com.upchiapas.kt_demohilt.features.explorer.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.navigation.Routes
import com.upchiapas.kt_demohilt.core.ui.dayLabel
import com.upchiapas.kt_demohilt.core.ui.formatDuration
import com.upchiapas.kt_demohilt.core.ui.formatKmPrecise
import com.upchiapas.kt_demohilt.core.ui.formatSteps
import com.upchiapas.kt_demohilt.core.ui.walkTitle
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.HistoryRange
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.HistoryTab
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.HistoryViewModel
import com.upchiapas.kt_demohilt.ui.components.cards.PlaceCard
import com.upchiapas.kt_demohilt.ui.components.cards.RouteCard
import com.upchiapas.kt_demohilt.ui.components.chips.AndaraChip
import com.upchiapas.kt_demohilt.ui.components.feedback.EmptyState
import com.upchiapas.kt_demohilt.ui.components.navigation.AndaraSegmentedControl
import com.upchiapas.kt_demohilt.ui.components.navigation.AndaraTopBar
import com.upchiapas.kt_demohilt.ui.theme.Spacing

@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit = {},
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listPadding = PaddingValues(horizontal = Spacing.pageMargin, vertical = 12.dp)

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            AndaraTopBar(title = "Guardados e historial", onBack = onBack)

            Column(
                modifier = Modifier.padding(horizontal = Spacing.pageMargin),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AndaraSegmentedControl(
                    options = HistoryTab.entries.map { it.label },
                    selectedIndex = uiState.tab.ordinal,
                    onSelected = { viewModel.onTabChange(HistoryTab.entries[it]) },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HistoryRange.entries.forEach { range ->
                        AndaraChip(
                            label = range.label,
                            selected = uiState.range == range,
                            onClick = { viewModel.onRangeChange(range) },
                        )
                    }
                }
            }

            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (uiState.tab) {
                    HistoryTab.ROUTES -> if (uiState.routes.isEmpty()) {
                        val noneAtAll = uiState.totalRoutes == 0
                        EmptyState(
                            icon = Icons.Outlined.Timeline,
                            title = if (noneAtAll) "Aún no hay recorridos" else "No hay recorridos en este periodo",
                            message = if (noneAtAll) {
                                "Pulsa el botón de inicio para guardar tu primera ruta."
                            } else {
                                "Prueba con otro periodo."
                            },
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().navigationBarsPadding(),
                            contentPadding = listPadding,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(uiState.routes, key = { it.id }) { route ->
                                val minutes = (((route.endTime ?: route.startTime) - route.startTime) / 60_000L).toInt()
                                RouteCard(
                                    title = walkTitle(route.startTime),
                                    stats = "${formatKmPrecise(route.totalDistanceMeters.toDouble())} · " +
                                            "${formatDuration(minutes)} · ${formatSteps(route.totalSteps)} pasos",
                                    dateLabel = dayLabel(route.startTime),
                                    onClick = { onNavigate(Routes.routeSummary(route.id)) },
                                )
                            }
                        }
                    }

                    HistoryTab.PLACES -> if (uiState.places.isEmpty()) {
                        val noneAtAll = uiState.totalPlaces == 0
                        EmptyState(
                            icon = Icons.Outlined.BookmarkBorder,
                            title = if (noneAtAll) "Aún no hay lugares guardados" else "No hay lugares en este periodo",
                            message = if (noneAtAll) {
                                "Guarda tus lugares favoritos desde el mapa en vivo."
                            } else {
                                "Prueba con otro periodo."
                            },
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().navigationBarsPadding(),
                            contentPadding = listPadding,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(uiState.places, key = { it.id }) { place ->
                                PlaceCard(
                                    name = place.name,
                                    subtitle = listOfNotNull(
                                        place.note.takeIf { it.isNotBlank() },
                                        dayLabel(place.createdAt),
                                    ).joinToString(" · "),
                                    imageUrl = place.photoUri,
                                    onClick = { onNavigate(Routes.placeDetail(Routes.KIND_PLACE, place.id)) },                                )
                            }
                        }
                    }
                }
            }
        }
    }
}