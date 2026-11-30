package com.upchiapas.kt_demohilt.features.explorer.presentation.screens

import androidx.activity.ComponentActivity
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.navigation.Routes
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.SavePlaceViewModel
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButton
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButtonStyle
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraIconButton
import com.upchiapas.kt_demohilt.ui.components.inputs.AndaraTextField
import com.upchiapas.kt_demohilt.ui.theme.SheetShape
import com.upchiapas.kt_demohilt.ui.theme.Spacing
import kotlinx.coroutines.delay

@Composable
fun SavePlaceScreen(
    onNavigate: (String) -> Unit,
    onBack: () -> Unit = {},
    viewModel: SavePlaceViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = remember(context) { context as ComponentActivity }
    val previewView = remember { PreviewView(context) }

    LaunchedEffect(Unit) {
        viewModel.prepareCamera(lifecycleOwner, previewView)
    }

    LaunchedEffect(uiState.saved) {
        if (uiState.saved) onNavigate(Routes.HISTORY)
    }

    // El error se muestra unos segundos y se limpia solo.
    LaunchedEffect(uiState.error) {
        if (uiState.error != null) {
            delay(4_000)
            viewModel.clearError()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

        AndaraIconButton(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Volver",
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(Spacing.pageMargin),
        )

        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().imePadding()) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .shadow(12.dp, SheetShape)
                    .clip(SheetShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .navigationBarsPadding()
                    .padding(horizontal = Spacing.pageMargin)
                    .padding(top = Spacing.lg, bottom = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Guardar lugar", style = MaterialTheme.typography.headlineMedium)
                AndaraTextField(
                    value = uiState.name,
                    onValueChange = viewModel::onNameChange,
                    label = "Nombre del lugar",
                    modifier = Modifier.fillMaxWidth(),
                )
                AndaraTextField(
                    value = uiState.note,
                    onValueChange = viewModel::onNoteChange,
                    label = "Nota (opcional)",
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (uiState.photoUri != null) {
                    Text(
                        "Foto capturada ✓",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                uiState.error?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AndaraButton(
                        text = "Capturar foto",
                        onClick = viewModel::capturePhoto,
                        modifier = Modifier.weight(1f),
                        style = AndaraButtonStyle.Secondary,
                        leadingIcon = Icons.Outlined.PhotoCamera,
                        loading = uiState.isCapturing,
                    )
                    AndaraButton(
                        text = "Guardar lugar",
                        onClick = viewModel::locateAndSave,
                        modifier = Modifier.weight(1f),
                        leadingIcon = Icons.Outlined.BookmarkBorder,
                        loading = uiState.isSaving,
                    )
                }
            }
        }
    }
}