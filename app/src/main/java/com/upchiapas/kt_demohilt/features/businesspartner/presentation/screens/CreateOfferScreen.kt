package com.upchiapas.kt_demohilt.features.businesspartner.presentation.screens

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
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.features.businesspartner.presentation.viewmodels.CreateOfferViewModel
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButton
import com.upchiapas.kt_demohilt.ui.components.inputs.AndaraTextField
import com.upchiapas.kt_demohilt.ui.components.navigation.AndaraTopBar
import com.upchiapas.kt_demohilt.ui.theme.Spacing

@Composable
fun CreateOfferScreen(
    onBack: () -> Unit,
    viewModel: CreateOfferViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isCreated) {
        if (uiState.isCreated) onBack()
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        AndaraTopBar(title = "Crear oferta", onBack = onBack)

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.pageMargin),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Cuéntale a los exploradores qué ofreces.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AndaraTextField(
                value = uiState.businessName,
                onValueChange = viewModel::onBusinessNameChange,
                label = "Nombre del negocio",
                leadingIcon = Icons.Outlined.Storefront,
                errorMessage = uiState.businessNameError,
                modifier = Modifier.fillMaxWidth(),
            )
            AndaraTextField(
                value = uiState.title,
                onValueChange = viewModel::onTitleChange,
                label = "Título de la oferta",
                leadingIcon = Icons.Outlined.LocalOffer,
                errorMessage = uiState.titleError,
                modifier = Modifier.fillMaxWidth(),
            )
            AndaraTextField(
                value = uiState.description,
                onValueChange = viewModel::onDescriptionChange,
                label = "Descripción",
                singleLine = false,
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
            AndaraTextField(
                value = uiState.radius,
                onValueChange = viewModel::onRadiusChange,
                label = "Radio de aviso (metros)",
                leadingIcon = Icons.Outlined.Place,
                keyboardType = KeyboardType.Number,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "Los exploradores reciben un aviso cuando están a esta distancia de tu local.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            uiState.error?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }

        Column(Modifier.padding(horizontal = Spacing.pageMargin, vertical = Spacing.md).navigationBarsPadding()) {
            AndaraButton(
                text = "Publicar oferta",
                onClick = viewModel::create,
                modifier = Modifier.fillMaxWidth(),
                loading = uiState.isLoading,
            )
        }
    }
}