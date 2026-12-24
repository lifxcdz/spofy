package com.soundify.ultra

import android.app.PendingIntent
import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

/** Timer tidur hidup di proses aplikasi, jadi tetap berjalan saat layar aplikasi ditutup. */
object SleepTimer {
    private val handler = Handler(Looper.getMainLooper())
    var onExpire: (() -> Unit)? = null
    var minutes: Int = 0
        private set

    private val task = Runnable {
        minutes = 0
        onExpire?.invoke()
    }

    fun start(value: Int) {
        handler.removeCallbacks(task)
        minutes = value
        if (value > 0) handler.postDelayed(task, value * 60_000L)
    }
}

class PlaybackService : MediaSessionService() {
    private var session: MediaSession? = null
    private val tracker = Handler(Looper.getMainLooper())
    private var tick: Runnable? = null

    override fun onCreate() {
        super.onCreate()
        val notifications = DefaultMediaNotificationProvider.Builder(this).build()
        notifications.setSmallIcon(R.drawable.ic_stat_note)
        setMediaNotificationProvider(notifications)
        val attributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(attributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()
        val openApp = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        session = MediaSession.Builder(this, player)
            .setSessionActivity(openApp)
            .setCallback(object : MediaSession.Callback {
                override fun onAddMediaItems(
                    mediaSession: MediaSession,
                    controller: MediaSession.ControllerInfo,
                    mediaItems: MutableList<MediaItem>
                ): ListenableFuture<MutableList<MediaItem>> {
                    val resolved = mediaItems.map { item ->
                        val uri = item.requestMetadata.mediaUri
                        if (uri == null) item else item.buildUpon().setUri(uri).build()
                    }.toMutableList()
                    return Futures.immediateFuture(resolved)
                }
            })
            .build()
        SleepTimer.onExpire = { player.pause() }

        val stats = Stats(this)
        tick = object : Runnable {
            override fun run() {
                val item = player.currentMediaItem
                if (player.isPlaying && item != null) {
                    stats.add(
                        Track(
                            item.mediaId,
                            item.mediaMetadata.title?.toString().orEmpty(),
                            item.mediaMetadata.artist?.toString().orEmpty(),
                            item.localConfiguration?.uri?.toString().orEmpty(),
                            player.duration.coerceAtLeast(0L),
                            sourceOf(item.mediaId),
                            item.mediaMetadata.artworkUri?.toString()
                        ),
                        10
                    )
                }
                tracker.postDelayed(this, 10_000L)
            }
        }.also { tracker.postDelayed(it, 10_000L) }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = session?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) stopSelf()
    }

    override fun onDestroy() {
        tick?.let { tracker.removeCallbacks(it) }
        SleepTimer.start(0)
        SleepTimer.onExpire = null
        session?.let {
            it.player.release()
            it.release()
        }
        session = null
        super.onDestroy()
    }
}
