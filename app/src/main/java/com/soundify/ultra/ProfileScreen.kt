package com.soundify.ultra

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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

@Composable
fun ProfileScreen(viewModel: AppViewModel) {
    val email = viewModel.email
    LazyColumn(
        Modifier.fillMaxSize().imePadding().padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(Modifier.fillMaxWidth().padding(top = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(92.dp).clip(CircleShape).background(Blue), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Person, null, Modifier.size(48.dp), tint = Color.White)
                }
                Spacer(Modifier.height(10.dp))
                Text(email ?: "Tamu", style = MaterialTheme.typography.titleLarge)
                Text(if (viewModel.admin) "Administrator" else "Pendengar Spofy", color = Soft)
            }
        }
        item {
            Card("Akun") {
                when {
                    !viewModel.cloudAvailable -> Text(
                        "Mode lokal aktif. Semua fitur musik tetap berjalan; login tersedia setelah Firebase dipasang.",
                        color = Soft
                    )
                    email == null -> LoginForm(viewModel)
                    else -> OutlinedButton(onClick = viewModel::signOut, modifier = Modifier.fillMaxWidth()) { Text("Keluar") }
                }
            }
        }
        item {
            Text("TIMER TIDUR", style = MaterialTheme.typography.bodySmall, color = Soft, modifier = Modifier.padding(start = 16.dp, bottom = 6.dp))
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
        }
        if (viewModel.admin) item { AdminPanel(viewModel) }
        item {
            Card("Tentang") {
                Text("Spofy 2.5. Lagu Indonesia lewat YouTube. Font Inter (SIL OFL).", color = Soft)
            }
            Spacer(Modifier.height(24.dp))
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
