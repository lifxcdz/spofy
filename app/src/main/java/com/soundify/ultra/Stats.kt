package com.soundify.ultra

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

/** Catatan mendengarkan. Ditulis oleh PlaybackService, jadi tetap terhitung saat main di latar belakang. */
class Stats(context: Context) {
    private val prefs = context.getSharedPreferences("spofy_stats", Context.MODE_PRIVATE)

    fun raw(): String = prefs.getString("data", "{}") ?: "{}"
    fun replace(value: String) = prefs.edit().putString("data", value).apply()
    private fun root(): JSONObject = runCatching { JSONObject(raw()) }.getOrDefault(JSONObject())

    fun add(track: Track, seconds: Int) {
        val root = root()
        val now = Calendar.getInstance()
        val day = dayKey(now)
        root.child("days").bump(day, seconds)
        root.child("hours").bump(now.get(Calendar.HOUR_OF_DAY).toString(), seconds)
        root.child("artists").bump(track.artist, seconds)
        root.child("songs").child(quarterKey(now)).bump(track.id, seconds)
        root.child("last").put(track.id, now.timeInMillis)
        root.child("tracks").put(
            track.id,
            JSONObject().put("t", track.title).put("a", track.artist).put("u", track.uri)
                .put("d", track.durationMs).put("i", track.artwork.orEmpty())
        )
        val today = root.optJSONObject("today")?.takeIf { it.optString("date") == day }
        val ids = today?.optJSONArray("ids")?.let { list -> List(list.length()) { list.getString(it) } }.orEmpty()
        root.put("today", JSONObject().put("date", day).put("ids", JSONArray((listOf(track.id) + (ids - track.id)).take(20))))
        replace(root.toString())
    }

    fun snapshot(): Snapshot {
        val root = root()
        val now = Calendar.getInstance()
        val days = root.optJSONObject("days") ?: JSONObject()
        fun back(count: Int): Int {
            val date = now.clone() as Calendar
            date.add(Calendar.DAY_OF_YEAR, -count)
            return days.optInt(dayKey(date))
        }

        var streak = 0
        var offset = if (back(0) >= 60) 0 else 1
        while (back(offset) >= 60) {
            streak++
            offset++
        }
        val monday = (now.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val week = List(7) { if (it <= monday) back(monday - it) else 0 }
        val tracks = root.optJSONObject("tracks") ?: JSONObject()
        fun track(id: String): Track? = tracks.optJSONObject(id)?.let {
            Track(id, it.optString("t"), it.optString("a"), it.optString("u"), it.optLong("d"),
                sourceOf(id), it.optString("i").ifEmpty { null })
        }

        val today = root.optJSONObject("today")?.takeIf { it.optString("date") == dayKey(now) }?.optJSONArray("ids")
        val songs = root.optJSONObject("songs")?.optJSONObject(quarterKey(now))
        val top = songs?.keys()?.asSequence()?.maxByOrNull { songs.optInt(it) }
        val artists = root.optJSONObject("artists") ?: JSONObject()
        val hours = root.optJSONObject("hours") ?: JSONObject()
        val year = now.get(Calendar.YEAR).toString()
        return Snapshot(
            todayMinutes = back(0) / 60,
            streak = streak,
            todayTracks = if (today == null) emptyList() else List(today.length()) { today.getString(it) }.mapNotNull { track(it) },
            week = week,
            weekday = monday,
            daysActive = (0 until 28).count { back(it) >= 60 },
            topSong = top?.let { track(it) },
            topSongLast = top?.let { root.optJSONObject("last")?.optLong(it) } ?: 0L,
            topArtists = artists.keys().asSequence().sortedByDescending { artists.optInt(it) }.take(10).toList(),
            hours = List(24) { hours.optInt(it.toString()) },
            yearMinutes = days.keys().asSequence().filter { it.startsWith(year) }.sumOf { days.optInt(it) } / 60
        )
    }

    fun totalSeconds(data: String): Long = runCatching {
        val days = JSONObject(data).getJSONObject("days")
        days.keys().asSequence().sumOf { days.optLong(it) }
    }.getOrDefault(0L)

    fun gamesToday(): Int =
        if (prefs.getString("gameDate", "") == dayKey(Calendar.getInstance())) prefs.getInt("gameCount", 0) else 0

    fun startGame() {
        val count = gamesToday() + 1
        prefs.edit().putString("gameDate", dayKey(Calendar.getInstance())).putInt("gameCount", count).apply()
    }

    fun bestScore(): Int = prefs.getInt("best", 0)
    fun saveScore(score: Int) {
        if (score > bestScore()) prefs.edit().putInt("best", score).apply()
    }

    private fun dayKey(date: Calendar): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date.time)
    private fun quarterKey(date: Calendar): String = "${date.get(Calendar.YEAR)}-${date.get(Calendar.MONTH) / 3}"
    private fun JSONObject.child(key: String): JSONObject = optJSONObject(key) ?: JSONObject().also { put(key, it) }
    private fun JSONObject.bump(key: String, value: Int) {
        put(key, optInt(key) + value)
    }
}

data class Snapshot(
    val todayMinutes: Int,
    val streak: Int,
    val todayTracks: List<Track>,
    val week: List<Int>,
    val weekday: Int,
    val daysActive: Int,
    val topSong: Track?,
    val topSongLast: Long,
    val topArtists: List<String>,
    val hours: List<Int>,
    val yearMinutes: Int
)
