package com.upchiapas.kt_demohilt.features.businesspartner.presentation.screens

import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButtonStyle
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.material3.Icon
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.compose.rememberLauncherForActivityResult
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
    // Selector de fotos del sistema: no requiere permiso de almacenamiento.
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.onPhotoPicked(uri.toString())
    }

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
            Box(
                modifier = Modifier.fillMaxWidth().height(160.dp).clip(MaterialTheme.shapes.extraLarge)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .clickable { pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                contentAlignment = Alignment.Center,
            ) {
                if (uiState.photoUri != null) {
                    AsyncImage(
                        model = uiState.photoUri,
                        contentDescription = "Foto del local",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.AddPhotoAlternate, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                        Text("Agregar foto del local", style = MaterialTheme.typography.labelLarge)
                        Text(
                            "Se muestra en el detalle de la oferta",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (uiState.photoUri != null) {
                AndaraButton(
                    "Cambiar foto",
                    onClick = { pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    style = AndaraButtonStyle.Text,
                )
            }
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