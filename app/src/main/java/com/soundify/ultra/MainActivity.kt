package com.soundify.ultra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AppBg = Color(0xFFF5F5F7)
private val CardWhite = Color.White
private val Ink = Color(0xFF171717)
private val Muted = Color(0xFF85858B)
private val Green = Color(0xFF1DB954)
private val Line = Color(0xFFE6E6EA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SoundifyApp() }
    }
}

@Composable
fun SoundifyApp() {
    var selectedTab by remember { mutableStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    var currentTrack by remember { mutableStateOf("Discover music") }
    var currentArtist by remember { mutableStateOf("Explore Audius") }
    var showPlayer by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = lightColorScheme(
        background = AppBg, surface = CardWhite, primary = Green,
        onBackground = Ink, onSurface = Ink
    )) {
        Scaffold(
            containerColor = AppBg,
            bottomBar = {
                Column {
                    MiniPlayer(
                        title = currentTrack, artist = currentArtist, playing = playing,
                        onPlay = { playing = !playing }, onOpen = { showPlayer = true }
                    )
                    NavigationBar(containerColor = CardWhite, tonalElevation = 0.dp) {
                        val items = listOf("Home", "Search", "Library", "Profile")
                        val icons = listOf(Icons.Default.Home, Icons.Default.Search, Icons.Default.LibraryMusic, Icons.Default.Person)
                        items.forEachIndexed { index, label ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = { Icon(icons[index], contentDescription = label) },
                                label = { Text(label, fontSize = 11.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Green, selectedTextColor = Green,
                                    indicatorColor = Color(0xFFE8F7ED)
                                )
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding)) {
                when (selectedTab) {
                    0 -> HomeScreen(onTrack = { currentTrack = it; currentArtist = "Audius track"; playing = true })
                    1 -> SearchScreen(onTrack = { currentTrack = it; currentArtist = "Search result"; playing = true })
                    2 -> LibraryScreen()
                    else -> ProfileScreen()
                }
                if (showPlayer) {
                    FullPlayer(
                        title = currentTrack, artist = currentArtist, playing = playing,
                        onPlay = { playing = !playing }, onClose = { showPlayer = false }
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen(onTrack: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Good evening", color = Muted, fontSize = 14.sp)
                Text("Soundify", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Ink)
            }
            IconButton(onClick = {}) {
                Icon(Icons.Default.NotificationsNone, contentDescription = "Notifications", tint = Ink)
            }
            Box(Modifier.size(42.dp).clip(CircleShape).background(Color(0xFFE8E8EC)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, contentDescription = "Profile", tint = Ink)
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickTile("Made for you", Color(0xFFE8F3EB), Modifier.weight(1f))
            QuickTile("New releases", Color(0xFFECEAF7), Modifier.weight(1f))
        }
        Spacer(Modifier.height(26.dp))
        SectionTitle("Trending now", "Live catalog")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            items(listOf("Daily Discovery", "Fresh Finds", "Popular Tracks", "Chill Mix")) { item ->
                MusicCard(item, "Explore Audius", onClick = { onTrack(item) })
            }
        }
        Spacer(Modifier.height(24.dp))
        SectionTitle("Recently played", "Your listening")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            items(listOf("Late Night", "Soft Pop", "Focus Mode")) { item ->
                MusicCard(item, "Music collection", onClick = { onTrack(item) })
            }
        }
        Spacer(Modifier.height(24.dp))
        Surface(shape = RoundedCornerShape(24.dp), color = CardWhite, border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Discover your next favorite", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                    Text("Explore music from the live catalog.", color = Muted, fontSize = 13.sp)
                }
                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Green)
            }
        }
    }
}

@Composable
fun QuickTile(title: String, tint: Color, modifier: Modifier = Modifier) {
    Surface(modifier.height(70.dp), shape = RoundedCornerShape(18.dp), color = tint,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = .7f)))
            Spacer(Modifier.width(10.dp))
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}

@Composable
fun SectionTitle(title: String, subtitle: String) {
    Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), verticalAlignment = Alignment.Bottom) {
        Text(title, Modifier.weight(1f), fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun MusicCard(title: String, artist: String, onClick: () -> Unit) {
    Column(Modifier.width(145.dp).clickable { onClick() }.animateContentSize()) {
        Box(Modifier.size(145.dp).clip(RoundedCornerShape(20.dp)).background(
            Color(0xFFE5E5E9)
        ), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.MusicNote, contentDescription = null, tint = Green, modifier = Modifier.size(48.dp))
        }
        Spacer(Modifier.height(9.dp))
        Text(title, fontWeight = FontWeight.SemiBold, maxLines = 1)
        Text(artist, color = Muted, fontSize = 12.sp, maxLines = 1)
    }
}

@Composable
fun SearchScreen(onTrack: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Search", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Songs, artists, albums") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(18.dp),
            singleLine = true
        )
        Spacer(Modifier.height(22.dp))
        Text("Browse all", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        listOf("Trending", "Pop", "Electronic", "Hip-Hop", "Indie", "Chill").forEach {
            Surface(
                Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable { onTrack(if (query.isBlank()) it else query) },
                shape = RoundedCornerShape(15.dp), color = CardWhite,
                border = androidx.compose.foundation.BorderStroke(1.dp, Line)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (query.isBlank()) it else "Search: $query", Modifier.weight(1f))
                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Muted)
                }
            }
        }
    }
}

@Composable
fun LibraryScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Your Library", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        listOf("Playlists", "Favorite Songs", "Albums", "Artists", "Recently Played", "Local Music").forEach {
            Row(Modifier.fillMaxWidth().padding(vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(Color.White), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = Green)
                }
                Spacer(Modifier.width(14.dp))
                Text(it, Modifier.weight(1f), fontWeight = FontWeight.Medium)
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Muted)
            }
        }
    }
}

@Composable
fun ProfileScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(25.dp))
        Box(Modifier.size(90.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(45.dp), tint = Muted)
        }
        Spacer(Modifier.height(14.dp))
        Text("Your Soundify Account", fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Sign in with Google to sync your library", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(20.dp))
        Button(onClick = {}, shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Ink)) {
            Icon(Icons.Default.AccountCircle, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Continue with Google")
        }
        Spacer(Modifier.height(30.dp))
        listOf("Account settings", "Playback settings", "Appearance", "Privacy", "About Soundify").forEach {
            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(it, Modifier.weight(1f))
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Muted)
            }
        }
    }
}

@Composable
fun MiniPlayer(title: String, artist: String, playing: Boolean, onPlay: () -> Unit, onOpen: () -> Unit) {
    Surface(
        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp).clickable { onOpen() },
        shape = RoundedCornerShape(17.dp), color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Line)
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFE5E5E9)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.MusicNote, contentDescription = null, tint = Green)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, maxLines = 1, fontSize = 13.sp)
                Text(artist, color = Muted, maxLines = 1, fontSize = 11.sp)
            }
            IconButton(onClick = onPlay) {
                Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play/Pause")
            }
        }
    }
}

@Composable
fun FullPlayer(title: String, artist: String, playing: Boolean, onPlay: () -> Unit, onClose: () -> Unit) {
    Column(Modifier.fillMaxSize().background(AppBg).padding(22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Close player") }
            Text("Now Playing", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            IconButton(onClick = {}) { Icon(Icons.Default.MoreHoriz, contentDescription = "More") }
        }
        Spacer(Modifier.weight(1f))
        Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(30.dp)).background(Color(0xFFE4E4E9)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.MusicNote, contentDescription = null, tint = Green, modifier = Modifier.size(100.dp))
        }
        Spacer(Modifier.height(28.dp))
        Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(artist, color = Muted, fontSize = 16.sp)
        Spacer(Modifier.height(22.dp))
        Slider(value = 0.25f, onValueChange = {}, colors = SliderDefaults.colors(thumbColor = Green, activeTrackColor = Green))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("0:00", color = Muted, fontSize = 12.sp)
            Text("--:--", color = Muted, fontSize = 12.sp)
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {}) { Icon(Icons.Default.Shuffle, contentDescription = "Shuffle") }
            IconButton(onClick = {}) { Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(35.dp)) }
            FilledIconButton(onClick = onPlay, modifier = Modifier.size(68.dp), colors = IconButtonDefaults.filledIconButtonColors(containerColor = Ink)) {
                Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play/Pause", modifier = Modifier.size(34.dp))
            }
            IconButton(onClick = {}) { Icon(Icons.Default.SkipNext, contentDescription = "Next", modifier = Modifier.size(35.dp)) }
            IconButton(onClick = {}) { Icon(Icons.Default.Repeat, contentDescription = "Repeat") }
        }
        Spacer(Modifier.weight(1f))
    }
}
