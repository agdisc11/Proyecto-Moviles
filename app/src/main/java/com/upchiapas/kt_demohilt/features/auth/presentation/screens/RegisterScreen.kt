package com.upchiapas.kt_demohilt.features.auth.presentation.screens

import com.upchiapas.kt_demohilt.ui.components.cards.RoleCard
import com.upchiapas.kt_demohilt.core.session.UserRole
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.navigation.Routes
import com.upchiapas.kt_demohilt.features.auth.presentation.viewmodels.RegisterViewModel
import com.upchiapas.kt_demohilt.ui.components.branding.AuthBackdrop
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButton
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButtonStyle
import com.upchiapas.kt_demohilt.ui.components.inputs.AndaraTextField
import com.upchiapas.kt_demohilt.ui.components.navigation.AndaraTopBar
import com.upchiapas.kt_demohilt.ui.theme.Spacing

@Composable
fun RegisterScreen(
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isRegistered) {
        if (uiState.isRegistered) onNavigate(Routes.PERMISSIONS)
    }

    AuthBackdrop {
        Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
            AndaraTopBar(title = "Crear cuenta", onBack = onBack)
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.pageMargin),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(Spacing.md))
                Text(
                    "Empieza a explorar tu ciudad",
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.align(Alignment.Start),
                )
                Text(
                    "Crea tu cuenta para guardar recorridos y lugares.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Start),
                )
                Spacer(Modifier.height(Spacing.md))
                // El rol se guarda en la API: define a qué pantallas entra la cuenta.
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    RoleCard(
                        "Explorer", "Camina y descubre", Icons.Outlined.DirectionsWalk,
                        selected = uiState.role == UserRole.EXPLORER,
                        onClick = { viewModel.onRoleChange(UserRole.EXPLORER) },
                        modifier = Modifier.weight(1f),
                    )
                    RoleCard(
                        "Business", "Promociona tu local", Icons.Outlined.Storefront,
                        selected = uiState.role == UserRole.BUSINESS_PARTNER,
                        onClick = { viewModel.onRoleChange(UserRole.BUSINESS_PARTNER) },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(Spacing.md))
                AndaraTextField(
                    uiState.name, viewModel::onNameChange, "Nombre", Modifier.fillMaxWidth(),
                    leadingIcon = Icons.Outlined.Person, errorMessage = uiState.nameError,
                )
                Spacer(Modifier.height(12.dp))
                AndaraTextField(
                    uiState.email, viewModel::onEmailChange, "Correo electrónico", Modifier.fillMaxWidth(),
                    leadingIcon = Icons.Outlined.Email, keyboardType = KeyboardType.Email,
                    errorMessage = uiState.emailError,
                )
                Spacer(Modifier.height(12.dp))
                AndaraTextField(
                    uiState.password, viewModel::onPasswordChange, "Contraseña", Modifier.fillMaxWidth(),
                    leadingIcon = Icons.Outlined.Lock, isPassword = true, errorMessage = uiState.passwordError,
                )
                Spacer(Modifier.height(12.dp))
                AndaraTextField(
                    uiState.confirmPassword, viewModel::onConfirmPasswordChange, "Confirmar contraseña",
                    Modifier.fillMaxWidth(),
                    leadingIcon = Icons.Outlined.Lock, isPassword = true, errorMessage = uiState.confirmPasswordError,
                )
                uiState.serverError?.let {
                    Text(
                        it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Start).padding(top = 12.dp, start = 4.dp),
                    )
                }
                Spacer(Modifier.height(Spacing.lg))
                AndaraButton(
                    "Crear cuenta", onClick = viewModel::register,
                    modifier = Modifier.fillMaxWidth(), loading = uiState.isLoading,
                )
                Spacer(Modifier.height(Spacing.md))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "¿Ya tienes cuenta?",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    AndaraButton("Iniciar sesión", onClick = onBack, style = AndaraButtonStyle.Text)
                }
                Spacer(Modifier.height(Spacing.md))
            }
        }
    }
}
