package com.soundify.ultra

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.abs

private enum class Tab(val label: String, val icon: ImageVector) {
    HOME("Beranda", Icons.Rounded.Home),
    SEARCH("Cari", Icons.Rounded.Search),
    INDO("Indo", Icons.Rounded.SmartDisplay),
    LIBRARY("Koleksi", Icons.Rounded.LibraryMusic),
    PROFILE("Profil", Icons.Rounded.Person)
}

@Composable
fun SpofyApp(viewModel: AppViewModel) {
    var tab by rememberSaveable { mutableStateOf(Tab.HOME) }
    var collection by rememberSaveable { mutableStateOf<String?>(null) }
    var playerOpen by rememberSaveable { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.refreshDevice()
        else viewModel.message = "Izin audio ditolak. Aktifkan lewat Pengaturan HP, Aplikasi, Spofy, Izin."
    }
    val rubber = rememberRubber()
    var videoId by rememberSaveable { mutableStateOf<String?>(null) }
    val playVideo: (Video) -> Unit = {
        viewModel.pause()
        videoId = it.id
    }
    val allowMusic: () -> Unit = { permission.launch(DeviceMusic.permission) }

    Box(Modifier.fillMaxSize()) {
        WaveBackground()
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = Label,
            bottomBar = {
                Column(Modifier.navigationBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp)) {
                    MiniPlayer(viewModel, onOpen = { playerOpen = true })
                    Row(Modifier.fillMaxWidth().glass(RoundedCornerShape(30.dp)).padding(vertical = 8.dp)) {
                        Tab.entries.forEach { item ->
                            val color = if (tab == item) Blue else Soft
                            Column(
                                Modifier.weight(1f).gummy {
                                    collection = null
                                    tab = item
                                },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(item.icon, null, tint = color)
                                Text(item.label, color = color, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        ) { padding ->
            Box(
                Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).clipToBounds()
                    .nestedScroll(rubber).graphicsLayer { translationY = rubber.offset }
            ) {
                when (tab) {
                    Tab.HOME -> HomeScreen(
                        viewModel,
                        onSearch = { tab = Tab.SEARCH },
                        onSettings = { tab = Tab.PROFILE },
                        onRecent = {
                            collection = "recent"
                            tab = Tab.LIBRARY
                        },
                        onTrending = {
                            collection = "trending"
                            tab = Tab.LIBRARY
                        },
                        onAllowMusic = allowMusic,
                        onIndo = { tab = Tab.INDO }
                    )
                    Tab.SEARCH -> SearchScreen(viewModel)
                    Tab.INDO -> IndoScreen(viewModel, playVideo)
                    Tab.LIBRARY -> LibraryScreen(viewModel, collection, { collection = it }, allowMusic)
                    Tab.PROFILE -> ProfileScreen(viewModel)
                }
            }
        }

        AnimatedVisibility(
            visible = playerOpen && viewModel.current != null,
            enter = slideInVertically { it },
            exit = slideOutVertically { it }
        ) {
            PlayerScreen(viewModel, onClose = { playerOpen = false })
        }

        val video = viewModel.videos.firstOrNull { it.id == videoId }
        if (video != null) VideoScreen(video, viewModel.videos, onSelect = playVideo, onClose = { videoId = null })
    }

    viewModel.message?.let { text ->
        AlertDialog(
            onDismissRequest = { viewModel.message = null },
            title = { Text("Spofy") },
            text = { Text(text) },
            confirmButton = { TextButton(onClick = { viewModel.message = null }) { Text("OK") } }
        )
    }
}

@Composable
private fun MiniPlayer(viewModel: AppViewModel, onOpen: () -> Unit) {
    val track = viewModel.current ?: return
    var drag by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    val shift by animateFloatAsState(
        if (dragging) drag else 0f, spring(dampingRatio = 0.35f, stiffness = 380f), label = "miniPlayer"
    )
    Column(
        Modifier.fillMaxWidth()
            .pointerInput(Unit) {
                // Geser kiri untuk lagu berikutnya, kanan untuk sebelumnya.
                detectHorizontalDragGestures(
                    onDragStart = {
                        drag = 0f
                        dragging = true
                    },
                    onDragEnd = {
                        if (drag < -60.dp.toPx()) viewModel.next()
                        else if (drag > 60.dp.toPx()) viewModel.previous()
                        dragging = false
                    },
                    onDragCancel = { dragging = false }
                ) { change, amount ->
                    change.consume()
                    drag += amount
                }
            }
            .graphicsLayer {
                translationX = shift * 0.45f
                val stretch = (abs(shift) / 2000f).coerceAtMost(0.06f)
                scaleX = 1f + stretch
                scaleY = 1f - stretch
            }
            .gummy(onClick = onOpen)
            .glass(RoundedCornerShape(26.dp))
    ) {
        Row(Modifier.padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Artwork(track.id, 50.dp, url = track.artwork)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(track.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(track.artist, style = MaterialTheme.typography.bodySmall, color = Soft, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = viewModel::toggle) {
                Icon(if (viewModel.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, "Putar atau jeda")
            }
            IconButton(onClick = viewModel::next) { Icon(Icons.Rounded.SkipNext, "Berikutnya") }
        }
        val progress = if (viewModel.duration > 0) viewModel.position.toFloat() / viewModel.duration else 0f
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(3.dp),
            color = Blue,
            trackColor = Color.Transparent
        )
    }
    Spacer(Modifier.height(10.dp))
}
