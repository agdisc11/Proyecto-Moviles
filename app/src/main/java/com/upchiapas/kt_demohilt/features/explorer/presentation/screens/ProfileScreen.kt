package com.upchiapas.kt_demohilt.features.explorer.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.navigation.Routes
import com.upchiapas.kt_demohilt.core.permissions.AppPermissions
import com.upchiapas.kt_demohilt.core.permissions.rememberPermissionRequester
import com.upchiapas.kt_demohilt.core.ui.formatSteps
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.ProfileViewModel
import com.upchiapas.kt_demohilt.ui.components.branding.AndaraAvatar
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButton
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButtonStyle
import com.upchiapas.kt_demohilt.ui.components.settings.GoalStepperRow
import com.upchiapas.kt_demohilt.ui.components.settings.SettingsDivider
import com.upchiapas.kt_demohilt.ui.components.settings.SettingsSection
import com.upchiapas.kt_demohilt.ui.components.settings.SettingsSwitchRow
import com.upchiapas.kt_demohilt.ui.components.settings.SettingsValueRow
import com.upchiapas.kt_demohilt.ui.theme.Spacing
import java.util.Locale

@Composable
fun ProfileScreen(
    onNavigate: (String) -> Unit,
    onBack: () -> Unit, // se conserva por compatibilidad con AppNavHost; la barra inferior ya navega
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.settings
    val permissions = rememberPermissionRequester()
    val permissionsOk = permissions.areGranted(AppPermissions.all.toTypedArray())

    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.pageMargin, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AndaraAvatar(name = uiState.name)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(uiState.name.ifBlank { "Explorador" }, style = MaterialTheme.typography.headlineMedium)
            Text(
                uiState.email,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        SettingsSection("Mi actividad") {
            SettingsValueRow(
                icon = Icons.Outlined.History, label = "Guardados e historial", value = null,
                onClick = { onNavigate(Routes.HISTORY) },
            )
        }

        SettingsSection("Metas diarias") {
            GoalStepperRow(
                icon = Icons.Outlined.DirectionsWalk, label = "Pasos",
                value = formatSteps(settings.stepGoal),
                onDecrement = { viewModel.changeStepGoal(-500) },
                onIncrement = { viewModel.changeStepGoal(500) },
            )
            SettingsDivider()
            GoalStepperRow(
                icon = Icons.Outlined.Straighten, label = "Distancia",
                value = String.format(Locale.US, "%.1f km", settings.distanceGoalKm),
                onDecrement = { viewModel.changeDistanceGoal(-0.5f) },
                onIncrement = { viewModel.changeDistanceGoal(0.5f) },
            )
        }

        SettingsSection("Preferencias") {
            SettingsSwitchRow(
                icon = Icons.Outlined.Notifications, label = "Aviso de meta cumplida",
                checked = settings.goalReachedAlert, onCheckedChange = viewModel::setGoalReachedAlert,
            )
            SettingsDivider()
            SettingsSwitchRow(
                icon = Icons.Outlined.CalendarMonth, label = "Resumen semanal",
                checked = settings.weeklySummary, onCheckedChange = viewModel::setWeeklySummary,
            )
            SettingsDivider()
            SettingsValueRow(
                icon = Icons.Outlined.VerifiedUser, label = "Permisos concedidos",
                value = if (permissionsOk) "Activos" else "Pendientes",
                onClick = { onNavigate(Routes.PERMISSIONS) },
            )
            SettingsDivider()
            SettingsValueRow(
                icon = Icons.Outlined.Contrast, label = "Tema",
                value = settings.themeMode.label, onClick = viewModel::cycleTheme,
            )
            SettingsDivider()
            SettingsValueRow(
                icon = Icons.Outlined.Email, label = "Contáctame", value = null,
                onClick = { onNavigate(Routes.CONTACT) },
            )
        }

        AndaraButton("Cerrar sesión", onClick = viewModel::logout, style = AndaraButtonStyle.Text)
    }
}