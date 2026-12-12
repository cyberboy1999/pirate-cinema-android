# Pirate Cinema Android — project overview

## Release candidate — 2026-12-12

72/0.6.3-rc.7, SHA256 ae009829c4e7a37ac5f1c1c7a03cb67afd1fefe63c0d3dc07d5cd98a615e57d3. Russian TV11/11 PASS167.288s; same APK20min ArtPlayer PASS40samples/1wrap/0bad samples. API35 phone8/8; Rust/npm audits0known vulnerabilities with chrono maintenance warning. Final evidence and open coverage: [RU/EN release notes](RELEASE_ANDROID_0.6.3-rc.7.md). Older checkpoints below are historical and superseded.

## Historical audit — 2026-12-09

Published prerelease: 0.6.3-rc.4. Local candidate: 71/0.6.3-rc.6, signed with the same permanent identity. Favorites and Watch later are implemented as two local hash lists in one collections key. Backup schema3 includes lists; schemas1/2 remain readable without replacing current lists. Export and safety snapshots share currentBackup(), and schema3 restore only changes React state after transactional storage succeeds. Current source audit and missing Desktop capabilities: [ANDROID_AUDIT_2026-12-09.md](ANDROID_AUDIT_2026-12-09.md). RuTube now reuses the generation request guard (exact URL mode), invalidates input edits/unmount, binds playlist identity to accepted results, and closes its modal before parent navigation. Payload LRU remains disk-backed and bounded to 384 MiB. Historical isolated .dev instructions below are not the current TV test mode: signed-main instrumentation requires explicit releaseTarget=true and is removed after testing.

## Active production-readiness work (2026-12-04)

Physical TV access was authorized on2026-12-05. Tanix W2 ARMv7 QA uses an isolated .dev package; local emulator QA uses an isolated Android Studio emulator (`emulator-5580`, API 37, x86_64, 16KiB pages). The user subsequently authorized publication: 0.6.3-rc.2 is a prerelease, while stable remains 0.6.2. Current follow-up fixes are not yet published.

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

### Follow-up, 2026-12-05
HLS uses the pinned default loader with a narrow correction for Capacitor's local
GET-proxy response URL. Relative playlists and segments resolve against the
upstream URL; ordinary response URLs (including redirects) remain intact.
Reproduced on Tanix before the fix; owned HLS decoding and gear selection passed
for two quality variants, two audio tracks and WebVTT subtitles after the fix.
The catalog has bounded two-attempt retries and a screen-lifetime cancellation
signal. Actual catalog cards passed on the TV; this does not guarantee every
external-network request. See ANDROID_TASKS.md for release blockers.

Voice search uses Android SpeechRecognizer with runtime RECORD_AUDIO permission and no new dependency. Recognized text populates the search field without submitting; cancellation preserves the query. The system provider may use online recognition.

Voice input update: direct SpeechRecognizer replaces the previous recognition
Activity chooser. Uses Android's configured default RecognitionService, requests
RECORD_AUDIO only on button activation, keeps the UI in app, supports cancel,
30s deadline and cleanup on stop/destroy. No bundled speech model or library.
System service may use network; app does not force an offline-only provider.

Episode selection is an explicit modal focus scope, overriding floating stream
actions. Stream payload cache is removed on first engine initialization and
after engine shutdown, with canonical-path confinement. History/metadata and
torrent definitions are retained; force-stop cleanup occurs on next launch.

Android TV episode picker uses an app-rendered listbox because the native WebView
select popup on Tanix did not visibly highlight its focused row. Selected entry
has a checkmark; focus has accent background and contrasting text. Phone keeps
the native select. Back closes only the list and restores trigger focus.

Torrent import starts paused: the HTTP API now maps its paused
query parameter to librqbit AddTorrentOptions; mobile magnet and torrent imports
request it. Metadata is resolved first; ExternalPlayer selects one file and starts
it only when playback is requested. This prevents a large multi-file collection
from downloading all episodes while the user is still choosing a file.

Root Back explicitly finishes MainActivity and stops TorrentService only when finishing; HOME/configuration changes retain it. Native Back dispatches a bubbling cancelable event from document so window capture handlers can cancel before page bubble navigation. Binary torrent uploads use File because Capacitor does not preserve ArrayBuffer bodies. Verification checkpoint: docs/RELEASE_ANDROID_0.6.3-rc.4.md.

Build-tool security follow-up: scoped Capacitor CLI transitive overrides remove32 full-tree npm advisories (production-only scan had0). Frozen install, CLI CJS API smoke, sync and release build pass; APK and WebView JS hashes unchanged. See ANDROID_DEPENDENCIES_QA_2026-12-09.md. This does not certify Rust/Maven advisories.

Final rc.6 physical verification:5/5 short tests57.2s plus signed-main20minute ArtPlayer soak1/1 PASS1237.419s incl preparation/Back. Installed APK hash verified, test package removed. See ANDROID_COLLECTIONS_QA_2026-12-09.md for loop/mute/cache/resource scope and remaining unverified phone/network/disk-full/speech scenarios.

rc.7 resumed2026-12-11 after user stop: docs/ANDROID_PHONE_RC7_QA_2026-12-11.md records prior phone coverage and pending final theme/TV/video checks. Existing rc.6 soak is not rc.7 certification.

2026-12-11 Rust hardening: seven RustSec vulnerabilities resolved in Cargo.lock; uTP0.7 vendored solely to upgrade ringbuf0.5.3. Root tests3/3 PASS, audit zero vulnerabilities with remaining chrono maintenance warning. Android rebuilt-candidate checks pending; previous rc7 APK is stale. See ANDROID_RUST_SECURITY_2026-12-11.md.

2026-12-12 resumed after host interruption. Installed final rc7 APK verified byte-for-byte (ae009829...). Prior final soak stopped at753.038s without completion and is NOT a20min PASS. Full11-case Russian TV regression with20min soak restarted. No release published yet.

2026-12-12 published v0.6.3-rc.7 prerelease from5af04bd with APK, SHA256SUMS and licenses. GitHub asset digest exactly matches tested ae009829...; stable0.6.2 retained. Release: https://github.com/cyberboy1999/pirate-cinema-android/releases/tag/v0.6.3-rc.7 .

2026-12-12 active rc8: playbackError maps native failures to RU/EN recovery messages; DesktopPlayer adds explicit Retry and distinguishes fatal network errors; rebuilds owned player/HLS from retained position, guarded until initial seek succeeds. SystemPlayer handles active cancelled preparation instead of indefinite spinner. Current version73/rc8, no build/device PASS yet; rc7 is published. Review caught pre-ready zero-position reset, corrected with positionReady guard; regression pending.

rc8 verification update: baseline on published rc7 FAILED50.852s with the expected incorrect unsupported-format alert after injected fatal HLS network error (real local decoding/menu tests precede it). HlsPlaybackTest now targets owned local fixture plus known public Sintel shell, explicitly supports signed-main guard and safely reloads/restores history on cleanup. Earlier failure masked by cleanup was fixed in test harness; raw receipt retained. Retry is owned by SystemPlayer (fresh resolve/prepare/key), not a child-only URL reload. New release build in progress.

Final rc8 candidate SHA256 cd8260a5de87d3648e8c83cf5ea05f99a265088bdf2cf72e8f04e5cf59be02ad. Signed build/lint/16KiB verification PASS; final12-case Russian TV suite+20min active and9-case API35 debug phone suite active. Watchdog uses monotonic performance time; quality uses nextLevel to avoid flushing the currently playing fragment. Earlier intermittent quality stalls retained as failures, not claimed hardware root cause resolved. Final HLS standalone prior clock-only edit PASS76.676s; final HLS first suite case also PASS, remainder pending.

Resumed after approval-review usage-limit failure. The rejected keyboard edit had NOT executed; now implemented native PlatformTools.hideKeyboard with shared dismissKeyboard on explicit Search/RuTube forms. Typecheck/61Node pass; debug build and phone revalidation active. HLS fixture native preparation is redirected to owned loopback media rather than public torrent peers, avoiding an unrelated network dependency in this isolated test. Previous final cd826... TV suite12/12 incl20min PASS1443.721s; new keyboard build must be verified separately. rc8 not published.

Final keyboard candidate d436c183...: API35 debug phone9/9 PASS240.855s, including explicit IME dismissal and owned HLS retry/watchdog with instrumentation-assets preparation. TV final12-case rerun active. Native helper reviewed, no important findings. Earlier phone failures (IME dismissal and unrelated public-peer preparation) retained; HLS fixture preparation now targets the same owned loopback media as decoding. No new release published yet.

Final rc8 gate: signed d436c183... TV12/12 PASS200.498s; same-source API35 debug9/9 PASS240.855s; typecheck/61Node/fresh npm audit PASS. APK ZIP contains no HLS instrumentation fixtures; includes ARMv7/ARM64 and x86_64. Prior cd826...20min result remains explicitly separate. Publishing prerelease, stable0.6.2 unchanged.

Published v0.6.3-rc.8 prerelease from67b4e4a. GitHub API confirms uploaded APK digest sha256:d436c183268cf4926dbeeccba8ba5770ead277a4231600802817ce68a6c71ff8. APK/checksums/licenses/RU-EN notes available; stable0.6.2 retained.

Final published rc8 binary soak PASS1219.049s,40samples/1171.958s timeline/1wrap/0bad. Additional API35 tests: native background +10quality cycles2/2; HLS lifecycle/orientation+10cycles+retry1/1; actual emulator network loss/recovery realtorrent1/1; storage/nopeer/cleanup/exit5/5. Physical phone absent; stable gate report ANDROID_STABLE_GATE_2026-12-12.md. Public APK unchanged; test-only changes independently reviewed.

TV follow-up2/2 PASS93.054s:10actual HLS quality switches+retry/watchdog and native background release/resume. Final binary unchanged. rc8 release notes updated with fresh QA report; stable promotion blocked by unavailable physical-phone coverage and unverified uncached network rebuffering.

Physical-phone gate: Infinix Android16/API36 clean signed rc8 install/hash match; full13/13 PASS206.542s, actual lock/unlock, rotate, native result via production bridge,10quality switches, realtorrent. Extra unbuffered HTTP503 HLS1/1 PASS6.207s; storage/exit5/5 PASS4.957s; magnet metadata+restart restoration PASS. Replaced incompatible ActivityScenario result trampoline with equivalent production-bridge assertions; test-only changes. See ANDROID_PHYSICAL_PHONE_QA_2026-12-12.md. Physical handoff requires independent USB transport, still open.
