package com.soundify.ultra

import android.net.Uri
import org.json.JSONObject

/** Lagu trending dari API publik Audius. Nama artis selalu ditampilkan sesuai ketentuan mereka. */
object Audius {
    private const val BASE = "https://api.audius.co/v1"
    private const val APP = "Spofy"

    /** Harus dipanggil di luar thread utama. Query kosong berarti trending, bisa disaring per genre. */
    fun load(query: String = "", genre: String = ""): List<Track> {
        val url = Uri.parse(BASE + if (query.isBlank()) "/tracks/trending" else "/tracks/search").buildUpon()
            .appendQueryParameter("app_name", APP)
        if (query.isNotBlank()) url.appendQueryParameter("query", query.trim())
        else if (genre.isNotBlank()) url.appendQueryParameter("genre", genre)
        return parse(httpText(url.build().toString()))
    }

    fun parse(json: String): List<Track> {
        val data = JSONObject(json).getJSONArray("data")
        val tracks = mutableListOf<Track>()
        for (index in 0 until data.length()) {
            if (tracks.size == 100) break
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
