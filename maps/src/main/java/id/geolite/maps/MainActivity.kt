package id.geolite.maps

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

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
                onMapReady = { map, overlay -> mapView = map; locationOverlay = overlay }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GeoLiteApp(
    onLocation: () -> Unit,
    onNearby: () -> Unit,
    onMapReady: (MapView, MyLocationNewOverlay) -> Unit
) {
    var dark by remember { mutableStateOf(false) }
    var offlinePanel by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var showNearby by remember { mutableStateOf(false) }
    val colors = if (dark) darkColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF8AB4F8), secondary = androidx.compose.ui.graphics.Color(0xFF80CBC4)) else lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF176B5B), secondary = androidx.compose.ui.graphics.Color(0xFF397F72))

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
                Surface(Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(12.dp), shape = RoundedCornerShape(18.dp), tonalElevation = 5.dp) {
                    OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search places…") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true)
                }
                Column(Modifier.align(Alignment.BottomEnd).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SmallFloatingActionButton(onClick = onLocation) { Icon(Icons.Default.MyLocation, "My location") }
                    SmallFloatingActionButton(onClick = { dark = !dark }) { Icon(Icons.Default.Contrast, "Change theme") }
                }
                if (offlinePanel) Surface(Modifier.align(Alignment.BottomCenter).padding(12.dp), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface) {
                    Text("Offline map packs are not enabled yet. The next milestone adds region downloads and local tile storage.", modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                }
                if (showNearby) AlertDialog(
                    onDismissRequest = { showNearby = false },
                    confirmButton = { TextButton(onClick = { showNearby = false }) { Text("OK") } },
                    title = { Text("Nearby devices") },
                    text = { Text("Bluetooth permissions are requested only when you open Nearby. BLE discovery and nearby user sharing will be added in a later milestone and will require explicit consent.") }
                )
            }
        }
    }
}
