# Spofy 3.0

Pemutar musik Android (Kotlin, Jetpack Compose, Media3).

## Fitur
- Tampilan terang bergaya iOS dengan panel kaca
- Lagu Indonesia di Beranda dan tab Indo (per genre dan pencarian) lewat pemutar resmi YouTube;
  tidak memutar di latar belakang. API key tertanam di `YouTube.kt`: jaga repository tetap private.
- Lagu dari Audius, netlabel Internet Archive, dan radio Indonesia (bisa di latar belakang)
- Profil: menit harian, streak, grafik pekan, kilas balik, pola dengar, Tebak Lagu, Titik Temu
- Dengar Bersama dan cadangan akun (butuh Firebase; pasang ulang rules)
- Putar di latar belakang dengan kontrol notifikasi dan layar kunci
- Acak, ulangi, geser posisi, timer tidur
- Lagu disukai, playlist, riwayat, pencarian dan filter
- Opsional (Firebase): akun email, pengumuman, katalog lagu online, panel admin

## Build di GitHub
1. Buat repository baru, unggah SEMUA isi ZIP (termasuk folder `.github`).
2. Buka tab Actions, pilih "Build Spofy APK", lalu Run workflow.
3. Unduh artifact `Spofy-debug-apk`, ekstrak, pasang `app-debug.apk`.

Firebase tidak wajib: tanpa konfigurasi, aplikasi berjalan dalam mode lokal.

## Memasang Firebase (opsional)
1. Buat proyek di https://console.firebase.google.com, tambah aplikasi Android `com.soundify.ultra`.
2. Simpan `google-services.json` ke folder `app/`, atau tempel isinya ke secret GitHub `GOOGLE_SERVICES_JSON`.
3. Aktifkan Authentication (Email/Password), Cloud Firestore, dan Realtime Database.
4. Tempel `firestore.rules` dan `database.rules.json` ke tab Rules masing-masing.
5. Jika Realtime Database bukan di us-central1, isi `DATABASE_URL` di `Cloud.kt`.
6. Untuk akun admin, jalankan `tools/set-admin.js`, lalu keluar dan masuk lagi di aplikasi.

Jangan pernah mengunggah file service account ke repository atau memasukkannya ke APK.

APK yang dihasilkan adalah build debug, ditandatangani dengan `app/debug.keystore` yang ikut di repository. Gunakan repository **private**, dan buat kunci rilis sendiri sebelum menyebarkan aplikasi.

## Login Google
1. Firebase, Project settings, aplikasi Android: tambahkan SHA-1 dari `app/debug.keystore`
   (`keytool -list -v -keystore app/debug.keystore -storepass android`).
2. Authentication, Sign-in method: aktifkan Google.
3. Unduh ulang `google-services.json`.
