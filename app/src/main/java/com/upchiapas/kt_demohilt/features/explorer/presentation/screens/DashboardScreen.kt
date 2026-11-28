package com.upchiapas.kt_demohilt.features.explorer.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.DashboardViewModel

private const val STEP_GOAL = 10_000

@Composable
fun DashboardScreen(
    onNavigate: (String) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("¡Buenos días, Sofía!", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Walk. Discover. Connect.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        progress = { (uiState.steps.toFloat() / STEP_GOAL).coerceIn(0f, 1f) },
                        modifier = Modifier.size(88.dp),
                        strokeWidth = 8.dp,
                    )
                    Column(Modifier.padding(start = 20.dp)) {
                        Text(
                            "%,d".format(uiState.steps),
                            style = MaterialTheme.typography.headlineLarge,
                        )
                        Text("pasos hoy", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Meta: ${"%,d".format(STEP_GOAL)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            uiState.activeRoute?.let { route ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Recorrido en curso", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${route.totalDistanceMeters / 1000f} km · ${route.totalSteps} pasos",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { onNavigate(Routes.LIVE_MAP) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Continuar recorrido")
                        }
                    }
                }
            }

            Button(
                onClick = { onNavigate(Routes.LIVE_MAP) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (uiState.activeRoute == null) "Iniciar recorrido" else "Ir al mapa en vivo")
            }
            Button(
                onClick = { onNavigate(Routes.DISCOVER) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Descubrir lugares y ofertas")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = { onNavigate(Routes.HISTORY) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Historial")
                }
                Button(
                    onClick = { onNavigate(Routes.STATS) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Estadísticas")
                }
            }
            Button(
                onClick = { onNavigate(Routes.PROFILE) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Perfil y ajustes")
            }
        }
    }
}
