package com.upchiapas.kt_demohilt.features.explorer.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.map.MapMarker
import com.upchiapas.kt_demohilt.core.map.OsmMap
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.GeoPoint
import com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels.DiscoverViewModel

private val DEFAULT_CENTER = GeoPoint(16.7516, -93.1029)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    onBack: () -> Unit,
    viewModel: DiscoverViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Descubrir") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val center = uiState.offers.firstOrNull()
                ?.let { GeoPoint(it.latitude, it.longitude) }
                ?: uiState.places.firstOrNull()
                    ?.let { GeoPoint(it.latitude, it.longitude) }
                ?: DEFAULT_CENTER

            OsmMap(
                modifier = Modifier.fillMaxSize(),
                center = center,
                markers = buildList {
                    uiState.offers.forEach { offer ->
                        add(MapMarker(offer.latitude, offer.longitude, offer.title))
                    }
                    uiState.places.forEach { place ->
                        add(MapMarker(place.latitude, place.longitude, place.name))
                    }
                },
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(androidx.compose.ui.Alignment.BottomCenter)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                uiState.offers.forEach { offer ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(offer.title, style = MaterialTheme.typography.titleMedium)
                            Text(offer.businessName, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
