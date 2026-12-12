# Android rc.7 phone/TV checkpoint — 2026-12-11

Local72/0.6.3-rc.7, not published. User resumed after explicit stop. Previous
published prerelease remains rc.4; stable0.6.2. Desktop is read-only reference.

## Changes under verification
- Explicit Search and RuTube form submit blur the editor; automatic debounce
  search retains keyboard for typing. Library query is independent of Search.
- Completed search marker/results survive tab navigation beyond60s request cache;
  pending/failed requests retain retry behavior. Cache-expiry UI regression waits62s.
- Correct no-newer-APK message; older available releases do not mean no releases.
- English restore confirmation/toast and torrent-import form labels.
- Hide irrelevant torrent FAB on RuTube, empty saved-queue button and Next for
  a single/last video. Original list/video data formats remain unchanged.
- Dark native window/status/navigation backgrounds. Capacitor SystemBars paints
  decor/inset padding from theme windowBackground; inherited DayNight light color
  caused white bars with light icons on Android15. No player-engine changes.

## Prior observed evidence
API35 Google APIs x86_64/4KiB, isolated PirateCinema_Phone35:
PhoneUiTest2 + NativePlayerTest6 PASS8/8,185.786s before latest theme assertions.
Actual IME, cache-expiry navigation, all-tab width bounds, import dialog, older
GitHub-release mock; native decode/pause/seek/recreation/tracks/subtitles/errors.
Latest enhanced suite was repeated after Rust security updates:8/8 PASS194.805s, including dark theme, IME Back and English restore confirmation.

Manual Computer Use on the API37.2 PlayStore16KiB emulator: first launch,
Home/catalog actual posters, real RuTor search using Android keyboard/IME,
Library empty state, RU/EN settings/disclosures, actual SAF backup save/restore,
GitHub update result, real RuTube search and saved progress across reboot.
Observed splash ship logo. A WebView package update killed the initial app
process (ApplicationExitInfo reason16 PACKAGE UPDATED), not an app crash.

API37 initial8-case batch FAILED: repeated global JS const in the test and
missing external fixture files. Fixed the test and explicit asset preflight;
missing fixtures are not a Media3 decoder failure. Two owned files must be
prepared as files/fixture.mp4 and files/multitrack-fixture.mkv.
Real RuTube video showed colored stripes in both scrcpy and native screenshot;
software/host GPU change did not settle cause. Do not label clean playback PASS
from frame counters. Real-video visual countercheck on API35/TV is PENDING.

## Current execution
2026-12-11 bothTV192.168.3.142 and isolated emulator available. Debug/release
rebuild completed after Rust security remediation (see ANDROID_RUST_SECURITY_2026-12-11.md). Current
phone regression8/8 and signed TV regression11/11 passed. Actual live RuTube picture/fullscreen countercheck and fresh20-minute soak remain pending. No physical-phone, actual disk-full, spoken phrase or mobile handoff claim.
Raw receipts remain ignored under release-local. Signing keys remain outside git.

Final web-copy rebuild SHA256 ae009829c4e7a37ac5f1c1c7a03cb67afd1fefe63c0d3dc07d5cd98a615e57d3: phone API35 suite8/8 PASS187.703s. Manual Computer Use + ADB: live RuTube Sintel search and clean video confirmed; explicit submit hid IME. Landscape request and actual display0 ROTATION90 observed; Back restored actual portrait ROTATION0, player retained; next Back closed player. Original emulator DNS failed despite IP connectivity; restarting the owned AVD with explicit public DNS resolved it. This was emulator configuration, not an app DNS bypass. API37 striped-video cause remains unresolved.
TV Computer Use during final soak: clean Sintel picture, Russian gear and player fitting visible; download62percent with active peers while video played, confirming precompletion playback. Current final20min soak still running.

2026-12-12 continuation: installed release APK read back from the device and SHA256 matched final ae009829... exactly. Prior Dec11 trace ended at753.038s without final instrumentation result, so not counted as a20min success. Repeated all11 classes: first10 passed, final ArtPlayer soak now reached15min and crossed one loop wrap with continuing frames. Final result pending.

Dec12 completed ArtPlayer20min on final APK: PASS,40samples,1172.068416s observed timeline progression,1wrap,28275last frames,0paused/error/hidden samples. Combined11-case run finished10PASS/1FAIL: the new RuTube rejection test incorrectly assumed its search was the third total API request. Diagnostic rerun recorded playlist, search, player options, then retry search (4requests). Fixed only test selection by URL/query, retaining localized-message assertion; current whole-suite rerun pending. No APK/runtime changes;20min evidence still applies to identical signed bytes. Prior assertion that first10 had passed was premature and is superseded by this complete result.

Final corrected complete TV suite:11/11 PASS167.288s (release-local/dec12-final-fixed-tv-tests.txt). Only harness request selection changed; signed APK unchanged. This supersedes pending rerun notes above. Successful20min trace remains applicable to the exact final APK.
