package com.soundify.ultra

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class LocalStore(context: Context) {
    private val prefs = context.getSharedPreferences("spofy", Context.MODE_PRIVATE)

    fun likes(): List<String> = readList("likes")
    fun saveLikes(ids: List<String>) = writeList("likes", ids)

    fun recent(): List<String> = readList("recent")
    fun saveRecent(ids: List<String>) = writeList("recent", ids)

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

    private fun readList(key: String): List<String> = runCatching {
        val array = JSONArray(prefs.getString(key, "[]"))
        List(array.length()) { array.getString(it) }
    }.getOrDefault(emptyList())

    private fun writeList(key: String, values: List<String>) {
        prefs.edit().putString(key, JSONArray(values).toString()).apply()
    }
}
