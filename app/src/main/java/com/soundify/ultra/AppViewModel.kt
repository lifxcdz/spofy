package com.soundify.ultra

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val store = LocalStore(application)
    private val cloud = Cloud(application)
    val cloudAvailable: Boolean = cloud.available

    var deviceTracks by mutableStateOf(emptyList<Track>())
        private set
    var deviceAllowed by mutableStateOf(DeviceMusic.allowed(application))
        private set
    var cloudTracks by mutableStateOf(emptyList<Track>())
        private set
    var trending by mutableStateOf(emptyList<Track>())
        private set
    var trendingLoading by mutableStateOf(false)
        private set
    var trendingFailed by mutableStateOf(false)
        private set
    private var saved by mutableStateOf(store.saved())
    var youTubeKey by mutableStateOf(store.youTubeKey().ifBlank { YouTube.DEFAULT_KEY })
        private set
    var videos by mutableStateOf(emptyList<Video>())
        private set
    var videosLoading by mutableStateOf(false)
        private set
    var videoError by mutableStateOf<String?>(null)
        private set
    private var videoJob: Job? = null
    var homeVideos by mutableStateOf(emptyList<Video>())
        private set
    var homeFailed by mutableStateOf(false)
        private set
    var news by mutableStateOf(emptyList<Announcement>())
        private set
    var likes by mutableStateOf(store.likes())
        private set
    var recent by mutableStateOf(store.recent())
        private set
    var playlists by mutableStateOf(store.playlists())
        private set

    var current by mutableStateOf<Track?>(null)
        private set
    var playing by mutableStateOf(false)
        private set
    var position by mutableStateOf(0L)
        private set
    var duration by mutableStateOf(0L)
        private set
    var shuffle by mutableStateOf(false)
        private set
    var repeatMode by mutableStateOf(Player.REPEAT_MODE_OFF)
        private set
    var sleepMinutes by mutableStateOf(SleepTimer.minutes)
        private set

    var email by mutableStateOf<String?>(null)
        private set
    var admin by mutableStateOf(false)
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)

    val allTracks: List<Track> get() = (trending + cloudTracks + deviceTracks + saved).distinctBy { it.id }
    val ownTracks: List<Track> get() = cloudTracks + deviceTracks

    private var controller: MediaController? = null
    private val controllerFuture: ListenableFuture<MediaController>

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) = sync()

        override fun onPlayerError(error: PlaybackException) {
            message = "Lagu ini tidak bisa diputar. Periksa file atau koneksi internet."
        }
    }

    init {
        val token = SessionToken(application, ComponentName(application, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(application, token).buildAsync()
        controllerFuture.addListener({
            runCatching { controllerFuture.get() }.onSuccess {
                controller = it
                it.addListener(listener)
                sync()
            }.onFailure { message = "Pemutar gagal dijalankan." }
        }, ContextCompat.getMainExecutor(application))

        refreshDevice()
        loadHome()
        viewModelScope.launch {
            while (isActive) {
                controller?.let { position = it.currentPosition.coerceAtLeast(0L) }
                sleepMinutes = SleepTimer.minutes
                delay(500)
            }
        }
        cloud.start(
            onUser = { user ->
                email = user?.email
                admin = false
                if (user != null) viewModelScope.launch {
                    val result = cloud.isAdmin(user)
                    if (email == user.email) admin = result
                }
            },
            onTracks = { cloudTracks = it },
            onNews = { list ->
                news = list
                val latest = list.firstOrNull()
                val previous = store.lastNews()
                if (latest != null && latest.createdAt > previous) {
                    store.saveLastNews(latest.createdAt)
                    // Pemuatan pertama tidak diberi notifikasi agar pengumuman lama tidak muncul lagi.
                    if (previous > 0L) Notifier.show(getApplication<Application>(), latest)
                }
            }
        )
    }

    private fun sync() {
        val player = controller ?: return
        playing = player.isPlaying
        shuffle = player.shuffleModeEnabled
        repeatMode = player.repeatMode
        position = player.currentPosition.coerceAtLeast(0L)
        duration = player.duration.coerceAtLeast(0L)
        val item = player.currentMediaItem
        val track = item?.let {
            Track(
                id = it.mediaId,
                title = it.mediaMetadata.title?.toString().orEmpty(),
                artist = it.mediaMetadata.artist?.toString().orEmpty(),
                uri = it.requestMetadata.mediaUri?.toString().orEmpty(),
                durationMs = duration,
                source = when {
                    it.mediaId.startsWith("cloud_") -> Source.CLOUD
                    it.mediaId.startsWith("audius_") -> Source.AUDIUS
                    else -> Source.DEVICE
                },
                artwork = it.mediaMetadata.artworkUri?.toString()
            )
        }
        val changed = track != null && track.id != current?.id
        current = track
        if (track != null && changed) {
            recent = (listOf(track.id) + recent.filter { it != track.id }).take(20)
            store.saveRecent(recent)
            remember(track.id)
        }
    }

    fun refreshTrending() {
        if (trendingLoading) return
        trendingLoading = true
        trendingFailed = false
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { Audius.trending() } }
            result.onSuccess { trending = it }
            trendingFailed = result.isFailure
            trendingLoading = false
        }
    }

    private fun remember(id: String) {
        val track = allTracks.firstOrNull { it.id == id } ?: current?.takeIf { it.id == id } ?: return
        if (track.source != Source.AUDIUS || saved.any { it.id == id }) return
        saved = (listOf(track) + saved).take(300)
        store.saveTracks(saved)
    }

    fun saveYouTubeKey(value: String) {
        youTubeKey = value.trim()
        store.saveYouTubeKey(youTubeKey)
        videos = emptyList()
        videoError = null
        loadHome()
    }

    fun loadHome() {
        homeFailed = false
        viewModelScope.launch {
            val result = runCatching { fetchVideos(YouTube.DEFAULT_QUERY) }
            result.onSuccess { homeVideos = it }
            homeFailed = result.isFailure
        }
    }

    private suspend fun fetchVideos(query: String): List<Video> = withContext(Dispatchers.IO) {
        store.videoCache(query) ?: YouTube.load(youTubeKey, query).also {
            if (it.isNotEmpty()) store.saveVideoCache(query, it)
        }
    }

    fun loadVideos(query: String) {
        videoJob?.cancel()
        videosLoading = false
        if (youTubeKey.isBlank()) return
        videosLoading = true
        videoError = null
        videoJob = viewModelScope.launch {
            val result = runCatching { fetchVideos(query.ifBlank { YouTube.DEFAULT_QUERY }) }
            ensureActive()
            result.onSuccess { videos = it }
            result.onFailure {
                videos = emptyList()
                videoError = if (it is IllegalStateException) it.message else "Periksa koneksi internet Anda."
            }
            videosLoading = false
        }
    }

    fun pause() {
        controller?.pause()
    }

    fun refreshDevice() {
        deviceAllowed = DeviceMusic.allowed(getApplication<Application>())
        viewModelScope.launch {
            deviceTracks = withContext(Dispatchers.IO) { DeviceMusic.load(getApplication<Application>()) }
        }
    }

    fun play(track: Track, queue: List<Track>) {
        val player = controller
        if (player == null) {
            message = "Pemutar sedang disiapkan, coba lagi sebentar."
            return
        }
        val list = if (queue.any { it.id == track.id }) queue else listOf(track)
        val items = list.map { item ->
            val uri = Uri.parse(item.uri)
            MediaItem.Builder()
                .setMediaId(item.id)
                .setUri(uri)
                .setRequestMetadata(MediaItem.RequestMetadata.Builder().setMediaUri(uri).build())
                .setMediaMetadata(
                    MediaMetadata.Builder().setTitle(item.title).setArtist(item.artist)
                        .setArtworkUri(item.artwork?.let { Uri.parse(it) })
                        .build()
                )
                .build()
        }
        player.setMediaItems(items, list.indexOfFirst { it.id == track.id }, 0L)
        player.prepare()
        player.play()
    }

    fun shuffleAll(queue: List<Track>) {
        if (queue.isEmpty()) return
        controller?.shuffleModeEnabled = true
        play(queue.random(), queue)
    }

    fun toggle() {
        val player = controller ?: return
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_IDLE) player.prepare()
            if (player.playbackState == Player.STATE_ENDED) player.seekTo(0L)
            player.play()
        }
    }

    fun next() {
        controller?.seekToNext()
    }

    fun previous() {
        controller?.seekToPrevious()
    }

    fun seek(value: Long) {
        controller?.seekTo(value)
        position = value
    }

    fun toggleShuffle() {
        controller?.let { it.shuffleModeEnabled = !it.shuffleModeEnabled }
    }

    fun cycleRepeat() {
        controller?.let {
            it.repeatMode = when (it.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    fun sleep(minutes: Int) {
        SleepTimer.start(minutes)
        sleepMinutes = minutes
    }

    fun toggleLike(id: String) {
        remember(id)
        likes = if (id in likes) likes - id else listOf(id) + likes
        store.saveLikes(likes)
    }

    fun createPlaylist(name: String) {
        if (name.isBlank()) return
        updatePlaylists(playlists + Playlist(UUID.randomUUID().toString(), name.trim(), emptyList()))
    }

    fun deletePlaylist(id: String) = updatePlaylists(playlists.filter { it.id != id })

    fun togglePlaylistTrack(playlistId: String, trackId: String) {
        remember(trackId)
        updatePlaylists(playlists.map {
            if (it.id != playlistId) it
            else it.copy(trackIds = if (trackId in it.trackIds) it.trackIds - trackId else it.trackIds + trackId)
        })
    }

    private fun updatePlaylists(value: List<Playlist>) {
        playlists = value
        store.savePlaylists(value)
    }

    fun tracksFor(ids: List<String>): List<Track> {
        val byId = allTracks.associateBy { it.id }
        return ids.mapNotNull { byId[it] }
    }

    fun signIn(address: String, password: String, register: Boolean) = launchTask(
        if (register) "Akun berhasil dibuat." else "Berhasil masuk."
    ) { cloud.signIn(address.trim(), password, register) }

    fun signInWithGoogle(activity: Context) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            try {
                cloud.signInWithGoogle(activity)
                message = "Berhasil masuk dengan Google."
            } catch (e: GetCredentialCancellationException) {
                // Pengguna menutup pemilih akun, tidak perlu pesan.
            } catch (e: Exception) {
                message = e.localizedMessage ?: "Login Google gagal."
            }
            busy = false
        }
    }

    fun resetPassword(address: String) = launchTask("Tautan reset kata sandi sudah dikirim ke email.") {
        cloud.resetPassword(address.trim())
    }

    fun signOut() {
        cloud.signOut()
        message = "Anda sudah keluar."
    }

    fun sendAnnouncement(title: String, body: String) = launchTask("Pengumuman terkirim.") {
        cloud.sendAnnouncement(title.trim(), body.trim())
    }

    fun addCloudTrack(title: String, artist: String, url: String) = launchTask("Lagu ditambahkan ke katalog.") {
        cloud.addTrack(title.trim(), artist.trim(), url.trim())
    }

    private fun launchTask(success: String, action: suspend () -> Unit) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            message = try {
                action()
                success
            } catch (e: Exception) {
                e.localizedMessage ?: "Terjadi kesalahan."
            }
            busy = false
        }
    }

    override fun onCleared() {
        cloud.stop()
        controller?.removeListener(listener)
        MediaController.releaseFuture(controllerFuture)
        controller = null
    }
}
