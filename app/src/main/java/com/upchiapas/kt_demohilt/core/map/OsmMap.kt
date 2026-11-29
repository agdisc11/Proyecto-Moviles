package com.upchiapas.kt_demohilt.core.map

import android.annotation.SuppressLint
import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.GeoPoint
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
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
 *
 * - recenterOnChange: si es true, el mapa se desplaza cuando `center` cambia.
 * - onMarkerClick: recibe el índice del marcador tocado (en la lista `markers`).
 * - fitToRoute: encuadra toda la ruta en pantalla (para vistas previas).
 * - interactive: si es false, el mapa no responde a gestos.
 */
@SuppressLint("ClickableViewAccessibility")
@Composable
fun OsmMap(
    modifier: Modifier = Modifier,
    center: GeoPoint? = null,
    zoom: Double = 15.0,
    routePoints: List<GeoPoint> = emptyList(),
    markers: List<MapMarker> = emptyList(),
    recenterOnChange: Boolean = false,
    onMarkerClick: ((Int) -> Unit)? = null,
    fitToRoute: Boolean = false,
    interactive: Boolean = true,
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(interactive)
                controller.setZoom(zoom)
                center?.let { controller.setCenter(it.toOsm()) }
                tag = center
                if (!interactive) setOnTouchListener { _, _ -> true }
            }
        },
        update = { mapView ->
            if (recenterOnChange && center != null && mapView.tag != center) {
                mapView.tag = center
                mapView.controller.animateTo(center.toOsm())
            }

            mapView.overlays.clear()

            if (routePoints.size >= 2) {
                mapView.overlays.add(
                    Polyline(mapView).apply {
                        setPoints(routePoints.map { it.toOsm() })
                        outlinePaint.color = Color.rgb(159, 174, 71) // lime olive
                        outlinePaint.strokeWidth = 8f
                    },
                )
                if (fitToRoute) {
                    val box = BoundingBox.fromGeoPoints(routePoints.map { it.toOsm() })
                    mapView.post { mapView.zoomToBoundingBox(box, false, 64) }
                }
            }

            markers.forEachIndexed { index, marker ->
                mapView.overlays.add(
                    Marker(mapView).apply {
                        position = OsmGeoPoint(marker.latitude, marker.longitude)
                        title = marker.title
                        if (onMarkerClick != null) {
                            setOnMarkerClickListener { _, _ ->
                                onMarkerClick(index)
                                true
                            }
                        }
                    },
                )
            }

            mapView.invalidate()
        },
    )
}

private fun GeoPoint.toOsm(): OsmGeoPoint = OsmGeoPoint(latitude, longitude)