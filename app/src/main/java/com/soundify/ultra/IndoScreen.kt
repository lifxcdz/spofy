package com.soundify.ultra

import android.annotation.SuppressLint
import android.content.Intent
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import coil.compose.AsyncImage

@Composable
fun IndoScreen(viewModel: AppViewModel, onPlay: (Video, List<Video>) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var key by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        if (viewModel.videos.isEmpty()) viewModel.loadVideos(query)
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = screenPadding) {
        item {
            Text("Lagu Indonesia", style = MaterialTheme.typography.headlineLarge)
            Text("Didukung YouTube", color = Soft)
            Spacer(Modifier.height(14.dp))
        }
        if (viewModel.youTubeKey.isBlank()) {
            item {
                Column(Modifier.fillMaxWidth().glass(RoundedCornerShape(24.dp)).padding(18.dp)) {
                    Text("Sekali saja: masukkan API key", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Buat gratis di console.cloud.google.com: aktifkan YouTube Data API v3, lalu buat API key.",
                        color = Soft
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        key, { key = it }, label = { Text("API key") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { viewModel.saveYouTubeKey(key) }, enabled = key.trim().length > 20) { Text("Simpan") }
                }
            }
        } else {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Cari lagu atau artis Indonesia") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { viewModel.loadVideos(query) }),
                    shape = RoundedCornerShape(18.dp),
                    singleLine = true
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                    items(YouTube.categories) { (label, search) ->
                        FilterChip(
                            selected = query == search,
                            onClick = {
                                query = search
                                viewModel.loadVideos(search)
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }
            val error = viewModel.videoError
            if (viewModel.videosLoading) {
                item { EmptyState("Memuat", "Mengambil daftar dari YouTube...") }
            } else if (error != null) {
                item {
                    EmptyState("Gagal dimuat", error) {
                        Button(onClick = { viewModel.loadVideos(query) }) { Text("Coba lagi") }
                    }
                }
            } else if (viewModel.videos.isEmpty()) {
                item { EmptyState("Tidak ada hasil", "Coba kata kunci lain.") }
            }
            items(viewModel.videos, key = { it.id }) { video -> VideoRow(video) { onPlay(video, viewModel.videos) } }
        }
    }
}

@Composable
private fun VideoRow(video: Video, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 10.dp).gummy(onClick = onClick)
            .glass(RoundedCornerShape(20.dp)).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            video.thumbnail, null,
            Modifier.size(width = 112.dp, height = 63.dp).clip(RoundedCornerShape(12.dp)).background(Hairline),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(video.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(video.channel, style = MaterialTheme.typography.bodySmall, color = Soft, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Video harus tetap terlihat dan berhenti saat aplikasi ditinggalkan, sesuai ketentuan YouTube. */
@Composable
fun VideoScreen(video: Video, others: List<Video>, onSelect: (Video) -> Unit, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    Column(
        Modifier.fillMaxSize().background(Background)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
            .statusBarsPadding().navigationBarsPadding()
    ) {
        IconButton(onClick = onClose) { Icon(Icons.Rounded.KeyboardArrowDown, "Tutup", Modifier.size(32.dp)) }
        YouTubePlayer(video.id, Modifier.fillMaxWidth().aspectRatio(16f / 9f))
        Column(Modifier.padding(18.dp)) {
            Text(video.title, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(video.channel, color = Soft)
        }
        LazyColumn(Modifier.weight(1f).padding(horizontal = 18.dp)) {
            items(others.filter { it.id != video.id }, key = { it.id }) { item -> VideoRow(item) { onSelect(item) } }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubePlayer(id: String, modifier: Modifier) {
    val owner = LocalLifecycleOwner.current
    var webView by remember { mutableStateOf<WebView?>(null) }

    DisposableEffect(owner, webView) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) webView?.onPause()
            if (event == Lifecycle.Event.ON_RESUME) webView?.onResume()
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    AndroidView(
        modifier = modifier.background(Color.Black),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        // Tautan di dalam pemutar dibuka di aplikasi YouTube atau browser.
                        if (!request.isForMainFrame) return false
                        runCatching { view.context.startActivity(Intent(Intent.ACTION_VIEW, request.url)) }
                        return true
                    }
                }
                webView = this
            }
        },
        update = { view ->
            if (view.tag != id) {
                view.tag = id
                // Alamat dasar ini menjadi Referer yang diminta YouTube. Tanpanya muncul error 153.
                val origin = "https://${view.context.packageName}"
                val page = """
                    <!DOCTYPE html><html><head>
                    <meta name="viewport" content="width=device-width,initial-scale=1">
                    <style>html,body{margin:0;height:100%;background:#000}iframe{border:0;width:100%;height:100%}</style>
                    </head><body>
                    <iframe src="https://www.youtube.com/embed/$id?autoplay=1&playsinline=1&rel=0&fs=0"
                        referrerpolicy="strict-origin-when-cross-origin" allow="autoplay; encrypted-media"></iframe>
                    </body></html>
                """.trimIndent()
                view.loadDataWithBaseURL(origin, page, "text/html", "UTF-8", null)
            }
        },
        onRelease = { view ->
            webView = null
            view.destroy()
        }
    )
}
