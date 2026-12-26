package app.nexa.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.encodeURLParameter
import io.ktor.http.decodeURLQueryComponent
import io.ktor.client.request.header
import kotlinx.coroutines.launch

private data class SearchResult(val title: String, val url: String, val snippet: String)
private enum class ThemeMode { SYSTEM, LIGHT, DARK, GRADIENT }

private val formats = listOf("All", "PDF", "DOCX", "PPTX", "XLSX", "CSV", "TXT", "JSON", "XML", "HTML", "ZIP")
private val copy = mapOf(
    "id" to mapOf(
        "tagline" to "Pencarian web ringan, cepat, dan cerdas",
        "search" to "Cari", "placeholder" to "Cari informasi di seluruh web…",
        "formats" to "Format", "empty" to "Mulai dengan pencarian",
        "emptyHint" to "Temukan halaman, dokumen, dan sumber tepercaya.",
        "loading" to "Mencari di web…", "noResults" to "Tidak ada hasil yang ditemukan",
        "tryAgain" to "Coba kata kunci lain.", "settings" to "Pengaturan",
        "theme" to "Tema", "language" to "Bahasa", "safe" to "Pencarian aman",
        "aiKey" to "Gemini API Key", "aiHint" to "Masukkan API key milik Anda untuk mengaktifkan AI.",
        "analyze" to "Analisis dengan AI", "analyzing" to "AI sedang menganalisis sumber…",
        "aiTitle" to "Ringkasan AI", "aiDisclaimer" to "Ringkasan dibuat AI dari cuplikan hasil pencarian. Periksa sumber asli sebelum mengambil keputusan.",
        "source" to "Buka sumber", "powered" to "Web search · DuckDuckGo", "error" to "Pencarian gagal. Periksa koneksi internet.",
        "aiError" to "Analisis AI gagal. Periksa API key dan koneksi internet.",
        "system" to "Sistem", "light" to "Terang", "dark" to "Gelap", "gradient" to "Gradient",
        "clear" to "Hapus hasil", "recent" to "Pencarian terakhir"
    ),
    "en" to mapOf(
        "tagline" to "Lightweight, fast, intelligent web search",
        "search" to "Search", "placeholder" to "Search information across the web…",
        "formats" to "Format", "empty" to "Start with a search",
        "emptyHint" to "Discover web pages, documents, and trusted sources.",
        "loading" to "Searching the web…", "noResults" to "No results found",
        "tryAgain" to "Try another search term.", "settings" to "Settings",
        "theme" to "Theme", "language" to "Language", "safe" to "Safe search",
        "aiKey" to "Gemini API Key", "aiHint" to "Enter your own API key to enable AI.",
        "analyze" to "Analyze with AI", "analyzing" to "AI is analyzing sources…",
        "aiTitle" to "AI overview", "aiDisclaimer" to "AI-generated overview based on search snippets. Verify original sources before making decisions.",
        "source" to "Open source", "powered" to "Web search · DuckDuckGo", "error" to "Search failed. Check your internet connection.",
        "aiError" to "AI analysis failed. Check your API key and internet connection.",
        "system" to "System", "light" to "Light", "dark" to "Dark", "gradient" to "Gradient",
        "clear" to "Clear results", "recent" to "Recent searches"
    ),
    "es" to mapOf(
        "tagline" to "Búsqueda web ligera, rápida e inteligente", "search" to "Buscar",
        "placeholder" to "Buscar información en la web…", "formats" to "Formato",
        "empty" to "Comienza una búsqueda", "emptyHint" to "Descubre páginas, documentos y fuentes.",
        "loading" to "Buscando en la web…", "noResults" to "No se encontraron resultados",
        "tryAgain" to "Prueba otra búsqueda.", "settings" to "Ajustes", "theme" to "Tema",
        "language" to "Idioma", "safe" to "Búsqueda segura", "aiKey" to "Clave API de Gemini",
        "aiHint" to "Introduce tu clave API para activar la IA.", "analyze" to "Analizar con IA",
        "analyzing" to "La IA está analizando las fuentes…", "aiTitle" to "Resumen de IA",
        "aiDisclaimer" to "Resumen generado por IA. Verifica las fuentes originales.",
        "source" to "Abrir fuente", "powered" to "Búsqueda web · DuckDuckGo",
        "error" to "Error de búsqueda. Comprueba tu conexión.", "aiError" to "Error de IA. Comprueba tu clave API.",
        "system" to "Sistema", "light" to "Claro", "dark" to "Oscuro", "gradient" to "Degradado",
        "clear" to "Borrar resultados", "recent" to "Búsquedas recientes"
    ),
    "fr" to mapOf(
        "tagline" to "Recherche web légère, rapide et intelligente", "search" to "Rechercher",
        "placeholder" to "Rechercher sur le Web…", "formats" to "Format",
        "empty" to "Commencez une recherche", "emptyHint" to "Découvrez des pages, documents et sources.",
        "loading" to "Recherche sur le Web…", "noResults" to "Aucun résultat",
        "tryAgain" to "Essayez une autre recherche.", "settings" to "Paramètres", "theme" to "Thème",
        "language" to "Langue", "safe" to "Recherche sécurisée", "aiKey" to "Clé API Gemini",
        "aiHint" to "Saisissez votre clé API pour activer l’IA.", "analyze" to "Analyser avec l’IA",
        "analyzing" to "L’IA analyse les sources…", "aiTitle" to "Résumé IA",
        "aiDisclaimer" to "Résumé généré par IA. Vérifiez les sources originales.",
        "source" to "Ouvrir la source", "powered" to "Recherche Web · DuckDuckGo",
        "error" to "Échec de la recherche. Vérifiez votre connexion.", "aiError" to "Échec de l’IA. Vérifiez la clé API.",
        "system" to "Système", "light" to "Clair", "dark" to "Sombre", "gradient" to "Dégradé",
        "clear" to "Effacer les résultats", "recent" to "Recherches récentes"
    ),
    "ja" to mapOf(
        "tagline" to "軽くて速く、スマートなウェブ検索", "search" to "検索",
        "placeholder" to "ウェブで情報を検索…", "formats" to "形式",
        "empty" to "検索を始めましょう", "emptyHint" to "ウェブページ、文書、情報源を検索します。",
        "loading" to "ウェブを検索中…", "noResults" to "結果が見つかりません",
        "tryAgain" to "別のキーワードをお試しください。", "settings" to "設定", "theme" to "テーマ",
        "language" to "言語", "safe" to "セーフサーチ", "aiKey" to "Gemini API キー",
        "aiHint" to "AI を有効にするには API キーを入力してください。", "analyze" to "AI で分析",
        "analyzing" to "AI が情報源を分析しています…", "aiTitle" to "AI の概要",
        "aiDisclaimer" to "AI による概要です。元の情報源を確認してください。",
        "source" to "情報源を開く", "powered" to "ウェブ検索 · DuckDuckGo",
        "error" to "検索に失敗しました。接続を確認してください。", "aiError" to "AI 分析に失敗しました。API キーを確認してください。",
        "system" to "システム", "light" to "ライト", "dark" to "ダーク", "gradient" to "グラデーション",
        "clear" to "結果を消去", "recent" to "最近の検索"
    )
)

@Composable
fun NexaApp() {
    var themeMode by remember { mutableStateOf(ThemeMode.SYSTEM) }
    var language by remember { mutableStateOf("id") }
    var safeSearch by remember { mutableStateOf(true) }
    var query by remember { mutableStateOf("") }
    var apiKey by remember { mutableStateOf("") }
    var activeFormat by remember { mutableStateOf("All") }
    var results by remember { mutableStateOf(emptyList<SearchResult>()) }
    var searched by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var aiLoading by remember { mutableStateOf(false) }
    var aiAnswer by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(emptyList<String>()) }
    val scope = rememberCoroutineScope()
    val client = remember { HttpClient() }
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.GRADIENT -> true
    }
    val gradient = themeMode == ThemeMode.GRADIENT
    val t = copy[language] ?: copy.getValue("en")
    val bg = if (dark) Color(0xFF0B1020) else Color(0xFFF4F6FB)
    val panel = if (dark) Color(0xFF151D2D) else Color.White
    val ink = if (dark) Color(0xFFEAF0FF) else Color(0xFF182238)
    val muted = if (dark) Color(0xFF9AA9C2) else Color(0xFF68758B)
    val accent = Color(0xFF7182FF)
    val uriHandler = LocalUriHandler.current

    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Color(0xFFAAB4FF), surface = panel, background = bg) else lightColorScheme(primary = Color(0xFF5368E8), surface = panel, background = bg)) {
        Box(
            Modifier.fillMaxSize().background(
                if (gradient) Brush.linearGradient(listOf(Color(0xFF11182D), Color(0xFF30265D), Color(0xFF164A65)))
                else Brush.linearGradient(listOf(bg, bg))
            )
        ) {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(Modifier.fillMaxWidth().widthIn(max = 900.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).background(Brush.linearGradient(listOf(Color(0xFF687BFF), Color(0xFF35C7D5))), RoundedCornerShape(15.dp)), Alignment.Center) {
                        Text("N", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Nexa Search", color = ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text(t.getValue("tagline"), color = muted, fontSize = 11.sp)
                    }
                    TextButton(onClick = { settingsOpen = !settingsOpen }) {
                        Text(if (settingsOpen) "✕" else "⚙", color = ink, fontSize = 22.sp)
                    }
                }

                Spacer(Modifier.height(25.dp))
                Column(Modifier.fillMaxWidth().widthIn(max = 820.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Search beyond limits.", color = ink, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(5.dp))
                    Text(t.getValue("tagline"), color = muted, fontSize = 13.sp)
                    Spacer(Modifier.height(18.dp))
                    Surface(color = panel, shape = RoundedCornerShape(20.dp), shadowElevation = if (dark) 0.dp else 4.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("⌕", Modifier.padding(start = 10.dp), color = muted, fontSize = 26.sp)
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
                                        aiAnswer = ""; aiError = false
                                        history = (listOf(q) + history.filterNot { it.equals(q, true) }).take(12)
                                        scope.launch {
                                            try {
                                                val suffix = if (activeFormat == "All") "" else " filetype:${activeFormat.lowercase()}"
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
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 19.dp, vertical = 12.dp)
                            ) { Text(t.getValue("search"), fontWeight = FontWeight.SemiBold) }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(t.getValue("formats"), color = muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(8.dp))
                        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            formats.take(6).forEach { format ->
                                FilterChip(selected = activeFormat == format, onClick = { activeFormat = format },
                                    label = { Text(if (format == "All") "All" else format, fontSize = 10.sp) },
                                    shape = CircleShape)
                            }
                        }
                    }
                }

                if (settingsOpen) {
                    Spacer(Modifier.height(10.dp))
                    Surface(Modifier.fillMaxWidth().widthIn(max = 820.dp), color = panel, shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(t.getValue("theme"), color = ink, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.GRADIENT).forEach { mode ->
                                    val label = when (mode) {
                                        ThemeMode.SYSTEM -> t.getValue("system")
                                        ThemeMode.LIGHT -> t.getValue("light")
                                        ThemeMode.DARK -> t.getValue("dark")
                                        ThemeMode.GRADIENT -> t.getValue("gradient")
                                    }
                                    FilterChip(selected = themeMode == mode, onClick = { themeMode = mode }, label = { Text(label, fontSize = 11.sp) })
                                }
                            }
                            Text(t.getValue("language"), color = ink, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("id" to "Indonesia", "en" to "English", "es" to "Español", "fr" to "Français", "ja" to "日本語").forEach { (code, label) ->
                                    FilterChip(selected = language == code, onClick = { language = code }, label = { Text(label, fontSize = 10.sp) })
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(t.getValue("safe"), color = ink, modifier = Modifier.weight(1f))
                                Switch(checked = safeSearch, onCheckedChange = { safeSearch = it })
                            }
                            Text(t.getValue("aiKey"), color = ink, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = apiKey, onValueChange = { apiKey = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("AIza…") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                supportingText = { Text(t.getValue("aiHint"), color = muted) }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Column(Modifier.fillMaxWidth().widthIn(max = 820.dp).weight(1f)) {
                    when {
                        loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Spacer(Modifier.height(10.dp))
                                Text(t.getValue("loading"), color = muted)
                            }
                        }
                        error -> Box(Modifier.fillMaxSize(), Alignment.Center) { Text(t.getValue("error"), color = muted) }
                        results.isNotEmpty() -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${results.size} results", color = muted, fontSize = 12.sp)
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = { results = emptyList(); searched = false; aiAnswer = "" }) { Text(t.getValue("clear")) }
                            }
                            if (apiKey.isNotBlank()) {
                                Button(
                                    onClick = {
                                        if (!aiLoading) {
                                            aiLoading = true; aiError = false; aiAnswer = ""
                                            scope.launch {
                                                try { aiAnswer = analyzeWithGemini(client, apiKey.trim(), query, results) }
                                                catch (_: Exception) { aiError = true }
                                                finally { aiLoading = false }
                                            }
                                        }
                                    },
                                    enabled = !aiLoading,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(13.dp)
                                ) {
                                    if (aiLoading) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                                    else Text("✦  ${t.getValue("analyze")}")
                                }
                            }
                            if (aiError) Text(t.getValue("aiError"), color = Color(0xFFE57373), fontSize = 12.sp, modifier = Modifier.padding(6.dp))
                            if (aiAnswer.isNotBlank()) {
                                Surface(color = panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(14.dp)) {
                                        Text("✦  ${t.getValue("aiTitle")}", color = accent, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.height(7.dp))
                                        Text(aiAnswer, color = ink, fontSize = 13.sp, lineHeight = 19.sp)
                                        Spacer(Modifier.height(7.dp))
                                        Text(t.getValue("aiDisclaimer"), color = muted, fontSize = 10.sp)
                                    }
                                }
                                Spacer(Modifier.height(9.dp))
                            }
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
                                items(results) { item ->
                                    Surface(color = panel, shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth().clickable {
                                        runCatching { uriHandler.openUri(item.url) }
                                    }) {
                                        Column(Modifier.padding(14.dp)) {
                                            Text(item.title, color = Color(0xFF788AFF), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                            Text(item.url, color = muted, fontSize = 10.sp, maxLines = 1)
                                            if (item.snippet.isNotBlank()) {
                                                Spacer(Modifier.height(5.dp))
                                                Text(item.snippet, color = ink, fontSize = 12.sp, lineHeight = 17.sp, maxLines = 4)
                                            }
                                            Spacer(Modifier.height(5.dp))
                                            Text(t.getValue("source") + " ↗", color = accent, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                        searched -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("⌕", color = muted, fontSize = 40.sp)
                                Text(t.getValue("noResults"), color = ink, fontWeight = FontWeight.SemiBold)
                                Text(t.getValue("tryAgain"), color = muted, fontSize = 12.sp)
                            }
                        }
                        else -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(Modifier.size(72.dp).background(Brush.linearGradient(listOf(Color(0xFF667AFF), Color(0xFF37C7D5))), CircleShape), Alignment.Center) {
                                    Text("⌕", color = Color.White, fontSize = 42.sp)
                                }
                                Spacer(Modifier.height(13.dp))
                                Text(t.getValue("empty"), color = ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text(t.getValue("emptyHint"), color = muted, fontSize = 12.sp)
                                if (history.isNotEmpty()) {
                                    Spacer(Modifier.height(17.dp))
                                    Text(t.getValue("recent"), color = muted, fontSize = 11.sp)
                                    history.take(5).forEach { term ->
                                        TextButton(onClick = { query = term }) { Text("↗  $term", color = ink) }
                                    }
                                }
                            }
                        }
                    }
                }
                Text(t.getValue("powered"), color = muted, fontSize = 10.sp, modifier = Modifier.padding(top = 5.dp))
            }
        }
    }
}

private suspend fun analyzeWithGemini(client: HttpClient, apiKey: String, query: String, results: List<SearchResult>): String {
    val sourceText = results.take(10).joinToString("\n\n") { "Title: ${it.title}\nURL: ${it.url}\nSnippet: ${it.snippet}" }
    val prompt = """
You are a careful research assistant. Answer in the same language as this question: "$query".
Use ONLY the search snippets and URLs supplied below. Summarize the most relevant facts, distinguish confirmed details from uncertainty, and cite claims inline using [1], [2], etc. Never invent facts, dates, quotes, or sources. If the snippets do not establish an answer, say so clearly. End with a short "Sources" list using the exact URLs and matching numbers.
Question: $query

Search results:
$sourceText
""".trimIndent()
    val response = client.post("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent") {
        header("x-goog-api-key", apiKey)
        contentType(ContentType.Application.Json)
        setBody("""{"contents":[{"parts":[{"text":${jsonQuote(prompt)}}]}],"generationConfig":{"temperature":0.2,"maxOutputTokens":900}}""")
    }
    val raw = response.bodyAsText()
    if (response.status.value !in 200..299) throw IllegalStateException("Gemini request failed: ${response.status.value}")
    val encoded = Regex(""""text"\s*:\s*"((?:\\.|[^"\\])*)"""").find(raw)?.groupValues?.get(1)
        ?: throw IllegalStateException("No AI text returned")
    return decodeJsonString(encoded)
}

private fun jsonQuote(value: String): String = "\"" + value
    .replace("\\", "\\\\").replace("\"", "\\\"")
    .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t") + "\""

private fun decodeJsonString(value: String): String {
    val out = StringBuilder()
    var i = 0
    while (i < value.length) {
        val c = value[i++]
        if (c != '\\' || i >= value.length) { out.append(c); continue }
        when (val escaped = value[i++]) {
            '"' -> out.append('"')
            '\\' -> out.append('\\')
            '/' -> out.append('/')
            'n' -> out.append('\n')
            'r' -> out.append('\r')
            't' -> out.append('\t')
            'b' -> out.append('\b')
            'f' -> out.append('\u000C')
            'u' -> if (i + 4 <= value.length) {
                val code = value.substring(i, i + 4).toIntOrNull(16)
                if (code != null) out.append(code.toChar())
                i += 4
            } else out.append(escaped)
            else -> out.append(escaped)
        }
    }
    return out.toString()
}

private fun parseResults(html: String): List<SearchResult> {
    val patterns = listOf(
        Regex("""<a[^>]*class="result__a"[^>]*href="([^"]+)"[^>]*>(.*?)</a>""", RegexOption.IGNORE_CASE),
        Regex("""<a[^>]*href="([^"]+)"[^>]*class="result__a"[^>]*>(.*?)</a>""", RegexOption.IGNORE_CASE)
    )
    val matches = patterns.flatMap { it.findAll(html).toList() }.distinctBy { it.groupValues[1] }.sortedBy { it.range.first }
    return matches.mapIndexedNotNull { index, match ->
        val rawUrl = match.groupValues[1].replace("&amp;", "&")
        val url = runCatching {
            if (rawUrl.contains("uddg=")) {
                val encoded = rawUrl.substringAfter("uddg=").substringBefore("&")
                encoded.decodeURLQueryComponent()
            } else rawUrl
        }.getOrDefault(rawUrl)
        if (!url.startsWith("http")) return@mapIndexedNotNull null
        val title = cleanHtml(match.groupValues[2])
        if (title.isBlank()) return@mapIndexedNotNull null
        val end = if (index + 1 < matches.size) matches[index + 1].range.first else html.length
        val block = html.substring(match.range.last + 1, end.coerceAtLeast(match.range.last + 1)).take(5000)
        val snippetMatch = Regex("""class="result__snippet"[^>]*>(.*?)</(?:a|td|div)""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).find(block)
        SearchResult(title, url, snippetMatch?.groupValues?.get(1)?.let(::cleanHtml).orEmpty())
    }.take(25)
}

private fun cleanHtml(value: String): String = value
    .replace(Regex("<[^>]*>"), " ")
    .replace("&amp;", "&").replace("&quot;", "\"")
    .replace("&#x27;", "'").replace("&lt;", "<").replace("&gt;", ">")
    .replace("&#39;", "'").replace("&nbsp;", " ")
    .replace(Regex("\\s+"), " ").trim()
