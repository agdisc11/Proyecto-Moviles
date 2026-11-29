package com.upchiapas.kt_demohilt.features.auth.presentation.screens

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
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.navigation.Routes
import com.upchiapas.kt_demohilt.features.auth.presentation.viewmodels.LoginViewModel
import com.upchiapas.kt_demohilt.ui.components.branding.AndaraBrandHeader
import com.upchiapas.kt_demohilt.ui.components.branding.AuthBackdrop
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButton
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButtonStyle
import com.upchiapas.kt_demohilt.ui.components.cards.RoleCard
import com.upchiapas.kt_demohilt.ui.components.inputs.AndaraTextField
import com.upchiapas.kt_demohilt.ui.theme.Spacing

// Solo visual por ahora: el rol real lo define el backend/sesión, no esta selección.
private enum class LoginProfile(val title: String, val subtitle: String) {
    Explorer("Explorer", "Camina y descubre"),
    Business("Business", "Promociona tu local"),
}

@Composable
fun LoginScreen(
    onNavigate: (String) -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var profile by remember { mutableStateOf(LoginProfile.Explorer) }

    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) onNavigate(Routes.PERMISSIONS)
    }

    AuthBackdrop {
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.pageMargin),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(48.dp))
            AndaraBrandHeader()
            Spacer(Modifier.height(Spacing.xl))

            Text("Elige tu perfil", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.align(Alignment.Start))
            Text(
                "Explora la ciudad caminando o conecta tu negocio local.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Start),
            )
            Spacer(Modifier.height(Spacing.md))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RoleCard(
                    LoginProfile.Explorer.title, LoginProfile.Explorer.subtitle, Icons.Outlined.DirectionsWalk,
                    selected = profile == LoginProfile.Explorer, onClick = { profile = LoginProfile.Explorer },
                    modifier = Modifier.weight(1f),
                )
                RoleCard(
                    LoginProfile.Business.title, LoginProfile.Business.subtitle, Icons.Outlined.Storefront,
                    selected = profile == LoginProfile.Business, onClick = { profile = LoginProfile.Business },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(20.dp))
            AndaraTextField(
                value = uiState.email, onValueChange = viewModel::onEmailChange,
                label = "Correo electrónico", leadingIcon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email, errorMessage = uiState.emailError,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            AndaraTextField(
                value = uiState.password, onValueChange = viewModel::onPasswordChange,
                label = "Contraseña", leadingIcon = Icons.Outlined.Lock, isPassword = true,
                errorMessage = uiState.passwordError, modifier = Modifier.fillMaxWidth(),
            )
            uiState.serverError?.let {
                Text(
                    it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Start).padding(top = 12.dp, start = 4.dp),
                )
            }

            Spacer(Modifier.height(Spacing.lg))
            AndaraButton(
                text = "Entrar como ${profile.title}",
                onClick = viewModel::login,
                modifier = Modifier.fillMaxWidth(),
                loading = uiState.isLoading,
            )
            Spacer(Modifier.height(Spacing.md))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "¿Aún no tienes cuenta?",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AndaraButton("Crear cuenta", onClick = { onNavigate(Routes.REGISTER) }, style = AndaraButtonStyle.Text)
            }
            Spacer(Modifier.height(Spacing.md))
        }
    }
}
