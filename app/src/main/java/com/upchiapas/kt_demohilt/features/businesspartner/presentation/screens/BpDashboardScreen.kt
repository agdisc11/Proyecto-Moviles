package com.upchiapas.kt_demohilt.features.businesspartner.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.navigation.Routes
import com.upchiapas.kt_demohilt.features.auth.presentation.viewmodels.SessionViewModel
import com.upchiapas.kt_demohilt.features.businesspartner.presentation.viewmodels.BpDashboardViewModel
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BpDashboardScreen(
    onNavigate: (String) -> Unit,
    viewModel: BpDashboardViewModel = hiltViewModel(),
    sessionViewModel: SessionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Mi negocio") },
                actions = {
                    OutlinedButton(onClick = sessionViewModel::logout) { Text("Salir") }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MetricCard("Ofertas", "${uiState.metrics.totalOffers}", Modifier.weight(1f))
                MetricCard("Vistas", "${uiState.metrics.totalViews}", Modifier.weight(1f))
            }
            Button(
                onClick = { onNavigate(Routes.CREATE_OFFER) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Crear oferta") }

            Text("Mis ofertas", style = MaterialTheme.typography.titleMedium)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (uiState.offers.isEmpty()) {
                    item { Text("Aún no tienes ofertas.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                items(uiState.offers, key = { "bp-offer-${it.id}" }) { offer ->
                    OfferCard(offer)
                }
            }
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(value, style = MaterialTheme.typography.headlineLarge)
            Text(title, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun OfferCard(offer: Offer) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(offer.title, style = MaterialTheme.typography.titleMedium)
            Text(offer.businessName, style = MaterialTheme.typography.labelSmall)
            Text(offer.description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
