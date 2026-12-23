package com.soundify.ultra

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Calendar

private val screenPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 24.dp)

private fun greeting(): String = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 4..10 -> "Selamat pagi"
    in 11..14 -> "Selamat siang"
    in 15..17 -> "Selamat sore"
    else -> "Selamat malam"
}

@Composable
fun HomeScreen(viewModel: AppViewModel) {
    val catalog = viewModel.cloudTracks + viewModel.demoTracks
    val recent = viewModel.tracksFor(viewModel.recent).take(6)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = screenPadding) {
        item {
            Text("SPOFY", style = MaterialTheme.typography.titleMedium, color = Pink)
            Text(greeting(), style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(16.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(AccentBrush).padding(22.dp)
            ) {
                Text("MIX HARI INI", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                Text("Biarkan musik\nyang bercerita.", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.shuffleAll(viewModel.allTracks) },
                    enabled = viewModel.allTracks.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Ink)
                ) {
                    Icon(Icons.Rounded.Shuffle, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Putar acak")
                }
            }
        }
        if (viewModel.news.isNotEmpty()) {
            item { SectionTitle("Pengumuman") }
            items(viewModel.news, key = { "news_" + it.id }) { news ->
                Column(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(RoundedCornerShape(18.dp))
                        .background(Panel).padding(16.dp)
                ) {
                    Text(news.title, style = MaterialTheme.typography.titleMedium)
                    Text(news.body, color = Soft)
                }
            }
        }
        item { SectionTitle("Jelajahi") }
        if (catalog.isEmpty()) {
            item { EmptyState("Menyiapkan musik", "Lagu demo sedang dibuat di perangkat Anda.") }
        } else {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(catalog, key = { it.id }) { track ->
                        Column(Modifier.width(140.dp).clickable { viewModel.play(track, catalog) }) {
                            Artwork(track.id, 140.dp, corner = 22.dp)
                            Spacer(Modifier.height(8.dp))
                            Text(track.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, style = MaterialTheme.typography.bodySmall, color = Soft, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
        if (recent.isNotEmpty()) {
            item { SectionTitle("Baru diputar") }
            items(recent, key = { "recent_" + it.id }) { TrackRow(it, viewModel, recent) }
        }
    }
}

@Composable
fun SearchScreen(viewModel: AppViewModel) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf<Source?>(null) }
    val results = viewModel.allTracks.filter {
        (filter == null || it.source == filter) &&
            (it.title.contains(query.trim(), true) || it.artist.contains(query.trim(), true))
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = screenPadding) {
        item {
            Text("Cari", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Judul lagu atau artis") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                trailingIcon = {
                    if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Rounded.Close, "Hapus") }
                },
                shape = RoundedCornerShape(18.dp),
                singleLine = true
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                items(listOf(null to "Semua", Source.DEMO to "Demo", Source.DEVICE to "Di HP", Source.CLOUD to "Online")) { (source, label) ->
                    FilterChip(selected = filter == source, onClick = { filter = source }, label = { Text(label) })
                }
            }
        }
        if (results.isEmpty()) item { EmptyState("Tidak ada hasil", "Coba kata kunci atau filter lain.") }
        items(results, key = { it.id }) { TrackRow(it, viewModel, results) }
    }
}

@Composable
fun LibraryScreen(viewModel: AppViewModel) {
    var opened by rememberSaveable { mutableStateOf<String?>(null) }
    var creating by remember { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.refreshDevice()
        else viewModel.message = "Izin audio ditolak. Anda bisa mengaktifkannya di Pengaturan HP."
    }

    BackHandler(enabled = opened != null) { opened = null }

    val selected = opened
    if (selected != null) {
        val playlist = viewModel.playlists.firstOrNull { it.id == selected }
        val title = when (selected) {
            "liked" -> "Lagu disukai"
            "device" -> "Musik di HP"
            else -> playlist?.name ?: "Playlist"
        }
        val tracks = when (selected) {
            "liked" -> viewModel.tracksFor(viewModel.likes)
            "device" -> viewModel.deviceTracks
            else -> viewModel.tracksFor(playlist?.trackIds.orEmpty())
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = screenPadding) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { opened = null }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
                    Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                    if (playlist != null) IconButton(onClick = { viewModel.deletePlaylist(playlist.id); opened = null }) {
                        Icon(Icons.Rounded.Delete, "Hapus playlist", tint = Soft)
                    }
                }
                if (tracks.isNotEmpty()) {
                    Button(onClick = { viewModel.play(tracks.first(), tracks) }, modifier = Modifier.padding(vertical = 8.dp)) {
                        Icon(Icons.Rounded.PlayArrow, null)
                        Text("Putar semua")
                    }
                }
            }
            if (tracks.isEmpty()) item {
                EmptyState(
                    "Masih kosong",
                    if (selected == "device") "Belum ada file musik yang ditemukan."
                    else "Tambahkan lagu dari tombol di layar pemutar."
                )
            }
            items(tracks, key = { it.id }) { TrackRow(it, viewModel, tracks) }
        }
    } else {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = screenPadding) {
            item {
                Text("Koleksi", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(14.dp))
                LibraryCard("Lagu disukai", "${viewModel.tracksFor(viewModel.likes).size} lagu", "liked", true) { opened = "liked" }
                LibraryCard(
                    "Musik di HP",
                    if (viewModel.deviceAllowed) "${viewModel.deviceTracks.size} lagu" else "Ketuk untuk mengizinkan akses",
                    "device", false
                ) {
                    if (viewModel.deviceAllowed) {
                        viewModel.refreshDevice()
                        opened = "device"
                    } else {
                        permission.launch(DeviceMusic.permission)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle("Playlist saya", Modifier.weight(1f))
                    TextButton(onClick = { creating = true }) {
                        Icon(Icons.Rounded.Add, null)
                        Text("Buat")
                    }
                }
            }
            if (viewModel.playlists.isEmpty()) item { EmptyState("Belum ada playlist", "Buat playlist pertama Anda.") }
            items(viewModel.playlists, key = { it.id }) { playlist ->
                LibraryCard(playlist.name, "${viewModel.tracksFor(playlist.trackIds).size} lagu", playlist.id, false) {
                    opened = playlist.id
                }
            }
        }
    }

    if (creating) NameDialog(onDismiss = { creating = false }) {
        viewModel.createPlaylist(it)
        creating = false
    }
}

@Composable
private fun LibraryCard(title: String, subtitle: String, seed: String, heart: Boolean, onClick: () -> Unit) {
    val (light, dark) = artPair(seed)
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(20.dp))
            .background(Panel).clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(56.dp).clip(if (heart) CircleShape else RoundedCornerShape(16.dp))
                .background(if (heart) AccentBrush else Brush.linearGradient(listOf(light, dark))),
            contentAlignment = Alignment.Center
        ) {
            Icon(if (heart) Icons.Rounded.Favorite else Icons.AutoMirrored.Rounded.QueueMusic, null, tint = Color.White)
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Soft)
        }
    }
}

@Composable
fun NameDialog(onDismiss: () -> Unit, onCreate: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Playlist baru") },
        text = { OutlinedTextField(name, { name = it.take(40) }, label = { Text("Nama playlist") }, singleLine = true) },
        confirmButton = { TextButton(onClick = { onCreate(name) }, enabled = name.isNotBlank()) { Text("Buat") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
