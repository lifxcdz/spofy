package com.soundify.ultra

enum class Source { CLOUD, AUDIUS, ARCHIVE, RADIO }

fun sourceOf(id: String): Source = when {
    id.startsWith("cloud_") -> Source.CLOUD
    id.startsWith("ia_") -> Source.ARCHIVE
    id.startsWith("radio_") -> Source.RADIO
    else -> Source.AUDIUS
}

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val uri: String,
    val durationMs: Long,
    val source: Source,
    val artwork: String? = null
)

data class Playlist(val id: String, val name: String, val trackIds: List<String>)

data class Announcement(val id: String, val title: String, val body: String, val createdAt: Long)

fun formatTime(ms: Long): String {
    val total = (ms.coerceAtLeast(0L)) / 1000
    val minutes = total / 60
    val seconds = total % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
