package com.soundify.ultra

import android.net.Uri
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.json.JSONArray
import org.json.JSONObject

internal fun httpText(url: String): String {
    val connection = URL(url).openConnection() as HttpURLConnection
    try {
        connection.connectTimeout = 15_000
        connection.readTimeout = 20_000
        connection.setRequestProperty("User-Agent", "Spofy/3.0")
        check(connection.responseCode == HttpURLConnection.HTTP_OK) { "HTTP ${connection.responseCode}" }
        return connection.inputStream.bufferedReader().use { it.readText() }
    } finally {
        connection.disconnect()
    }
}

/** Musik berlisensi Creative Commons dari koleksi netlabel Internet Archive. */
object Archive {
    suspend fun load(query: String): List<Track> = coroutineScope {
        val words = query.replace(Regex("[^\\p{L}\\p{N} ]"), " ").trim()
        val search = "collection:netlabels AND mediatype:audio" + if (words.isEmpty()) "" else " AND ($words)"
        val url = Uri.parse("https://archive.org/advancedsearch.php").buildUpon()
            .appendQueryParameter("q", search)
            .appendQueryParameter("fl[]", "identifier")
            .appendQueryParameter("sort[]", "downloads desc")
            .appendQueryParameter("rows", "12")
            .appendQueryParameter("output", "json")
            .build().toString()
        val docs = JSONObject(httpText(url)).getJSONObject("response").getJSONArray("docs")
        List(docs.length()) { docs.getJSONObject(it).getString("identifier") }
            .map { id -> async(Dispatchers.IO) { runCatching { album(id) }.getOrDefault(emptyList()) } }
            .awaitAll()
            .flatten()
    }

    private fun album(id: String): List<Track> {
        val root = JSONObject(httpText("https://archive.org/metadata/${Uri.encode(id)}"))
        val info = root.optJSONObject("metadata")
        val creator = when (val value = info?.opt("creator")) {
            is JSONArray -> value.optString(0)
            is String -> value
            else -> ""
        }.ifBlank { "Artis netlabel" }
        val files = root.getJSONArray("files")
        val tracks = mutableListOf<Track>()
        for (index in 0 until files.length()) {
            if (tracks.size == 6) break
            val file = files.getJSONObject(index)
            val name = file.optString("name")
            if (!name.endsWith(".mp3", true)) continue
            val length = file.optString("length")
            val seconds = length.split(":").fold(0.0) { total, part -> total * 60 + (part.toDoubleOrNull() ?: 0.0) }
            tracks += Track(
                id = "ia_${id}_$index",
                title = file.optString("title").ifBlank { name.substringAfterLast('/').dropLast(4) },
                artist = creator,
                uri = "https://archive.org/download/${Uri.encode(id)}/${Uri.encode(name, "/")}",
                durationMs = (seconds * 1000).toLong(),
                source = Source.ARCHIVE,
                artwork = "https://archive.org/services/img/${Uri.encode(id)}"
            )
        }
        return tracks
    }
}
