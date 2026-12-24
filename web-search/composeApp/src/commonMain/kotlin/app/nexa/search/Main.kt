package app.nexa.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.encodeURLParameter
import kotlinx.coroutines.launch

private data class SearchResult(val title: String, val url: String, val snippet: String)
private enum class ThemeMode { SYSTEM, LIGHT, DARK }

private val formats = listOf("Semua", "PDF", "DOCX", "PPTX", "XLSX", "CSV", "TXT", "JSON", "XML", "HTML", "ZIP")
private val copyId = mapOf(
    "app" to "Nexa Search", "tagline" to "Pencarian web yang cepat, ringan, dan fokus.",
    "placeholder" to "Cari apa saja di web…", "search" to "Cari", "filters" to "Format",
    "all" to "Semua", "safe" to "Pencarian aman", "emptyTitle" to "Mulai dengan pencarian",
    "emptyBody" to "Temukan halaman, dokumen, dan referensi dari web.",
    "loading" to "Sedang mencari…", "results" to "hasil", "error" to "Pencarian gagal. Periksa koneksi internet lalu coba lagi.",
    "theme" to "Tema", "language" to "Bahasa", "system" to "Sistem", "light" to "Terang", "dark" to "Gelap",
    "clear" to "Hapus", "powered" to "Didukung DuckDuckGo · Tanpa API key"
)
private val copyEn = mapOf(
    "app" to "Nexa Search", "tagline" to "Fast, lightweight, focused web search.",
    "placeholder" to "Search the web…", "search" to "Search", "filters" to "Format",
    "all" to "All", "safe" to "Safe search", "emptyTitle" to "Start with a search",
    "emptyBody" to "Discover web pages, documents, and references.",
    "loading" to "Searching…", "results" to "results", "error" to "Search failed. Check your connection and try again.",
    "theme" to "Theme", "language" to "Language", "system" to "System", "light" to "Light", "dark" to "Dark",
    "clear" to "Clear", "powered" to "Powered by DuckDuckGo · No API key"
)

@Composable
fun NexaApp() {
    var darkMode by remember { mutableStateOf(ThemeMode.SYSTEM) }
    var language by remember { mutableStateOf("id") }
    var safeSearch by remember { mutableStateOf(true) }
    var query by remember { mutableStateOf("") }
    var activeFormat by remember { mutableStateOf("Semua") }
    var results by remember { mutableStateOf(emptyList<SearchResult>()) }
    var searched by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(emptyList<String>()) }
    val scope = rememberCoroutineScope()
    val client = remember { HttpClient() }
    val dark = when (darkMode) {
        ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val t = if (language == "id") copyId else copyEn
    val bg = if (dark) Color(0xFF0B1018) else Color(0xFFF4F6FA)
    val panel = if (dark) Color(0xFF151D29) else Color.White
    val ink = if (dark) Color(0xFFEAF0FA) else Color(0xFF172033)
    val muted = if (dark) Color(0xFF9AA9BC) else Color(0xFF69778B)
    val accent = Color(0xFF6D7CFF)

    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Color(0xFF9BA5FF), background = bg, surface = panel) else lightColorScheme(primary = Color(0xFF5969E8), background = bg, surface = panel)) {
        Surface(modifier = Modifier.fillMaxSize(), color = bg) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(modifier = Modifier.fillMaxWidth().widthIn(max = 1040.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(accent, RoundedCornerShape(14.dp)), Alignment.Center) {
                        Text("N", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(t.getValue("app"), color = ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text(t.getValue("tagline"), color = muted, fontSize = 12.sp)
                    }
                    TextButton(onClick = { settingsOpen = !settingsOpen }) {
                        Text(if (settingsOpen) "✕" else "⚙", fontSize = 21.sp, color = ink)
                    }
                }
                Spacer(Modifier.height(30.dp))
                Column(Modifier.fillMaxWidth().widthIn(max = 850.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Search beyond limits.", color = ink, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(7.dp))
                    Text(t.getValue("tagline"), color = muted, fontSize = 14.sp)
                    Spacer(Modifier.height(22.dp))
                    Surface(color = panel, shape = RoundedCornerShape(20.dp), shadowElevation = if (dark) 0.dp else 3.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(7.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("⌕", Modifier.padding(start = 12.dp), color = muted, fontSize = 26.sp)
                            TextField(
                                value = query, onValueChange = { query = it },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text(t.getValue("placeholder"), color = muted) },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                                    focusedTextColor = ink, unfocusedTextColor = ink
                                )
                            )
                            Button(
                                onClick = {
                                    val q = query.trim()
                                    if (q.isNotEmpty() && !loading) {
                                        loading = true; error = false; searched = true
                                        history = (listOf(q) + history.filterNot { it.equals(q, true) }).take(12)
                                        scope.launch {
                                            try {
                                                val suffix = if (activeFormat == "Semua") "" else " filetype:${activeFormat.lowercase()}"
                                                val safe = if (safeSearch) "1" else "-2"
                                                val html = client.get("https://html.duckduckgo.com/html/?q=${(q + suffix).encodeURLParameter()}&kp=$safe").bodyAsText()
                                                results = parseResults(html)
                                                error = false
                                            } catch (_: Exception) {
                                                results = emptyList(); error = true
                                            } finally { loading = false }
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(14.dp), contentPadding = PaddingValues(horizontal = 22.dp, vertical = 13.dp)
                            ) { Text(t.getValue("search"), fontWeight = FontWeight.SemiBold) }
                        }
                    }
                    Spacer(Modifier.height(15.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(t.getValue("filters"), color = muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(9.dp))
                        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            formats.take(6).forEach { format ->
                                FilterChip(
                                    selected = activeFormat == format,
                                    onClick = { activeFormat = format },
                                    label = { Text(if (format == "Semua") t.getValue("all") else format, fontSize = 11.sp) },
                                    shape = CircleShape
                                )
                            }
                        }
                    }
                }
                if (settingsOpen) {
                    Spacer(Modifier.height(12.dp))
                    Surface(Modifier.fillMaxWidth().widthIn(max = 850.dp), color = panel, shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(t.getValue("theme"), color = ink, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK).forEach { mode ->
                                    FilterChip(selected = darkMode == mode, onClick = { darkMode = mode }, label = {
                                        Text(when (mode) { ThemeMode.SYSTEM -> t.getValue("system"); ThemeMode.LIGHT -> t.getValue("light"); ThemeMode.DARK -> t.getValue("dark") })
                                    })
                                }
                            }
                            Text(t.getValue("language"), color = ink, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = language == "id", onClick = { language = "id" }, label = { Text("Bahasa Indonesia") })
                                FilterChip(selected = language == "en", onClick = { language = "en" }, label = { Text("English") })
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(t.getValue("safe"), color = ink, modifier = Modifier.weight(1f))
                                Switch(checked = safeSearch, onCheckedChange = { safeSearch = it })
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Column(Modifier.fillMaxWidth().widthIn(max = 850.dp).weight(1f)) {
                    when {
                        loading -> Box(Modifier.fillMaxWidth().weight(1f), Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Spacer(Modifier.height(12.dp))
                                Text(t.getValue("loading"), color = muted)
                            }
                        }
                        error -> Box(Modifier.fillMaxWidth().weight(1f), Alignment.Center) { Text(t.getValue("error"), color = muted) }
                        results.isNotEmpty() -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${results.size} ${t.getValue("results")}", color = muted, fontSize = 12.sp)
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = { results = emptyList(); searched = false }) { Text(t.getValue("clear")) }
                            }
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                                items(results) { item ->
                                    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
                                    Surface(color = panel, shape = RoundedCornerShape(16.dp), onClick = { runCatching { uriHandler.openUri(item.url) } }) {
                                        Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                            Text(item.title, color = Color(0xFF7282FF), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                                            Text(item.url, color = muted, fontSize = 11.sp, maxLines = 1)
                                            if (item.snippet.isNotBlank()) {
                                                Spacer(Modifier.height(6.dp))
                                                Text(item.snippet, color = ink, fontSize = 13.sp, lineHeight = 19.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        searched -> Box(Modifier.fillMaxWidth().weight(1f), Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("⌕", color = muted, fontSize = 42.sp)
                                Text("Tidak ada hasil yang ditemukan", color = ink, fontWeight = FontWeight.SemiBold)
                                Text("Coba kata kunci atau format lain.", color = muted, fontSize = 12.sp)
                            }
                        }
                        else -> Box(Modifier.fillMaxWidth().weight(1f), Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(Modifier.size(76.dp).background(if (dark) Color(0xFF202B3D) else Color(0xFFE8EBFF), CircleShape), Alignment.Center) {
                                    Text("⌕", color = accent, fontSize = 42.sp)
                                }
                                Spacer(Modifier.height(15.dp))
                                Text(t.getValue("emptyTitle"), color = ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text(t.getValue("emptyBody"), color = muted, fontSize = 13.sp)
                                if (history.isNotEmpty()) {
                                    Spacer(Modifier.height(20.dp))
                                    Text("Pencarian terakhir", color = muted, fontSize = 12.sp)
                                    history.take(5).forEach { term ->
                                        TextButton(onClick = { query = term }) { Text("↗  $term", color = ink) }
                                    }
                                }
                            }
                        }
                    }
                }
                Text(t.getValue("powered"), color = muted, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp, bottom = 2.dp))
            }
        }
    }
}

private fun parseResults(html: String): List<SearchResult> {
    val anchors = Regex("""<a[^>]*class="result__a"[^>]*href="([^"]+)"[^>]*>(.*?)</a>""", RegexOption.IGNORE_CASE)
    val fallback = Regex("""<a[^>]*href="([^"]+)"[^>]*class="result__a"[^>]*>(.*?)</a>""", RegexOption.IGNORE_CASE)
    val matches = (anchors.findAll(html).toList() + fallback.findAll(html).toList()).distinctBy { it.groupValues[1] }
    return matches.mapNotNull { match ->
        val rawUrl = match.groupValues[1].replace("&amp;", "&")
        val url = runCatching {
            if (rawUrl.contains("uddg=")) {
                val encoded = rawUrl.substringAfter("uddg=").substringBefore("&")
                java.net.URLDecoder.decode(encoded, "UTF-8")
            } else rawUrl
        }.getOrDefault(rawUrl)
        if (!url.startsWith("http")) return@mapNotNull null
        val title = cleanHtml(match.groupValues[2])
        if (title.isBlank()) return@mapNotNull null
        SearchResult(title, url, "")
    }.take(25)
}

private fun cleanHtml(value: String): String = value
    .replace(Regex("<[^>]*>"), "")
    .replace("&amp;", "&").replace("&quot;", "\"")
    .replace("&#x27;", "'").replace("&lt;", "<").replace("&gt;", ">")
    .replace(Regex("\\s+"), " ").trim()
