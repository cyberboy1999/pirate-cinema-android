# Pirate Cinema Android — project overview

## Active production-readiness work (2026-12-04)

Physical TV access was authorized on2026-12-05. Tanix W2 ARMv7 QA uses an isolated .dev package; local emulator QA uses an isolated Android Studio emulator (`emulator-5580`, API 37, x86_64, 16KiB pages). No push or release publication is authorized for this work.

The Media3 Activity owns and dismisses its error dialog with its lifecycle, preserves fullscreen state through recreation, clears keep-screen-on while paused/stopped, and offers external-player fallback. ExternalPlayer preparation is single-worker and cancellable; SystemPlayer invalidates stale async completions when its screen changes. Check ANDROID_PROGRESS.md, ANDROID_TASKS.md, ANDROID_QA.md and DESKTOP_PARITY.md for current scope and actual evidence.

2026-12-03: Tanix W2 requires an updated Android System WebView (84 showed a
black screen; 158 renders the UI). D-pad candidate selection now prioritizes
overlapping rows/columns, so Right from Russian selects English rather than
the wide Start button below it.

TV follow-up: focus uses one accent outline without scale or shadow; anchored
buttons retain absolute positioning. Search results and long TV pages flex
within the viewport. Android text editing retains arrow keys for cursor and
selection; fields return to TV read-only focus on blur. System keyboard opening
and text retention were checked on Tanix; native clipboard paste also passed instrumentation.

## Scope

This repository contains the standalone Android phone, tablet and Android TV
application. It is local-first and does not require TorrServer, Electron or MPV. ArtPlayer/hls.js were reintroduced by explicit user request on2026-12-05 for browser-compatible streams; native Media3 remains the fallback.

## Runtime architecture

1. React renders the phone and TV interfaces inside a Capacitor WebView.
2. Capacitor plugins bridge the UI to the Android foreground service.
3. Rust JNI embeds librqbit for magnet and `.torrent` processing.
4. A loopback-only HTTP Range endpoint exposes the selected torrent file.
5. ArtPlayer/hls.js render browser-compatible streams; native Media3 handles other containers/codecs and embedded tracks. The system player chooser remains available.
6. One Cinemeta catalog client supplies movies/series, genre/rating collections, bounded24-hour cache and offline fallback; disabling metadata also disables the catalog.

Torrent state, per-file playback history and the sparse 384 MiB LRU cache remain
on the device. Cinemeta metadata is enabled by default and can be disabled.
TVmaze access requires separate consent.

## Source layout

- `app/mobile/` — Android UI, search, metadata and system-player integration.
- `mobile/` — Vite entry point and global styles.
- `android/app/` — Android application, service, plugins and UI tests.
- `android/rust/` — JNI bridge and embedded torrent runtime.
- `android/vendor/librqbit/` — pinned librqbit 9.0.1 source.
- `tests/` — Node unit and integration tests.
- `scripts/` — release and license-generation helpers.

## Supported release targets

The public release APK contains ARM64 and ARMv7 native libraries. Debug builds
also contain x86_64 for Android emulators. Version `0.6.1` is the initial release
of this standalone repository.

## Verification

```powershell
pnpm install --frozen-lockfile
pnpm run mobile:typecheck
pnpm test
pnpm run android:sync
cd android
.\gradlew.bat test lint assembleDebug
```

The self-contained local checkout can run `.\build-debug.ps1`. A signed release
is produced with `.\build-release.ps1`; signing credentials must stay outside
Git and are supplied through environment variables or the ignored `_secrets`
directory.

## Release policy

- update the version in `package.json` and `android/version.properties`;
- run the complete debug and signed-release verification;
- verify the APK certificate, ABI set, alignment and SHA-256 file;
- create a Git tag named `v<version>`;
- attach the APK and `SHA256SUMS` to the matching GitHub Release;
- never commit APKs, signing keys, caches, databases or torrent payloads.


Current player/catalog/settings evidence: [2026-12-05 QA](ANDROID_PLAYER_CATALOG_QA_2026-12-05.md).
