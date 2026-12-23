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
import androidx.compose.ui.graphics.vector.ImageVector

private val Ink = Color(0xFF101116)
private val Panel = Color(0xFF1B1C23)
private val Soft = Color(0xFF292A33)
private val Accent = Color(0xFFB7F36B)
private val Muted = Color(0xFF9A9BA8)
private val White = Color(0xFFF7F7FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SpofyApp() }
    }
}

enum class Page { HOME, SEARCH, LIBRARY, ACCOUNT, PROFILE, LOGIN, SETTINGS, EDIT_PROFILE,
    NOTIFICATIONS, PLAYLISTS, QUEUE, DOWNLOADS, EQUALIZER, ADMIN, ABOUT }

data class Track(val title: String, val artist: String, val mood: String)

@Composable
fun SpofyApp() {
    var page by remember { mutableStateOf(Page.HOME) }
    var playing by remember { mutableStateOf(false) }
    var currentTrack by remember { mutableStateOf(Track("Midnight Drive", "Nova Lane", "Chill")) }
    var signedIn by remember { mutableStateOf(false) }
    var userName by remember { mutableStateOf("Pengguna Spofy") }
    var email by remember { mutableStateOf("user@example.com") }
    var search by remember { mutableStateOf("") }
    var dark by remember { mutableStateOf(true) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var announcements by remember { mutableStateOf(listOf("Selamat datang di Spofy! • Pengumuman demo")) }
    var playlist by remember { mutableStateOf(listOf<Track>()) }
    var queue by remember { mutableStateOf(listOf(Track("Ocean Eyes", "Luna", "Chill"), Track("City Lights", "Arden", "Pop"))) }

    val tracks = listOf(
        Track("Midnight Drive", "Nova Lane", "Chill"),
        Track("Ocean Eyes", "Luna", "Dream pop"),
        Track("City Lights", "Arden", "Pop"),
        Track("Golden Hour", "Mika Sol", "Acoustic"),
        Track("Afterglow", "The North", "Indie"),
        Track("Slow Motion", "Rae", "R&B")
    )
    val bg = if (dark) Ink else Color(0xFFF4F4F7)
    val card = if (dark) Panel else Color.White
    val fg = if (dark) White else Ink
    val muted = if (dark) Muted else Color(0xFF666775)

    MaterialTheme(colorScheme = if (dark) darkColorScheme(
        background = bg, surface = card, primary = Accent,
        onPrimary = Ink, onBackground = fg, onSurface = fg
    ) else lightColorScheme(
        background = bg, surface = card, primary = Accent,
        onPrimary = Ink, onBackground = fg, onSurface = fg
    )) {
        Scaffold(
            containerColor = bg,
            bottomBar = {
                if (page in listOf(Page.HOME, Page.SEARCH, Page.LIBRARY, Page.ACCOUNT)) {
                    Column {
                        if (page != Page.ACCOUNT) MiniPlayer(currentTrack, playing, fg, card) { playing = !playing }
                        NavigationBar(containerColor = card, tonalElevation = 0.dp) {
                            NavItem("Home", Icons.Default.Home, page == Page.HOME) { page = Page.HOME }
                            NavItem("Cari", Icons.Default.Search, page == Page.SEARCH) { page = Page.SEARCH }
                            NavItem("Koleksi", Icons.Default.LibraryMusic, page == Page.LIBRARY) { page = Page.LIBRARY }
                            NavItem("Akun", Icons.Default.Person, page == Page.ACCOUNT) { page = Page.ACCOUNT }
                        }
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                when (page) {
                    Page.HOME -> HomeScreen(tracks, fg, muted, card, currentTrack, playing,
                        onPlay = { currentTrack = it; playing = true },
                        onOpen = { page = it }, onSeeAll = { page = Page.PLAYLISTS })
                    Page.SEARCH -> SearchScreen(search, { search = it }, tracks, fg, muted, card) {
                        currentTrack = it; playing = true
                    }
                    Page.LIBRARY -> LibraryScreen(playlist, fg, muted, card,
                        { page = Page.PLAYLISTS }, { page = Page.DOWNLOADS }, { page = Page.QUEUE })
                    Page.ACCOUNT -> AccountScreen(signedIn, userName, email, fg, muted, card,
                        { page = if (signedIn) Page.PROFILE else Page.LOGIN },
                        { page = Page.SETTINGS }, { page = Page.NOTIFICATIONS }, { page = Page.ADMIN },
                        { page = Page.ABOUT })
                    Page.PROFILE -> ProfileScreen(userName, email, fg, muted, card, { page = Page.EDIT_PROFILE }, { page = Page.ACCOUNT })
                    Page.LOGIN -> LoginScreen(fg, muted, card, { name, mail ->
                        userName = name.ifBlank { "Pengguna Spofy" }; email = mail
                        signedIn = true; page = Page.PROFILE
                    }, { page = Page.ACCOUNT })
                    Page.EDIT_PROFILE -> EditProfileScreen(userName, email, fg, muted, card, { n, e ->
                        userName = n; email = e; page = Page.PROFILE
                    }, { page = Page.PROFILE })
                    Page.SETTINGS -> SettingsScreen(dark, { dark = it }, notificationsEnabled,
                        { notificationsEnabled = it }, fg, muted, card, { page = Page.ACCOUNT })
                    Page.NOTIFICATIONS -> NotificationsScreen(if (notificationsEnabled) announcements else emptyList(), fg, muted, card) { page = Page.ACCOUNT }
                    Page.ADMIN -> AdminScreen(announcements, fg, muted, card, { announcements = it }, { page = Page.ACCOUNT })
                    Page.PLAYLISTS -> PlaylistScreen(playlist, tracks, fg, muted, card,
                        { playlist = if (it in playlist) playlist else playlist + it }, { page = Page.LIBRARY })
                    Page.QUEUE -> QueueScreen(queue, fg, muted, card, { queue = it }, { page = Page.LIBRARY })
                    Page.DOWNLOADS -> SimpleScreen("Download", "Belum ada lagu offline.", Icons.Default.Download, fg, muted) { page = Page.LIBRARY }
                    Page.EQUALIZER -> SimpleScreen("Equalizer", "Pengaturan audio lanjutan dapat ditambahkan saat integrasi audio aktif.", Icons.Default.Equalizer, fg, muted) { page = Page.LIBRARY }
                    Page.ABOUT -> SimpleScreen("Tentang Spofy", "Spofy • Music experience\nVersi 1.0.0\nUI starter project", Icons.Default.Info, fg, muted) { page = Page.ACCOUNT }
                }
            }
        }
    }
}

@Composable
fun NavItem(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = { Icon(imageVector = icon, contentDescription = label) },
        label = { Text(label) },
        colors = NavigationBarItemDefaults.colors(selectedIconColor = Accent, selectedTextColor = Accent)
    )
}

@Composable
fun Header(title: String, subtitle: String? = null, fg: Color, muted: Color, back: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
        if (back != null) { IconButton(onClick = back) { Icon(Icons.Default.ArrowBack, null, tint = fg) } }
        Column(Modifier.weight(1f)) {
            Text(title, color = fg, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            if (subtitle != null) Text(subtitle, color = muted, fontSize = 13.sp)
        }
        Text("spofy", color = Accent, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
    }
}

@Composable
fun HomeScreen(tracks: List<Track>, fg: Color, muted: Color, card: Color, current: Track, playing: Boolean,
               onPlay: (Track) -> Unit, onOpen: (Page) -> Unit, onSeeAll: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 18.dp)) {
        item { Header("Selamat datang", "Temukan musik untuk suasana kamu", fg, muted) }
        item {
            Box(Modifier.padding(horizontal = 18.dp).fillMaxWidth().height(150.dp)
                .background(Accent, RoundedCornerShape(24.dp)).padding(20.dp)) {
                Column(Modifier.align(Alignment.CenterStart)) {
                    Text("YOUR SOUND, YOUR MOOD", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Putar musik.\nNikmati momen.", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                }
                Icon(Icons.Default.Headphones, null, tint = Ink.copy(alpha = .22f), modifier = Modifier.size(95.dp).align(Alignment.CenterEnd))
            }
        }
        item { SectionTitle("Baru diputar", "Lihat semua", fg) { onSeeAll() } }
        items(tracks.take(4)) { TrackRow(it, fg, muted, card, { onPlay(it) }, { onPlay(it) }) }
        item { SectionTitle("Menu cepat", null, fg) {} }
        item {
            Row(Modifier.padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile("Playlist", Icons.Default.QueueMusic, card, fg) { onOpen(Page.PLAYLISTS) }
                QuickTile("Antrean", Icons.Default.PlaylistPlay, card, fg) { onOpen(Page.QUEUE) }
                QuickTile("Equalizer", Icons.Default.Equalizer, card, fg) { onOpen(Page.EQUALIZER) }
            }
        }
    }
}

@Composable
fun SectionTitle(title: String, action: String?, fg: Color, onAction: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = fg, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        if (action != null) Text(action, color = Accent, modifier = Modifier.clickable { onAction() })
    }
}

@Composable
fun TrackRow(track: Track, fg: Color, muted: Color, card: Color, onPlay: () -> Unit, onAdd: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 5.dp)
        .background(card, RoundedCornerShape(16.dp)).clickable { onPlay() }.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).background(Soft, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.MusicNote, null, tint = Accent)
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(track.title, color = fg, fontWeight = FontWeight.SemiBold)
            Text(track.artist, color = muted, fontSize = 12.sp)
        }
        IconButton(onClick = onAdd) { Icon(Icons.Default.Add, null, tint = muted) }
        IconButton(onClick = onPlay) { Icon(Icons.Default.PlayArrow, null, tint = Accent) }
    }
}

@Composable
fun MiniPlayer(track: Track, playing: Boolean, fg: Color, card: Color, onToggle: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp)
        .background(card.copy(alpha = .96f), RoundedCornerShape(18.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Album, null, tint = Accent, modifier = Modifier.size(34.dp))
        Column(Modifier.weight(1f).padding(start = 10.dp)) {
            Text(track.title, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(track.artist, color = Muted, fontSize = 11.sp)
        }
        IconButton(onClick = onToggle) { Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Accent) }
        Icon(Icons.Default.SkipNext, null, tint = fg)
    }
}

@Composable
fun SearchScreen(query: String, setQuery: (String) -> Unit, tracks: List<Track>, fg: Color, muted: Color, card: Color, play: (Track) -> Unit) {
    Column {
        Header("Cari musik", "Cari judul atau artis", fg, muted)
        OutlinedTextField(query, setQuery, Modifier.fillMaxWidth().padding(horizontal = 18.dp),
            placeholder = { Text("Judul lagu atau nama artis…") }, leadingIcon = { Icon(Icons.Default.Search, null) },
            shape = RoundedCornerShape(18.dp), singleLine = true)
        LazyColumn { items(tracks.filter { query.isBlank() || it.title.contains(query, true) || it.artist.contains(query, true) }) {
            TrackRow(it, fg, muted, card, { play(it) }, { play(it) })
        } }
    }
}

@Composable
fun LibraryScreen(playlist: List<Track>, fg: Color, muted: Color, card: Color, playlists: () -> Unit, downloads: () -> Unit, queue: () -> Unit) {
    Column {
        Header("Koleksi kamu", "Semua yang kamu simpan di satu tempat", fg, muted)
        MenuRow("Playlist saya", "Lagu yang kamu tambahkan", Icons.Default.QueueMusic, fg, muted, card, playlists)
        MenuRow("Antrean lagu", "Atur lagu berikutnya", Icons.Default.PlaylistPlay, fg, muted, card, queue)
        MenuRow("Download", "Musik offline", Icons.Default.Download, fg, muted, card, downloads)
        SectionTitle("Lagu tersimpan (${playlist.size})", null, fg) {}
        if (playlist.isEmpty()) EmptyState("Belum ada lagu tersimpan", "Tambahkan lagu dari Beranda atau Cari.", fg, muted)
        else LazyColumn { items(playlist) { TrackRow(it, fg, muted, card, {}, {}) } }
    }
}

@Composable
fun AccountScreen(signed: Boolean, name: String, email: String, fg: Color, muted: Color, card: Color,
                  account: () -> Unit, settings: () -> Unit, notif: () -> Unit, admin: () -> Unit, about: () -> Unit) {
    Column {
        Header("Akun", "Profil dan preferensi aplikasi", fg, muted)
        Row(Modifier.fillMaxWidth().padding(18.dp).background(card, RoundedCornerShape(22.dp)).clickable { account() }.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(58.dp).background(Accent, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, null, tint = Ink, modifier = Modifier.size(30.dp))
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(if (signed) name else "Masuk / Buat akun", color = fg, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(if (signed) email else "Sinkronkan profil kamu", color = muted, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = muted)
        }
        MenuRow("Pengaturan", "Tema, notifikasi, dan preferensi", Icons.Default.Settings, fg, muted, card, settings)
        MenuRow("Notifikasi", "Pengumuman aplikasi", Icons.Default.Notifications, fg, muted, card, notif)
        MenuRow("Admin", "Panel pengumuman demo", Icons.Default.AdminPanelSettings, fg, muted, card, admin)
        MenuRow("Tentang Spofy", "Versi dan informasi aplikasi", Icons.Default.Info, fg, muted, card, about)
    }
}

@Composable
fun MenuRow(title: String, desc: String, icon: ImageVector, fg: Color, muted: Color, card: Color, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 5.dp).background(card, RoundedCornerShape(16.dp))
        .clickable { click() }.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Accent, modifier = Modifier.size(25.dp))
        Column(Modifier.weight(1f).padding(start = 13.dp)) {
            Text(title, color = fg, fontWeight = FontWeight.SemiBold)
            Text(desc, color = muted, fontSize = 12.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = muted)
    }
}

@Composable
fun RowScope.QuickTile(title: String, icon: ImageVector, card: Color, fg: Color, click: () -> Unit) {
    Column(Modifier.weight(1f).background(card, RoundedCornerShape(16.dp)).clickable { click() }.padding(15.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Accent, modifier = Modifier.size(26.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, color = fg, fontSize = 12.sp)
    }
}

@Composable
fun ProfileScreen(name: String, email: String, fg: Color, muted: Color, card: Color, edit: () -> Unit, back: () -> Unit) {
    Column {
        Header("Profil", "Informasi akun", fg, muted, back)
        Box(Modifier.fillMaxWidth().padding(top = 20.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(90.dp).background(Accent, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, null, tint = Ink, modifier = Modifier.size(48.dp))
            }
        }
        Text(name, color = fg, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 14.dp))
        Text(email, color = muted, modifier = Modifier.align(Alignment.CenterHorizontally))
        MenuRow("Edit profil", "Ubah nama dan email tampilan", Icons.Default.Edit, fg, muted, card, edit)
        Text("Akun lokal demo — belum terhubung ke Firebase/Google.", color = muted, fontSize = 12.sp, modifier = Modifier.padding(20.dp))
    }
}

@Composable
fun LoginScreen(fg: Color, muted: Color, card: Color, submit: (String, String) -> Unit, back: () -> Unit) {
    var name by remember { mutableStateOf("") }; var mail by remember { mutableStateOf("") }
    Column {
        Header("Masuk akun", "Isi profil demo untuk mencoba fitur akun", fg, muted, back)
        Column(Modifier.padding(20.dp).background(card, RoundedCornerShape(22.dp)).padding(18.dp)) {
            OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Nama") }, singleLine = true)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(mail, { mail = it }, Modifier.fillMaxWidth(), label = { Text("Email") }, singleLine = true)
            Spacer(Modifier.height(16.dp))
            Button(onClick = { submit(name, mail.ifBlank { "user@spofy.local" }) }, Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)) { Text("Lanjut", fontWeight = FontWeight.Bold) }
            Text("Ini login demo lokal, bukan autentikasi sungguhan.", color = muted, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
        }
    }
}

@Composable
fun EditProfileScreen(name: String, email: String, fg: Color, muted: Color, card: Color, save: (String, String) -> Unit, back: () -> Unit) {
    var n by remember { mutableStateOf(name) }; var e by remember { mutableStateOf(email) }
    Column {
        Header("Edit profil", "Perbarui informasi tampilan", fg, muted, back)
        Column(Modifier.padding(20.dp).background(card, RoundedCornerShape(22.dp)).padding(18.dp)) {
            OutlinedTextField(n, { n = it }, Modifier.fillMaxWidth(), label = { Text("Nama") }, singleLine = true)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(e, { e = it }, Modifier.fillMaxWidth(), label = { Text("Email") }, singleLine = true)
            Spacer(Modifier.height(16.dp))
            Button(onClick = { save(n, e) }, Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)) { Text("Simpan perubahan") }
        }
    }
}

@Composable
fun SettingsScreen(dark: Boolean, setDark: (Boolean) -> Unit, notif: Boolean, setNotif: (Boolean) -> Unit, fg: Color, muted: Color, card: Color, back: () -> Unit) {
    Column {
        Header("Pengaturan", "Atur pengalaman Spofy", fg, muted, back)
        Row(Modifier.fillMaxWidth().padding(18.dp).background(card, RoundedCornerShape(16.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("Mode gelap", color = fg, fontWeight = FontWeight.SemiBold); Text("Tampilan nyaman untuk malam", color = muted, fontSize = 12.sp) }
            Switch(dark, setDark)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp).background(card, RoundedCornerShape(16.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("Notifikasi", color = fg, fontWeight = FontWeight.SemiBold); Text("Aktifkan pengumuman aplikasi", color = muted, fontSize = 12.sp) }
            Switch(notif, setNotif)
        }
    }
}

@Composable
fun NotificationsScreen(items: List<String>, fg: Color, muted: Color, card: Color, back: () -> Unit) {
    Column {
        Header("Notifikasi", "Pemberitahuan Spofy", fg, muted, back)
        if (items.isEmpty()) EmptyState("Belum ada notifikasi", "Pengumuman baru akan tampil di sini.", fg, muted)
        else LazyColumn { items(items) { msg -> MenuRow(msg, "Pengumuman aplikasi", Icons.Default.Campaign, fg, muted, card) {} } }
    }
}

@Composable
fun AdminScreen(items: List<String>, fg: Color, muted: Color, card: Color, update: (List<String>) -> Unit, back: () -> Unit) {
    var message by remember { mutableStateOf("") }
    Column {
        Header("Admin", "Panel pengumuman lokal (demo)", fg, muted, back)
        Column(Modifier.padding(18.dp).background(card, RoundedCornerShape(20.dp)).padding(16.dp)) {
            OutlinedTextField(message, { message = it }, Modifier.fillMaxWidth(), label = { Text("Tulis pengumuman") })
            Spacer(Modifier.height(12.dp))
            Button(onClick = { if (message.isNotBlank()) { update(listOf(message) + items); message = "" } },
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)) { Text("Terbitkan pengumuman") }
        }
        Text("Catatan: panel ini hanya demo di perangkat. Broadcast ke semua pengguna butuh server/admin auth + push notification.", color = muted, fontSize = 12.sp, modifier = Modifier.padding(18.dp))
    }
}

@Composable
fun PlaylistScreen(saved: List<Track>, tracks: List<Track>, fg: Color, muted: Color, card: Color, add: (Track) -> Unit, back: () -> Unit) {
    Column {
        Header("Playlist", "Pilih lagu untuk disimpan", fg, muted, back)
        LazyColumn { items(tracks) { TrackRow(it, fg, muted, card, {}, { add(it) }) } }
    }
}

@Composable
fun QueueScreen(queue: List<Track>, fg: Color, muted: Color, card: Color, update: (List<Track>) -> Unit, back: () -> Unit) {
    Column {
        Header("Antrean lagu", "Lagu berikutnya", fg, muted, back)
        if (queue.isEmpty()) EmptyState("Antrean kosong", "Tambahkan lagu untuk mulai menyusun antrean.", fg, muted)
        else LazyColumn { items(queue) { TrackRow(it, fg, muted, card, {}, { update(queue - it) }) } }
    }
}

@Composable
fun SimpleScreen(title: String, desc: String, icon: ImageVector, fg: Color, muted: Color, back: () -> Unit) {
    Column {
        Header(title, null, fg, muted, back)
        EmptyState(title, desc, fg, muted, icon)
    }
}

@Composable
fun EmptyState(title: String, desc: String, fg: Color, muted: Color, icon: ImageVector = Icons.Default.MusicNote) {
    Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Accent, modifier = Modifier.size(50.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, color = fg, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(desc, color = muted, fontSize = 13.sp)
    }
}
