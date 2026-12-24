package com.soundify.ultra

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun ProfileScreen(viewModel: AppViewModel) {
    var page by rememberSaveable { mutableStateOf("") }
    BackHandler(enabled = page.isNotEmpty()) { page = "" }
    if (page.isEmpty()) ProfileHome(viewModel) { page = it }
    else LazyColumn(
        Modifier.fillMaxSize().imePadding().padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { page = "" }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
                Text(
                    when (page) {
                        "game" -> "Tebak Lagu"
                        "match" -> "Titik Temu"
                        "together" -> "Dengar Bersama"
                        else -> "Pengaturan"
                    },
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }
        item {
            when (page) {
                "game" -> Card("Dengar cuplikan, tebak judulnya") { GuessGame(viewModel) }
                "match" -> MatchPanel(viewModel)
                "together" -> TogetherPanel(viewModel)
                else -> SettingsPanel(viewModel)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ProfileHome(viewModel: AppViewModel, open: (String) -> Unit) {
    var stats by remember { mutableStateOf(viewModel.stats.snapshot()) }
    var help by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            stats = viewModel.stats.snapshot()
            delay(5_000)
        }
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = screenPadding,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                GlassButton(Icons.AutoMirrored.Rounded.HelpOutline, "Bantuan") { help = true }
                Spacer(Modifier.width(10.dp))
                GlassButton(Icons.Rounded.Settings, "Pengaturan") { open("settings") }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.gummy { editing = true }, verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(72.dp).clip(CircleShape).background(Color(0xFF35A5DD)), contentAlignment = Alignment.Center) {
                    Text(
                        viewModel.profileName.take(1).uppercase(),
                        style = MaterialTheme.typography.headlineMedium, color = Color.White
                    )
                }
                Spacer(Modifier.width(18.dp))
                Column {
                    Text(viewModel.profileName, style = MaterialTheme.typography.headlineMedium)
                    Text("@" + viewModel.username, color = Soft)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Pill("Titik Temu", Icons.Rounded.AllInclusive) { open("match") }
                Pill("Dengar Bersama", Icons.Rounded.Sensors) { open("together") }
            }
        }
        item {
            Panel {
                Row {
                    Text(
                        SimpleDateFormat("EEEE, d MMM", Locale("id")).format(Date()).uppercase(),
                        style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f)
                    )
                    Text("🔥 ${stats.streak} hari", style = MaterialTheme.typography.labelLarge)
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("${stats.todayMinutes}", style = MaterialTheme.typography.displayMedium)
                    Text("  menit hari ini", color = Soft, modifier = Modifier.padding(bottom = 8.dp))
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(stats.todayTracks, key = { it.id }) { track ->
                        Artwork(
                            track.id, 48.dp, Modifier.gummy { viewModel.play(track, stats.todayTracks) },
                            corner = 10.dp, url = track.artwork
                        )
                    }
                }
            }
        }
        item {
            Panel(onClick = { open("game") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("TEBAK LAGU", style = MaterialTheme.typography.labelMedium, color = Soft)
                        val played = viewModel.stats.gamesToday()
                        Text(
                            if (played >= 3) "Selesai hari ini" else "Sesi ${played + 1} dari 3",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text("Skor terbaik ${viewModel.stats.bestScore()}/5", color = Soft)
                    }
                    Icon(Icons.Rounded.SportsEsports, null, Modifier.size(40.dp))
                }
            }
        }
        item {
            Panel {
                Text("Pekan ini", style = MaterialTheme.typography.titleLarge)
                val total = stats.week.sum() / 60
                Text("${total / 60} j ${total % 60} mnt", color = Soft)
                Bars(stats.week, listOf("S", "S", "R", "K", "J", "S", "M"), stats.weekday)
            }
        }
        item {
            val song = stats.topSong
            Panel(color = Color(0xFFD9E8FD), onClick = song?.let { { viewModel.play(it, listOf(it)) } }) {
                Text("KILAS BALIK · TRIWULAN INI", style = MaterialTheme.typography.labelMedium, color = Soft)
                if (song == null) Text("Putar lagu dulu untuk melihat kilas balikmu.", color = Soft)
                else {
                    Text(song.title, style = MaterialTheme.typography.titleLarge, maxLines = 1)
                    Text(
                        "Terakhir diputar " + SimpleDateFormat("d MMM, HH.mm", Locale("id")).format(Date(stats.topSongLast)),
                        color = Soft
                    )
                }
                HorizontalDivider(color = Hairline)
                Text("Tahun ini: ${stats.yearMinutes} menit", style = MaterialTheme.typography.titleMedium)
            }
        }
        item {
            Panel {
                Text("Pola dengar", style = MaterialTheme.typography.titleLarge)
                Text("Aktif ${stats.daysActive} dari 28 hari")
                stats.topArtists.firstOrNull()?.let { Text("Artis teratas: $it") }
                Text("Jam dengar kamu", style = MaterialTheme.typography.bodySmall, color = Soft)
                Bars(stats.hours, List(24) { if (it % 6 == 0) "$it" else "" }, -1)
            }
            Spacer(Modifier.height(10.dp))
        }
    }
    if (help) AlertDialog(
        onDismissRequest = { help = false },
        title = { Text("Bantuan") },
        text = {
            Text(
                "Menit dan streak dihitung dari lagu yang diputar di Spofy, termasuk di latar belakang. " +
                    "Video YouTube tidak dihitung. Ketuk nama untuk mengubah profil. " +
                    "Jika musik berhenti saat layar mati, buka Pengaturan lalu izinkan baterai tanpa batasan."
            )
        },
        confirmButton = { TextButton(onClick = { help = false }) { Text("OK") } }
    )
    if (editing) {
        var name by remember { mutableStateOf(viewModel.profileName) }
        var user by remember { mutableStateOf(viewModel.username) }
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text("Ubah profil") },
            text = {
                Column {
                    OutlinedTextField(name, { name = it.take(30) }, label = { Text("Nama") }, singleLine = true)
                    OutlinedTextField(
                        user, { value -> user = value.filter { it.isLetterOrDigit() || it == '_' }.take(20) },
                        label = { Text("Username") }, singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.saveProfile(name, user)
                        editing = false
                    },
                    enabled = name.isNotBlank() && user.isNotBlank()
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { editing = false }) { Text("Batal") } }
        )
    }
}

@Composable
private fun Pill(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        Modifier.gummy(onClick = onClick).glass(CircleShape, GlassStrong).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun Panel(color: Color = GlassStrong, onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val base = Modifier.fillMaxWidth()
    Column(
        (if (onClick != null) base.gummy(onClick = onClick) else base)
            .glass(RoundedCornerShape(26.dp), color).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) { content() }
}

@Composable
private fun Bars(values: List<Int>, labels: List<String>, highlight: Int) {
    val max = (values.maxOrNull() ?: 0).coerceAtLeast(1)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if (values.size > 7) 2.dp else 8.dp)) {
        values.forEachIndexed { index, value ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(6.dp)).background(Hairline),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        Modifier.fillMaxWidth().height(56.dp * (value.toFloat() / max))
                            .background(if (index == highlight) Label else Soft)
                    )
                }
                Text(labels[index], style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
private fun MatchPanel(viewModel: AppViewModel) {
    val context = LocalContext.current
    var friend by rememberSaveable { mutableStateOf("") }
    Card("Seberapa cocok selera kalian?") {
        Text("Kirim kodemu ke teman, lalu tempel kode teman di sini.", color = Soft)
        Button(
            onClick = {
                val send = Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, viewModel.tasteCode())
                context.startActivity(Intent.createChooser(send, "Bagikan kode"))
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Bagikan kode saya") }
        OutlinedTextField(friend, { friend = it }, label = { Text("Kode teman") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)
        if (friend.isNotBlank()) Text(viewModel.compareTaste(friend), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun TogetherPanel(viewModel: AppViewModel) {
    var code by rememberSaveable { mutableStateOf("") }
    Card("Putar lagu yang sama, bareng teman") {
        when {
            !viewModel.cloudAvailable -> Text("Fitur ini butuh Firebase. Lihat README untuk memasangnya.", color = Soft)
            viewModel.email == null -> Text("Masuk ke akun dulu lewat Pengaturan.", color = Soft)
            viewModel.room != null -> {
                Text(if (viewModel.hosting) "Kamu tuan rumah. Kode ruang:" else "Kamu bergabung di ruang:", color = Soft)
                Text(viewModel.room.orEmpty(), style = MaterialTheme.typography.displaySmall)
                OutlinedButton(onClick = viewModel::leaveRoom, modifier = Modifier.fillMaxWidth()) { Text("Keluar dari ruang") }
            }
            else -> {
                Button(onClick = viewModel::createRoom, modifier = Modifier.fillMaxWidth()) { Text("Buat ruang") }
                OutlinedTextField(
                    code, { code = it.uppercase().filter { c -> c.isLetterOrDigit() }.take(6) },
                    label = { Text("Kode ruang teman") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { viewModel.joinRoom(code) }, enabled = code.length == 6, modifier = Modifier.fillMaxWidth()
                ) { Text("Gabung") }
            }
        }
    }
}

@Composable
private fun SettingsPanel(viewModel: AppViewModel) {
    val context = LocalContext.current
    val email = viewModel.email
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card("Akun") {
            when {
                !viewModel.cloudAvailable -> Text(
                    "Mode lokal aktif. Login dan cadangan tersedia setelah Firebase dipasang.", color = Soft
                )
                email == null -> LoginForm(viewModel)
                else -> {
                    Text(email + if (viewModel.admin) " (Administrator)" else "", color = Soft)
                    Button(onClick = viewModel::backup, enabled = !viewModel.busy, modifier = Modifier.fillMaxWidth()) {
                        Text("Cadangkan ke akun")
                    }
                    Button(onClick = viewModel::restore, enabled = !viewModel.busy, modifier = Modifier.fillMaxWidth()) {
                        Text("Pulihkan dari akun")
                    }
                    OutlinedButton(onClick = viewModel::signOut, modifier = Modifier.fillMaxWidth()) { Text("Keluar") }
                }
            }
        }
        Card("Latar belakang") {
            Text("Di halaman info aplikasi, buka Baterai lalu pilih tanpa batasan.", color = Soft)
            OutlinedButton(
                onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + context.packageName))
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Buka info aplikasi") }
        }
        Text("TIMER TIDUR", style = MaterialTheme.typography.bodySmall, color = Soft, modifier = Modifier.padding(start = 16.dp))
        MenuGroup {
            val options = listOf(0, 15, 30, 45, 60)
            options.forEach { minutes ->
                MenuRow(
                    if (minutes == 0) "Mati" else "$minutes menit",
                    if (viewModel.sleepMinutes == minutes) Icons.Rounded.Check else null,
                    if (viewModel.sleepMinutes == minutes) Blue else Label
                ) { viewModel.sleep(minutes) }
                if (minutes != options.last()) HorizontalDivider(Modifier.padding(start = 16.dp), color = Hairline)
            }
        }
        if (viewModel.admin) AdminPanel(viewModel)
        Card("Tentang") {
            Text(
                "Spofy 3.0. Musik dari Audius, Internet Archive (netlabel), Radio Browser, dan YouTube. Font Inter (SIL OFL).",
                color = Soft
            )
        }
    }
}

@Composable
private fun Card(title: String, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().glass(RoundedCornerShape(22.dp)).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        content()
    }
}

@Composable
private fun LoginForm(viewModel: AppViewModel) {
    var address by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var register by rememberSaveable { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }
    val validEmail = Patterns.EMAIL_ADDRESS.matcher(address.trim()).matches()

    val context = LocalContext.current
    OutlinedButton(
        onClick = { viewModel.signInWithGoogle(context) },
        enabled = !viewModel.busy,
        modifier = Modifier.fillMaxWidth()
    ) { Text("Lanjutkan dengan Google") }
    Text("atau pakai email", style = MaterialTheme.typography.bodySmall, color = Soft)

    OutlinedTextField(
        address, { address = it }, label = { Text("Email") }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        password, { password = it }, label = { Text("Kata sandi (min. 6 karakter)") }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, "Lihat kata sandi")
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
    Button(
        onClick = { viewModel.signIn(address, password, register) },
        enabled = validEmail && password.length >= 6 && !viewModel.busy,
        modifier = Modifier.fillMaxWidth()
    ) { Text(if (viewModel.busy) "Memproses..." else if (register) "Daftar" else "Masuk") }
    TextButton(onClick = { register = !register }) {
        Text(if (register) "Sudah punya akun? Masuk" else "Belum punya akun? Daftar")
    }
    if (!register) TextButton(onClick = { viewModel.resetPassword(address) }, enabled = validEmail && !viewModel.busy) {
        Text("Lupa kata sandi?")
    }
}

@Composable
private fun AdminPanel(viewModel: AppViewModel) {
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    var song by rememberSaveable { mutableStateOf("") }
    var artist by rememberSaveable { mutableStateOf("") }
    var url by rememberSaveable { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card("Admin: pengumuman") {
            OutlinedTextField(title, { title = it.take(80) }, label = { Text("Judul") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(body, { body = it.take(500) }, label = { Text("Isi pesan") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = { viewModel.sendAnnouncement(title, body) },
                enabled = title.isNotBlank() && body.isNotBlank() && !viewModel.busy
            ) { Text("Kirim ke semua") }
        }
        Card("Admin: tambah lagu online") {
            Text("Hanya unggah musik yang hak siarnya Anda miliki.", color = Soft)
            OutlinedTextField(song, { song = it.take(100) }, label = { Text("Judul lagu") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(artist, { artist = it.take(100) }, label = { Text("Artis") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(url, { url = it }, label = { Text("URL audio (https://)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = { viewModel.addCloudTrack(song, artist, url) },
                enabled = song.isNotBlank() && artist.isNotBlank() && url.trim().startsWith("https://") && !viewModel.busy
            ) { Text("Tambahkan") }
        }
    }
}
