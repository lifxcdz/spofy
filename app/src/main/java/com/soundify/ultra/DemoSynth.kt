package com.soundify.ultra

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

/** Musik instrumental orisinal yang dibuat di perangkat, jadi tidak butuh aset atau lisensi pihak lain. */
object DemoSynth {
    private const val RATE = 22050
    private const val SECONDS = 48

    private class Song(
        val id: String,
        val title: String,
        val bpm: Int,
        val roots: IntArray,
        val minor: BooleanArray,
        val pattern: IntArray,
        val drums: Boolean
    )

    private val songs = listOf(
        Song("demo_aurora", "Aurora", 92, intArrayOf(57, 53, 60, 55),
            booleanArrayOf(true, false, false, false), intArrayOf(0, 1, 2, 3, 2, 1, 2, 1), true),
        Song("demo_neon", "Neon Jakarta", 112, intArrayOf(50, 58, 53, 60),
            booleanArrayOf(true, false, false, false), intArrayOf(0, 2, 1, 3, 0, 2, 3, 2), true),
        Song("demo_hujan", "Hujan Sore", 72, intArrayOf(60, 57, 53, 55),
            booleanArrayOf(false, true, false, false), intArrayOf(3, 2, 1, 0, 1, 2, 1, 2), false),
        Song("demo_senja", "Senja di Pantai", 84, intArrayOf(55, 52, 60, 50),
            booleanArrayOf(false, true, false, false), intArrayOf(0, 1, 2, 1, 3, 1, 2, 1), true),
        Song("demo_malam", "Tengah Malam", 64, intArrayOf(52, 60, 55, 50),
            booleanArrayOf(true, false, false, false), intArrayOf(0, 2, 3, 2, 0, 2, 3, 2), false)
    )

    fun tracks(directory: File): List<Track> {
        directory.mkdirs()
        return songs.map { song ->
            val file = File(directory, "${song.id}.wav")
            if (!file.exists() || file.length() != 44L + RATE * SECONDS * 2L) write(song, file)
            Track(song.id, song.title, "Spofy Studio", file.toURI().toString(), SECONDS * 1000L, Source.DEMO)
        }
    }

    private fun frequency(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    private fun write(song: Song, target: File) {
        val count = RATE * SECONDS
        val buffer = ByteBuffer.allocate(44 + count * 2).order(ByteOrder.LITTLE_ENDIAN)
        buffer.put("RIFF".toByteArray()).putInt(36 + count * 2).put("WAVE".toByteArray())
        buffer.put("fmt ".toByteArray()).putInt(16).putShort(1).putShort(1)
        buffer.putInt(RATE).putInt(RATE * 2).putShort(2).putShort(16)
        buffer.put("data".toByteArray()).putInt(count * 2)

        val beat = 60.0 / song.bpm
        val bar = beat * 4
        val step = beat / 2
        for (i in 0 until count) {
            val t = i.toDouble() / RATE
            val chord = (t / bar).toInt() % song.roots.size
            val root = song.roots[chord]
            val third = if (song.minor[chord]) 3 else 4
            val notes = intArrayOf(root, root + third, root + 7, root + 12)

            val inBar = t % bar
            val padEnvelope = minOf(1.0, inBar / 0.4, (bar - inBar) / 0.4)
            var sample = 0.0
            for (n in 0 until 3) sample += sin(2 * PI * frequency(notes[n]) * t) * 0.07 * padEnvelope

            val inStep = t % step
            val note = notes[song.pattern[(t / step).toInt() % song.pattern.size]] + 12
            val pluck = exp(-inStep * 7.0) * minOf(1.0, inStep / 0.005)
            val f = frequency(note)
            sample += (sin(2 * PI * f * t) + 0.3 * sin(4 * PI * f * t)) * 0.16 * pluck

            val inBeat = t % beat
            sample += sin(2 * PI * frequency(root - 12) * t) * 0.14 * exp(-inBeat * 2.0) * minOf(1.0, inBeat / 0.01)
            if (song.drums && t >= bar) {
                sample += sin(2 * PI * (48.0 * inBeat + 3.0 * (1 - exp(-inBeat * 30.0)))) * 0.30 * exp(-inBeat * 9.0)
            }

            val fade = minOf(1.0, t / 1.5, (SECONDS - t) / 3.0)
            buffer.putShort((sample * fade).coerceIn(-1.0, 1.0).times(32000).toInt().toShort())
        }
        val temporary = File(target.path + ".tmp")
        temporary.writeBytes(buffer.array())
        target.delete()
        temporary.renameTo(target)
    }
}
