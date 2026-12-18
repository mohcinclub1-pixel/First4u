# First4u Pro V2 - UI Preview

This is a **buildable source-code update** to the First4u V1 GitHub project. It is not a finished IPTV app or compiled APK.

## Delivered
- First4u Pro application label and electric-blue, dark Android TV dashboard with focus highlighting.
- Live TV M3U player carried forward from V1.
- Navigation entries for Movies, Series, Xtream, Stalker, Local Setup and Online Activation.
- Stalker URL + virtual MAC settings (no Stalker login yet).
- Xtream server and username settings (no login or catalog yet; password is not stored).
- Local activation QR displays the TV's Wi-Fi/Ethernet IPv4 address and app device ID.
- Fixed V1 Kotlin compilation error (`isFillViewport`).

## Still to build
- Actual local-IP HTTP pairing server and secure QR session (the QR currently shares device details only).
- Stalker/Ministra authorized portal authentication, channel listing and playback.
- Xtream API authentication, VOD and series catalogs.
- Secure encrypted credential storage, server-side licensing and TV UI polish.

## Update your GitHub repo
Extract the ZIP and upload the **contents** of `First4u/` to the root of your repository, replacing existing files. Keep your existing `.github/workflows/android.yml` workflow unchanged. Commit to main; Actions will build `assembleDebug`. Download the APK from the successful run's Artifacts.

Use only IPTV services you are authorized to access. The MAC is a virtual profile value, not a guarantee of hardware MAC access.
