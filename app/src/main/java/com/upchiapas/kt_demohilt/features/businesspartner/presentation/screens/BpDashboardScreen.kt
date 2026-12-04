package com.upchiapas.kt_demohilt.features.businesspartner.presentation.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.upchiapas.kt_demohilt.ui.components.feedback.ErrorState
import com.upchiapas.kt_demohilt.ui.components.feedback.LoadingState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.navigation.Routes
import com.upchiapas.kt_demohilt.features.auth.presentation.viewmodels.SessionViewModel
import com.upchiapas.kt_demohilt.features.businesspartner.presentation.viewmodels.BpDashboardViewModel
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButton
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButtonStyle
import com.upchiapas.kt_demohilt.ui.components.cards.AndaraCard
import com.upchiapas.kt_demohilt.ui.components.cards.StatTile
import com.upchiapas.kt_demohilt.ui.components.chips.AndaraBadge
import com.upchiapas.kt_demohilt.ui.components.feedback.EmptyState
import com.upchiapas.kt_demohilt.ui.theme.Spacing

@Composable
fun BpDashboardScreen(
    onNavigate: (String) -> Unit,
    viewModel: BpDashboardViewModel = hiltViewModel(),
    sessionViewModel: SessionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.pageMargin, vertical = Spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Mi negocio", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Administra tus ofertas",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AndaraButton("Salir", onClick = sessionViewModel::logout, style = AndaraButtonStyle.Text)
        }

        Column(
            modifier = Modifier.padding(horizontal = Spacing.pageMargin),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricTile(Icons.Outlined.LocalOffer, "Ofertas", "${uiState.metrics.totalOffers}", Modifier.weight(1f))
                MetricTile(Icons.Outlined.Visibility, "Vistas", "${uiState.metrics.totalViews}", Modifier.weight(1f))
            }
            AndaraButton(
                "Crear oferta",
                onClick = { onNavigate(Routes.CREATE_OFFER) },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = Icons.Outlined.Add,
            )
            Text("Mis ofertas", style = MaterialTheme.typography.titleMedium)
            if (uiState.error != null && uiState.offers.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Sin conexión: mostrando datos guardados.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                    AndaraButton("Reintentar", onClick = viewModel::refresh, style = AndaraButtonStyle.Text)
                }
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (uiState.offers.isEmpty() && uiState.isLoading) {
                LoadingState()
            } else if (uiState.offers.isEmpty() && uiState.error != null) {
                ErrorState(uiState.error!!, onRetry = viewModel::refresh)
            } else if (uiState.offers.isEmpty()) {
                EmptyState(
                    icon = Icons.Outlined.LocalOffer,
                    title = "Aún no tienes ofertas",
                    message = "Crea la primera para que los exploradores te encuentren.",
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().navigationBarsPadding(),
                    contentPadding = PaddingValues(horizontal = Spacing.pageMargin, vertical = Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(uiState.offers, key = { "bp-offer-${it.id}" }) { offer ->
                        BpOfferCard(offer)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(icon: ImageVector, label: String, value: String, modifier: Modifier = Modifier) {
    AndaraCard(modifier) {
        StatTile(
            value = value, label = label, icon = icon,
            modifier = Modifier.fillMaxWidth(),
            valueStyle = MaterialTheme.typography.headlineLarge,
        )
    }
}

@Composable
private fun BpOfferCard(offer: Offer) {
    AndaraCard(Modifier.fillMaxWidth()) {
        offer.photoUrl?.let { url ->
            AsyncImage(
                model = url,
                contentDescription = "Foto de ${offer.businessName}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(120.dp).clip(MaterialTheme.shapes.large),
            )
            Spacer(Modifier.height(10.dp))
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                offer.title, style = MaterialTheme.typography.titleMedium,
                maxLines = 1, modifier = Modifier.weight(1f),
            )
            AndaraBadge("${offer.radiusMeters.toInt()} m")
        }
        Text(
            offer.businessName,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (offer.description.isNotBlank()) {
            Text(
                offer.description,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}