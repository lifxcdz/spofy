package com.soundify.ultra

import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

/** Lagu trending dari API publik Audius. Nama artis selalu ditampilkan sesuai ketentuan mereka. */
object Audius {
    private const val BASE = "https://api.audius.co/v1"
    private const val APP = "Spofy"

    /** Harus dipanggil di luar thread utama. Melempar exception bila jaringan atau respons bermasalah. */
    fun trending(): List<Track> {
        val connection = URL("$BASE/tracks/trending?app_name=$APP").openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 20_000
            check(connection.responseCode == HttpURLConnection.HTTP_OK) { "HTTP ${connection.responseCode}" }
            return parse(connection.inputStream.bufferedReader().use { it.readText() })
        } finally {
            connection.disconnect()
        }
    }

    fun parse(json: String): List<Track> {
        val data = JSONObject(json).getJSONArray("data")
        val tracks = mutableListOf<Track>()
        for (index in 0 until data.length()) {
            if (tracks.size == 40) break
            val item = data.optJSONObject(index) ?: continue
            val id = item.optString("id")
            val title = item.optString("title").trim()
            if (id.isEmpty() || title.isEmpty()) continue
            if (!item.optBoolean("is_streamable", true) || item.optBoolean("is_stream_gated", false)) continue
            val artist = item.optJSONObject("user")?.optString("name").orEmpty()
            val artwork = item.optJSONObject("artwork")?.optString("480x480").orEmpty()
            tracks += Track(
                id = "audius_$id",
                title = title,
                artist = artist.ifBlank { "Artis Audius" },
                uri = "$BASE/tracks/$id/stream?app_name=$APP",
                durationMs = item.optLong("duration") * 1000L,
                source = Source.AUDIUS,
                artwork = artwork.takeIf { it.startsWith("https://") }
            )
        }
        return tracks
    }
}
