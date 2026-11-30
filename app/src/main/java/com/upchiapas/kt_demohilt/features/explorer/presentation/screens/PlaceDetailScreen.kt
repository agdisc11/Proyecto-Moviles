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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.upchiapas.kt_demohilt.core.ui.formatDistance
import com.upchiapas.kt_demohilt.core.ui.openDirections
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.PlaceDetail
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.PlaceDetailViewModel
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButton
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraIconButton
import com.upchiapas.kt_demohilt.ui.components.cards.AndaraCard
import com.upchiapas.kt_demohilt.ui.components.chips.AndaraBadge
import com.upchiapas.kt_demohilt.ui.components.feedback.EmptyState
import com.upchiapas.kt_demohilt.ui.components.feedback.LoadingState
import com.upchiapas.kt_demohilt.ui.theme.Spacing
import java.util.Locale

@Composable
fun PlaceDetailScreen(
    onBack: () -> Unit,
    viewModel: PlaceDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val detail = state.detail

    Surface(Modifier.fillMaxSize()) {
        when {
            state.loading -> LoadingState()
            detail == null -> EmptyState(
                icon = Icons.Outlined.Place,
                title = "No encontramos este lugar",
                message = "Puede que ya no esté disponible.",
                actionLabel = "Volver",
                onAction = onBack,
            )
            else -> DetailContent(detail, onBack)
        }
    }
}

@Composable
private fun DetailContent(detail: PlaceDetail, onBack: () -> Unit) {
    val context = LocalContext.current

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().height(260.dp).background(MaterialTheme.colorScheme.surfaceContainer)) {
                AsyncImage(
                    model = detail.photoUri,
                    contentDescription = detail.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                if (detail.photoUri == null) {
                    Icon(
                        if (detail.isOffer) Icons.Outlined.Storefront else Icons.Outlined.Place,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.align(Alignment.Center).size(64.dp),
                    )
                }
                AndaraIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(Spacing.pageMargin),
                )
            }

            Column(
                modifier = Modifier.padding(horizontal = Spacing.pageMargin, vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Column {
                    AndaraBadge(if (detail.isOffer) "Oferta" else "Lugar guardado")
                    Spacer(Modifier.height(8.dp))
                    Text(detail.name, style = MaterialTheme.typography.headlineLarge)
                    detail.distanceMeters?.let {
                        Text(
                            "${formatDistance(it)} de ti",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (detail.isOffer) {
                    Text("Ofertas vigentes", style = MaterialTheme.typography.titleMedium)
                    AndaraCard(Modifier.fillMaxWidth()) {
                        AndaraBadge("Oferta activa")
                        Spacer(Modifier.height(8.dp))
                        Text(detail.headline, style = MaterialTheme.typography.titleMedium)
                        if (detail.description.isNotBlank()) {
                            Text(
                                detail.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        detail.radiusMeters?.let {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Se avisa a menos de ${it.toInt()} m del local.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else if (detail.headline.isNotBlank()) {
                    Text("Nota", style = MaterialTheme.typography.titleMedium)
                    AndaraCard(Modifier.fillMaxWidth()) {
                        Text(detail.headline, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                AndaraCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Ubicación",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                String.format(Locale.US, "%.5f, %.5f", detail.latitude, detail.longitude),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        Icon(Icons.Outlined.Place, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        Column(Modifier.padding(horizontal = Spacing.pageMargin, vertical = Spacing.md).navigationBarsPadding()) {
            AndaraButton(
                text = "Cómo llegar",
                onClick = { openDirections(context, detail.name, detail.latitude, detail.longitude) },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = Icons.Outlined.Directions,
            )
        }
    }
}