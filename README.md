# All-in-One QR Scanner Generator (Native Android)

This repo contains a native Kotlin Android app for scanning and generating multiple 1D/2D code formats.

## Build a debug APK in Codex Cloud (one command)

Run:

```bash
./scripts/build_debug_apk_codex.sh
```

What this script does:
- Installs Android command-line tools to `/workspace/android-sdk` (if missing)
- Accepts Android SDK licenses
- Installs required packages (`platform-tools`, `platforms;android-34`, `build-tools;34.0.0`)
- Writes `local.properties` with `sdk.dir`
- Builds debug APK

Output APK:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Manual local build

```bash
gradle :app:assembleDebug
```

Release build:

```bash
gradle :app:assembleRelease
```

Release output:

```text
app/build/outputs/apk/release/app-release.apk
```
