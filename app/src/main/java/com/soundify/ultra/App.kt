package com.soundify.ultra

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private enum class Tab(val label: String, val icon: ImageVector) {
    HOME("Beranda", Icons.Rounded.Home),
    SEARCH("Cari", Icons.Rounded.Search),
    LIBRARY("Koleksi", Icons.Rounded.LibraryMusic),
    PROFILE("Profil", Icons.Rounded.Person)
}

@Composable
fun SpofyApp(viewModel: AppViewModel) {
    var tab by rememberSaveable { mutableStateOf(Tab.HOME) }
    var playerOpen by rememberSaveable { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(Ink)) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                Column {
                    MiniPlayer(viewModel, onOpen = { playerOpen = true })
                    NavigationBar(containerColor = Panel) {
                        Tab.entries.forEach { item ->
                            NavigationBarItem(
                                selected = tab == item,
                                onClick = { tab = item },
                                icon = { Icon(item.icon, null) },
                                label = { Text(item.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.White, selectedTextColor = Color.White,
                                    indicatorColor = Violet,
                                    unselectedIconColor = Soft, unselectedTextColor = Soft
                                )
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
                when (tab) {
                    Tab.HOME -> HomeScreen(viewModel)
                    Tab.SEARCH -> SearchScreen(viewModel)
                    Tab.LIBRARY -> LibraryScreen(viewModel)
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
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(18.dp)).background(PanelHigh).clickable(onClick = onOpen)
    ) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Artwork(track.id, 46.dp, corner = 12.dp)
            Spacer(Modifier.width(12.dp))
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
            modifier = Modifier.fillMaxWidth().height(3.dp),
            color = Pink,
            trackColor = Color.Transparent
        )
    }
}
