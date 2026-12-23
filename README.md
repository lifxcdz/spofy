# SOUNDIFY ULTRA expanded UI
Expanded Compose UI starter: Home, live-search layout, library, profile/account, settings, player, queue, playlists, downloads, equalizer, notifications and admin announcement preview. Translucent floating mini-player and iPhone-inspired floating dock with soft gray outline, light/dark toggles and page transitions.

Build: JDK 17 + Android SDK 35, `gradle assembleDebug`. Output: `app/build/outputs/apk/debug/app-debug.apk`.

Production integrations still needed: Audius repository and live UI mapping, Media3 stream player, Firebase Google Auth/Firestore, and real FCM broadcast backend. The admin page currently previews locally only. See `ADMIN_BROADCAST_SETUP.md`.
