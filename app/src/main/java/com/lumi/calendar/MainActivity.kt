package com.lumi.calendar

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LumiCalendarApp() }
    }
}

@Composable
private fun LumiCalendarApp() {
    val context = LocalContext.current
    val locale = Locale.getDefault()
    val isIndonesian = locale.language.equals("id", ignoreCase = true)
    var darkMode by remember { mutableStateOf(false) }
    var visibleMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var events by remember { mutableStateOf(loadEvents(context)) }
    var showAddDialog by remember { mutableStateOf(false) }

    val colors = if (darkMode) darkColorScheme(
        primary = Color(0xFFD0BCFF),
        secondary = Color(0xFFCCC2DC),
        surface = Color(0xFF1D1B20),
        background = Color(0xFF141218)
    ) else lightColorScheme(
        primary = Color(0xFF6750A4),
        secondary = Color(0xFF625B71),
        surface = Color(0xFFFFFFFF),
        background = Color(0xFFF8F6FC)
    )

    MaterialTheme(colorScheme = colors) {
        val backgroundBrush = if (darkMode) {
            Brush.verticalGradient(listOf(Color(0xFF242033), Color(0xFF141218)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFEDE7FA), Color(0xFFF8F6FC)))
        }

        Box(Modifier.fillMaxSize().background(backgroundBrush)) {
            Column(
                modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)
                    .padding(top = 12.dp, bottom = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Lumi", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text(if (isIndonesian) "Kalender" else "Calendar", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { darkMode = !darkMode }) {
                        Icon(if (darkMode) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = if (isIndonesian) "Ganti tema" else "Toggle theme")
                    }
                }

                Spacer(Modifier.height(18.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(visibleMonth.month.getDisplayName(TextStyle.FULL, locale)
                                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() },
                                    style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(visibleMonth.year.toString(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { visibleMonth = visibleMonth.minusMonths(1) }) {
                                Icon(Icons.Default.ChevronLeft, contentDescription = if (isIndonesian) "Bulan sebelumnya" else "Previous month")
                            }
                            IconButton(onClick = { visibleMonth = visibleMonth.plusMonths(1) }) {
                                Icon(Icons.Default.ChevronRight, contentDescription = if (isIndonesian) "Bulan berikutnya" else "Next month")
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        val firstDay = WeekFields.of(locale).firstDayOfWeek
                        Row(Modifier.fillMaxWidth()) {
                            (0..6).forEach { index ->
                                val day = DayOfWeek.of((firstDay.value - 1 + index) % 7 + 1)
                                Text(
                                    day.getDisplayName(TextStyle.NARROW, locale),
                                    modifier = Modifier.weight(1f),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        val firstOffset = (visibleMonth.atDay(1).dayOfWeek.value - firstDay.value + 7) % 7
                        val cells: List<LocalDate?> = List(firstOffset) { null } +
                            (1..visibleMonth.lengthOfMonth()).map { visibleMonth.atDay(it) }
                        cells.chunked(7).forEach { week ->
                            Row(Modifier.fillMaxWidth()) {
                                week.forEach { date ->
                                    Box(
                                        modifier = Modifier.weight(1f).height(48.dp).padding(2.dp)
                                            .then(if (date != null) Modifier.clickable { selectedDate = date } else Modifier),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (date != null) {
                                            val isSelected = date == selectedDate
                                            val hasEvents = !events[date.toString()].isNullOrEmpty()
                                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                                Box(
                                                    modifier = Modifier.size(34.dp)
                                                        .background(
                                                            if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                            CircleShape
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        date.dayOfMonth.toString(),
                                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                }
                                                if (hasEvents) Box(Modifier.padding(top = 1.dp).size(4.dp).background(MaterialTheme.colorScheme.tertiary, CircleShape))
                                            }
                                        }
                                    }
                                }
                                repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            selectedDate.dayOfWeek.getDisplayName(TextStyle.FULL, locale)
                                .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(selectedDate.format(java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy", locale)),
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FilledTonalButton(onClick = { selectedDate = LocalDate.now(); visibleMonth = YearMonth.now() }) {
                        Text(if (isIndonesian) "Hari ini" else "Today")
                    }
                }
                Spacer(Modifier.height(12.dp))

                val selectedEvents = events[selectedDate.toString()].orEmpty()
                if (selectedEvents.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
                    ) {
                        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("☀️", style = MaterialTheme.typography.displaySmall)
                                Spacer(Modifier.height(8.dp))
                                Text(if (isIndonesian) "Belum ada acara" else "No events yet", fontWeight = FontWeight.SemiBold)
                                Text(if (isIndonesian) "Hari kamu masih kosong. Tambahkan sesuatu untuk diingat." else "Your day is clear. Add something to remember.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(selectedEvents) { event ->
                            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(10.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
                                    Spacer(Modifier.width(12.dp))
                                    Text(event, Modifier.weight(1f), fontWeight = FontWeight.Medium)
                                    IconButton(onClick = {
                                        val updated = events.toMutableMap()
                                        updated[selectedDate.toString()] = selectedEvents.filterNot { it == event }.toMutableList()
                                        events = updated
                                        saveEvents(context, updated)
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = if (isIndonesian) "Hapus acara" else "Delete event")
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isIndonesian) "Tambah acara" else "Add event")
                }
            }
        }

        if (showAddDialog) {
            var title by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text(if (isIndonesian) "Acara baru" else "New event") },
                text = {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(if (isIndonesian) "Nama acara" else "Event name") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        val cleanTitle = title.trim()
                        if (cleanTitle.isNotEmpty()) {
                            val updated = events.toMutableMap()
                            updated[selectedDate.toString()] = (updated[selectedDate.toString()] ?: mutableListOf()).toMutableList().apply { add(cleanTitle) }
                            events = updated
                            saveEvents(context, updated)
                        }
                        showAddDialog = false
                    }) { Text(if (isIndonesian) "Simpan" else "Save") }
                },
                dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text(if (isIndonesian) "Batal" else "Cancel") } }
            )
        }
    }
}

private fun loadEvents(context: Context): MutableMap<String, MutableList<String>> {
    val raw = context.getSharedPreferences("lumi_calendar", Context.MODE_PRIVATE)
        .getString("events", "{}") ?: "{}"
    return try {
        val json = JSONObject(raw)
        buildMap<String, MutableList<String>> {
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val array = json.optJSONArray(key) ?: JSONArray()
                put(key, MutableList(array.length()) { index -> array.optString(index) })
            }
        }.toMutableMap()
    } catch (_: Exception) {
        mutableMapOf()
    }
}

private fun saveEvents(context: Context, events: Map<String, List<String>>) {
    val json = JSONObject()
    events.forEach { (date, titles) -> json.put(date, JSONArray(titles)) }
    context.getSharedPreferences("lumi_calendar", Context.MODE_PRIVATE)
        .edit().putString("events", json.toString()).apply()
}
