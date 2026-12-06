# Android QA — production-readiness work

## Baseline, 2026-12-04
| Check | Result | Evidence |
| --- | --- | --- |
| TypeScript | PASS | build-debug.ps1 |
| Node suite | PASS | 34/34 |
| Debug APK + Rust ARM64/ARMv7/x86_64 | PASS | Gradle assembleDebug, 24s |
| New changes on physical TV box | BLOCKED | User explicitly postponed all access |
| New changes on emulator | NOT TESTED | Isolated emulator being prepared |
| Network recovery / 20-minute playback / resource measurements | NOT TESTED | Must record actual measurements, not infer from compilation |

No device or codec support claim may be inferred from these build results.

## Tanix physical run — 2026-12-05
- User authorized testing. Target: Tanix W2, Android 11/API30, ARMv7, 1920x1080, density320. Original signed package remains untouched; `.dev` debug package is updated without clearing its data.
- Initial native playback/options/search/media batch: 9/10 PASS in70.527s. Native player 4/4 (rendered MP4, pause/seeking/release, error lifecycle, recreation, aspect + stable episode ID), search2/2 (including corrupt-candidate protection).
- The remaining failure exposed an obsolete arm64-only FFmpegKit bridge (`libffmpegkit_abidetect.so` absent on ARMv7). Source review confirmed no app/mobile JS caller; Media3 already handles active playback and HLS. Removed unused bridge/registration/dependencies; kept storage/readiness regressions and replaced obsolete bridge tests with native error-to-external fallback/resume coverage. No reachable playback feature is disabled.
- Independent review identified cancellation during HTTP I/O could still reach `/start`. Added generation checks between mutations/polls, active-connection disconnect and an actual loopback-HTTP cancellation regression.
- Candidate without obsolete runtime: BUILD/lint PASS; replacement physical batch PASS10/10 in118.045s: native5/5 including external fallback with15s resume, search2/2, storage/readiness2/2, real delayed-HTTP cancellation1/1. This replaces obsolete FFmpeg-generation checks with tests of the active playback path.
- Native 20-minute Sintel loopback torrent soak: PASS1/1; log release-local/qa-soak-2026-12-05.txt. Do not mark PASS until the explicit final assertion.

## Emulator baseline / reproduced defect
- Dedicated `PirateCinema_QA`, serial `emulator-5580`, API 37, x86_64, 16,384-byte pages. Uses Android Studio's installed image, separate writable data directory. No remote device commands issued.
- `NativePlayerTest.errorDialogDetachesWhenActivityStops`: FAIL before fix (50.663s). Actual missing-file playback opened an error dialog; moving Activity to CREATED left its window attached. This confirms lifecycle cleanup defect rather than an inferred warning.
- After implementation, TypeScript + 34 Node tests, debug builds for all ABIs, debug instrumentation APK, app lint and Gradle unit-test tasks: PASS. Note Gradle's existing Java unit-test task has no source tests; this is not counted as coverage.
- After fix: `NativePlayerTest` PASS 3/3 in 18.739s on emulator. The dialog detached onStop; owned H.264/AAC MP4 produced rendered frames, paused, sought both directions, resumed and released its player; Activity recreation retained the paused position.

## Player/catalog/settings follow-up
See [2026-12-05 report](ANDROID_PLAYER_CATALOG_QA_2026-12-05.md) for latest45Node/3Rust, physical track/settings/ArtPlayer/navigation passes and currently running ArtPlayer soak. Historical passes do not certify the current APK for public release.

## Signed-target diagnostic mode — 2026-12-06
Gradle `-PpirateDeviceTests :app:assembleReleaseAndroidTest` builds an instrumentation
APK targeting the normal package (requires the existing release signing variables).
Verify its certificate matches android/release-certificate.sha256 before install.
Run DesktopPlayerUiTest with explicit `-e realTorrent true -e releaseTarget true`;
add `-e endProbe true` for a verified end-to-start wrap, or `-e artSoakSeconds 1200`
for the long run. It updates the owned Sintel playback history. It is not a new
launcher variant. Remove com.piratecinema.app.test after testing.
The long test syncs a bounded event/sample log to the app external-files directory
art-soak-trace.jsonl every30seconds. Keep traces in ignored release-local; never
publish local playback traces as release assets. Null JS/video samples now report
a precise diagnostic failure instead of an unrelated JSONArray exception.
Current rc.3 end-wrap regression on signed Tanix main passed1/1,34.047s.
