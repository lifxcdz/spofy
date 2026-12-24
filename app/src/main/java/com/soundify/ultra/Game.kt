package com.soundify.ultra

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.delay

private const val ROUNDS = 5

/** Tebak lagu: dengar cuplikan 10 detik, pilih judulnya. Maksimal 3 sesi per hari. */
@Composable
fun GuessGame(viewModel: AppViewModel) {
    val context = LocalContext.current
    val pool = remember(viewModel.allTracks.size) {
        viewModel.allTracks.filter { it.source != Source.RADIO }.distinctBy { it.title }
    }
    var questions by remember { mutableStateOf(emptyList<Pair<Track, List<Track>>>()) }
    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<Track?>(null) }
    var replay by remember { mutableIntStateOf(0) }
    var sessions by remember { mutableIntStateOf(viewModel.stats.gamesToday()) }
    // Pemutar terpisah agar judul jawaban tidak muncul di notifikasi.
    val player = remember {
        val attributes = AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build()
        ExoPlayer.Builder(context).setAudioAttributes(attributes, true).build()
    }
    DisposableEffect(Unit) { onDispose { player.release() } }

    val question = questions.getOrNull(round)
    LaunchedEffect(question?.first?.id, replay) {
        val answer = question?.first ?: return@LaunchedEffect
        player.setMediaItem(MediaItem.fromUri(answer.uri), if (answer.durationMs > 45_000L) 30_000L else 0L)
        player.prepare()
        player.play()
        // Tunggu sampai benar-benar berbunyi sebelum menghitung 10 detik.
        var waited = 0
        while (!player.isPlaying && waited < 100) {
            delay(100)
            waited++
        }
        delay(10_000)
        player.pause()
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Skor terbaik: ${viewModel.stats.bestScore()}/$ROUNDS", color = Soft)
        if (question == null) {
            if (questions.isNotEmpty()) Text("Skor kamu: $score/$ROUNDS", style = MaterialTheme.typography.headlineSmall)
            Button(
                onClick = {
                    viewModel.pause()
                    viewModel.stats.startGame()
                    sessions = viewModel.stats.gamesToday()
                    questions = pool.shuffled().take(ROUNDS).map { answer ->
                        answer to (pool.filter { it.id != answer.id }.shuffled().take(3) + answer).shuffled()
                    }
                    round = 0
                    score = 0
                    picked = null
                },
                enabled = sessions < 3 && pool.size >= ROUNDS,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    when {
                        pool.size < ROUNDS -> "Lagu belum termuat"
                        sessions >= 3 -> "Jatah hari ini habis"
                        else -> "Mulai sesi ${sessions + 1} dari 3"
                    }
                )
            }
        } else {
            val (answer, options) = question
            Text("Soal ${round + 1} dari $ROUNDS", style = MaterialTheme.typography.titleLarge)
            OutlinedButton(onClick = { replay++ }) { Text("Putar ulang cuplikan") }
            options.forEach { option ->
                val mark = when {
                    picked == null -> ""
                    option.id == answer.id -> "✓ "
                    option.id == picked?.id -> "✗ "
                    else -> ""
                }
                OutlinedButton(
                    onClick = {
                        if (picked == null) {
                            picked = option
                            if (option.id == answer.id) score++
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("$mark${option.title} - ${option.artist}", maxLines = 1) }
            }
            if (picked != null) Button(
                onClick = {
                    player.pause()
                    picked = null
                    if (round == ROUNDS - 1) viewModel.stats.saveScore(score)
                    round++
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (round == ROUNDS - 1) "Lihat skor" else "Lanjut") }
        }
    }
}
