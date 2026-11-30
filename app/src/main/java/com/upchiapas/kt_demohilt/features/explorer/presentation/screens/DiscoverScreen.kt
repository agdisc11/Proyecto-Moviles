package com.upchiapas.kt_demohilt.features.explorer.presentation.screens

import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.map.MapMarker
import com.upchiapas.kt_demohilt.core.map.OsmMap
import com.upchiapas.kt_demohilt.core.ui.formatDistance
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.GeoPoint
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.DiscoverFilter
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.DiscoverItem
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.DiscoverViewModel
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButton
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraIconButton
import com.upchiapas.kt_demohilt.ui.components.cards.AndaraCard
import com.upchiapas.kt_demohilt.ui.components.chips.AndaraBadge
import com.upchiapas.kt_demohilt.ui.components.chips.AndaraChip
import com.upchiapas.kt_demohilt.ui.components.inputs.AndaraSearchField
import com.upchiapas.kt_demohilt.ui.theme.Spacing
import androidx.compose.material.icons.outlined.Info
import com.upchiapas.kt_demohilt.core.navigation.Routes
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButtonStyle


private val DEFAULT_CENTER = GeoPoint(16.7516, -93.1029)

@Composable
fun DiscoverScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit = {},
    viewModel: DiscoverViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val selected = uiState.selected

    val center = selected?.let { GeoPoint(it.latitude, it.longitude) }
        ?: uiState.userLocation
        ?: uiState.items.firstOrNull()?.let { GeoPoint(it.latitude, it.longitude) }
        ?: DEFAULT_CENTER

    fun openDirections(item: DiscoverItem) {
        val uri = Uri.parse("geo:0,0?q=${item.latitude},${item.longitude}(${Uri.encode(item.name)})")
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: ActivityNotFoundException) {
            // No hay app de mapas instalada.
        }
    }

    Box(Modifier.fillMaxSize()) {
        OsmMap(
            modifier = Modifier.fillMaxSize(),
            center = center,
            recenterOnChange = true,
            markers = uiState.items.map { MapMarker(it.latitude, it.longitude, it.name) },
            onMarkerClick = { index -> uiState.items.getOrNull(index)?.let { viewModel.onSelect(it.id) } },
        )

        Column(
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().statusBarsPadding()
                .padding(horizontal = Spacing.pageMargin, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            AndaraSearchField(
                value = uiState.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = "Buscar ofertas y lugares",
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DiscoverFilter.entries.forEach { filter ->
                    AndaraChip(
                        label = filter.label,
                        selected = uiState.filter == filter,
                        onClick = { viewModel.onFilterChange(filter) },
                    )
                }
            }
        }

        Column(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(Spacing.pageMargin),
        ) {
            when {
                selected != null -> DetailCard(
                    item = selected,
                    onClose = { viewModel.onSelect(null) },
                    onDirections = { openDirections(selected) },
                    onDetails = {
                        val kind = if (selected.isOffer) Routes.KIND_OFFER else Routes.KIND_PLACE
                        onNavigate(Routes.placeDetail(kind, selected.id.substringAfter('-').toLong()))
                    },
                )

                uiState.items.isEmpty() && uiState.isLoading -> AndaraCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text("  Cargando ofertas cercanas…", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                uiState.items.isEmpty() && uiState.error != null -> AndaraCard(Modifier.fillMaxWidth()) {
                    Text("No pudimos cargar las ofertas", style = MaterialTheme.typography.titleMedium)
                    Text(
                        uiState.error!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    AndaraButton("Reintentar", onClick = viewModel::refresh, style = AndaraButtonStyle.Text)
                }

                uiState.items.isEmpty() -> AndaraCard(Modifier.fillMaxWidth()) {
                    Text("No encontramos resultados", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Prueba con otra búsqueda o cambia el filtro.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                else -> LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(uiState.items, key = { it.id }) { item ->
                        ResultCard(item, onClick = { viewModel.onSelect(item.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultCard(item: DiscoverItem, onClick: () -> Unit) {
    AndaraCard(modifier = Modifier.width(210.dp), onClick = onClick) {
        Text(item.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
        Text(
            listOfNotNull(item.detail.takeIf { it.isNotBlank() }, item.distanceMeters?.let(::formatDistance))
                .joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Spacer(Modifier.height(8.dp))
        AndaraBadge(if (item.isOffer) "Oferta" else "Guardado")
    }
}

@Composable
private fun DetailCard(
    item: DiscoverItem,
    onClose: () -> Unit,
    onDirections: () -> Unit,
    onDetails: () -> Unit,
) {
    AndaraCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    listOfNotNull(item.detail.takeIf { it.isNotBlank() }, item.distanceMeters?.let(::formatDistance))
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                AndaraBadge(if (item.isOffer) "Oferta activa" else "Guardado")
            }
            AndaraIconButton(Icons.Outlined.Close, "Cerrar", onClose)
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AndaraButton(
                "Ver detalle", onClick = onDetails, modifier = Modifier.weight(1f),
                style = AndaraButtonStyle.Secondary, leadingIcon = Icons.Outlined.Info,
            )
            AndaraButton(
                "Cómo llegar", onClick = onDirections, modifier = Modifier.weight(1f),
                leadingIcon = Icons.Outlined.Directions,
            )
        }
    }
}