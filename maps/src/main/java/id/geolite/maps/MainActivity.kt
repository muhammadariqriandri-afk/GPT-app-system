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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import androidx.compose.ui.viewinterop.AndroidView

class MainActivity : ComponentActivity() {
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance().userAgentValue = packageName
        setContent { GeoLiteApp { requestAppPermissions() } }
    }
    private fun requestAppPermissions() {
        val permissions = mutableListOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
        if (Build.VERSION.SDK_INT >= 31) { permissions += Manifest.permission.BLUETOOTH_SCAN; permissions += Manifest.permission.BLUETOOTH_CONNECT }
        permissionLauncher.launch(permissions.toTypedArray())
    }
}

@Composable
private fun GeoLiteApp(onRequestPermissions: () -> Unit) {
    var dark by remember { mutableStateOf(false) }
    var offline by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var showInfo by remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
        Scaffold(topBar = {
            CenterAlignedTopAppBar(title = { Text("GeoLite Maps", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { Icon(Icons.Default.Explore, contentDescription = "GeoLite", modifier = Modifier.padding(start = 16.dp)) },
                actions = { IconButton(onClick = { dark = !dark }) { Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = "Toggle theme") } })
        }, bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = true, onClick = {}, icon = { Icon(Icons.Default.Map, null) }, label = { Text("Map") })
                NavigationBarItem(selected = false, onClick = { offline = !offline }, icon = { Icon(Icons.Default.CloudDownload, null) }, label = { Text("Offline") })
                NavigationBarItem(selected = false, onClick = { showInfo = true }, icon = { Icon(Icons.Default.Devices, null) }, label = { Text("Nearby") })
                NavigationBarItem(selected = false, onClick = onRequestPermissions, icon = { Icon(Icons.Default.MyLocation, null) }, label = { Text("Location") })
            }
        }) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                AndroidView(factory = { context -> MapView(context).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(13.0)
                    controller.setCenter(GeoPoint(-0.3050, 100.3692))
                } }, modifier = Modifier.fillMaxSize(), update = { it.onResume() })
                Surface(Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(12.dp), shape = RoundedCornerShape(18.dp), tonalElevation = 5.dp) {
                    OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search places…") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true)
                }
                Column(Modifier.align(Alignment.BottomEnd).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SmallFloatingActionButton(onClick = onRequestPermissions) { Icon(Icons.Default.MyLocation, "My location") }
                    SmallFloatingActionButton(onClick = { dark = !dark }) { Icon(Icons.Default.Contrast, "Change map theme") }
                }
                if (offline) Surface(Modifier.align(Alignment.BottomCenter).padding(12.dp), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface) {
                    Text("Offline maps: place compatible osmdroid .mbtiles / .sqlite archives in app storage. Map download manager is planned.", modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                }
                if (showInfo) AlertDialog(onDismissRequest = { showInfo = false }, confirmButton = { TextButton(onClick = { showInfo = false }) { Text("OK") } }, title = { Text("Nearby devices") }, text = { Text("Bluetooth discovery requires runtime permission and explicit user action. Nearby people are not exposed automatically; privacy-preserving sharing needs opt-in.") })
            }
        }
    }
}
