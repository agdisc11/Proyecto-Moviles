package com.upchiapas.kt_demohilt.features.explorer.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.navigation.Routes
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.RouteSummaryViewModel

@Composable
fun RouteSummaryScreen(
    onNavigate: (String) -> Unit,
    viewModel: RouteSummaryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val route = uiState.route

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("¡Recorrido completado!", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(24.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SummaryRow("Distancia", "%.2f km".format((route?.totalDistanceMeters ?: 0f) / 1000f))
                    SummaryRow("Pasos", "${route?.totalSteps ?: 0}")
                    SummaryRow("Tiempo activo", formatDuration(route?.startTime, route?.endTime))
                }
            }
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { onNavigate(Routes.DASHBOARD) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Hecho") }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { onNavigate(Routes.HISTORY) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Ver historial") }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(value, style = MaterialTheme.typography.headlineMedium)
    }
}

private fun formatDuration(startTime: Long?, endTime: Long?): String {
    if (startTime == null) return "0 min"
    val end = endTime ?: System.currentTimeMillis()
    val minutes = (end - startTime) / 60_000L
    val seconds = ((end - startTime) % 60_000L) / 1000L
    return "${minutes} min ${seconds}s"
}
