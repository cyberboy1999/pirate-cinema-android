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

## Stable-blocker continuation
Catalog: native Android HTTP200 body stalls after~20KiB; direct Chromium fetch timed out; Capacitor proxy fetch returned50items. Actual React catalog rendered20/50 on Tanix, testPASS5.12s. Added one bounded transport/server retry and cancellation/deadline coveringfetch+JSON, independently reviewed; TypeScript+52Node testsPASS. Current CatalogNetworkTest asserts actual rendered cards, not onlyHTTPstatus.
Large-file fixture: release-local/owned-large-fixture.mp4=559231237bytes (533MiB), generated owned H264/AAC video. Host-only Rust example owned_qa_seed binds127.0.0.1:16081, DHT/trackers/LSDdisabled; Android adb reverse16081->16081. Fixturehash f4daa394e7d2d51f9aaee95d3905f8b16c78da96; .dev torrentid2. Host forward13031->device3030. Streamed450MiB, original/backwardfirst64KiB SHA256PASS. Allocatedcache393236KiB (~384MiB), logicalfile533MiB. Afteridle, Range20MiB timedout20s; knownseedpeerDead. NewstreamonlyreconnectsNotNeeded, notDead; deadbackoff factor6 grows10s,60s,360s,etc. Added demand-triggered outgoingDead retry with10sec cooldown+unitregression; NOT physicallyverified yet.
Active host seeder session85000 logs release-local/qa-seed-debug.log; oldseeder28993stopped. Native3ABI rebuild session21404 logsstream-recovery-build.log; vendorunit session31145 logsdead-peer-unit.log. Firstvendorunitattempt lacked tracing-subscriber-utils feature; rerunwithsamefeaturesasAndroid. Do not markfixPASSuntilunit+devicebackwardseek/networkrecovery.
Original signedmain is stopped while .dev engineowns3030. No newpublication yet.

## Follow-up verification 2026-12-05 (current, supersedes earlier running markers)
- No active 20-minute soak; rc.2 remains prerelease, not stable.
- Fixed HLS upstream base lost through Capacitor XHR proxy: before fix actual HLS failed audioTrackLoadError and requested https://localhost/low.m3u8. After fix owned fixture video + 480p + second audio + subtitles passed instrumentation 1/1, 25.753s (`release-local/hls-owned-device-fixed2.txt`). This is not RuTube live-service evidence.
- Catalog current helper TV regression passed 1/1,5.106s (`release-local/catalog-current-device.txt`). TypeScript and53 Node tests passed.
- HLS test preparation now waits for engine, starts owned torrent, connects owned seed and pre-fills first range. Fixed test-only readAllBytes incompatibility with Android11 using a bounded-buffer read loop. No production use of that API found.
- Earlier 45-second outage output said PASS but also explicitly said offline range was cached; do not count as rebuffer/recovery PASS. Separate post-restart range timed out. Controlled re-run remains open.
- Current debug APK installed in .dev only; published rc.2 is unchanged.

### Controlled large-stream recovery (verified after the fixes)
On the current .dev APK, owned533MiB torrent: sequential450MiB read PASS41.15s.
Stopped the only owned host seeder; a20MiB-offset64KiB range stayed blocked for6s,
proving a cache miss. Restarted the seed while the same HTTP read was waiting;
read completed after16.66s total and matched the original bytes exactly.
Device allocated sparse cache393240KiB (~384MiB plus filesystem bookkeeping).
This proves one peer-loss/rebuffer case through ADB reverse, not physical Wi-Fi
handoff, arbitrary swarm recovery, or full application playback over an outage.
Earlier standalone timeout remains recorded; broaden idle/backseek checks.

## Latest resume checkpoint
Repeated ArtPlayer20-minute test FAILED: Unexpected pause, total test893.89s.
Do not count this as a passed soak or publish stable. Investigate end-of-media
loop/visibility/lifecycle using evidence; no root cause confirmed yet.
ADB daemon had stopped; reconnect192.168.3.142:5555 succeeded. Saved current
logcat/activity snapshots in release-local/soak-failure-*.txt; retention may not
cover the actual failure. rc.3 signed artifact18:48 predates SystemBars fix;
final rebuild command did not execute (no final build log). Do not deliver it
as the final fixed APK. Emulator native6/6 PASS118.336s; corrected onboarding/tab
and SystemBars assertion1/1 PASS6.43s. These are emulator results, not phone.

End-of-media probe on Tanix PASS1/1,35.826s: seek to duration-3 with video.loop enabled did not leave video paused. This does not explain the earlier893.89s failure. Screen-off timeout2147483647. Added pause/play/ended/visibility event diagnostics to the long test. Repeated diagnostic soak pending; no stable certification.

Diagnostic soak finished FAILED470.214s: JS evaluation returned null instead of expected video sample array (JSONException). This is not a successful20minute playback test and does not establish cause. At user status check ADB connected, neither Pirate Cinema process running; foreground top.rootu.dddplayer/.ui.PlayerActivity, screenshot black, crash buffer empty. Do not equate external-player screenshot with Pirate Cinema rendering.

## Voice input added
Search microphone uses VoiceInputPlugin/ACTION_RECOGNIZE_SPEECH (ru-RU/en-US),
without RECORD_AUDIO permission or dependencies. Text fills existing search;
cancellation preserves it; missing service/security failure reports an error.
Current .dev APK installed on Tanix. TypeScript,53 Node tests and debug lint/build
passed. Physical TV test1/1 PASS7.723s: D-pad OK opens Android recognizer chooser,
Back returns and re-enables button with unchanged query. First test failed only
because Instrumentation cannot inject Back into another app; corrected to shell
UiAutomation input. Actual spoken phrase recognition/microphone not verified.
Published APK unchanged. Existing long-playback blocker remains unresolved.

Voice correction per user: replaced Activity chooser with direct SpeechRecognizer.
Tanix default service ru.local.tvvoice/.OfflineRecognitionService. Added microphone
runtime permission and RecognitionService package visibility. Direct in-app
start/cancel test PASS1/1,7.277s; query preserved, Activity retains focus.
TypeScript,53 Node tests, assembleDebug/lint PASS. Spoken phrase not verified.
QA microphone permission granted for this test; release requests it on first use.

## Episode focus + stream cache cleanup
User reported unresponsive series dialog. Reproduced on main signed app: D-pad
went to floating Share/Choose player buttons; heuristic picked their higher-z
surface. Episode sheet now explicit aria-modal dialog, prioritized in tvFocus.
Physical isolated modal/cleanup tests PASS2/2,7.282s. Signed rc.3 rebuilt and
installed main. Actual Star Wars62-file selection changed from Ahsoka S01E01
to Andor S01E01 with native selector and D-pad. No playback success inferred.
Before update Star Wars payload allocated1067624KiB and storage quota blocked
playback. After cold start with cleanup total payload directory56KiB; library
and62-file torrent metadata retained. Cleanup after joined native stop and on
next initialization handles abrupt termination; history/metadata retained.
Read-only reviewer found no important defects. TS,53Node,debug lint/build and
signed release build passed. Existing long-playback blocker remains open.

Episode highlight regression: reproduced native popup with indistinguishable rows. Added TV-only EpisodeSelect listbox, selected checkmark and accent focus fill. Physical focus/selected styling/Back test PASS1/1,6.712s. TypeScript+53Node PASS; signed main APK rebuild/install follows.

Final rc.3 batch physical Tanix14/14 PASS136.63s. TS53Node3Rust locked/offline PASS; source reviewed. Signed APK780e3e7a68e03d68d0a88d4074c732ae68478d349f5a36a00d77bfb916b3ad7c. Publish as prerelease only; known long-run failures retained in notes. Removing only .dev and .dev.test per explicit user request, retaining signed main package.

## Publication completed — 2026-12-05
Published https://github.com/cyberboy1999/pirate-cinema-android/releases/tag/v0.6.3-rc.3
as prerelease, tag targetcd3ed4db7102a759af4dc989a964359289fb2a29. Remote asset
SHA256 matches780e3e7a68e03d68d0a88d4074c732ae68478d349f5a36a00d77bfb916b3ad7c.
Removed exactly com.piratecinema.app.dev.test and com.piratecinema.app.dev per user
request. pm list packages piratecinema now returns only com.piratecinema.app.
Main cold launch succeeded, versionCode68/name0.6.3-rc.3, local engine responds.
Auto-review rejected main-branch advancement as separately unauthorised and not
required for publishing; safe alternative pushed only codex work branch and
published its commit. main unchanged. Stable0.6.2 unchanged. Long-run failures
remain disclosed; no stable certification or actual speech recognition claim.

## Active follow-up — 2026-12-06
Signed-target instrumentation now uses optional pirateDeviceTests Gradle mode,
with the existing signing identity and explicit releaseTarget=true. It targets
main rather than installing a second launcher variant. End-wrap probe corrected
to require time<10s and decoded/playing state; signed rc.3 Tanix PASS1/1,34.047s.
A20-minute signed rc.3 run is ACTIVE, log release-local/release-soak-2026-12-06.txt,
external-files/art-soak-trace.jsonl synced every30s; finally removes main.test
and restarts main. Do not mark PASS until full completion. Last observed542.9s,
video574.36/888.064s,13171frames,visible/unpaused; appPSS217768KiB.
Independent related fix: imports previously started all payloads before file
choice. Added paused=true handling in HTTP query/options and client; mobile
magnet/torrent import requests paused metadata. Before regression confirmed
initializing_paused:false; after Rust3/3 and Node53/53 plus TS PASS. Stop cleanup
assertion retained. Android three-ABI build ACTIVE; new code not installed yet.
Read-only review found no important blockers. Published rc.3 unchanged.

## Authoritative checkpoint — 2026-12-06, rc.4
- [x] Signed rc.3 continuous 20-minute ArtPlayer soak PASS 1227.348s, 40 samples; not repeated on final rc.4.
- [x] Paused import API/client and binary Capacitor .torrent upload fixed; TypeScript/53 Node/3 Rust PASS.
- [x] Three-ABI native build and signed rc.4 release lint/signature/alignment verified.
- [x] Final rc.4 TV tests 3/3 PASS 39.588s: upload paused, root exit/cleanup, real Sintel/fullscreen Back durability.
- [x] Saved torrent restoration after payload cleanup passes host Rust regression.
- [x] One ~11s physical Wi-Fi interruption recovered with same app PID and new peer data; not mobile handoff.
- [x] scrcpy Home/Search/focus smoke; only main package remains, instrumentation removed.
- [ ] Physical phone, spoken phrase, real disk-full and Wi-Fi/mobile handoff remain unverified.
- [ ] Earlier long-run pause/null causes remain unproven; new 20-minute run did not reproduce them.
- Release remains prerelease. Historical active/build/failure entries below are superseded only where explicitly covered above.


See bilingual docs/RELEASE_ANDROID_0.6.3-rc.4.md for exact candidate provenance and limits. Back trace proved parent history.back ran before cancellation on window-target events; dispatching a bubbling event from document restores capture/bubble ordering. Old test could transiently pass before teardown; strengthened delayed assertion now passes. Root Back previously left foreground service and 125944 KiB payload alive; explicit activity finish plus onDestroy stop fixes it. Binary ArrayBuffer upload previously returned HTTP400; File body passes actual hidden-input UI test. Persistence stores session.json and .torrent under files/librqbit/session, separate from payload cache.

## rc.4 publication — 2026-12-06
Published https://github.com/cyberboy1999/pirate-cinema-android/releases/tag/v0.6.3-rc.4
from 52b51ff5b0c76e2f27d55fb3e4922a69971ed6eb on codex/android-production-readiness.
GitHub confirms prerelease=true, APK39119411bytes and matching server asset digest
6015263fb2d517bfcc9762ccf73f8940f77b25b066bd25fc2872046556f44400.
Main69/0.6.3-rc.4 is installed on Tanix; no temporary test/dev packages remain.
Final crash buffer empty. Stable0.6.2 and main branch unchanged. Generated native
libraries and pre-existing handoff.md remain unstaged. Remaining stable gates are
explicit in the bilingual release report; no blanket production certification.

## Current checkpoint — 2026-12-09
- [x] Source audit Desktop/Android: docs/ANDROID_AUDIT_2026-12-09.md; absent favorites/watch-later, configurable Torznab and desktop FFmpeg HLS parity explicitly recorded.
- [x] RuTube obsolete results/errors, playlist identity, empty playlist launch, modal Back/focus and unreadable default controls fixed.
- [x] TypeScript, 55 Node tests, release build/lint/signature/16KiB checks PASS; production pnpm audit 0 advisories (npm only).
- [x] Final signed candidate TV tests 4/4 PASS 36.743s, including real Sintel decode/seek/fullscreen Back; mocked RuTube race/navigation test does not prove real RuTube online playback.
- [x] scrcpy final visual: readable graphite buttons and no CURRENT-QA test video; test/dev APK removed, main70/0.6.3-rc.5 installed.
- [ ] rc.5 remains local candidate, not published; public prerelease remains rc.4, stable0.6.2.
- [ ] Final-candidate20min, physical phone/handoff, real disk-full and spoken phrase remain unverified. Earlier long-run pause/null root causes unproven.
- [ ] Favorites/watch later with backup integration; optional Torznab; real RuTube playlist end-to-end coverage.

Final evidence: release-local/audit-2026-12-09-device-final-rerun.txt, 4/4 PASS36.743s. Previous final batch had3passing and1failure80.572s only in test cleanup: nav[0] was RuTube, so unmount never occurred. Corrected to Home/Главная by label; no production change required. Earlier test left exact CURRENT-QA queue/video fixture; initial snapshot did not preserve the prior queue value, so recovery of that prior value is not claimed. Current test preserves snapshots after unmount; final visual confirms fixture absent.
Candidate APK SHA256 db5cd5d8e92633a05572bb0368bdf8c8fb6d96b136d1ae0d3c3d0c0002cf4abd. Full artifact under release-local/android/0.6.3-rc.5. No rc.5 publication performed. UI has same existing colors and typography; detector only flagged incumbent Roboto. Read-only review found no important production defects; test-cleanup findings fixed. RuTube fullscreen specifically was not exercised; real Sintel generic fullscreen regression passed.

## Collections checkpoint — 2026-12-09, rc.6
- [x] Favorites/Watch later detail toggles and library filters, single local collections key.
- [x] Backup schema3, readable legacy schemas1/2, shared export/safety snapshot, transactional restore and undo.
- [x] TypeScript59Node, signed release build/lint/signature/16KiB verification.
- [x] TV5/5 PASS57.2s: collection D-pad/reload/filter/export/import/undo plus RuTube/import/exit/real Sintel regression.
- [x] scrcpy filter/card layout visual QA; same existing UI tokens.
- [ ] Signed rc.6 20-minute soak ACTIVE, not passed yet.
- [ ] Phone/handoff, real disk-full, spoken phrase, Torznab and real RuTube online end-to-end remain open.
- Published prerelease remains rc.4; rc.6 is a local candidate.

See ANDROID_COLLECTIONS_QA_2026-12-09.md for evidence and failed setup provenance.

## Final rc.6 verification — 2026-12-09
- [x] Signed-main 20-minute ArtPlayer soak PASS1/1,1237.419s total including preparation and final Back checks.
- [x] Persistent trace40samples,1173.581s observed timeline progression,28294last decoded frames,1loop wrap;0paused/error/hidden samples.
- [x] Sampled main-process PSS about206–217MiB; oneActivity/oneWebView.10s /proc CPU deltas69.9%,67.3%,71.4% of one core (CLK_TCK100). Not aggregate renderer/codec memory or device CPU.
- [x] Installed base.apk SHA256 matches final rebuilt local APK38c3c02fa49f08c5bc99f0d70071071b90e711ade6b225de5662c81dcb3108f4.
- [x] Crash buffer empty; no matching ANR/crash event in captured5000-event buffer. Temporary test APK removed; only main71/rc.6 remains.
- [x] Full npm audit0 after scoped build-tool fixes; frozen install/typecheck59Node/release checks PASS; rebuilt artifact bit-identical.
- [ ] Physical phone/handoff, real disk-full, spoken phrase, Torznab, real RuTube online end-to-end remain open. Previous pause/null causes remain unproven.
- This is a local candidate, not a stable/public release. Public prerelease remains rc.4; stable0.6.2.

The long test loops the14:48 public Sintel MP4 and mutes it; this does not prove audible audio, episode auto-next, network handoff or continuous peer download for20minutes. Torrent was fully fetched129302391bytes early in the run; earlier rate-limited owned-torrent tests separately cover playback before complete download. Only sampled main-process resources are reported. Loop boundary waiting/seeking resolved in about174ms. Current20minute pass does not establish a cause for old893.89s pause/470.214s null failures. Local raw traces retained under ignored release-local, not published as assets.
