package com.varanasi.traffic.ui

import android.graphics.drawable.GradientDrawable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.varanasi.traffic.model.TrafficAlert
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@Composable
fun MapScreen(
    alerts: List<TrafficAlert>,
    onAlertClick: (TrafficAlert) -> Unit,
    onLocateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(12.5)
                    controller.setCenter(GeoPoint(25.3176, 82.9739)) // Varanasi District center
                }
            },
            update = { mapView ->
                mapView.overlays.clear()
                alerts.filter { it.status != "removed" }.forEach { alert ->
                    val marker = Marker(mapView).apply {
                        position = GeoPoint(alert.lat, alert.lng)
                        title = alert.titleEn
                        snippet = "${alert.locationName} • ${alert.verificationStatus.key}"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        icon = GradientDrawable().apply {
                            shape = GradientDrawable.OVAL
                            setSize(42, 42)
                            setColor(alert.category.markerColor.toArgb())
                            setStroke(4, android.graphics.Color.WHITE)
                        }
                        setOnMarkerClickListener { _, _ ->
                            onAlertClick(alert)
                            true
                        }
                    }
                    mapView.overlays.add(marker)
                }
                mapView.invalidate()
            }
        )

        FloatingActionButton(
            onClick = onLocateClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Filled.MyLocation, contentDescription = "Current GPS Location")
        }
    }
}
