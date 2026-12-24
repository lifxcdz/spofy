package com.soundify.ultra

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.itemsIndexed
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

val screenPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 24.dp)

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
                items(listOf(null to "Semua", Source.AUDIUS to "Trending", Source.DEVICE to "Di HP", Source.CLOUD to "Online")) { (source, label) ->
                    FilterChip(selected = filter == source, onClick = { filter = source }, label = { Text(label) })
                }
            }
        }
        if (results.isEmpty()) item { EmptyState("Tidak ada hasil", "Coba kata kunci atau filter lain.") }
        itemsIndexed(results, key = { _, track -> track.id }) { index, track ->
            TrackRow(track, viewModel, results, index == 0, index == results.lastIndex)
        }
    }
}

@Composable
fun LibraryScreen(viewModel: AppViewModel, opened: String?, onOpen: (String?) -> Unit, onAllowMusic: () -> Unit) {
    var creating by remember { mutableStateOf(false) }
    BackHandler(enabled = opened != null) { onOpen(null) }

    val selected = opened
    if (selected != null) {
        val playlist = viewModel.playlists.firstOrNull { it.id == selected }
        val title = when (selected) {
            "liked" -> "Lagu disukai"
            "device" -> "Musik di HP"
            "recent" -> "Baru diputar"
            "trending" -> "Sedang trending"
            else -> playlist?.name ?: "Playlist"
        }
        val tracks = when (selected) {
            "liked" -> viewModel.tracksFor(viewModel.likes)
            "device" -> viewModel.deviceTracks
            "recent" -> viewModel.tracksFor(viewModel.recent)
            "trending" -> viewModel.trending
            else -> viewModel.tracksFor(playlist?.trackIds.orEmpty())
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = screenPadding) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onOpen(null) }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
                    Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                    if (playlist != null) IconButton(onClick = { viewModel.deletePlaylist(playlist.id); onOpen(null) }) {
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
            itemsIndexed(tracks, key = { _, track -> track.id }) { index, track ->
                TrackRow(track, viewModel, tracks, index == 0, index == tracks.lastIndex)
            }
        }
    } else {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = screenPadding) {
            item {
                Text("Koleksi", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(14.dp))
                LibraryCard("Lagu disukai", "${viewModel.tracksFor(viewModel.likes).size} lagu", "liked", true) { onOpen("liked") }
                LibraryCard(
                    "Musik di HP",
                    if (viewModel.deviceAllowed) "${viewModel.deviceTracks.size} lagu" else "Ketuk untuk mengizinkan akses",
                    "device", false
                ) {
                    if (viewModel.deviceAllowed) {
                        viewModel.refreshDevice()
                        onOpen("device")
                    } else {
                        onAllowMusic()
                    }
                }
                Row(verticalAlignment = Alignment.Bottom) {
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
                    onOpen(playlist.id)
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
            .background(Glass).clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(56.dp).clip(if (heart) CircleShape else RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(light, dark))),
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
