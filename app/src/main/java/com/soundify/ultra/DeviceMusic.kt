package com.soundify.ultra

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.ContextCompat

object DeviceMusic {
    val permission: String =
        if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
        else Manifest.permission.READ_EXTERNAL_STORAGE

    fun allowed(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    fun load(context: Context): List<Track> {
        if (!allowed(context)) return emptyList()
        return runCatching {
            val tracks = mutableListOf<Track>()
            val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            val projection = arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.DURATION
            )
            context.contentResolver.query(
                collection, projection, "${MediaStore.Audio.Media.IS_MUSIC} != 0", null,
                "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(0)
                    val artist = cursor.getString(2)
                    tracks += Track(
                        id = "device_$id",
                        title = cursor.getString(1) ?: "Tanpa judul",
                        artist = if (artist == null || artist == MediaStore.UNKNOWN_STRING) "Artis tidak dikenal" else artist,
                        uri = ContentUris.withAppendedId(collection, id).toString(),
                        durationMs = cursor.getLong(3),
                        source = Source.DEVICE
                    )
                }
            }
            tracks.toList()
        }.getOrDefault(emptyList())
    }
}
