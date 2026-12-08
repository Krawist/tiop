package com.tiop.feature.places.map

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.tiop.core.design.component.TiopMapMe
import com.tiop.core.design.component.TiopPlacePin
import com.tiop.core.design.image.tiopHttpClient
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.place.GeoPoint
import com.tiop.feature.places.R
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.module.http.HttpRequestUtil

// The tiles of OpenStreetMap, drawn as they are: no key, no account. Their attribution is drawn on the map.
private const val OSM_STYLE = """
{
  "version": 8,
  "sources": {
    "osm": {
      "type": "raster",
      "tiles": ["https://tile.openstreetmap.org/{z}/{x}/{y}.png"],
      "tileSize": 256,
      "maxzoom": 19
    }
  },
  "layers": [{ "id": "osm", "type": "raster", "source": "osm" }]
}
"""

// Yaoundé, where the map opens when nothing else tells where the user is.
private val DEFAULT_CENTRE = GeoPoint(latitude = 3.8667, longitude = 11.5167)
private const val NEIGHBOURHOOD_ZOOM = 15.0
private const val ATTRIBUTION_ALPHA = 0.7f

// The box a mark of the map is centred in, as large as a pin.
private val MarkSize = 32.dp

/**
 * A map of the neighbourhood around [centre] on OpenStreetMap tiles, with the numbered [pins] of the places and the
 * user's position [me]. A map that is not [interactive] does not move under the finger, as a small picture.
 */
@Composable
internal fun PlaceMap(
    pins: List<MapPin>,
    me: GeoPoint?,
    centre: GeoPoint?,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
) {
    val context = LocalContext.current
    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    // Each move of the camera moves the pins, drawn by Compose over the map.
    var moves by remember { mutableIntStateOf(0) }
    val mapView = remember {
        mapViewOf(context).apply {
            getMapAsync { loaded ->
                loaded.setStyle(Style.Builder().fromJson(OSM_STYLE))
                loaded.uiSettings.apply {
                    isLogoEnabled = false
                    isAttributionEnabled = false
                    isRotateGesturesEnabled = false
                    isTiltGesturesEnabled = false
                    setAllGesturesEnabled(interactive)
                }
                loaded.addOnCameraMoveListener { moves++ }
                loaded.addOnCameraIdleListener { moves++ }
                map = loaded
            }
        }
    }
    MapLifecycle(mapView)
    val target = centre ?: me ?: DEFAULT_CENTRE
    LaunchedEffect(map, target) {
        map?.cameraPosition = CameraPosition.Builder()
            .target(LatLng(target.latitude, target.longitude))
            .zoom(NEIGHBOURHOOD_ZOOM)
            .build()
        moves++
    }
    Box(modifier = modifier.clip(RoundedCornerShape(TiopRadius.large))) {
        AndroidView(factory = { mapView }, modifier = Modifier.matchParentSize())
        map?.let { shown ->
            // Keyed on the moves of the camera, so that each move draws the pins again at their new place.
            key(moves) {
                me?.let { MapMark(map = shown, position = it) { TiopMapMe() } }
                pins.forEach { pin ->
                    MapMark(map = shown, position = pin.position) {
                        TiopPlacePin(number = pin.number, toTry = pin.toTry)
                    }
                }
            }
        }
        Text(
            text = stringResource(R.string.places_map_attribution),
            style = TiopTheme.type.caption,
            color = TiopTheme.palette.ink,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .background(Color.White.copy(alpha = ATTRIBUTION_ALPHA))
                .padding(horizontal = TiopSpacing.space1),
        )
    }
}

/** Creates the map view in the [context], once MapLibre is set to fetch its tiles under Tiop's name. */
private fun mapViewOf(context: Context): MapView {
    MapLibre.getInstance(context)
    HttpRequestUtil.setOkHttpClient(tiopHttpClient())
    return MapView(context).apply { onCreate(null) }
}

/** Draws the [content] centred on the [position] of the [map], where the camera shows it now. */
@Composable
private fun MapMark(map: MapLibreMap, position: GeoPoint, content: @Composable () -> Unit) {
    val point = map.projection.toScreenLocation(LatLng(position.latitude, position.longitude))
    val half = with(LocalDensity.current) { (MarkSize / 2).roundToPx() }
    Box(
        modifier = Modifier.offset { IntOffset(point.x.toInt() - half, point.y.toInt() - half) }.size(MarkSize),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/** Passes the life of the screen on to the [mapView], which needs it to draw, pause and free its memory. */
@Composable
private fun MapLifecycle(mapView: MapView) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }
}
