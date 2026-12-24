package com.soundify.ultra

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

/** Permukaan kaca: putih tembus pandang dengan garis tepi terang. */
fun Modifier.glass(shape: Shape, color: Color = Glass): Modifier =
    this.clip(shape).background(color).border(1.dp, GlassStrong, shape)

/** Latar biru lembut dengan dua pita melengkung. */
@Composable
fun WaveBackground() {
    Canvas(Modifier.fillMaxSize().background(Background)) {
        val w = size.width
        val h = size.height
        drawRect(
            Brush.radialGradient(
                listOf(Color(0xFF8FB2F0), Color.Transparent),
                center = Offset(w * 0.9f, h * 0.05f), radius = w * 0.95f
            )
        )
        drawRect(
            Brush.radialGradient(
                listOf(Color(0xB38FB2F0), Color.Transparent),
                center = Offset(w, h * 0.9f), radius = w
            )
        )
        val top = Path().apply {
            moveTo(w * 0.68f, 0f)
            cubicTo(w * 0.55f, h * 0.14f, w * 0.45f, h * 0.20f, 0f, h * 0.27f)
            lineTo(0f, h * 0.34f)
            cubicTo(w * 0.60f, h * 0.27f, w * 0.75f, h * 0.20f, w, h * 0.10f)
            lineTo(w, 0f)
            close()
        }
        drawPath(top, Brush.linearGradient(listOf(Color(0x66FFFFFF), Color(0x55709CEB))))
        val bottom = Path().apply {
            moveTo(w, h * 0.74f)
            cubicTo(w * 0.55f, h * 0.76f, w * 0.60f, h * 0.90f, 0f, h * 0.93f)
            lineTo(0f, h)
            cubicTo(w * 0.60f, h * 0.98f, w * 0.70f, h * 0.88f, w, h * 0.86f)
            close()
        }
        drawPath(bottom, Color(0x4D5F8FE8))
    }
}

@Composable
fun Artwork(seed: String, size: Dp, modifier: Modifier = Modifier, corner: Dp = 14.dp, url: String? = null) {
    val (light, dark) = artPair(seed)
    Box(
        modifier.size(size).clip(RoundedCornerShape(corner)).background(Brush.linearGradient(listOf(light, dark))),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Rounded.MusicNote, null, tint = Color.White, modifier = Modifier.size(size * 0.46f))
        if (url != null) AsyncImage(url, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
}

@Composable
fun GlassButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(48.dp).glass(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, label, tint = Label) }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, accent: Boolean = false, onSeeAll: (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(top = 24.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (accent) {
            Box(Modifier.size(width = 6.dp, height = 24.dp).clip(CircleShape).background(Blue))
            Spacer(Modifier.width(10.dp))
        }
        Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (onSeeAll != null) Row(Modifier.clickable(onClick = onSeeAll), verticalAlignment = Alignment.CenterVertically) {
            Text("Lihat semua", style = MaterialTheme.typography.titleMedium)
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null)
        }
    }
}

/** Satu baris di dalam daftar berkelompok ala iOS. first dan last menentukan sudut yang membulat. */
@Composable
fun TrackRow(track: Track, viewModel: AppViewModel, queue: List<Track>, first: Boolean, last: Boolean) {
    var menu by remember { mutableStateOf(false) }
    val active = viewModel.current?.id == track.id
    val liked = track.id in viewModel.likes
    val top = if (first) 24.dp else 0.dp
    val bottom = if (last) 24.dp else 0.dp
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(top, top, bottom, bottom)).background(Glass)
            .clickable { viewModel.play(track, queue) }
    ) {
        Row(
            Modifier.padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Artwork(track.id, 56.dp, url = track.artwork)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    track.title, style = MaterialTheme.typography.titleMedium,
                    color = if (active) Blue else Label, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(track.artist, style = MaterialTheme.typography.bodySmall, color = Soft, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (active && viewModel.playing) Icon(Icons.Rounded.GraphicEq, "Sedang diputar", tint = Blue)
            IconButton(onClick = { viewModel.toggleLike(track.id) }) {
                Icon(
                    if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    if (liked) "Hapus dari disukai" else "Sukai",
                    tint = if (liked) Red else Soft
                )
            }
            IconButton(onClick = { menu = true }) { Icon(Icons.Rounded.MoreVert, "Menu lagu", tint = Soft) }
        }
        if (!last) HorizontalDivider(Modifier.padding(start = 88.dp, end = 16.dp), color = Hairline)
    }
    if (menu) TrackSheet(track, viewModel, onDismiss = { menu = false })
}

/** Lembar menu dari bawah: suka dan tambah ke playlist. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackSheet(track: Track, viewModel: AppViewModel, onDismiss: () -> Unit) {
    var creating by remember { mutableStateOf(false) }
    val liked = track.id in viewModel.likes
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Artwork(track.id, 56.dp, url = track.artwork)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(track.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(track.artist, style = MaterialTheme.typography.bodySmall, color = Soft)
                }
            }
            Spacer(Modifier.height(16.dp))
            MenuGroup {
                MenuRow(
                    if (liked) "Hapus dari disukai" else "Sukai lagu",
                    if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder
                ) { viewModel.toggleLike(track.id) }
            }
            Spacer(Modifier.height(14.dp))
            MenuGroup {
                viewModel.playlists.forEach { playlist ->
                    MenuRow(playlist.name, if (track.id in playlist.trackIds) Icons.Rounded.Check else null) {
                        viewModel.togglePlaylistTrack(playlist.id, track.id)
                    }
                    HorizontalDivider(Modifier.padding(start = 16.dp), color = Hairline)
                }
                MenuRow("Playlist baru", Icons.Rounded.Add) { creating = true }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
    if (creating) NameDialog(onDismiss = { creating = false }) {
        viewModel.createPlaylist(it)
        creating = false
    }
}

@Composable
fun MenuGroup(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().glass(RoundedCornerShape(18.dp), GlassStrong)) { content() }
}

@Composable
fun MenuRow(text: String, icon: ImageVector?, color: Color = Label, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, color = color, modifier = Modifier.weight(1f))
        if (icon != null) Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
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

@Composable
fun EmptyState(title: String, body: String, action: (@Composable () -> Unit)? = null) {
    Column(
        Modifier.fillMaxWidth().glass(RoundedCornerShape(24.dp)).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Rounded.MusicNote, null, tint = Blue, modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(body, style = MaterialTheme.typography.bodySmall, color = Soft)
        if (action != null) {
            Spacer(Modifier.height(14.dp))
            action()
        }
    }
}
