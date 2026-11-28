package com.upchiapas.kt_demohilt.core.map

import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.GeoPoint
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint as OsmGeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

data class MapMarker(
    val latitude: Double,
    val longitude: Double,
    val title: String,
)

/**
 * Wrapper de osmdroid (OpenStreetMap) para Compose. Renderiza la ruta como
 * polilínea y los marcadores de lugares/ofertas.
 */
@Composable
fun OsmMap(
    modifier: Modifier = Modifier,
    center: GeoPoint? = null,
    zoom: Double = 15.0,
    routePoints: List<GeoPoint> = emptyList(),
    markers: List<MapMarker> = emptyList(),
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(zoom)
                center?.let { controller.setCenter(it.toOsm()) }
            }
        },
        update = { mapView ->
            mapView.overlays.clear()

            if (routePoints.size >= 2) {
                mapView.overlays.add(
                    Polyline(mapView).apply {
                        setPoints(routePoints.map { it.toOsm() })
                        outlinePaint.color = Color.rgb(94, 139, 26)
                        outlinePaint.strokeWidth = 6f
                    },
                )
            }

            markers.forEach { marker ->
                mapView.overlays.add(
                    Marker(mapView).apply {
                        position = OsmGeoPoint(marker.latitude, marker.longitude)
                        title = marker.title
                    },
                )
            }

            mapView.invalidate()
        },
    )
}

private fun GeoPoint.toOsm(): OsmGeoPoint = OsmGeoPoint(latitude, longitude)
