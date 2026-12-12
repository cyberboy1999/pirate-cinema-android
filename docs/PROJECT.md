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

USB physical handoff follow-up:1/1 PASS34.683s, validated cellular boundHTTPS200 +advancing video, no default network with both channels off, restoredWiFi/video. First attempt DNS failed beforecellvalidated, retained. Emulator real reserve pressure/pause/kernelENOSPC/recovery1/1 PASS13.057s; ownedfile removed, free4GiB restored. Starting0.6.3/version74 signed build; final candidate requires own repeat checks and20min. Runtime implementation unchanged fromrc8.

Stable0.6.3 candidate APK897104fac3b55d7f2b775cc53cd43add9a084d90ee5006995cf795c46eec4c96 built/signature/lint/16KiB PASS; nativebytes identicalrc8. Final TV14-case suite+20min active(session30404), resources45213. Final phone full13:12PASS/1FAIL218.691s, bound cellular api.github.com DNS UnknownHost despiteVALIDATED; do not publish yet. Cellular diagnostic acrossGitHub/RuTube/Cinemeta active(session21839). README/stable release doc are uncommitted drafts with pending result placeholders. Sourceversion74/0.6.3, no newpublication.

USER BLOCKER: fullscreen ArtPlayer control clipped under Android navigation. Baseline FullscreenLayoutTest FAIL: viewport812CSSpx/DPR3, nativevisible x108..2316, fullscreen control x774..812CSS beyondsafe right772. Added regression source/screenshotlocal; candidate74 invalid forpublication. Native PlayerScreen now publishes measured WebView-visible insetCSSvars whilefullscreen; CSScontrols/settings use insets. Version75 pendingbuild/retest. CurrentTV74 soak stillrunning, not certification fornewfix. Final74 phone correctedDNS full13/13 PASS263.396s retained.

Fullscreen root-cause confirmed ArtPlayer FULLSCREEN_WEB_IN_BODY movesplayer into body, dropping ancestor-scopedCSS. Candidate75 inset-only fix FAIL retained. Candidate76 (APK5cda043852ee5a1b48bf8174635be9fdfebeaddfa9d0b7954cba58651217b008) attachesownedpirate-player rootclass/styles andobservesroot acrossportal. FullscreenLayoutTest PASS22.737s, rightbutton724..762CSSwithin nativesafe right772CSS; paddingright50CSS/inset40CSS, actualtap exits andportraitrestores. Still need repeat/fullregression/new20min for76; no stablepublication.

Candidate76 fullscreen repeatsPASS13.826s/12.454s incl normal-container dimensions. Old candidate74 TV14/14 incl20min PASS1369.984s retained, NOT certification offullscreenfix. UpgradingTVto76 now; need fresh15-case+20min andphone14-case. No publication yet.

Final candidate76 gated runs active: TV15 incl20min session77601, phone14 inclfullscreenBounds+USBnetwork session66038. Need freshcode76 trace/resource collection (oldmonitor45213/code74finished). Twoextra fullscreenlayout repeatsPASS13.826s/12.454s; independentrootfixreview no importantissues. Release doc pending counters/hash updatedto76. No publication or sourcecommit since322b294.

Resumed usercontinue: no phone inADB (USBandwirelessgone); TV/emulatoravailable. Candidate77 APK69f48db2d7e9ce79d733d47ce3b8516e5df6f382abc3d2b304f01aa65bb85c9d built/signed/lintPASS. Portable ownedroot nativekeydown+TVfullscreen focus scope fix now installedonTV; actualDpad seek10/pause/resume/exit+bounds regression running logrelease-local/code77-tv-dpad.txt session86837. Need result, repeatphonewhenavailable, fullfinal/20min on77, update stale stable-release doc hash/version/results, sourcecommit/push/release onlyafterPASS. Candidate76 olderTVsoaknot77 certification. No stable0.6.3publication yet; publishedrc8 unchanged.

Candidate77 TV fullscreen bounds+Dpad10s forward/back, centerpause/resume andexit PASS1/1 28.902s (code77-tv-dpad.txt). User says phone returned; reconnect and run77 phone regressions next. No publishedstable yet.

Resumed phone USBreturned. Candidate77 APK69f48db2d7e9ce79d733d47ce3b8516e5df6f382abc3d2b304f01aa65bb85c9d: actualfullscreen bounds+Dpad seek10/pause/resume/exit PASSonTV28.902s andphone24.416s. Nativeownedrootkeydown avoidsReactportaldrop, tvFocus scopesfullscreen, no keyboardduplicates. Final77 phone14running(session60861,code77-phone-full.txt) andTV15+20min FULLSCREENsoakrunning(session39874,code77-tv-full-soak.txt). Need collectresults, fresh77trace/metrics, removeQApackages/files, update stale stable release doc hash/version/results, sourceallowlistcommit/pushbranch, publishstable0.6.3onlyafterPASS. Prior76resultsareNOT77certification. No newstablepublished yet.

Final77 phone14/14 PASS250.024s (code77-phone-full.txt), including nativevisiblefullscreen bounds, Dpad10/center/exit, lock-focus readiness, HLSunbuffered503/retry andphysicalUSBnetwork. Final77 TV15-case FULLSCREEN20min stillactive39874, resourcemonitor13567. No releaseyet. CurrentAPK69f48db2... code77. Need finishTV, independentlyreviewnewkeys/focus, reportsfinalhash, cleanup, allowlistcommit/pushbranch andstablepublish/remoteDigestverify.

ReviewerP2: initialnormalmodefocus stilloutercontainer afternativekeydownmovedtochild. FixedfocusownedplayerRoot, removedoutertabIndex; candidate78 building(code78-focus-release-build.txt), no installed78yet. Prior77phone14PASS250.024s,77TVsoakstillactive butNOTnew78certification. Must add initialkeyregression withoutmanualroot.focus, finish78checks/buildsourcepush/releaseafterPASS. Do notpublishstale77docs/hash. Currentrelease docs placeholderspendingTV/SOAK andversion77 stale. No stablepublished.

LATEST: reviewerP2 initialfocus fixed toownedplayerRoot, outercontainer tabIndex removed. Candidate78 signed APK3e4bd8f02845edf90338710c5ae398aa5b75fd11a04380e78c6af1c6dd8f7afc built/lint/signaturePASS; regression now tests immediate normal-mode center WITHOUTmanualfocus beforefullscreen Dpadseek10/pause/exit+bounds. Installed/running shortlayout tests onphone+TV sequentialsession17074; logscode78-layout-PHONE_USB_SERIAL.txt andcode78-layout-192.168.3.142-5555.txt. TV77soak39874 intentionallyinterrupted byupgrade78; NOT20minPASS. Monitor13567belongsold77, do notuse mixedmetrics. Need78layoutresults, finalphone14 andTV15+20min newruns; docsREADME/release0.6.3 pending &stale77hash/version update; no newsourcecommit/publish since322b294; releaseonlyafterfinalPASS. UserphoneUSBpresent.

78initialfocus regression FAIL: focuscall precededplayerRootassignment (optionalchainnoop). Fixedorder: assignroot,tabIndex,listener thenfocus; candidate79building(code79-release-build.txt). Do notpublish78. Neednew79layout immediatekeys,fullphone/TV+20min. Allprevioussourceisunstaged exceptprior322b294. Usergoalcontinueautonomous stablepublishaftertests; currentlyNOstablepublication.

Candidate79 d8094eb74ab9d1312b4e896487fdc88386445b57a97971f8e20708bb19a4dd1d installedphone+TV. Immediate-focus +fullscreenDpad/layout phonePASS36.839s (code79-layout-PHONE_USB_SERIAL.txt); TVtestpending session86740 logcode79-layout-192.168.3.142-5555.txt. Need79finalphone14/TV15FULLSCREEN20minfresh. Prior77soakintentionallyinterruptedupgrade78; oldmonitor13567mixednotvalidfor79. New79compiletestpackagecanreuse unchangedJava test78 sourceforlayoutonly; build79testsforfinal. No stablepublished, README/release docsstaleversion77hash andpendingfields mustupdateafter79PASS.

CURRENT79 final runs: phone14session62431 logfilecode79-phone-full.txt; TV15+20minFULLSCREENsession26045 logfilecode79-tv-full-soak.txt. TV79layout immediate-normal+fullDpad PASS45.07s. APKd8094eb... sourceversion79/0.6.3. Preserve alluserhandoff.md/generatedSOunstaged. After79runsPASS: collecttrace fromTVandresource/logcat, cleanupQAtestpackages/files; updateRELEASE_ANDROID_0.6.3.md pendinghash/version/results (currentlySTALE77), READMEpreparedstable, sourceallowlistcommit/push codex/android-production-readiness, ghreleasecreatev0.6.3 stable--latest withAPK/checksums/licenses/RUENnotes, verifyremoteAPKdigest. No mainpush. No stablepublishedyet. Existingpublishedrc8remainsunchanged.

FINAL79 phone14/14 PASS304.424s inclimmediatekeys/dpad/fullbounds/lock/focus/HLS/network, settingsrestored1/1. AdditionalphoneFULLSCREEN300s started(code79-phone-fullscreen-soak.txt). TV79FULLSCREEN20minactive26045/resources19607. Stable release docupdated79/d8094eb... phone304.424s; stillTV/SOAKpending. Mustfinishchecks/cleanup/sourcecommit/push/publication/digest.

Final79 phonefull14PASS304.424s + FULLSCREEN300s1/1PASS340.011s inclprep/seeks/Back; tracepulledcode79-phone-fullscreen-trace.jsonl. TV79fullscreen20minactive26045 ~10minnow, resources19607 code79-soak-resources.jsonl; no finalTVPASSyet. Sourceimplementationfrozen79, reviewer no furtherimportantissues, pending finish/cleanup/docscommit/release.

RELEASE BLOCKER FINAL79: TVfull15 ended14PASS/1FAIL1362.227s: HlsPlaybackTest line73 manual480p currentLevel stays0 next1, bufferStalledError readyState2, buffered15s/time~9. No publication. 20minFULLSCREEN actualtorrent separatelyPASS:40samples,1171.702656s timeline,1wrap,0bad,PSS231251..241698KiB. Phone14PASS304.424s, fullscreen300PASS340.011s. Userreportedfullscreenclipping+initialDpadfixed79; HLSrenditionstall onAmlogic stillreal. Need fix manualquality transition (likely fullplayer/video/HLS recreate retainingposition+requestedquality instead ofnextLevel sameMediaSource), testmultiple10cycles TV/phone, fullchecks/rebuild/newhash beforestablepublish. CurrentAPKversion79d8094eb... sourceuncommitted, draftREADMEclaims0.6.3butnotpublished; release docTV/SOAKpending. Keep allfailurelogs. No sourcecommit since322b294, generatedSOanduserhandoffuntouched. Next inspect DesktopPlayer.tsx manualquality callback/SystemPlayer attempt-key andhlsstartLevel beforeimplement; no weakeningtest.

HLSmanualquality blocker fixcandidate80 implemented: newownedArt/video/HLS perselectedquality usingReactqualityeffect, retainreadyposition/fullscreen/pause; fixedstartLevel/loadLevelbeforedecode avoidsin-placeMSEresolutionchange; absolutereadyseek. Buildcode80-quality-restart-build.txt active. NeedindependentreviewandTVHLS10cycles baselineprevious79stall, rebuildtestAPKandinstall80; fullfinaltests+20min beforepublication. Do notpublish79 (TV14/15). Draftreleasedocstale79hash/results. Allsourceunstagedexceptolder322b294, generatedSOsandhandoffuntouched.

Candidate80 reviewcaughttrackloss onqualityremount; snapshot/restores audio/subtitle/display andspeed/aspect/volume/mute; addedpostcycleaudio1/subtitle0/display assertion. Buildcode80-quality-preserve-build.txt. Needtest10cyclesTV+phoneandreviewbeforepublication. Currentrelease docsareSTALE79; DO NOTpublish. Sourceallunstagedsince322b294, generatedSOs/handoffmuststayunstaged. Lastpublishedrc8 only. Final79TVHLSstallFAIL,20minseparatelyPASS; cannotuseas80certification.

Candidate80 HLS probesFAIL TVaudio1 atline64, phonequality240line73 (playing/notstalled, menuunchanged). Found restoring snapshot onEVERYtracklist event overridinglateruserchoices;81 appliesaudio/subtitle restorationONCEpernewHLS. Testlocator strengthened exactleftlabel/excludesbackrow (previousincludescouldclickparent). Sourceversion81buildcode81-quality-build.txt. Needcompiletest/install81/run10quality+trackpreservationbothdevices, reviews,fullchecks/new20minbeforepublish. No stablepublished. Lastpublicrc8. Candidate79real20minpassedbutTVmanualqualitystalledFAIL soNOTreleasable. DraftstableREADME/release0.6.3stale79hash/results; manualsourcecommit/pushbranchrequiredafterPASS; neverstagegeneratedSO/handoff/secrets/APK.

81HLS10cycles FAIL both: TV postcycleaudio/subtitle/display assertion at78; phone ready>=3&&!seeking&&!paused at74, diagnostics lackedpaused/seeking/subtitle. Added harnessdiagnosticfields+constructorautoplay/loop capture (sourceHlsPlaybackTest). Runtime81d4bafd... installedboth. Need inspectstates beforefurtherfix; likely selection restorationtiming vsHLSdefaultcontroller and/orpause snapshot, DO NOTpublish. No finalchecks for81passed. No newstablepublished, finalreleasedocstale79.

81diagnostic: audio1retained, subtitle-1/captionstrue lost; loopconstructoroptionfalse atnextswitch evenvideoReady4 pausedfalse. Artplayeroption.loopdoesnotsetnativevideo.loop, so restoreexplicitlysetsnativevideo.loop afterconstruct; deferredONCEaudio/subtitle restoration microtaskafterHLSdefaultcontrollers finish, refreshmenuafterrestore, skipdisposed. Candidate82building(code82-quality-build.txt). Needreview/testing beforepublish. Tests81diagnostic logcode81-hls-diagnostic.txt; newfields pause/seeking/optionsloop help. No82certificationyet; no stablepublished; no sourcecommit since322b294.

Candidate82 APK09f0575657a312b99a67867223d42d481da92b007f41acf68fbb7d2e34af4eb1 built/signed/lint, installedboth. PhoneHLS10cycles+trackpreservation/retry/unbuffered recoveryPASS70.128s (code82-hls-PHONE_USB_SERIAL.txt actuallocalfilenameincludesrealserial). TVsameproberunning10222 logcode82-hls-192.168.3.142-5555.txt, earlycycle0passed. NeedTVresult/repeat plus reviewmicrotaskonce-restore/nativeLoop, finalfullphone14/TV15+new20min82 beforestablepublish. No publicstable, sourceuncommittedsince322b294; release docsREADMEcurrentlystale79 hash/version/results; don'tpublishuntilupdatedPASS. Userhandoff/generatedSO/secrets/APKmustnotstage.


## 2026-12-12 — возобновление USB QA, кандидат 82
Телефон снова доступен по USB. Полный первый прогон: 14 тестов, 4 ошибки; три нативных теста запускались без необходимых fixture.mp4/multitrack-fixture.mkv (ошибка подготовки), HLS также завершился ошибкой. Повторный TV HLS 82 не прошёл выбор дорожки. Эти результаты не считаются успешными релизными проверками.
В HlsPlaybackTest устранена гонка проверки старого экземпляра после смены качества: теперь требуется новый Hls/media. Выбор пункта ожидает существующий видимый пункт и проверяет факт клика вместо безусловного optional chaining. APK приложения не менялся. После исправления ожидания экземпляра отдельный phone HLS: 1/1 PASS 69.998 s; TV ещё FAIL. Запущены повторные проверки с ожиданием готовности меню и полный телефонный набор после восстановления тестовых файлов. Стабильный релиз заблокирован до итоговых результатов.


## Итоговый gate 0.6.3 / versionCode 82 — 2026-12-12
Этот итог заменяет незавершённые проверки старых кандидатов выше.
- [x] Phone full 14/14 PASS 258.730 s; fullscreen real torrent 5 min 1/1 PASS 334.009 s; cleanup/no peers/storage 5/5 PASS 4.930 s.
- [x] TV full 15/15 PASS 1382.824 s, real torrent fullscreen 20 min, 40 samples, 1 loop, 0 bad samples.
- [x] Installed phone and TV APK SHA-256 equal 09f0575657a312b99a67867223d42d481da92b007f41acf68fbb7d2e34af4eb1.
- [x] TypeScript, 61 JS tests, Rust fmt/3 tests, Rust/npm audits zero known vulnerabilities; chrono maintenance warning retained.
- [x] Fix fullscreen insets/portal focus and HLS quality remount; independent review found no important issue. Test preparation/race failures retained, not counted as passes.
- [x] Published stable v0.6.3, source 2e8beca8c5af856b8e52e3d6fcbc2c1e18ed45c2; GitHub latest/draft=false/prerelease=false and uploaded APK digest verified. No main-branch push.
Подробный отчёт: RELEASE_ANDROID_0.6.3.md. Spoken voice / physical-phone disk exhaustion / severe-loss uTP remain explicit limitations.

Публикация: https://github.com/cyberboy1999/pirate-cinema-android/releases/tag/v0.6.3 — APK 39174601 bytes, SHA-256 09f0575657a312b99a67867223d42d481da92b007f41acf68fbb7d2e34af4eb1. Подписанный кандидат82 установлен на обоих устройствах; тестовые APK удалены, русский первый экран открыт.
