package id.geolite.maps

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private data class PlaceResult(
    val name: String,
    val latitude: Double,
    val longitude: Double
)

class MainActivity : ComponentActivity() {
    private var mapView: MapView? = null
    private var locationOverlay: MyLocationNewOverlay? = null
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants[Manifest.permission.ACCESS_FINE_LOCATION] == true || grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            locationOverlay?.enableMyLocation()
            locationOverlay?.enableFollowLocation()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance().userAgentValue = packageName
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        setContent {
            GeoLiteApp(
                onLocation = { requestLocation() },
                onNearby = { requestNearbyPermission() },
                onMapReady = { map, overlay -> mapView = map; locationOverlay = overlay },
                onMapSearch = { latitude, longitude ->
                    mapView?.controller?.animateTo(GeoPoint(latitude, longitude))
                    mapView?.controller?.setZoom(16.0)
                }
            )
        }
    }

    private fun requestLocation() {
        val permissions = arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
        if (permissions.any { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }) {
            locationOverlay?.enableMyLocation()
            locationOverlay?.enableFollowLocation()
        } else permissionLauncher.launch(permissions)
    }

    private fun requestNearbyPermission() {
        if (Build.VERSION.SDK_INT >= 31) {
            permissionLauncher.launch(arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT))
        }
    }

    override fun onResume() { super.onResume(); mapView?.onResume() }
    override fun onPause() { mapView?.onPause(); super.onPause() }
    override fun onDestroy() { mapView?.onDetach(); mapView = null; super.onDestroy() }
}

private suspend fun searchPlacesOnline(query: String): List<PlaceResult> = withContext(Dispatchers.IO) {
    val encodedQuery = URLEncoder.encode(query.trim(), "UTF-8")
    val connection = (URL("https://nominatim.openstreetmap.org/search?format=jsonv2&limit=6&q=$encodedQuery").openConnection() as HttpURLConnection)
    try {
        connection.requestMethod = "GET"
        connection.connectTimeout = 10_000
        connection.readTimeout = 12_000
        connection.setRequestProperty("User-Agent", "GeoLiteMaps/1.0 (Android; OpenStreetMap Nominatim client)")
        connection.setRequestProperty("Accept", "application/json")
        val status = connection.responseCode
        if (status !in 200..299) throw IllegalStateException("Location service returned HTTP $status")
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val json = JSONArray(body)
        buildList {
            for (index in 0 until json.length()) {
                val item = json.getJSONObject(index)
                val lat = item.optString("lat").toDoubleOrNull() ?: continue
                val lon = item.optString("lon").toDoubleOrNull() ?: continue
                val displayName = item.optString("display_name").ifBlank { query }
                add(PlaceResult(displayName, lat, lon))
            }
        }
    } finally {
        connection.disconnect()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GeoLiteApp(
    onLocation: () -> Unit,
    onNearby: () -> Unit,
    onMapReady: (MapView, MyLocationNewOverlay) -> Unit,
    onMapSearch: (Double, Double) -> Unit
) {
    var dark by remember { mutableStateOf(false) }
    var offlinePanel by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var showNearby by remember { mutableStateOf(false) }
    var searching by remember { mutableStateOf(false) }
    var searchMessage by remember { mutableStateOf<String?>(null) }
    var results by remember { mutableStateOf<List<PlaceResult>>(emptyList()) }
    val scope = rememberCoroutineScope()
    val colors = if (dark) darkColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF8AB4F8), secondary = androidx.compose.ui.graphics.Color(0xFF80CBC4)) else lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF176B5B), secondary = androidx.compose.ui.graphics.Color(0xFF397F72))

    fun performSearch() {
        if (query.trim().length < 2 || searching) return
        scope.launch {
            searching = true
            searchMessage = "Searching OpenStreetMap…"
            results = emptyList()
            try {
                results = searchPlacesOnline(query)
                searchMessage = if (results.isEmpty()) "No matching places found. Try another search." else null
            } catch (error: Exception) {
                searchMessage = "Search failed. Check your internet connection and try again."
            } finally {
                searching = false
            }
        }
    }

    MaterialTheme(colorScheme = colors) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("GeoLite Maps", style = MaterialTheme.typography.titleLarge) },
                    navigationIcon = { Icon(Icons.Default.Explore, contentDescription = "GeoLite", modifier = Modifier.padding(start = 16.dp)) },
                    actions = { IconButton(onClick = { dark = !dark }) { Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = "Toggle theme") } }
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(selected = !offlinePanel, onClick = { offlinePanel = false }, icon = { Icon(Icons.Default.Map, null) }, label = { Text("Map") })
                    NavigationBarItem(selected = offlinePanel, onClick = { offlinePanel = true }, icon = { Icon(Icons.Default.CloudDownload, null) }, label = { Text("Offline") })
                    NavigationBarItem(selected = false, onClick = { onNearby(); showNearby = true }, icon = { Icon(Icons.Default.Devices, null) }, label = { Text("Nearby") })
                    NavigationBarItem(selected = false, onClick = onLocation, icon = { Icon(Icons.Default.MyLocation, null) }, label = { Text("Location") })
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                AndroidView(
                    factory = { context ->
                        MapView(context).apply {
                            setTileSource(TileSourceFactory.MAPNIK)
                            setMultiTouchControls(true)
                            controller.setZoom(13.0)
                            controller.setCenter(GeoPoint(-0.3050, 100.3692))
                            val overlay = MyLocationNewOverlay(GpsMyLocationProvider(context), this)
                            overlays.add(overlay)
                            onMapReady(this, overlay)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
                Column(
                    Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(shape = RoundedCornerShape(18.dp), tonalElevation = 5.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 6.dp)) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it; results = emptyList(); searchMessage = null },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("Search places, addresses or cities") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { performSearch() })
                            )
                            IconButton(onClick = { performSearch() }, enabled = query.trim().length >= 2 && !searching) {
                                if (searching) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                                else Icon(Icons.Default.Search, contentDescription = "Find location")
                            }
                        }
                    }
                    if (searchMessage != null) {
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 4.dp) {
                            Text(searchMessage!!, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (results.isNotEmpty()) {
                        Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 6.dp) {
                            Column {
                                results.forEachIndexed { index, place ->
                                    Row(
                                        Modifier.fillMaxWidth().clickable {
                                            onMapSearch(place.latitude, place.longitude)
                                            query = place.name
                                            results = emptyList()
                                            searchMessage = null
                                        }.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Place, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(10.dp))
                                        Text(place.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                                    }
                                    if (index != results.lastIndex) HorizontalDivider()
                                }
                                Text("Search results © OpenStreetMap contributors", modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Column(Modifier.align(Alignment.BottomEnd).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SmallFloatingActionButton(onClick = onLocation) { Icon(Icons.Default.MyLocation, "My location") }
                    SmallFloatingActionButton(onClick = { dark = !dark }) { Icon(Icons.Default.Contrast, "Change theme") }
                }
                if (offlinePanel) Surface(Modifier.align(Alignment.BottomCenter).padding(12.dp), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface) {
                    Text("Offline map downloads are not available yet. Region downloads and local tile storage are planned for a future update.", modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                }
                if (showNearby) AlertDialog(
                    onDismissRequest = { showNearby = false },
                    confirmButton = { TextButton(onClick = { showNearby = false }) { Text("OK") } },
                    title = { Text("Nearby devices") },
                    text = { Text("Bluetooth permissions are requested only when you open Nearby. Bluetooth discovery and nearby user sharing are planned for a future update and will require your explicit consent.") }
                )
            }
        }
    }
}
