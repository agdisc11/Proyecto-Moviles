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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.navigation.Routes
import com.upchiapas.kt_demohilt.core.ui.formatKm
import com.upchiapas.kt_demohilt.core.ui.formatSteps
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.DashboardViewModel
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButton
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButtonStyle
import com.upchiapas.kt_demohilt.ui.components.cards.AndaraCard
import com.upchiapas.kt_demohilt.ui.components.cards.OfferCard
import com.upchiapas.kt_demohilt.ui.components.cards.StatTile
import com.upchiapas.kt_demohilt.ui.components.cards.GoalReachedBanner
import com.upchiapas.kt_demohilt.ui.components.progress.StepsRing
import com.upchiapas.kt_demohilt.ui.theme.Spacing
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale


private fun greetingForHour(hour: Int) = when {
    hour < 12 -> "Buenos días"
    hour < 19 -> "Buenas tardes"
    else -> "Buenas noches"
}

@Composable
fun DashboardScreen(
    onNavigate: (String) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val greeting = remember { greetingForHour(LocalTime.now().hour) }
    val today = remember {
        LocalDate.now()
            .format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale.forLanguageTag("es-MX")))
            .replaceFirstChar { it.uppercase() }
    }
    val firstName = uiState.userName.substringBefore(" ").trim()
    val title = if (firstName.isEmpty()) "¡$greeting!" else "¡$greeting, $firstName!"
    val goalPercent = (uiState.steps * 100 / uiState.stepGoal.coerceAtLeast(1)).coerceAtMost(100)

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f), MaterialTheme.colorScheme.surface),
            ),
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.pageMargin, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            Column {
                Text(today, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(title, style = MaterialTheme.typography.headlineLarge)
            }
            if (uiState.steps >= uiState.stepGoal) {
                GoalReachedBanner(goalSteps = uiState.stepGoal)
            }
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                StepsRing(steps = uiState.steps, goal = uiState.stepGoal, icon = Icons.Outlined.DirectionsWalk)
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                StatTile(
                    "${uiState.estimatedCalories} kcal", "Calorías",
                    icon = Icons.Outlined.LocalFireDepartment,
                )
                StatTile(
                    formatKm(uiState.estimatedDistanceMeters), "Distancia",
                    icon = Icons.Outlined.Straighten,
                )
                StatTile("$goalPercent %", "De la meta", icon = Icons.Outlined.Flag)
            }

            val route = uiState.activeRoute
            if (route != null) {
                AndaraCard(Modifier.fillMaxWidth()) {
                    Text("Recorrido en curso", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${formatKm(route.totalDistanceMeters.toDouble())} · ${formatSteps(route.totalSteps)} pasos",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    AndaraButton(
                        "Continuar recorrido", onClick = { onNavigate(Routes.LIVE_MAP) },
                        modifier = Modifier.fillMaxWidth(), leadingIcon = Icons.Outlined.PlayArrow,
                    )
                }
            } else {
                AndaraButton(
                    "Iniciar recorrido", onClick = { onNavigate(Routes.LIVE_MAP) },
                    modifier = Modifier.fillMaxWidth(), leadingIcon = Icons.Outlined.PlayArrow,
                )
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Cerca de ti", style = MaterialTheme.typography.titleMedium)
                AndaraButton(
                    "Explorar mapa", onClick = { onNavigate(Routes.DISCOVER) },
                    style = AndaraButtonStyle.Text,
                )
            }
            if (uiState.offers.isEmpty()) {
                Text(
                    "Aún no hay ofertas cerca. Explora el mapa para descubrir lugares.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(uiState.offers.take(6)) { offer ->
                        OfferCard(
                            name = offer.businessName,
                            subtitle = offer.title,
                            badge = null,
                            imageUrl = offer.photoUrl,
                            onClick = { onNavigate(Routes.placeDetail(Routes.KIND_OFFER, offer.id)) },
                            modifier = Modifier.width(170.dp),
                        )
                    }
                }
            }
        }
    }
}