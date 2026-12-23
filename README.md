# Spofy Android

## Setup Firebase
1. Create a Firebase project at https://console.firebase.google.com/.
2. Add an Android app with package name `com.soundify.ultra`.
3. Download `google-services.json` and place it in the `app/` folder.
4. In Firebase Authentication, enable Email/Password.
5. Create Cloud Firestore and Realtime Database.
6. Set the database URL in `app/src/main/java/com/soundify/ultra/MainActivity.kt` if your Realtime Database is not the default region:
   `FirebaseDatabase.getInstance("https://YOUR-PROJECT-default-rtdb.REGION.firebasedatabase.app")`

## Build
Open with Android Studio or push to GitHub and run Actions → Build Spofy APK.
The APK is a debug build for testing. For public release, configure signing securely with GitHub Actions secrets.

## Important security
The included admin screen is a starter UI, not protected authorization. Do not publish broadcast writes until Firebase rules enforce an admin custom claim or another trusted server-side authorization check. Never put service-account private keys in the APK.

## Current scope
Firebase email/password auth, Firestore user profile record, Realtime Database announcement write starter, Compose navigation and UI shell. Track rows are sample UI; streaming/catalog/music rights and production playback backend are not included.
