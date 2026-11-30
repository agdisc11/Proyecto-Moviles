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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.ui.formatDuration
import com.upchiapas.kt_demohilt.core.ui.formatKm
import com.upchiapas.kt_demohilt.core.ui.formatSteps
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.StatsPeriod
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.StatsViewModel
import com.upchiapas.kt_demohilt.ui.components.cards.AndaraCard
import com.upchiapas.kt_demohilt.ui.components.charts.WeeklyBarChart
import com.upchiapas.kt_demohilt.ui.components.chips.AndaraBadge
import com.upchiapas.kt_demohilt.ui.components.navigation.AndaraSegmentedControl
import com.upchiapas.kt_demohilt.ui.theme.RoundShape
import com.upchiapas.kt_demohilt.ui.theme.Spacing
import com.upchiapas.kt_demohilt.ui.theme.TabularNumbers

@Composable
fun StatsScreen(
    onBack: () -> Unit, // se conserva por compatibilidad con AppNavHost; la barra inferior ya navega
    viewModel: StatsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selected = uiState.selected

    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.pageMargin, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Estadísticas", style = MaterialTheme.typography.headlineLarge)
            if (uiState.goalSteps != null && uiState.goalsMet > 0) {
                AndaraBadge(if (uiState.goalsMet == 1) "1 meta cumplida" else "${uiState.goalsMet} metas cumplidas")
            }
        }

        AndaraSegmentedControl(
            options = StatsPeriod.entries.map { it.label },
            selectedIndex = uiState.period.ordinal,
            onSelected = { viewModel.onPeriodChange(StatsPeriod.entries[it]) },
        )

        AndaraCard(Modifier.fillMaxWidth()) {
            if (selected != null) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(
                            selected.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "${formatSteps(selected.steps)} pasos",
                            style = MaterialTheme.typography.headlineMedium.merge(TabularNumbers),
                        )
                    }
                    uiState.goalSteps?.let {
                        Text(
                            "Meta: ${formatSteps(it)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(Spacing.md))
                WeeklyBarChart(
                    values = uiState.buckets.map { it.steps },
                    labels = uiState.buckets.map { it.label },
                    goal = uiState.goalSteps,
                    selectedIndex = uiState.selectedIndex,
                    onSelect = viewModel::onSelect,
                )
                if (!uiState.hasData) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Aún no hay recorridos en este periodo. Pulsa el botón de inicio para registrar el primero.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        uiState.averageDailySteps?.let { average ->
            AndaraCard(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(40.dp).clip(RoundShape).background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Outlined.DirectionsWalk, null, tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Promedio diario",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        "${formatSteps(average)} pasos",
                        style = MaterialTheme.typography.titleMedium.merge(TabularNumbers),
                    )
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryTile("Total distancia", formatKm(uiState.totalDistanceMeters.toDouble()), Modifier.weight(1f))
            SummaryTile(
                "Tiempo acumulado",
                formatDuration((uiState.totalDurationSeconds / 60).toInt()),
                Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SummaryTile(label: String, value: String, modifier: Modifier = Modifier) {
    AndaraCard(modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.headlineMedium.merge(TabularNumbers))
    }
}