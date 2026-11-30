package com.upchiapas.kt_demohilt.features.explorer.presentation.screens

import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButtonStyle
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.navigation.Routes
import com.upchiapas.kt_demohilt.core.permissions.AppPermissions
import com.upchiapas.kt_demohilt.core.permissions.rememberPermissionRequester
import com.upchiapas.kt_demohilt.core.session.UserRole
import com.upchiapas.kt_demohilt.features.auth.presentation.viewmodels.SessionViewModel
import com.upchiapas.kt_demohilt.ui.components.branding.AuthBackdrop
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButton
import com.upchiapas.kt_demohilt.ui.components.cards.AndaraCard
import com.upchiapas.kt_demohilt.ui.components.settings.SettingsDivider
import com.upchiapas.kt_demohilt.ui.theme.RoundShape
import com.upchiapas.kt_demohilt.ui.theme.Spacing

private class PermissionItem(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val permissions: Array<String>,
)

@Composable
fun PermissionsScreen(
    onNavigate: (String) -> Unit,
    sessionViewModel: SessionViewModel = hiltViewModel(),
) {
    val permissions = rememberPermissionRequester()
    val session by sessionViewModel.session.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        permissions.request(AppPermissions.all.toTypedArray())
    }

    val allGranted = permissions.areGranted(AppPermissions.all.toTypedArray())
    val items = remember {
        listOf(
            PermissionItem(Icons.Outlined.LocationOn, "Ubicación GPS", "Trazar tus recorridos sobre el mapa.", AppPermissions.location),
            PermissionItem(Icons.Outlined.DirectionsWalk, "Actividad física", "Contar tus pasos diarios automáticamente.", AppPermissions.activityRecognition),
            PermissionItem(Icons.Outlined.PhotoCamera, "Cámara", "Fotografiar los lugares que guardas.", AppPermissions.camera),
            PermissionItem(Icons.Outlined.Notifications, "Notificaciones", "Avisarte de ofertas y lugares cercanos.", AppPermissions.notifications),
        )
    }

    AuthBackdrop {
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.pageMargin),
        ) {
            Spacer(Modifier.height(56.dp))
            Text("Permisos necesarios", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Para acompañarte en cada caminata, Andara necesita acceso a:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Spacing.lg))

            AndaraCard(Modifier.fillMaxWidth()) {
                items.forEachIndexed { index, item ->
                    if (index > 0) SettingsDivider()
                    PermissionRow(item, granted = permissions.areGranted(item.permissions))
                }
            }

            val goHome = {
                val destination = if (session?.role == UserRole.BUSINESS_PARTNER) Routes.BP_DASHBOARD else Routes.DASHBOARD
                onNavigate(destination)
            }
            val blocked = permissions.deniedForever.isNotEmpty() && !allGranted

            if (blocked) {
                Spacer(Modifier.height(Spacing.md))
                Text(
                    "Rechazaste algún permiso de forma permanente. Para activarlo ve a Ajustes > Permisos. " +
                        "Puedes continuar, pero esas funciones no estarán disponibles.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Spacer(Modifier.height(Spacing.lg))
            AndaraButton(
                text = when {
                    allGranted -> "Continuar"
                    blocked -> "Abrir Ajustes"
                    else -> "Permitir acceso"
                },
                onClick = {
                    when {
                        allGranted -> goHome()
                        blocked -> permissions.openAppSettings()
                        else -> permissions.request(AppPermissions.all.toTypedArray())
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            if (!allGranted) {
                AndaraButton(
                    "Continuar sin estos permisos", onClick = goHome,
                    style = AndaraButtonStyle.Text, modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(Spacing.md))
        }
    }
}

@Composable
private fun PermissionRow(item: PermissionItem, granted: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(item.icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(item.title, style = MaterialTheme.typography.titleMedium)
            Text(
                item.description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            imageVector = if (granted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = if (granted) "Concedido" else "Pendiente",
            tint = if (granted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
        )
    }
}