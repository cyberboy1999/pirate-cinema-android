# Android player, catalog and settings — 2026-12-05

## Implemented

- User explicitly requested ArtPlayer again on 2026-12-05. AGENTS.md was updated accordingly. ArtPlayer 5.4.0 and hls.js 1.7.3 are exact copies of the desktop assets, bundled offline with license notices. No desktop build or desktop source edit.
- MP4/WebM and supported HLS use ArtPlayer. MKV/AVI/TS/WMV default to native Media3; ArtPlayer does not add codecs to WebView. Android and external-player fallback retain the last reported position.
- Gear menu: episode/file with stable identifiers, HLS quality variants, audio/subtitle variants, speed/aspect and native/external fallback. Unsupported embedded browser tracks route to Media3. No invented transcoded quality levels.
- Media3 gear: supported audio tracks, subtitles including Off, file/episode, actual video tracks, Fit/Stretch/Zoom and external chooser. Track parameters survive Activity recreation.
- Graphite surfaces and gold #f5c451 follow desktop tokens; phone navigation and TV D-pad targets remain. Playback has a separate back-stack screen, title above video and description below it.
- Compact settings: playback, language/screen mode, Cinemeta, expandable storage/backups and diagnostics, updates and destructive history action. Two columns on TV, one on phones. No editable fake server address.
- Cinemeta catalog replaces the old popular request path: movies/series, genres and popularity/rating, max100 titles per collection, 24-hour TTL, six cached collections, duplicate-request coalescing and offline cache. Selecting a card searches torrents; Cinemeta does not serve the videos. Metadata opt-out removes the catalog.
- Search normalizes Cyrillic/whitespace, ignores obsolete responses/errors, coalesces identical requests and keeps a bounded memory cache. Last-good torrent search index survives failed compaction/downloads.
- History mutations persist before changing UI; storage-full failures preserve the previous history. Background metadata lookup no longer opens TVmaze consent dialogs.

## Evidence on Tanix W2 / Android11 / ARMv7

Only the isolated com.piratecinema.app.dev profile was updated; original signed app and data were preserved.

| Check | Result | Evidence |
| --- | --- | --- |
| TypeScript | PASS | mobile:typecheck |
| Node | PASS45/45 | release-local/node-current.log |
| Rust offline locked | PASS3/3 | release-local/rust-current.log; includes loopback start/stop and index safety |
| Build + lint | PASS | release-local/build-ui-tests.log; three native ABIs built, no lint errors; warnings remain |
| Native lifecycle/search/cancellation batch | 8/9 initially | New track test initially used unnormalized language label; eight other tests passed |
| Actual MKV audio/subtitle gear and recreation | PASS1/1 after test-label correction | qa-real-tracks.txt; two AAC tracks plus embedded SRT; Russian selected, subtitle on/off, selection survives recreate |
| Native 20-minute public Sintel torrent | PASS1/1 | qa-soak-2026-12-05.txt; first frame17241ms; peakPSS231859KiB; payload129335296bytes; timeline1170.721s measured at last sample |
| Actual ArtPlayer torrent decode, pause, forward/back seek, gear, fullscreen Back | PASS1/1,25.318s | qa-art-real-torrent.txt; actual video1024x436; seek120s then30s |
| TV D-pad, clipboard, cold checkpoint; no peers cleanup | PASS3/3,11.406s | qa-tv-navigation.txt |
| All five tabs, compact settings, OK disclosure, opt-out and history quota | PASS2/2,9.494s | qa-settings-navigation.txt |
| ArtPlayer 20-minute combined scenario | FAIL at final fullscreen Back assertion; playback-only assertions completed | qa-art-20min.txt; later corrected and separately retested |
| Production JS dependency audit | No reported advisories | dependency-audit.json; vendored assets/native libraries are outside pnpm audit coverage |

Independent review found watched-state loss on background after end and catalog ignoring opt-out; both fixed. CORS-only protection also allowed untrusted browser-origin requests to reach the local API; reproduced on host (200), fixed with origin rejection (403), and host regression passed. The updated Origin guard is now physically verified: allowedOrigin200, foreignOrigin403. Real ArtPlayer regression passed.

## scrcpy

The installed4.0 limited capture to398x224 on this firmware. Source inspection identified its codec-capability constraint calculation; changing bitrate/encoder alias did not help. Official3.3.4, downloaded into ignored local-builds/scrcpy-amlogic and verified against GitHub asset SHA256 d8a155b7c180b7ca4cdadd40712b8750b63f3aab48cb5b8a2a39ac2d0d4c5d38, produces1280x720. One QA window, software c2.android.avc.encoder, max10fps,8Mbit/s, no audio/clipboard autosync. Existing C:/adb_run/scrcpy was not modified; its ADB remains in use.

HDMI reports2560x1440p60hz supported; active output remains1080p60 during the soak. User authorized changing to1440p60 after the test. 300Hz is not an advertised mode.

## Not yet verified / release limits

- Full twenty-minute combined ArtPlayer run failed only at final navigation; no fully passed twenty-minute run is claimed for rc.2.
- HLS quality/audio/subtitle UI is implemented, but actual multi-variant HLS switching has not been verified on this box. The successful MKV track test belongs to Media3.
- No physical phone is connected in this session. Phone screenshots are browser layout checks, not physical phone results.
- Network loss/recovery, Wi-Fi/mobile handoff, device lock, exhausted real disk and a payload larger than384MiB are not all verified on the current candidate. No release-readiness claim follows from the current passes.
- Media3 and WebView codec support depends on firmware. Native/external fallback remains necessary. Browser renderer memory is additional to the app-process PSS recorded by the ArtPlayer test.
- No Git push, tag or publication. Debug APK is a QA build, not a public release.

## ArtPlayer resource snapshot near minute18
App PID10757: PSS peak252251KiB (~246.3MiB). Its bound WebView renderer PID10847: PSS101484KiB (~99.1MiB), verified through ActivityManager service ownership. Combined snapshot ~345.4MiB; this is not a measured combined peak. CPU snapshots app41.8%, renderer36.1% of one core; whole-run CPU average was not measured. Software scrcpy encoding also consumes device CPU and is outside these process samples. Payload129335296bytes (~123.3MiB). Android toybox top printed an overflowing total-RAM figure; that total was discarded rather than treated as valid evidence.

## Final rc.2 gate
Initial physical batch13/14; cancellation fixture conflicted with the live engine port. After fixture isolation, rc.2 ArtPlayer+cancel regressions2/2PASS35.182s. Signed rc.2 APK certificate/ABI/16KiB alignment checksPASS. User authorized publication; release is prerelease only, stable blockers remain listed.
