package com.upchiapas.kt_demohilt.features.explorer.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.map.OsmMap
import com.upchiapas.kt_demohilt.core.navigation.Routes
import com.upchiapas.kt_demohilt.core.ui.formatDuration
import com.upchiapas.kt_demohilt.core.ui.formatKmPrecise
import com.upchiapas.kt_demohilt.core.ui.formatPace
import com.upchiapas.kt_demohilt.core.ui.formatSteps
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.RouteSummaryViewModel
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButton
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButtonStyle
import com.upchiapas.kt_demohilt.ui.components.cards.AndaraCard
import com.upchiapas.kt_demohilt.ui.components.cards.PlaceCard
import com.upchiapas.kt_demohilt.ui.components.cards.StatTile
import com.upchiapas.kt_demohilt.ui.components.chips.AndaraBadge
import com.upchiapas.kt_demohilt.ui.components.navigation.AndaraTopBar
import com.upchiapas.kt_demohilt.ui.theme.Spacing
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun clockTime(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm"))

private fun dayLabel(millis: Long): String {
    val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    return if (date == LocalDate.now()) {
        "Hoy"
    } else {
        date.format(DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("es-MX")))
    }
}

private fun walkTitle(startMillis: Long): String {
    val hour = Instant.ofEpochMilli(startMillis).atZone(ZoneId.systemDefault()).hour
    return when {
        hour < 12 -> "Paseo de la mañana"
        hour < 19 -> "Paseo de la tarde"
        else -> "Paseo de la noche"
    }
}

@Composable
fun RouteSummaryScreen(
    onNavigate: (String) -> Unit,
    viewModel: RouteSummaryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val route = uiState.route
    val end = route?.endTime ?: route?.startTime
    val durationSeconds = if (route != null && end != null) ((end - route.startTime) / 1000L).coerceAtLeast(0L) else 0L

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            AndaraTopBar(title = "Resumen del recorrido", onBack = { onNavigate(Routes.DASHBOARD) })

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.pageMargin),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                Box(Modifier.fillMaxWidth().height(200.dp).clip(MaterialTheme.shapes.extraLarge)) {
                    OsmMap(
                        modifier = Modifier.fillMaxSize(),
                        routePoints = uiState.points,
                        fitToRoute = true,
                        interactive = false,
                    )
                    AndaraBadge(
                        "Recorrido completado",
                        modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                    )
                }

                if (route != null) {
                    Column {
                        Text(walkTitle(route.startTime), style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "${dayLabel(route.startTime)} · ${clockTime(route.startTime)} – ${clockTime(end ?: route.startTime)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                AndaraCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        StatTile(formatKmPrecise((route?.totalDistanceMeters ?: 0f).toDouble()), "Distancia")
                        StatTile(formatDuration((durationSeconds / 60).toInt()), "Duración")
                        StatTile(formatSteps(route?.totalSteps ?: 0), "Pasos")
                        StatTile(formatPace(durationSeconds, route?.totalDistanceMeters ?: 0f), "Ritmo")
                    }
                }

                if (uiState.visitedPlaces.isNotEmpty()) {
                    Text("Lugares visitados en la ruta", style = MaterialTheme.typography.titleMedium)
                    uiState.visitedPlaces.forEach { place ->
                        PlaceCard(
                            name = place.name,
                            subtitle = place.note,
                            imageUrl = place.photoUri,
                            onClick = {},
                            badge = "Guardado",
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = Spacing.pageMargin, vertical = Spacing.md)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AndaraButton("Hecho", onClick = { onNavigate(Routes.DASHBOARD) }, modifier = Modifier.fillMaxWidth())
                AndaraButton(
                    "Ver historial", onClick = { onNavigate(Routes.HISTORY) },
                    modifier = Modifier.fillMaxWidth(), style = AndaraButtonStyle.Secondary,
                )
            }
        }
    }
}