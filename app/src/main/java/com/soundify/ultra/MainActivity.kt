package com.soundify.ultra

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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private val Ink = Color(0xFF101116)
private val Panel = Color(0xFF1B1D25)
private val Accent = Color(0xFF8D7CFF)
private val Soft = Color(0xFFB9BAC5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SpofyApp() }
    }
}

private enum class Page { Home, Search, Library, Profile, Settings, Admin }

@Composable
fun SpofyApp() {
    var page by remember { mutableStateOf(Page.Home) }
    var query by remember { mutableStateOf("") }
    var playing by remember { mutableStateOf(false) }
    var selectedTrack by remember { mutableStateOf("Midnight City") }
    var message by remember { mutableStateOf("") }
    var showAuth by remember { mutableStateOf(false) }
    var showAdmin by remember { mutableStateOf(false) }
    val auth = remember { FirebaseAuth.getInstance() }
    val user = auth.currentUser

    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Accent,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    listOf(Page.Home, Page.Search, Page.Library, Page.Profile).forEach { item ->
                        NavigationBarItem(
                            selected = page == item,
                            onClick = { page = item },
                            icon = {
                                Icon(when(item) {
                                    Page.Home -> Icons.Default.Home
                                    Page.Search -> Icons.Default.Search
                                    Page.Library -> Icons.Default.LibraryMusic
                                    else -> Icons.Default.Person
                                }, contentDescription = item.name)
                            },
                            label = { Text(item.name) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Accent, selectedTextColor = Accent,
                                indicatorColor = Accent.copy(alpha = .16f),
                                unselectedIconColor = Soft, unselectedTextColor = Soft
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("SPOFY", color = Accent, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                        Text(when(page) {
                            Page.Home -> "Discover your sound"
                            Page.Search -> "Find your next favorite"
                            Page.Library -> "Your collection"
                            Page.Profile -> "Your account"
                            Page.Settings -> "Preferences"
                            Page.Admin -> "Admin center"
                        }, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { page = Page.Settings }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Soft)
                    }
                }
                Spacer(Modifier.height(18.dp))
                when(page) {
                    Page.Home -> HomePage(selectedTrack, playing, onPlay = { selectedTrack = it; playing = true })
                    Page.Search -> {
                        OutlinedTextField(
                            value = query, onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Search tracks or artists") },
                            leadingIcon = { Icon(Icons.Default.Search, null) },
                            singleLine = true
                        )
                        Spacer(Modifier.height(14.dp))
                        TrackList(listOf("Midnight City", "Ocean Drive", "Golden Hour", "Afterglow")
                            .filter { it.contains(query, true) }, selectedTrack) {
                            selectedTrack = it; playing = true
                        }
                    }
                    Page.Library -> {
                        SectionTitle("Your playlists")
                        listOf("Liked Songs", "Late Night", "Focus Mode", "Weekend Mix").forEach {
                            Surface(Modifier.fillMaxWidth().padding(vertical = 5.dp), color = Panel,
                                shape = RoundedCornerShape(16.dp)) {
                                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.QueueMusic, null, tint = Accent)
                                    Spacer(Modifier.width(12.dp)); Text(it, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    Page.Profile -> ProfilePage(user?.email ?: "Guest", onAuth = { showAuth = true },
                        onAdmin = { page = Page.Admin })
                    Page.Settings -> SettingsPage(onSignOut = { auth.signOut(); page = Page.Profile })
                    Page.Admin -> AdminPage()
                }
                Spacer(Modifier.weight(1f))
                Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(selectedTrack, fontWeight = FontWeight.Bold)
                            Text("Spofy • Local preview", color = Soft, fontSize = 12.sp)
                        }
                        IconButton(onClick = { playing = !playing }) {
                            Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play pause", tint = Accent)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        if (showAuth) AuthDialog(onDismiss = { showAuth = false }) { message = it; showAuth = false }
        if (message.isNotBlank()) AlertDialog(
            onDismissRequest = { message = "" }, confirmButton = {
                TextButton(onClick = { message = "" }) { Text("OK") }
            }, title = { Text("Spofy") }, text = { Text(message) }
        )
    }
}

@Composable
private fun HomePage(selected: String, playing: Boolean, onPlay: (String) -> Unit) {
    SectionTitle("Made for you")
    Surface(color = Color(0xFF29243D), shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Text("YOUR DAILY MIX", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("A little more you.", fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("A collection for every moment.", color = Soft)
            Spacer(Modifier.height(14.dp))
            Button(onClick = { onPlay("Daily Mix") }, colors = ButtonDefaults.buttonColors(containerColor = Accent)) {
                Icon(Icons.Default.PlayArrow, null); Text("  Play mix")
            }
        }
    }
    Spacer(Modifier.height(22.dp))
    SectionTitle("Recently played")
    TrackList(listOf("Midnight City", "Ocean Drive", "Golden Hour", "Afterglow"), selected, onPlay)
}

@Composable
private fun TrackList(tracks: List<String>, selected: String, onPlay: (String) -> Unit) {
    LazyColumn {
        items(tracks) { track ->
            Row(Modifier.fillMaxWidth().clickable { onPlay(track) }.padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(46.dp).background(Panel, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.MusicNote, null, tint = Accent)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(track, fontWeight = FontWeight.SemiBold)
                    Text("Spofy preview", color = Soft, fontSize = 12.sp)
                }
                Icon(if (track == selected) Icons.Default.GraphicEq else Icons.Default.PlayArrow,
                    null, tint = Accent)
            }
        }
    }
}

@Composable private fun SectionTitle(value: String) {
    Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
}

@Composable
private fun ProfilePage(email: String, onAuth: () -> Unit, onAdmin: () -> Unit) {
    Surface(color = Panel, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(74.dp).background(Accent.copy(alpha = .2f), CircleShape),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, null, tint = Accent, modifier = Modifier.size(38.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(email, fontWeight = FontWeight.Bold)
            Text("Spofy member", color = Soft)
            Spacer(Modifier.height(14.dp))
            Button(onClick = onAuth) { Text("Login / Register") }
            TextButton(onClick = onAdmin) { Text("Admin center") }
        }
    }
}

@Composable
private fun SettingsPage(onSignOut: () -> Unit) {
    listOf("Playback", "Notifications", "Privacy", "About Spofy").forEach {
        ListItem(headlineContent = { Text(it) }, leadingContent = { Icon(Icons.Default.Tune, null) },
            colors = ListItemDefaults.colors(containerColor = Panel))
    }
    Spacer(Modifier.height(12.dp))
    OutlinedButton(onClick = onSignOut) { Text("Sign out") }
}

@Composable
private fun AdminPage() {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    Column {
        Text("Broadcast announcement", color = Soft)
        OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Title") })
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(body, { body = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Message") })
        Spacer(Modifier.height(10.dp))
        Button(onClick = {
            scope.launch {
                status = try {
                    FirebaseDatabase.getInstance().reference.child("announcements")
                        .push().setValue(mapOf("title" to title, "body" to body,
                            "createdAt" to System.currentTimeMillis())).await()
                    "Announcement sent."
                } catch (e: Exception) { "Failed: ${e.localizedMessage}" }
            }
        }, enabled = title.isNotBlank() && body.isNotBlank()) { Text("Send to all users") }
        if (status.isNotBlank()) Text(status, color = Soft)
        Text("Access must be restricted with Firebase Security Rules and an admin custom claim.",
            color = Soft, fontSize = 12.sp)
    }
}

@Composable
private fun AuthDialog(onDismiss: () -> Unit, onResult: (String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var register by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (register) "Create account" else "Welcome back") },
        text = {
            Column {
                OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true)
                OutlinedTextField(password, { password = it }, label = { Text("Password") }, singleLine = true)
                TextButton(onClick = { register = !register }) {
                    Text(if (register) "Already have an account? Login" else "New here? Register")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                scope.launch {
                    try {
                        val auth = FirebaseAuth.getInstance()
                        if (register) auth.createUserWithEmailAndPassword(email.trim(), password).await()
                        else auth.signInWithEmailAndPassword(email.trim(), password).await()
                        val current = auth.currentUser
                        if (current != null) FirebaseFirestore.getInstance().collection("users")
                            .document(current.uid).set(mapOf("email" to current.email,
                                "updatedAt" to System.currentTimeMillis())).await()
                        onResult("Account connected.")
                    } catch (e: Exception) { onResult(e.localizedMessage ?: "Authentication failed.") }
                }
            }) { Text(if (register) "Register" else "Login") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
