package com.soundify.ultra

import android.net.Uri
import android.text.Html
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

data class Video(val id: String, val title: String, val channel: String, val thumbnail: String)

/** YouTube Data API resmi. Video diputar hanya lewat pemutar YouTube. */
object YouTube {
    /** Key bawaan. Batasi ke YouTube Data API v3 di Google Cloud Console. */
    const val DEFAULT_KEY = "AIzaSyDGKevpbAIOCcUMc42Q7Ke1E4JfJMI9Zxc"
    const val DEFAULT_QUERY = "lagu Indonesia terbaru"

    val categories = listOf(
        "Terbaru" to DEFAULT_QUERY,
        "Pop" to "lagu pop Indonesia",
        "Galau" to "lagu galau Indonesia",
        "Dangdut" to "lagu dangdut Indonesia",
        "Koplo" to "dangdut koplo terbaru",
        "Indie" to "lagu indie Indonesia",
        "Nostalgia" to "lagu nostalgia Indonesia"
    )

    private val VIDEO_ID = Regex("[A-Za-z0-9_-]{11}")

    /** Harus dipanggil di luar thread utama. query kosong berarti daftar musik populer di Indonesia. */
    fun load(key: String, query: String): List<Video> {
        val search = query.isNotBlank()
        val builder = Uri.parse("https://www.googleapis.com/youtube/v3/" + if (search) "search" else "videos")
            .buildUpon()
            .appendQueryParameter("part", "snippet")
            .appendQueryParameter("regionCode", "ID")
            .appendQueryParameter("videoCategoryId", "10")
            .appendQueryParameter("maxResults", "30")
            .appendQueryParameter("key", key)
        if (search) {
            builder.appendQueryParameter("q", query.trim())
                .appendQueryParameter("type", "video")
                .appendQueryParameter("videoEmbeddable", "true")
                .appendQueryParameter("relevanceLanguage", "id")
        } else {
            builder.appendQueryParameter("chart", "mostPopular")
        }
        val connection = URL(builder.build().toString()).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 20_000
            val code = connection.responseCode
            check(code == HttpURLConnection.HTTP_OK) {
                if (code == 400 || code == 403) "API key ditolak atau kuota harian habis."
                else "YouTube tidak merespons (HTTP $code)."
            }
            val items = JSONObject(connection.inputStream.bufferedReader().use { it.readText() }).getJSONArray("items")
            val videos = mutableListOf<Video>()
            for (index in 0 until items.length()) {
                val item = items.getJSONObject(index)
                val id = if (search) item.optJSONObject("id")?.optString("videoId").orEmpty() else item.optString("id")
                val snippet = item.optJSONObject("snippet") ?: continue
                if (!VIDEO_ID.matches(id)) continue
                videos += Video(
                    id = id,
                    title = plain(snippet.optString("title")),
                    channel = plain(snippet.optString("channelTitle")),
                    thumbnail = snippet.optJSONObject("thumbnails")?.optJSONObject("medium")?.optString("url").orEmpty()
                )
            }
            return videos.distinctBy { it.id }
        } finally {
            connection.disconnect()
        }
    }

    private fun plain(text: String): String = Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY).toString()
}
