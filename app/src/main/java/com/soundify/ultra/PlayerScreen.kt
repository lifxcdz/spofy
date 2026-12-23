package com.soundify.ultra

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.media3.common.Player

@Composable
fun PlayerScreen(viewModel: AppViewModel, onClose: () -> Unit) {
    val track = viewModel.current ?: return
    var picking by remember { mutableStateOf(false) }
    var creating by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf<Float?>(null) }
    val rotation = remember { Animatable(0f) }

    // Didaftarkan di sini agar tombol Kembali menutup pemutar lebih dulu.
    BackHandler(onBack = onClose)

    LaunchedEffect(viewModel.playing) {
        while (viewModel.playing) {
            rotation.animateTo(rotation.value + 360f, tween(16000, easing = LinearEasing))
        }
    }

    Column(
        Modifier.fillMaxSize()
            .background(Ink)
            .background(Brush.verticalGradient(listOf(artPair(track.id).second, Ink)))
            // Menahan sentuhan agar tidak tembus ke layar di belakang.
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
            .statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.Rounded.KeyboardArrowDown, "Tutup", Modifier.size(32.dp)) }
            Text(
                "SEDANG DIPUTAR", style = MaterialTheme.typography.bodySmall, color = Soft,
                modifier = Modifier.weight(1f).padding(start = 8.dp)
            )
            IconButton(onClick = { picking = true }) { Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, "Tambah ke playlist") }
        }

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            val disc = min(maxWidth, maxHeight) * 0.92f
            Box(
                Modifier.size(disc).rotate(rotation.value % 360f).clip(CircleShape).background(Color(0xFF050508)),
                contentAlignment = Alignment.Center
            ) {
                Artwork(track.id, disc * 0.66f, corner = disc * 0.33f)
                Box(Modifier.size(disc * 0.08f).clip(CircleShape).background(Ink))
            }
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(track.title, style = MaterialTheme.typography.headlineSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(track.artist, color = Soft, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            val liked = track.id in viewModel.likes
            IconButton(onClick = { viewModel.toggleLike(track.id) }) {
                Icon(
                    if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, "Sukai",
                    tint = if (liked) Pink else Soft
                )
            }
        }

        val length = viewModel.duration.coerceAtLeast(1L).toFloat()
        val shown = (dragging ?: viewModel.position.toFloat()).coerceIn(0f, length)
        Slider(
            value = shown,
            onValueChange = { dragging = it },
            onValueChangeFinished = {
                dragging?.let { viewModel.seek(it.toLong()) }
                dragging = null
            },
            valueRange = 0f..length,
            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Pink, inactiveTrackColor = PanelHigh)
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatTime(shown.toLong()), style = MaterialTheme.typography.bodySmall, color = Soft)
            Text(formatTime(viewModel.duration), style = MaterialTheme.typography.bodySmall, color = Soft)
        }

        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = viewModel::toggleShuffle) {
                Icon(Icons.Rounded.Shuffle, "Acak", tint = if (viewModel.shuffle) Pink else Soft)
            }
            IconButton(onClick = viewModel::previous) { Icon(Icons.Rounded.SkipPrevious, "Sebelumnya", Modifier.size(38.dp)) }
            Box(
                Modifier.size(76.dp).clip(CircleShape).background(AccentBrush).clickable(onClick = viewModel::toggle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (viewModel.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    "Putar atau jeda", Modifier.size(40.dp), tint = Color.White
                )
            }
            IconButton(onClick = viewModel::next) { Icon(Icons.Rounded.SkipNext, "Berikutnya", Modifier.size(38.dp)) }
            IconButton(onClick = viewModel::cycleRepeat) {
                Icon(
                    if (viewModel.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    "Ulangi",
                    tint = if (viewModel.repeatMode == Player.REPEAT_MODE_OFF) Soft else Pink
                )
            }
        }
    }

    if (picking) AlertDialog(
        onDismissRequest = { picking = false },
        title = { Text("Tambah ke playlist") },
        text = {
            LazyColumn {
                if (viewModel.playlists.isEmpty()) item { Text("Belum ada playlist.", color = Soft) }
                items(viewModel.playlists, key = { it.id }) { playlist ->
                    Row(
                        Modifier.fillMaxWidth().clickable { viewModel.togglePlaylistTrack(playlist.id, track.id) }
                            .padding(vertical = 14.dp)
                    ) {
                        Text(playlist.name, Modifier.weight(1f))
                        if (track.id in playlist.trackIds) Icon(Icons.Rounded.Check, "Sudah ada", tint = Pink)
                    }
                }
                item {
                    TextButton(onClick = { creating = true }) {
                        Icon(Icons.Rounded.Add, null)
                        Text("Playlist baru")
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { picking = false }) { Text("Selesai") } }
    )

    if (creating) NameDialog(onDismiss = { creating = false }) {
        viewModel.createPlaylist(it)
        creating = false
    }
}
