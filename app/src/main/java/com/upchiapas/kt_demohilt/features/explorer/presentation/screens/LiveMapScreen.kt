package com.upchiapas.kt_demohilt.features.explorer.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.map.OsmMap
import com.upchiapas.kt_demohilt.core.navigation.Routes
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.GeoPoint
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.LiveMapViewModel

@Composable
fun LiveMapScreen(
    onNavigate: (String) -> Unit,
    viewModel: LiveMapViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.finishedRouteId) {
        uiState.finishedRouteId?.let { id ->
            viewModel.clearFinishedRoute()
            onNavigate(Routes.routeSummary(id))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        OsmMap(
            modifier = Modifier.fillMaxSize(),
            center = uiState.currentLocation,
            routePoints = uiState.routePoints.map { GeoPoint(it.latitude, it.longitude) },
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    StatItem("Distancia", "%.2f km".format((uiState.route?.totalDistanceMeters ?: 0f) / 1000f))
                    StatItem("Pasos", "${uiState.route?.totalSteps ?: 0}")
                    StatItem(
                        "Estado",
                        when {
                            uiState.isRecording -> "En ruta"
                            uiState.isPaused -> "Pausado"
                            else -> "Detenido"
                        },
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when {
                uiState.isRecording -> {
                    Button(onClick = viewModel::pause, modifier = Modifier.weight(1f)) { Text("Pausar") }
                    Button(onClick = viewModel::finish, modifier = Modifier.weight(1f)) { Text("Finalizar") }
                }
                uiState.isPaused -> {
                    Button(onClick = viewModel::resume, modifier = Modifier.weight(1f)) { Text("Reanudar") }
                    Button(onClick = viewModel::finish, modifier = Modifier.weight(1f)) { Text("Finalizar") }
                }
                else -> {
                    Button(onClick = viewModel::start, modifier = Modifier.weight(1f)) { Text("Iniciar recorrido") }
                    OutlinedButton(
                        onClick = { onNavigate(Routes.SAVE_PLACE) },
                        modifier = Modifier.weight(1f),
                    ) { Text("Guardar lugar") }
                }
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium)
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
