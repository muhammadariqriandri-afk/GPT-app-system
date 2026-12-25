package id.orbit.browser

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.UUID

private data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val url: String = "",
    val title: String = "New tab"
)

private enum class BrowserTheme { DARK, LIGHT, GRADIENT }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OrbitBrowserApp() }
    }
}

@Composable
private fun OrbitBrowserApp() {
    var theme by remember { mutableStateOf(BrowserTheme.GRADIENT) }
    val tabs = remember { mutableStateListOf(BrowserTab()) }
    var activeId by remember { mutableStateOf(tabs.first().id) }
    var address by remember { mutableStateOf("") }
    var loading by remember { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var showMenu by remember { mutableStateOf(false) }
    val activeTab = tabs.firstOrNull { it.id == activeId } ?: tabs.first()
    val dark = theme != BrowserTheme.LIGHT
    val background = when (theme) {
        BrowserTheme.DARK -> Color(0xFF10131C)
        BrowserTheme.LIGHT -> Color(0xFFF4F6FB)
        BrowserTheme.GRADIENT -> Color(0xFF11152B)
    }
    val surface = when (theme) {
        BrowserTheme.DARK -> Color(0xFF1C2230)
        BrowserTheme.LIGHT -> Color.White
        BrowserTheme.GRADIENT -> Color(0xFF202044)
    }
    val foreground = if (dark) Color(0xFFF4F6FF) else Color(0xFF182033)
    val accent = Color(0xFF7C83FF)
    val keyboard = LocalSoftwareKeyboardController.current

    fun navigate(raw: String) {
        val value = raw.trim()
        if (value.isEmpty()) return
        val target = when {
            value.startsWith("https://", true) || value.startsWith("http://", true) -> value
            value.contains(" ") || !value.contains(".") -> "https://www.google.com/search?q=" +
                URLEncoder.encode(value, StandardCharsets.UTF_8.toString())
            else -> "https://$value"
        }
        val index = tabs.indexOfFirst { it.id == activeId }
        if (index >= 0) tabs[index] = tabs[index].copy(url = target)
        address = target
        keyboard?.hide()
    }

    fun addTab() {
        val tab = BrowserTab()
        tabs.add(tab)
        activeId = tab.id
        address = ""
        webView = null
    }

    fun closeTab(id: String) {
        if (tabs.size == 1) {
            tabs[0] = BrowserTab()
            address = ""
            webView?.loadUrl("about:blank")
        } else {
            val index = tabs.indexOfFirst { it.id == id }
            tabs.removeAll { it.id == id }
            if (activeId == id) {
                val next = tabs[(index - 1).coerceAtLeast(0)]
                activeId = next.id
                address = next.url
                webView = null
            }
        }
    }

    BackHandler(enabled = canGoBack || activeTab.url.isNotEmpty()) {
        if (webView?.canGoBack() == true) webView?.goBack()
        else { navigate(""); address = ""; val i = tabs.indexOfFirst { it.id == activeId }; if (i >= 0) tabs[i] = tabs[i].copy(url = "") }
    }

    MaterialTheme(colorScheme = if (dark) darkColorScheme(
        background = background, surface = surface, onSurface = foreground, primary = accent
    ) else lightColorScheme(
        background = background, surface = surface, onSurface = foreground, primary = accent
    )) {
        Box(Modifier.fillMaxSize().background(
            if (theme == BrowserTheme.GRADIENT) Brush.verticalGradient(
                listOf(Color(0xFF171B3D), Color(0xFF251C48), Color(0xFF101827))
            ) else Brush.verticalGradient(listOf(background, background))
        )) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("ORBIT", color = foreground, fontSize = 19.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Text("Lightweight web explorer", color = foreground.copy(alpha = .62f), fontSize = 11.sp)
                    }
                    IconButton(onClick = { addTab() }) { Icon(Icons.Default.Add, "New tab", tint = foreground) }
                    Box {
                        IconButton(onClick = { showMenu = true }) { Icon(Icons.Default.MoreVert, "Menu", tint = foreground) }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(text = { Text("Dark theme") }, onClick = { theme = BrowserTheme.DARK; showMenu = false })
                            DropdownMenuItem(text = { Text("Light theme") }, onClick = { theme = BrowserTheme.LIGHT; showMenu = false })
                            DropdownMenuItem(text = { Text("Gradient theme") }, onClick = { theme = BrowserTheme.GRADIENT; showMenu = false })
                            DropdownMenuItem(text = { Text("New tab") }, onClick = { addTab(); showMenu = false })
                        }
                    }
                }

                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp).clip(RoundedCornerShape(18.dp))
                        .background(surface).padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Security, contentDescription = "Secure connection", tint = Color(0xFF38C99A), modifier = Modifier.size(18.dp))
                    TextField(
                        value = address,
                        onValueChange = { address = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        placeholder = { Text("Search or enter website", color = foreground.copy(alpha = .5f)) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = foreground, unfocusedTextColor = foreground
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = { navigate(address) })
                    )
                    IconButton(onClick = { navigate(address) }) { Icon(Icons.Default.Search, "Search", tint = accent) }
                }

                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        Row(
                            Modifier.padding(end = 6.dp).clip(RoundedCornerShape(12.dp))
                                .background(if (tab.id == activeId) accent.copy(alpha = .28f) else surface.copy(alpha = .7f))
                                .clickable {
                                    activeId = tab.id
                                    address = tab.url
                                    webView = null
                                }.padding(start = 12.dp, top = 8.dp, end = 5.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(tab.title.ifBlank { "New tab" }.take(14), color = foreground, fontSize = 12.sp, maxLines = 1)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Default.Close, "Close tab", tint = foreground.copy(alpha = .7f),
                                modifier = Modifier.size(15.dp).clickable { closeTab(tab.id) })
                        }
                    }
                    IconButton(onClick = { addTab() }) { Icon(Icons.Default.Add, "Add tab", tint = foreground) }
                }

                if (loading in 1..99) LinearProgressIndicator(
                    progress = { loading / 100f },
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = accent,
                    trackColor = Color.Transparent
                )

                Box(Modifier.weight(1f).fillMaxWidth()) {
                    if (activeTab.url.isBlank()) {
                        HomePage(
                            foreground = foreground, surface = surface, accent = accent,
                            onSite = { navigate(it) }
                        )
                    } else {
                        key(activeTab.id) {
                            BrowserWebView(
                                url = activeTab.url,
                                onCreated = { webView = it },
                                onProgress = { loading = it },
                                onTitle = { title ->
                                    val i = tabs.indexOfFirst { it.id == activeId }
                                    if (i >= 0) tabs[i] = tabs[i].copy(title = title)
                                },
                                onUrl = { url ->
                                    address = url
                                    val i = tabs.indexOfFirst { it.id == activeId }
                                    if (i >= 0) tabs[i] = tabs[i].copy(url = url)
                                },
                                onNavigation = { back, forward -> canGoBack = back; canGoForward = forward }
                            )
                        }
                    }
                }

                Row(
                    Modifier.fillMaxWidth().background(surface.copy(alpha = .96f)).navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { if (webView?.canGoBack() == true) webView?.goBack() }) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = if (canGoBack) foreground else foreground.copy(alpha = .3f))
                    }
                    IconButton(onClick = { if (webView?.canGoForward() == true) webView?.goForward() }) {
                        Icon(Icons.Default.ArrowForward, "Forward", tint = if (canGoForward) foreground else foreground.copy(alpha = .3f))
                    }
                    IconButton(onClick = { if (activeTab.url.isBlank()) navigate("https://www.google.com") else webView?.reload() }) {
                        Icon(if (activeTab.url.isBlank()) Icons.Default.Home else Icons.Default.Refresh, "Home or refresh", tint = foreground)
                    }
                    IconButton(onClick = { addTab() }) {
                        BadgedBox(badge = { Badge { Text(tabs.size.toString()) } }) {
                            Icon(Icons.Default.Tab, "Tabs", tint = foreground)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomePage(
    foreground: Color,
    surface: Color,
    accent: Color,
    onSite: (String) -> Unit
) {
    val sites = listOf(
        "Google" to "https://www.google.com",
        "YouTube" to "https://m.youtube.com",
        "Wikipedia" to "https://www.wikipedia.org",
        "Facebook" to "https://m.facebook.com",
        "Instagram" to "https://www.instagram.com",
        "Reddit" to "https://www.reddit.com",
        "Bing" to "https://www.bing.com",
        "GitHub" to "https://github.com"
    )
    Column(Modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(28.dp))
        Box(
            Modifier.size(84.dp).clip(CircleShape).background(
                Brush.linearGradient(listOf(Color(0xFF60D7F5), Color(0xFF8B72FF), Color(0xFFEF75C8)))
            ), contentAlignment = Alignment.Center
        ) { Text("O", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Black) }
        Spacer(Modifier.height(16.dp))
        Text("Explore without limits", color = foreground, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("A lighter way to browse the web.", color = foreground.copy(alpha = .65f), fontSize = 13.sp)
        Spacer(Modifier.height(30.dp))
        Text("POPULAR DESTINATIONS", color = foreground.copy(alpha = .65f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(14.dp))
        sites.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { (name, url) ->
                    Column(
                        Modifier.weight(1f).padding(bottom = 12.dp).clip(RoundedCornerShape(18.dp))
                            .background(surface.copy(alpha = .9f)).clickable { onSite(url) }.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(Modifier.size(38.dp).clip(CircleShape).background(accent.copy(alpha = .22f)), contentAlignment = Alignment.Center) {
                            Text(name.take(1), color = accent, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(name, color = foreground, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Spacer(Modifier.weight(1f))
        Text("Powered by Android System WebView", color = foreground.copy(alpha = .45f), fontSize = 11.sp)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun BrowserWebView(
    url: String,
    onCreated: (WebView) -> Unit,
    onProgress: (Int) -> Unit,
    onTitle: (String) -> Unit,
    onUrl: (String) -> Unit,
    onNavigation: (Boolean, Boolean) -> Unit
) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.loadsImagesAutomatically = true
                settings.javaScriptCanOpenWindowsAutomatically = false
                settings.setSupportMultipleWindows(false)
                settings.useWideViewPort = true
                settings.loadWithOverviewMode = true
                settings.builtInZoomControls = true
                settings.displayZoomControls = false
                settings.mediaPlaybackRequiresUserGesture = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                webViewClient = object : WebViewClient() {
                    override fun onPageStarted(view: WebView, pageUrl: String, favicon: Bitmap?) {
                        onUrl(pageUrl)
                        onNavigation(view.canGoBack(), view.canGoForward())
                    }
                    override fun onPageFinished(view: WebView, pageUrl: String) {
                        onUrl(pageUrl)
                        onTitle(view.title.orEmpty())
                        onNavigation(view.canGoBack(), view.canGoForward())
                    }
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        return !listOf("http", "https").contains(request.url.scheme)
                    }
                }
                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView, newProgress: Int) { onProgress(newProgress) }
                    override fun onReceivedTitle(view: WebView, title: String?) { onTitle(title.orEmpty()) }
                }
                onCreated(this)
                loadUrl(url)
            }
        },
        update = { view ->
            if (view.url != url && url.isNotBlank()) view.loadUrl(url)
        }
    )
}
