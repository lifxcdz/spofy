# SOUNDIFY ULTRA

Android native music player starter project (Kotlin + Jetpack Compose), with iPhone-inspired light UI, Audius API repository scaffold, Google/Firebase integration placeholders, and GitHub Actions APK build.

## Requirements
- Android Studio (recent stable)
- JDK 17
- Android SDK (compile/target SDK 35)
- An Audius API app/client configuration if required by the current API docs
- Firebase project and `google-services.json` for Google login/cloud features

## Build
Open this project in Android Studio and sync Gradle.

Debug APK:
```bash
./gradlew assembleDebug
```
APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## GitHub Actions
Workflow `.github/workflows/android.yml` builds the debug APK and uploads it as an artifact.

## Notes
This is a starter implementation, not a complete commercial streaming service. Audius catalog availability varies; only tracks authorized and available through the provider can be played. Google login and Firestore require Firebase setup. Add `google-services.json` to `app/` and enable Google Authentication in Firebase Console.
