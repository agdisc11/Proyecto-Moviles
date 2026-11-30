package com.upchiapas.kt_demohilt.features.contact.presentation.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.features.contact.presentation.viewmodels.ContactViewModel
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButton
import com.upchiapas.kt_demohilt.ui.components.cards.AndaraCard
import com.upchiapas.kt_demohilt.ui.components.inputs.AndaraTextField
import com.upchiapas.kt_demohilt.ui.components.navigation.AndaraTopBar
import com.upchiapas.kt_demohilt.ui.components.settings.SettingsDivider
import com.upchiapas.kt_demohilt.ui.components.settings.SettingsSection
import com.upchiapas.kt_demohilt.ui.components.settings.SettingsValueRow
import com.upchiapas.kt_demohilt.ui.theme.Spacing

private const val CONTACT_EMAIL = "contacto@andara.app"
private const val CONTACT_PHONE = "+529610000000"
private const val CONTACT_WHATSAPP = "529610000000"

@Composable
fun ContactScreen(
    onBack: () -> Unit,
    viewModel: ContactViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    fun open(intent: Intent) {
        runCatching { context.startActivity(intent) }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        AndaraTopBar(title = "Contáctame", onBack = onBack)

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.pageMargin),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "¿Tienes dudas o sugerencias? Escríbenos y te respondemos pronto.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AndaraTextField(
                value = uiState.name,
                onValueChange = viewModel::onNameChange,
                label = "Nombre",
                leadingIcon = Icons.Outlined.Person,
                errorMessage = uiState.nameError,
                modifier = Modifier.fillMaxWidth(),
            )
            AndaraTextField(
                value = uiState.email,
                onValueChange = viewModel::onEmailChange,
                label = "Correo",
                leadingIcon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email,
                errorMessage = uiState.emailError,
                modifier = Modifier.fillMaxWidth(),
            )
            AndaraTextField(
                value = uiState.message,
                onValueChange = viewModel::onMessageChange,
                label = "Mensaje",
                singleLine = false,
                minLines = 4,
                errorMessage = uiState.messageError,
                modifier = Modifier.fillMaxWidth(),
            )

            if (uiState.isSent) {
                AndaraCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                    Text(
                        "¡Mensaje enviado!",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    Text(
                        "Gracias por escribirnos. Te responderemos pronto.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }
            uiState.error?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            SettingsSection("También puedes contactarnos por") {
                SettingsValueRow(
                    icon = Icons.Outlined.Email, label = "Correo", value = CONTACT_EMAIL,
                    onClick = { open(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$CONTACT_EMAIL"))) },
                )
                SettingsDivider()
                SettingsValueRow(
                    icon = Icons.Outlined.Call, label = "Llamar", value = CONTACT_PHONE,
                    onClick = { open(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$CONTACT_PHONE"))) },
                )
                SettingsDivider()
                SettingsValueRow(
                    icon = Icons.Outlined.Chat, label = "WhatsApp", value = null,
                    onClick = { open(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$CONTACT_WHATSAPP"))) },
                )
            }
        }

        Column(Modifier.padding(horizontal = Spacing.pageMargin, vertical = Spacing.md).navigationBarsPadding()) {
            AndaraButton(
                text = "Enviar mensaje",
                onClick = viewModel::send,
                modifier = Modifier.fillMaxWidth(),
                loading = uiState.isLoading,
            )
        }
    }
}