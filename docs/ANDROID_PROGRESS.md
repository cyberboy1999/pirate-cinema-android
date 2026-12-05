# Android production readiness — 2026-12-04

## Active constraints
- 2026-12-05: user explicitly authorized access to the powered-on TV box. Target serial `192.168.3.142:5555`; preserve user data, prefer the isolated `.dev` package for destructive test scenarios.
- Desktop repository is read-only reference. No push or release publication in this task.
- Preserve existing signing identity, local data, ARMv7 and 384 MiB sparse LRU.

## Baseline
- Source: `eb0fe4d`, branch `codex/android-production-readiness`; pre-existing untracked `handoff.md` preserved.
- `build-debug.ps1`: PASS, 34 Node tests, TypeScript, Vite/Capacitor sync, ARM64/ARMv7/x86_64 Rust build and assembleDebug.
- Existing player is native Media3 1.9.4; extend it, do not introduce a second player.

## Current work
2026-12-05: Replacement physical suite passed10/10 in118.045s after removing unused FFmpeg bridge/dependencies. Native5/5, search2/2, storage/readiness2/2, delayed-HTTP cancellation1/1. Node34/34. Source regex assertions were updated for request generation parameters; no test disabled to hide failures. Compile/lint passed.

scrcpy singleton uses C:/adb_run/scrcpy, software c2.android.avc.encoder, 1280x720 window. The device encoder only emits398x224 despite its1920x1080 display: use direct ADB screenshots for sharp layout evidence. Do not start a second scrcpy.

Sintel public torrent is added to `.dev` library, hash08ada5a7a6183aae1e09d831df6748d566095a10, file5 selected. Forward tcp13031 ->3030. Correct CLI activity component: com.piratecinema.app.dev/com.piratecinema.app.MainActivity.

COMPLETED PASS: actual Media3 20-minute soak using updated TorrentSoakTest with `-e soak true -e source http://127.0.0.1:3030/torrents/08ada5a7a6183aae1e09d831df6748d566095a10/stream/5`. It measures rendered frames/timeline, PSS, CPU, payload allocation. Read release-local/qa-soak-2026-12-05.txt / TestRunner log for progress. Final result OK(1test), peakPSS231859KiB, payload129335296bytes.

APK incremental ZIP still contains ~46MiB unused gaps after dependency removal (87,082,075 bytes vs40,598,573 live entry bytes; no FFmpeg entries remain). Perform a clean app packaging build later to remove gaps; do not modify installed APK mid-soak.
Historical Tanix results remain in ANDROID_AUDIT_2026-12-03.md and do not count as verification of new changes.

## Next
Reproduce and fix player lifecycle errors; add instrumented regressions. Then navigation/search races, history, parity gaps and UI, followed by build/lint/security and local emulator playback/soak. Update QA evidence after every tested batch.

## Current continuation — player/catalog/settings
- Latest user authorized ArtPlayer transfer, desktop/AppleTV styling, a catalog, compact settings, sharper scrcpy and HDMI1440p60 after playback test. See ANDROID_PLAYER_CATALOG_QA_2026-12-05.md for exact evidence and limits.
- ArtPlayer soak RUNNING in instrumentation session30378; started device13:07:53, expected completion13:27:54 plus final fullscreen/back checks. Do not reinstall/start another instrumentation or change HDMI until finished. Source Russian labels and browser-origin guard are host-only until next install.
- Current single scrcpy: official3.3.4 in local-builds/scrcpy-amlogic; real1280x720 confirmed, PID12968 at last check (re-query before process actions). Original adb_run untouched.
- Settings/TV/history/native track tests have passed. Latest host Node45/45, Rust3/3. Clean APK packaging reduced debug APK from87MB to~41MB.
- Next: final soak result; build/install origin+RU labels; physical ArtPlayer/Origin regressions; HDMI1440p60 and layout check. No publishing authorized.

## Resume correction
ArtPlayer20-minute playback assertions completed (peak app PSS252251KiB), but final fullscreen Back assertion FAILED; the entire instrumentation run is not PASS. Added a500ms fullscreen-exit debounce to prevent one Back gesture closing both fullscreen and the player. This change requires physical regression. Previous process IDs/sessions are historical, not running after PC restart. ADB was empty on resume; reconnect attempted. HDMI1440p60 is authorized but not yet set. Signed local APK exists but predates this debounce; rebuild before delivery. No publication.

## Root HDMI result
Root uid0 available. Kernel log explained prior ignored writes: enable display/debug to set voutmode. Setting /sys/class/display/debug=1 then mode=2560x1440p60hz succeeded; restored debug=0 afterward. vinfo confirms2560x1440, sync2997/50 (~59.94Hz), HDMI ready1. Android compositor/screencap remains1920x1080; wm size override did not stick. This is actual HDMI1440p output with1080p UI composition, not native1440p application rendering. Reboot persistence not verified or configured; original1080p60 mode saved at /data/local/tmp/pc-original-display-mode. No firmware/bootloader/security-policy modifications.

Reboot verification: user authorized reboot; boot_completed=1. HDMI reverted to1080p60hz; vinfo1920x1080 and wm physical1920x1080. The manual1440p mode is NOT persistent. Launched isolated .dev app: actual1920x1080 screenshot release-local/pc-reboot-check.png shows rendered home, engine ready, two restored torrents and saved playback position. No claim of native1440p UI.

## Release gate 2026-12-05
User explicitly authorized GitHub release publication in latest request; previous no-publication constraint is superseded. Target prerelease0.6.3-rc.2/versionCode67; stable0.6.2 must remain latest stable. Full physical batch13/14 passed; cancellation fixture collided with running engine3030. Test now stops only isolated .dev owned engine before binding. Final ArtPlayer+cancel regressions running; do not publish before their results. Local API on physical device: allowedOrigin200, foreignOrigin403. JS dependency audit zero advisories. Remaining unverified scenarios explicitly in bilingual release notes; not a stable certification.
