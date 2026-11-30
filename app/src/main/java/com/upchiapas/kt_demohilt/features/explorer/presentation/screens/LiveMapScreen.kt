package com.upchiapas.kt_demohilt.features.explorer.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.map.OsmMap
import com.upchiapas.kt_demohilt.core.navigation.Routes
import com.upchiapas.kt_demohilt.core.ui.formatClock
import com.upchiapas.kt_demohilt.core.ui.formatKmPrecise
import com.upchiapas.kt_demohilt.core.ui.formatSteps
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.GeoPoint
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.LiveMapViewModel
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButton
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButtonStyle
import com.upchiapas.kt_demohilt.ui.components.cards.StatTile
import com.upchiapas.kt_demohilt.ui.components.chips.AndaraStatusPill
import com.upchiapas.kt_demohilt.ui.theme.GreenJujube
import com.upchiapas.kt_demohilt.ui.theme.OliveDeep
import com.upchiapas.kt_demohilt.ui.theme.PillShape
import com.upchiapas.kt_demohilt.ui.theme.SheetShape
import com.upchiapas.kt_demohilt.ui.theme.Spacing
import kotlinx.coroutines.delay

@Composable
fun LiveMapScreen(
    onNavigate: (String) -> Unit,
    viewModel: LiveMapViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(uiState.finishedRouteId) {
        uiState.finishedRouteId?.let { id ->
            viewModel.clearFinishedRoute()
            onNavigate(Routes.routeSummary(id))
        }
    }

    // Reloj del recorrido: avanza cada segundo solo mientras se graba.
    LaunchedEffect(uiState.isRecording) {
        while (uiState.isRecording) {
            now = System.currentTimeMillis()
            delay(1_000)
        }
    }

    // El error se muestra unos segundos y se limpia solo.
    LaunchedEffect(uiState.error) {
        if (uiState.error != null) {
            delay(4_000)
            viewModel.clearError()
        }
    }

    val route = uiState.route
    val elapsedSeconds = route?.let { ((now - it.startTime) / 1000L).coerceAtLeast(0L).toInt() } ?: 0
    val (statusText, statusColor) = when {
        uiState.isRecording -> "GPS activo · En curso" to GreenJujube
        uiState.isPaused -> "En pausa" to OliveDeep
        else -> "Listo para empezar" to MaterialTheme.colorScheme.outline
    }

    Box(modifier = Modifier.fillMaxSize()) {
        OsmMap(
            modifier = Modifier.fillMaxSize(),
            center = uiState.currentLocation,
            recenterOnChange = true,
            routePoints = uiState.routePoints.map { GeoPoint(it.latitude, it.longitude) },
        )

        AndaraStatusPill(
            text = statusText,
            dotColor = statusColor,
            modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(Spacing.pageMargin),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .shadow(12.dp, SheetShape)
                .clip(SheetShape)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .navigationBarsPadding()
                .padding(horizontal = Spacing.pageMargin)
                .padding(top = 12.dp, bottom = Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier.width(36.dp).height(4.dp).clip(PillShape)
                    .background(MaterialTheme.colorScheme.outlineVariant),
            )
            Spacer(Modifier.height(Spacing.md))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                StatTile(
                    formatKmPrecise((route?.totalDistanceMeters ?: 0f).toDouble()), "Distancia",
                    valueStyle = MaterialTheme.typography.headlineMedium,
                )
                StatTile(formatClock(elapsedSeconds), "Tiempo", valueStyle = MaterialTheme.typography.headlineMedium)
                StatTile(
                    formatSteps(route?.totalSteps ?: 0), "Pasos",
                    valueStyle = MaterialTheme.typography.headlineMedium,
                )
            }

            uiState.error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(Spacing.md))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                when {
                    uiState.isRecording -> {
                        AndaraButton(
                            "Pausar", onClick = viewModel::pause, modifier = Modifier.weight(1f),
                            leadingIcon = Icons.Outlined.Pause,
                        )
                        AndaraButton(
                            "Finalizar", onClick = viewModel::finish, modifier = Modifier.weight(1f),
                            style = AndaraButtonStyle.Secondary, leadingIcon = Icons.Outlined.Stop,
                        )
                    }

                    uiState.isPaused -> {
                        AndaraButton(
                            "Reanudar", onClick = viewModel::resume, modifier = Modifier.weight(1f),
                            leadingIcon = Icons.Outlined.PlayArrow,
                        )
                        AndaraButton(
                            "Finalizar", onClick = viewModel::finish, modifier = Modifier.weight(1f),
                            style = AndaraButtonStyle.Secondary, leadingIcon = Icons.Outlined.Stop,
                        )
                    }

                    else -> {
                        AndaraButton(
                            "Iniciar recorrido", onClick = viewModel::start, modifier = Modifier.weight(1f),
                            leadingIcon = Icons.Outlined.PlayArrow,
                        )
                        AndaraButton(
                            "Guardar lugar", onClick = { onNavigate(Routes.SAVE_PLACE) },
                            modifier = Modifier.weight(1f), style = AndaraButtonStyle.Secondary,
                            leadingIcon = Icons.Outlined.BookmarkBorder,
                        )
                    }
                }
            }
        }
    }
}