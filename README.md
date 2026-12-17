# First4u Android TV V1

Private Android TV player starter project (Kotlin, native Android Views, Media3).

## Build
1. Install Android Studio with Android SDK 35 and JDK 17.
2. Open this folder as a Gradle project; allow Android Studio to sync dependencies.
3. Select **Build > Build APK(s)**. Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.
4. Install on Android TV using ADB (`adb install -r app-debug.apk`) or a trusted file transfer method.

## Implemented
- TV launcher entry, landscape dark interface, focusable remote-control buttons.
- QR pointing to `https://first4u.xyz/activate?device=...` and pseudonymous device ID.
- HTTPS M3U download, basic EXTINF parsing, channel list and Media3 playback.
- Editable virtual MAC and HTTPS portal URL stored locally.

## Not implemented (do not represent as functional)
- Server-backed licence validation, pairing, expiry, admin panel, website deployment.
- MAC/Portal protocol login and channel loading. Requires specification and authorization.
- EPG, VOD categorization, favorites, comprehensive TV UI, secure credential vault.

## Production security notes
- The QR URL is only a placeholder until the domain hosts a working backend. Use short-lived pairing tokens instead of trusting a device ID alone.
- Add authenticated server-side licensing, TLS, revocation, rate limiting, and server-side validation.
- Do not store IPTV credentials in plaintext preferences. Use Android Keystore-backed encryption.
- Playlist fetching is limited to HTTPS and 2 MB of text; for production, enforce safe URL validation, download limits and playlist pagination.
- The app ships without streams or channels. Use only sources you are authorized to access.

This is source code, not a compiled or tested APK. No Android SDK/build environment was available to validate compilation here.
