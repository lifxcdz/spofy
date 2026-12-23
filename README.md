# Spofy Organized Full UI

Android Kotlin + Jetpack Compose starter dengan navigasi rapi dan UI terstruktur.

## Fitur UI
- Beranda, Cari, Koleksi, Akun
- Mini-player dan kontrol play/pause demo
- Daftar lagu demo, playlist lokal in-memory, antrean
- Profil, login demo, edit profil
- Pengaturan tema gelap dan toggle notifikasi
- Halaman notifikasi dan admin pengumuman lokal demo
- Download, equalizer, about placeholder

## Build
Buka folder ini di Android Studio lalu Sync Gradle dan Build APK.

## Penting
Ini starter UI, bukan layanan musik produksi:
- Login masih lokal/demo; belum Google Sign-In atau Firebase Auth.
- Lagu/streaming masih data demo; belum memakai katalog atau API musik.
- Admin announcement tersimpan dalam state aplikasi saja; broadcast ke semua user perlu backend aman, admin role, dan FCM.
- Download/equalizer screen saat ini masih placeholder.
