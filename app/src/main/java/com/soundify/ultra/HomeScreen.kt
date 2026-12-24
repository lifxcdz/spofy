package com.soundify.ultra

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import java.util.Calendar
import kotlin.math.abs

private fun greeting(): String = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 4..10 -> "Selamat pagi"
    in 11..14 -> "Selamat siang"
    in 15..17 -> "Selamat sore"
    else -> "Selamat malam"
}

private class Mix(val tag: String, val headline: String, val tracks: List<Track>)

@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    onSearch: () -> Unit,
    onSettings: () -> Unit,
    onRecent: () -> Unit,
    onIndo: () -> Unit,
    onVideo: (Video, List<Video>) -> Unit
) {
    val shelves = listOf(
        "Trending Audius" to viewModel.trending,
        "Lagu Indonesia di Audius" to viewModel.indonesia,
        "Netlabel Internet Archive" to viewModel.archive,
        "Katalog Spofy" to viewModel.cloudTracks
    ).filter { it.second.isNotEmpty() }
    val indo = viewModel.homeVideos
    val recent = viewModel.tracksFor(viewModel.recent).take(4)
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = screenPadding
    ) {
        item {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text("SPOFY", style = MaterialTheme.typography.headlineSmall)
                    Text(greeting(), style = MaterialTheme.typography.headlineLarge)
                    Text("Nikmati musik favoritmu hari ini", color = Soft)
                }
                GlassButton(Icons.Rounded.Search, "Cari", onSearch)
                Spacer(Modifier.width(10.dp))
                GlassButton(Icons.Rounded.Settings, "Pengaturan", onSettings)
            }
            Spacer(Modifier.height(22.dp))
            HeroPager(viewModel, onVideo)
        }
        if (viewModel.news.isNotEmpty()) {
            item { SectionTitle("Pengumuman") }
            items(viewModel.news, key = { "news_" + it.id }) { news ->
                Column(Modifier.padding(bottom = 8.dp).fillMaxWidth().glass(RoundedCornerShape(20.dp)).padding(16.dp)) {
                    Text(news.title, style = MaterialTheme.typography.titleMedium)
                    Text(news.body, color = Soft)
                }
            }
        }
        item { SectionTitle("Lagu Indonesia", accent = true, onSeeAll = onIndo) }
        item {
            when {
                indo.isNotEmpty() -> LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(indo, key = { it.id }) { video ->
                        Column(Modifier.width(200.dp).gummy { onVideo(video, indo) }.glass(RoundedCornerShape(22.dp))) {
                            AsyncImage(
                                video.thumbnail, null, Modifier.fillMaxWidth().height(112.dp),
                                contentScale = ContentScale.Crop
                            )
                            Column(Modifier.padding(12.dp)) {
                                Text(video.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, minLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(video.channel, style = MaterialTheme.typography.bodySmall, color = Soft, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                viewModel.homeFailed -> EmptyState("Lagu gagal dimuat", "Periksa internet atau API key YouTube.") {
                    Button(onClick = viewModel::loadHome) { Text("Coba lagi") }
                }
                else -> EmptyState("Memuat lagu Indonesia", "Mengambil daftar dari YouTube...")
            }
        }
        if (shelves.isEmpty()) item {
            SectionTitle("Musik")
            EmptyState("Memuat lagu", "Periksa internet bila daftar tidak muncul.") {
                Button(onClick = viewModel::loadCatalog) { Text("Muat ulang") }
            }
        }
        shelves.forEach { (title, list) ->
            item { SectionTitle(title, onSeeAll = onSearch) }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(list.take(20), key = { it.id }) { track ->
                        ExploreCard(track) { viewModel.play(track, list) }
                    }
                }
            }
        }
        if (recent.isNotEmpty()) {
            item { SectionTitle("Baru diputar", accent = true, onSeeAll = onRecent) }
            itemsIndexed(recent, key = { _, track -> "recent_" + track.id }) { index, track ->
                TrackRow(track, viewModel, recent, index == 0, index == recent.lastIndex)
            }
        }
    }
}

@Composable
private fun HeroPager(viewModel: AppViewModel, onVideo: (Video, List<Video>) -> Unit) {
    val all = viewModel.allTracks
    val indo = viewModel.homeVideos
    val mixes = listOf(
        Mix("LAGU INDONESIA", "Biarkan musik\nyang bercerita.", all),
        Mix("DISUKAI", "Lagu yang\nkamu cintai.", viewModel.tracksFor(viewModel.likes)),
        Mix("TERAKHIR", "Lanjutkan yang\nkemarin.", viewModel.tracksFor(viewModel.recent)),
        Mix("INDONESIA", "Lagu lokal,\nkapan saja.", viewModel.indonesia)
    )
    val state = rememberPagerState(pageCount = { mixes.size })
    Box {
        HorizontalPager(state = state, pageSpacing = 12.dp) { page ->
            val mix = mixes[page]
            // Halaman pertama memutar lagu Indonesia, halaman lain memutar musik Anda.
            val playable = if (page == 0) indo.isNotEmpty() else mix.tracks.isNotEmpty()
            Box(
                Modifier.fillMaxWidth().height(224.dp).graphicsLayer {
                    // Kartu merenggang kenyal selama digeser.
                    val distance = abs((state.currentPage - page) + state.currentPageOffsetFraction).coerceAtMost(1f)
                    scaleX = 1f - distance * 0.12f
                    scaleY = 1f - distance * 0.06f
                }.clip(RoundedCornerShape(30.dp))
            ) {
                Sky()
                Column(Modifier.padding(24.dp)) {
                    Row(
                        Modifier.clip(CircleShape).background(Color(0x40175CFF)).padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.GraphicEq, null, tint = Blue, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(mix.tag, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(mix.headline, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(16.dp))
                    Row(
                        Modifier.gummy(enabled = playable) {
                            if (page == 0) onVideo(indo.random(), indo) else viewModel.shuffleAll(mix.tracks)
                        }
                            .glass(CircleShape, GlassStrong)
                            .padding(horizontal = 26.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val color = if (playable) Label else Soft
                        Icon(Icons.Rounded.PlayArrow, null, tint = color)
                        Spacer(Modifier.width(14.dp))
                        Text("Putar acak", style = MaterialTheme.typography.titleMedium, color = color)
                        Spacer(Modifier.width(24.dp))
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = Soft)
                    }
                }
            }
        }
        Row(
            Modifier.align(Alignment.BottomEnd).padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(mixes.size) { index ->
                val selected = index == state.currentPage
                Box(
                    Modifier.size(width = if (selected) 20.dp else 9.dp, height = 9.dp).clip(CircleShape)
                        .background(if (selected) Label else GlassStrong)
                )
            }
        }
    }
}

/** Langit dan awan digambar langsung, jadi tidak perlu file gambar. */
@Composable
private fun Sky() {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(
            Brush.linearGradient(
                listOf(Color(0xFFC4E0FF), Color(0xFF94C0FA), Color(0xFF1F5FCB)),
                start = Offset(0f, h), end = Offset(w, 0f)
            )
        )
        fun puff(x: Float, y: Float, r: Float, color: Color = Color.White) {
            val center = Offset(w * x, h * y)
            drawCircle(
                Brush.radialGradient(listOf(color, color.copy(alpha = 0.7f), Color.Transparent), center = center, radius = h * r),
                radius = h * r, center = center
            )
        }
        puff(0.86f, 0.14f, 0.09f)
        puff(0.81f, 0.19f, 0.06f)
        puff(0.77f, 0.37f, 0.08f)
        puff(0.70f, 0.41f, 0.06f)
        puff(0.96f, 0.55f, 0.24f)
        puff(0.87f, 0.66f, 0.24f, Color(0xFFFFF1E6))
        puff(0.76f, 0.74f, 0.20f)
        puff(0.66f, 0.82f, 0.18f, Color(0xFFFFF1E6))
        puff(0.55f, 0.90f, 0.17f)
        puff(0.93f, 0.82f, 0.28f)
        puff(0.43f, 0.98f, 0.16f)
        val hills = Path().apply {
            moveTo(w * 0.35f, h)
            cubicTo(w * 0.55f, h * 0.90f, w * 0.65f, h * 0.98f, w * 0.78f, h * 0.89f)
            cubicTo(w * 0.86f, h * 0.84f, w * 0.92f, h * 0.93f, w, h * 0.88f)
            lineTo(w, h)
            close()
        }
        drawPath(hills, Color(0xAA3F6FB5))
    }
}

@Composable
private fun ExploreCard(track: Track, onClick: () -> Unit) {
    val (light, dark) = artPair(track.id)
    Box(
        Modifier.size(width = 148.dp, height = 172.dp).gummy(onClick = onClick).clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(light, dark)))
    ) {
        val artwork = track.artwork
        if (artwork != null) AsyncImage(artwork, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val wave = Path().apply {
                moveTo(0f, h * 0.70f)
                cubicTo(w * 0.25f, h * 0.48f, w * 0.55f, h * 0.76f, w, h * 0.28f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(wave, Color(0x40FFFFFF))
        }
        if (artwork == null) Icon(
            Icons.Rounded.MusicNote, null, tint = Color.White,
            modifier = Modifier.align(Alignment.Center).padding(bottom = 30.dp).size(70.dp)
        )
        Row(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().background(Color(0xCCFFFFFF)).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(track.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(track.artist, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(6.dp))
            Box(Modifier.size(30.dp).glass(CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null)
            }
        }
    }
}
