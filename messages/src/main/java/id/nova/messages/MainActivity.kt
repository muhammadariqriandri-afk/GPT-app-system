package id.nova.messages

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.telephony.SmsManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

private data class Chat(val name: String, val preview: String, val time: String, val unread: Int, val color: Color)
private val demoChats = listOf(
    Chat("Alex Morgan", "Are we still meeting today?", "12:42", 2, Color(0xFF6750A4)),
    Chat("Family Group", "Mom: Take care on your way home", "11:18", 1, Color(0xFF00897B)),
    Chat("Design Team", "The new mockups look great ✨", "Yesterday", 0, Color(0xFF1565C0)),
    Chat("Jamie Lee", "Photo · 2.4 MB", "Yesterday", 0, Color(0xFFAD5A87)),
    Chat("+1 202 555 0148", "Thanks!", "Mon", 0, Color(0xFF8A6D3B))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NovaApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NovaApp() {
    val context = LocalContext.current
    var dark by remember { mutableStateOf(false) }
    var gradient by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedChat by remember { mutableStateOf<Chat?>(null) }
    var query by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val smsPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) Toast.makeText(context, "SMS permission is required to send a text.", Toast.LENGTH_LONG).show()
    }
    val receivePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        Toast.makeText(context, if (granted) "Incoming SMS alerts enabled." else "SMS receive permission was not granted.", Toast.LENGTH_LONG).show()
    }
    val colors = if (dark) darkColorScheme(primary = Color(0xFFCEB8FF), secondary = Color(0xFF80CBC4))
        else lightColorScheme(primary = Color(0xFF6750A4), secondary = Color(0xFF00897B))
    MaterialTheme(colorScheme = colors) {
        val bg = if (gradient) Brush.linearGradient(listOf(Color(0xFF241B3D), Color(0xFF51417C), Color(0xFF172D48)))
            else Brush.verticalGradient(listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.background))
        Box(Modifier.fillMaxSize().background(bg)) {
            Scaffold(
                containerColor = if (gradient) Color.Transparent else MaterialTheme.colorScheme.background,
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text("Nova Messages", fontWeight = FontWeight.Bold)
                                Text("Simple. Connected. Yours.", style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        },
                        actions = {
                            IconButton(onClick = { dark = !dark }) { Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, "Toggle dark theme") }
                            IconButton(onClick = { gradient = !gradient }) { Icon(Icons.Default.Palette, "Toggle gradient theme") }
                            IconButton(onClick = { selectedTab = 0; selectedChat = Chat("New message", "", "Now", 0, Color(0xFF6750A4)); phone = ""; message = "" }) { Icon(Icons.Default.Edit, "New message") }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                    )
                },
                bottomBar = {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (gradient) .88f else 1f)) {
                        NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0; selectedChat = null },
                            icon = { Icon(Icons.Default.ChatBubble, null) }, label = { Text("Chats") })
                        NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1; selectedChat = null },
                            icon = { Icon(Icons.Default.Call, null) }, label = { Text("Calls") })
                        NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2; selectedChat = null },
                            icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Settings") })
                    }
                }
            ) { padding ->
                when {
                    selectedChat != null -> ConversationScreen(
                        chat = selectedChat!!, phone = phone, onPhoneChange = { phone = it },
                        message = message, onMessageChange = { message = it },
                        onBack = { selectedChat = null },
                        onSend = {
                            val target = phone.ifBlank { selectedChat!!.name.takeIf { it.startsWith("+") } ?: "" }
                            if (target.isBlank() || message.isBlank()) {
                                Toast.makeText(context, "Enter a phone number and message.", Toast.LENGTH_SHORT).show()
                            } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                                smsPermission.launch(Manifest.permission.SEND_SMS)
                            } else {
                                try {
                                    SmsManager.getDefault().sendTextMessage(target, null, message, null, null)
                                    Toast.makeText(context, "SMS submitted to the mobile network.", Toast.LENGTH_SHORT).show()
                                    message = ""
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Could not send SMS: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        onCall = {
                            val target = phone.ifBlank { selectedChat!!.name }
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$target")))
                        },
                        modifier = Modifier.padding(padding)
                    )
                    selectedTab == 0 -> {
                        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                            OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Search conversations") }, leadingIcon = { Icon(Icons.Default.Search, null) },
                                shape = RoundedCornerShape(28.dp), singleLine = true)
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = true, onClick = {}, label = { Text("All") })
                                FilterChip(selected = false, onClick = {}, label = { Text("Personal") })
                                FilterChip(selected = false, onClick = {}, label = { Text("Business") })
                            }
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(demoChats.filter { it.name.contains(query, true) || it.preview.contains(query, true) }) { chat ->
                                    ChatRow(chat) { selectedChat = chat; phone = chat.name.takeIf { it.startsWith("+") } ?: "" }
                                }
                            }
                            Card(Modifier.fillMaxWidth().padding(top = 8.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Info, null)
                                    Spacer(Modifier.width(10.dp))
                                    Text("SMS uses your SIM. Internet messaging and VoIP need an online service connection.", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    selectedTab == 1 -> Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
                        Text("Calls", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(20.dp)) {
                                Icon(Icons.Default.Call, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(8.dp))
                                Text("Make a phone call", style = MaterialTheme.typography.titleLarge)
                                OutlinedTextField(phone, { phone = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Phone number") })
                                Button(onClick = {
                                    if (phone.isNotBlank()) context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                                }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Call, null); Spacer(Modifier.width(8.dp)); Text("Open phone dialer") }
                            }
                        }
                        Text("Internet calling will be enabled after a secure VoIP service is connected.", Modifier.padding(top = 16.dp), style = MaterialTheme.typography.bodyMedium)
                    }
                    else -> Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
                        Text("Preferences", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        ListItem(headlineContent = { Text("Dark theme") }, supportingContent = { Text("Comfortable low-light appearance") },
                            leadingContent = { Icon(Icons.Default.DarkMode, null) }, trailingContent = { Switch(dark, { dark = it }) })
                        ListItem(headlineContent = { Text("Gradient theme") }, supportingContent = { Text("Colorful modern background") },
                            leadingContent = { Icon(Icons.Default.Palette, null) }, trailingContent = { Switch(gradient, { gradient = it }) })
                        ListItem(headlineContent = { Text("Incoming SMS alerts") }, supportingContent = { Text("Allow the app to detect incoming SMS messages") },
                            leadingContent = { Icon(Icons.Default.MarkEmailUnread, null) }, trailingContent = {
                                TextButton(onClick = {
                                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED) {
                                        Toast.makeText(context, "Incoming SMS permission is already enabled.", Toast.LENGTH_SHORT).show()
                                    } else receivePermission.launch(Manifest.permission.RECEIVE_SMS)
                                }) { Text("Enable") }
                            })
                        ListItem(headlineContent = { Text("Camera attachments") }, supportingContent = { Text("Open the system camera when adding a photo") },
                            leadingContent = { Icon(Icons.Default.CameraAlt, null) }, trailingContent = {
                                IconButton(onClick = { context.startActivity(Intent("android.media.action.IMAGE_CAPTURE")) }) { Icon(Icons.Default.OpenInNew, null) }
                            })
                        ListItem(headlineContent = { Text("Language") }, supportingContent = { Text("Follows your Android system language; English and Indonesian resources included.") },
                            leadingContent = { Icon(Icons.Default.Language, null) })
                        ListItem(headlineContent = { Text("About Nova Messages") }, supportingContent = { Text("Lightweight Android messaging interface · v0.1.0") },
                            leadingContent = { Icon(Icons.Default.Info, null) })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatRow(chat: Chat, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick),
        leadingContent = {
            Box(Modifier.size(52.dp).clip(CircleShape).background(chat.color), contentAlignment = Alignment.Center) {
                Text(chat.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        headlineContent = { Text(chat.name, fontWeight = FontWeight.SemiBold) },
        supportingContent = { Text(chat.preview, maxLines = 1) },
        trailingContent = { Column(horizontalAlignment = Alignment.End) {
            Text(chat.time, style = MaterialTheme.typography.labelSmall)
            if (chat.unread > 0) { Spacer(Modifier.height(6.dp)); Badge { Text(chat.unread.toString()) } }
        } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConversationScreen(
    chat: Chat, phone: String, onPhoneChange: (String) -> Unit, message: String, onMessageChange: (String) -> Unit,
    onBack: () -> Unit, onSend: () -> Unit, onCall: () -> Unit, modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
            Column(Modifier.weight(1f)) {
                Text(chat.name, fontWeight = FontWeight.Bold)
                Text("SMS conversation", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onCall) { Icon(Icons.Default.Call, "Call") }
            IconButton(onClick = {}) { Icon(Icons.Default.MoreVert, "More options") }
        }
        HorizontalDivider()
        Column(Modifier.weight(1f).fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Today", modifier = Modifier.align(Alignment.CenterHorizontally), style = MaterialTheme.typography.labelMedium)
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(18.dp)) {
                Text("Hi! This is your new conversation. Messages sent through this screen use your SIM card.", Modifier.padding(14.dp))
            }
            Text("Demo preview · Messages are not synced from your SMS inbox yet.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (chat.name.startsWith("+") || chat.name == "New message") {
            OutlinedTextField(phone, onPhoneChange, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp), label = { Text("Recipient number") }, singleLine = true)
        }
        Row(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {}) { Icon(Icons.Default.Add, "Attach") }
            OutlinedTextField(value = message, onValueChange = onMessageChange, modifier = Modifier.weight(1f),
                placeholder = { Text("Text message") }, shape = RoundedCornerShape(24.dp), maxLines = 4)
            Spacer(Modifier.width(6.dp))
            FilledIconButton(onClick = onSend) { Icon(Icons.Default.Send, "Send SMS") }
        }
    }
}