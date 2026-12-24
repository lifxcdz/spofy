package com.soundify.ultra

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class LocalStore(context: Context) {
    private val prefs = context.getSharedPreferences("spofy", Context.MODE_PRIVATE)

    fun lastNews(): Long = prefs.getLong("lastNews", 0L)
    fun saveLastNews(time: Long) = prefs.edit().putLong("lastNews", time).apply()

    fun youTubeKey(): String = prefs.getString("youtubeKey", "").orEmpty()
    fun saveYouTubeKey(key: String) = prefs.edit().putString("youtubeKey", key).apply()

    /** Hasil YouTube disimpan 12 jam agar kuota harian tidak cepat habis. */
    fun videoCache(query: String): List<Video>? = runCatching {
        val root = JSONObject(prefs.getString("videos_$query", null) ?: return null)
        if (System.currentTimeMillis() - root.getLong("time") > 12 * 60 * 60 * 1000L) return null
        val array = root.getJSONArray("items")
        List(array.length()) { index ->
            val item = array.getJSONObject(index)
            Video(item.getString("id"), item.getString("title"), item.getString("channel"), item.getString("thumbnail"))
        }
    }.getOrNull()

    fun saveVideoCache(query: String, videos: List<Video>) {
        val array = JSONArray()
        videos.forEach {
            array.put(
                JSONObject().put("id", it.id).put("title", it.title)
                    .put("channel", it.channel).put("thumbnail", it.thumbnail)
            )
        }
        val root = JSONObject().put("time", System.currentTimeMillis()).put("items", array)
        prefs.edit().putString("videos_$query", root.toString()).apply()
    }

    fun likes(): List<String> = readList("likes")
    fun saveLikes(ids: List<String>) = writeList("likes", ids)

    fun recent(): List<String> = readList("recent")
    fun saveRecent(ids: List<String>) = writeList("recent", ids)

    /** Data lagu online disimpan agar tetap ada di koleksi walau sudah keluar dari daftar trending. */
    fun saved(): List<Track> = runCatching {
        val array = JSONArray(prefs.getString("saved", "[]"))
        List(array.length()) { index ->
            val item = array.getJSONObject(index)
            Track(
                item.getString("id"), item.getString("title"), item.getString("artist"), item.getString("uri"),
                item.getLong("duration"), sourceOf(item.getString("id")), item.optString("artwork").ifEmpty { null }
            )
        }
    }.getOrDefault(emptyList()).filterNot { it.id.startsWith("radio_") }

    fun saveTracks(tracks: List<Track>) {
        val array = JSONArray()
        tracks.forEach {
            array.put(
                JSONObject().put("id", it.id).put("title", it.title).put("artist", it.artist)
                    .put("uri", it.uri).put("duration", it.durationMs).put("artwork", it.artwork.orEmpty())
            )
        }
        prefs.edit().putString("saved", array.toString()).apply()
    }

    fun playlists(): List<Playlist> = runCatching {
        val array = JSONArray(prefs.getString("playlists", "[]"))
        List(array.length()) { index ->
            val item = array.getJSONObject(index)
            val ids = item.getJSONArray("tracks")
            Playlist(item.getString("id"), item.getString("name"), List(ids.length()) { ids.getString(it) })
        }
    }.getOrDefault(emptyList())

    fun savePlaylists(playlists: List<Playlist>) {
        val array = JSONArray()
        playlists.forEach {
            array.put(JSONObject().put("id", it.id).put("name", it.name).put("tracks", JSONArray(it.trackIds)))
        }
        prefs.edit().putString("playlists", array.toString()).apply()
    }

    fun profileName(): String = prefs.getString("name", "Pendengar") ?: "Pendengar"
    fun username(): String = prefs.getString("username", "spofy") ?: "spofy"
    fun saveProfile(name: String, username: String) =
        prefs.edit().putString("name", name).putString("username", username).apply()

    fun raw(key: String): String = prefs.getString(key, "[]") ?: "[]"
    fun saveRaw(key: String, value: String) = prefs.edit().putString(key, value).apply()

    private fun readList(key: String): List<String> = runCatching {
        val array = JSONArray(prefs.getString(key, "[]"))
        List(array.length()) { array.getString(it) }
    }.getOrDefault(emptyList())

    private fun writeList(key: String, values: List<String>) {
        prefs.edit().putString(key, JSONArray(values).toString()).apply()
    }
}
