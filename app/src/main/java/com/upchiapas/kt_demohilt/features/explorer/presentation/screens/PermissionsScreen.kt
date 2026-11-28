package com.upchiapas.kt_demohilt.features.explorer.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.navigation.Routes
import com.upchiapas.kt_demohilt.core.permissions.AppPermissions
import com.upchiapas.kt_demohilt.core.permissions.rememberPermissionRequester
import com.upchiapas.kt_demohilt.core.session.UserRole
import com.upchiapas.kt_demohilt.features.auth.presentation.viewmodels.SessionViewModel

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

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text("Permisos", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Andara necesita estos accesos para registrar tu recorrido, " +
                    "guardar lugares con foto y avisarte de ofertas cercanas.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(24.dp))

            AppPermissions.all.forEach { permission ->
                val granted = permissions.isGranted(permission)
                val rationale = AppPermissions.rationale[permission].orEmpty()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (granted) Icons.Filled.CheckCircle else Icons.Outlined.Error,
                        contentDescription = null,
                        tint = if (granted) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.error,
                    )
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(permission.substringAfterLast('.'), style = MaterialTheme.typography.titleMedium)
                        Text(
                            rationale,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    if (allGranted) {
                        val destination = if (session?.role == UserRole.BUSINESS_PARTNER) {
                            Routes.BP_DASHBOARD
                        } else {
                            Routes.DASHBOARD
                        }
                        onNavigate(destination)
                    } else {
                        permissions.request(AppPermissions.all.toTypedArray())
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (allGranted) "Continuar" else "Permitir acceso")
            }
        }
    }
}
