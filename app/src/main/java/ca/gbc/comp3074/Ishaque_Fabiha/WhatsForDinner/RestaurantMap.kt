package ca.gbc.comp3074.Ishaque_Fabiha.WhatsForDinner

import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private fun hasMapsKey(context: Context): Boolean {
    return try {
        val info = context.packageManager.getApplicationInfo(context.packageName,
            PackageManager.GET_META_DATA)
        val key = info.metaData?.getString("com.google.android.geo.API_KEY")
        !key.isNullOrBlank() && key != "DEFAULT_API_KEY"
    } catch (_: Exception) {
        false
    }
}

@Suppress("DEPRECATION")
private suspend fun findAddress(context: Context, address: String): LatLng? =
    withContext(Dispatchers.IO) {
        try {
            Geocoder(context).getFromLocationName(address, 1)?.firstOrNull()?.let {
                LatLng(it.latitude, it.longitude)
            }
        } catch (_: Exception) {
            null
        }
    }

@Composable
fun RestaurantMapScreen(
    restaurant: Restaurant,
    choosingLocation: Boolean,
    onBack: () -> Unit,
    onConfirm: (Double, Double) -> Unit
) {
    val context = LocalContext.current
    val keyAvailable = remember { hasMapsKey(context) }

    if (!keyAvailable) {
        MapFallback(restaurant, choosingLocation, onBack, onConfirm)
        return
    }

    val savedPoint = if (restaurant.latitude != null && restaurant.longitude != null)
        LatLng(restaurant.latitude, restaurant.longitude) else null

    // The map starts in Toronto until a stored or geocoded restaurant location is available.
    val startingPoint = savedPoint ?: LatLng(43.6532, -79.3832)
    var point by remember { mutableStateOf(savedPoint) }
    var status by remember { mutableStateOf("") }
    val markerState = remember { MarkerState(position = startingPoint) }
    val camera = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(startingPoint, if (savedPoint == null) 11f else 16f)
    }
    var mapLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(savedPoint, restaurant.address) {
        if (savedPoint == null && restaurant.street.isNotBlank() && restaurant.city.isNotBlank()) {
            status = "Finding address..."
            val result = findAddress(context, restaurant.address)
            if (result != null && point == null) {
                point = result
                status = ""
            } else {
                status = if (choosingLocation) "Address not found. Select a point on the map."
                    else "Address not found. Open Google Maps for directions."
            }
        }
    }
    LaunchedEffect(point, mapLoaded) {
        point?.let {
            markerState.position = it
            if (mapLoaded) camera.move(CameraUpdateFactory.newLatLngZoom(it, 16f))
        }
    }

    Column(Modifier.fillMaxSize()) {
        Header(if (choosingLocation) "Choose Location" else "Restaurant Map", onBack)
        GoogleMap(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            cameraPositionState = camera,
            uiSettings = MapUiSettings(zoomControlsEnabled = true),
            onMapLoaded = { mapLoaded = true },
            onMapClick = { if (choosingLocation) { point = it; status = "" } },
            onMapLongClick = { if (choosingLocation) { point = it; status = "" } }
        ) {
            if (point != null) Marker(state = markerState, title = restaurant.name.ifBlank { "Selected Location" })
        }
        Column(Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (status.isNotBlank()) Text(status)
            if (choosingLocation) {
                Text("Tap or hold a point on the map to select the restaurant.")
                val selected = point
                if (selected != null) {
                    Text("Selected: %.5f, %.5f".format(selected.latitude, selected.longitude))
                    OrangeButton("Confirm Location", { onConfirm(selected.latitude, selected.longitude) },
                        Modifier.fillMaxWidth())
                } else {
                    Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
                        Text("Confirm Location")
                    }
                }
            } else {
                OrangeButton("Get Directions", { openDirections(context, restaurant) }, Modifier.fillMaxWidth())
                TextButton(onClick = { openMap(context, restaurant) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Open in Google Maps")
                }
            }
        }
    }
}

@Composable
private fun MapFallback(
    restaurant: Restaurant,
    choosingLocation: Boolean,
    onBack: () -> Unit,
    onConfirm: (Double, Double) -> Unit
) {
    val context = LocalContext.current
    var latitude by remember { mutableStateOf(restaurant.latitude?.toString() ?: "") }
    var longitude by remember { mutableStateOf(restaurant.longitude?.toString() ?: "") }
    var error by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        Header(if (choosingLocation) "Choose Location" else "Restaurant Map", onBack)
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(Modifier.fillMaxWidth().height(150.dp).background(LightGreen),
                contentAlignment = Alignment.Center) {
                Text("Google Maps API key not configured.")
            }
            Text(restaurant.address)
            OutlinedButton(onClick = { openMap(context, restaurant) },
                modifier = Modifier.fillMaxWidth()) { Text("Open in Google Maps") }
            if (choosingLocation) {
                Text("Enter the latitude and longitude from Google Maps.")
                FormField("Latitude", latitude, { latitude = it })
                FormField("Longitude", longitude, { longitude = it })
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
                OrangeButton("Confirm Location", {
                    val lat = latitude.toDoubleOrNull()
                    val lng = longitude.toDoubleOrNull()
                    if (lat != null && lng != null && lat in -90.0..90.0 && lng in -180.0..180.0) {
                        onConfirm(lat, lng)
                    } else {
                        error = "Enter valid latitude and longitude values."
                    }
                }, Modifier.fillMaxWidth())
            } else {
                OrangeButton("Get Directions", { openDirections(context, restaurant) }, Modifier.fillMaxWidth())
            }
        }
    }
}
