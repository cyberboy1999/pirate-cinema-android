## Active rc.7 gate — 2026-12-11
- [x] Phone UI fixes and dark native inset theme implemented; reviewed read-only.
- [x] Fresh debug build for3ABIs completed after prior interruption; Node59/typecheck passed.
- [x] Fresh full npm audit0advisories.
- [x] Final signed release build/lint/signature/ABI16KiB checks PASS; APK ae009829... installed and byte-verified.
- [x] Final API35 phone UI/native suite8/8 PASS187.703s, including current theme/IME assertions.
- [ ] Signed-main TV regression incl owned native fixtures and actual torrent playback.
- [ ] Visual real video, fullscreen/portrait restore on phone and TV D-pad.
- [x] Fresh RustSec scan2026-12-12:0 known vulnerabilities, chrono maintenance warning retained.
- No new publication or stable approval. See ANDROID_PHONE_RC7_QA_2026-12-11.md.

## Final rc.6 verification — 2026-12-09
- [x] Signed-main 20-minute ArtPlayer soak PASS1/1,1237.419s total including preparation and final Back checks.
- [x] Persistent trace40samples,1173.581s observed timeline progression,28294last decoded frames,1loop wrap;0paused/error/hidden samples.
- [x] Sampled main-process PSS about206–217MiB; oneActivity/oneWebView.10s /proc CPU deltas69.9%,67.3%,71.4% of one core (CLK_TCK100). Not aggregate renderer/codec memory or device CPU.
- [x] Installed base.apk SHA256 matches final rebuilt local APK38c3c02fa49f08c5bc99f0d70071071b90e711ade6b225de5662c81dcb3108f4.
- [x] Crash buffer empty; no matching ANR/crash event in captured5000-event buffer. Temporary test APK removed; only main71/rc.6 remains.
- [x] Full npm audit0 after scoped build-tool fixes; frozen install/typecheck59Node/release checks PASS; rebuilt artifact bit-identical.
- [ ] Physical phone/handoff, real disk-full, spoken phrase, Torznab, real RuTube online end-to-end remain open. Previous pause/null causes remain unproven.
- This is a local candidate, not a stable/public release. Public prerelease remains rc.4; stable0.6.2.

## Collections checkpoint — 2026-12-09, rc.6
- [x] Favorites/Watch later detail toggles and library filters, single local collections key.
- [x] Backup schema3, readable legacy schemas1/2, shared export/safety snapshot, transactional restore and undo.
- [x] TypeScript59Node, signed release build/lint/signature/16KiB verification.
- [x] TV5/5 PASS57.2s: collection D-pad/reload/filter/export/import/undo plus RuTube/import/exit/real Sintel regression.
- [x] scrcpy filter/card layout visual QA; same existing UI tokens.
- [x] Signed rc.6 20-minute soak PASS1/1,1237.419s incl preparation; final checkpoint above.
- [ ] Phone/handoff, real disk-full, spoken phrase, Torznab and real RuTube online end-to-end remain open.
- Published prerelease remains rc.4; rc.6 is a local candidate.

## Current checkpoint — 2026-12-09
- [x] Source audit Desktop/Android: docs/ANDROID_AUDIT_2026-12-09.md; absent favorites/watch-later, configurable Torznab and desktop FFmpeg HLS parity explicitly recorded.
- [x] RuTube obsolete results/errors, playlist identity, empty playlist launch, modal Back/focus and unreadable default controls fixed.
- [x] TypeScript, 55 Node tests, release build/lint/signature/16KiB checks PASS; production pnpm audit 0 advisories (npm only).
- [x] Final signed candidate TV tests 4/4 PASS 36.743s, including real Sintel decode/seek/fullscreen Back; mocked RuTube race/navigation test does not prove real RuTube online playback.
- [x] scrcpy final visual: readable graphite buttons and no CURRENT-QA test video; test/dev APK removed, main70/0.6.3-rc.5 installed.
- [ ] rc.5 remains local candidate, not published; public prerelease remains rc.4, stable0.6.2.
- [ ] Final-candidate20min, physical phone/handoff, real disk-full and spoken phrase remain unverified. Earlier long-run pause/null root causes unproven.
- [ ] Favorites/watch later with backup integration; optional Torznab; real RuTube playlist end-to-end coverage.

## Authoritative checkpoint — 2026-12-06, rc.4
- [x] rc.4 published from 52b51ff with APK and verified GitHub SHA-256; stable remains 0.6.2.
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

## Active — 2026-12-06
- [x] Accurate signed-main end-wrap check1/1 PASS34.047s; persistent bounded long-test traces.
- [ ] Signed-main20minute diagnostic run (active; not passed yet).
- [x] Paused-import bug reproduced and corrected in HTTP API/client/mobile; Rust3/3,Node53/53 andTS PASS.
- [ ] Android three-ABI build and physical paused-import/start verification.
- [ ] Remove temporary main.test package after instrumentation; leave only normal app.

- [x] Published v0.6.3-rc.3 prerelease with RU/EN notes, APK and matching SHA256SUMS.
- [x] Removed .dev and .dev.test from TV; only signed main68/0.6.3-rc.3 remains, startup/engine smoke passed.
## Authoritative release checkpoint — 2026-12-05
- [x] rc.3 signed build/lint/certificate/ABI/16KiB verification; SHA256 in release notes.
- [x] Final TV instrumentation14/14 PASS136.63s; TypeScript53Node3Rust PASS.
- [x] Direct SpeechRecognizer start/cancel and TV episode selected/focus highlights.
- [x] Cache cleanup on shutdown/next startup; library/history retained.
- [ ] Stable gate: diagnose failed long ArtPlayer runs (893.89s pause;470.214s null JS sample).
- [ ] Actual spoken phrase, physical phone, network handoff and real disk-full coverage.
- Current release is explicitly prerelease. Historical running/stale-build/chooser entries below are superseded by this checkpoint.

- [x] Episode modal focus trap and actual62-file selection verified on main signed app.
- [x] Stream cache cleanup on shutdown/next startup; main cache reduced~1GiB to56KiB, torrent list retained.
- [x] Voice input: system recognizer chooser opens by D-pad; cancel returns, query preserved (Tanix1/1).
- [ ] Verify actual spoken phrase with microphone; chooser/cancellation test does not prove speech recognition.
- [ ] P0: repeated20-minute ArtPlayer soak FAILED Unexpected pause at893.89s; investigate before stable.
- [ ] Rebuild rc.3 after SystemBars fix;18:48 artifact is stale.
## Current verification — 2026-12-05, after rc.2 publication
- [x] rc.2 published as prerelease; stable remains 0.6.2. The historical publication restrictions below are superseded by the user's release authorization.
- [x] Catalog retry/deadline/cancellation: TypeScript + Node regressions; actual TV cards 1/1 PASS (5.106s).
- [x] HLS relative URLs through Capacitor proxy: reproduced wrong localhost base, added loader URL correction; owned HLS fixture decode + quality/audio/subtitle gear 1/1 PASS (25.753s).
- [x] Current TypeScript + 53 Node tests PASS.
- [x] Native peer demand retry and stale reconnect epoch unit regression; Android three-ABI build completed.
- [x] Controlled large-file rebuffer:450MiB read41.15s; uncached range blocked offline6s, completed16.66s total after seed restart with exact bytes; cache393240KiB.
- [ ] Broaden idle/backseek and real playback network recovery; local seed test is not physical handoff coverage.
- [ ] Phone hardware, actual Wi-Fi/mobile handoff, low-space and remaining lifecycle coverage.
- [ ] New signed candidate after current fixes pass the release checks. Current fixes are not in published rc.2.

## Latest authorized work — 2026-12-05
- [x] Desktop ArtPlayer/hls.js assets and native fallback; actual torrent decode/seek/fullscreen regression.
- [x] Native audio/subtitle/episode/aspect gear; real MKV and recreation regression.
- [x] Cinemeta movies/series catalog replaces popular requests; TTL/LRU/offline cache, metadata consent.
- [x] Compact phone/TV settings, tab navigation, D-pad disclosures and storage-full history regression.
- [x] scrcpy sharp1280x720 via verified official3.3.4; one visible QA window.
- [x] Host browser-origin rejection regression (200 before fix,403 after); build Android libraries in progress.
- [ ] ArtPlayer20-minute final assertion (running until device13:27:54).
- [ ] Install latest origin/RU-label build and run physical regressions.
- [ ] Set HDMI2560x1440@60Hz authorized by user after soak, verify actual output/layout.
- [ ] Complete remaining network/large-payload/phone/low-space lifecycle scenarios; no public readiness claim.
- [ ] Signed local artifact and current report; no push/publication.

# Android — актуальные задачи

## Production readiness — active queue, 2026-12-04
| Priority | Task | Status | Components / verification |
| --- | --- | --- | --- |
| P0 | Baseline build/test | DONE | build-debug.ps1, 34 tests, all Android ABIs |
| P0 | Error dialog vs released player | DONE | Failing baseline reproduced; emulator regression + native playback/recreation 3/3 PASS |
| P0 | Cancel obsolete torrent preparation | IN_PROGRESS | ExternalPlayerPlugin/SystemPlayer; asynchronous cancellation tests |
| P0 | Search state/retry/index safety | TODO | page.tsx, TorrentSearchPlugin, Rust index; unit + integration |
| P0 | Range, LRU and JNI audit | TODO | android/rust, vendor engine; existing/new Rust tests |
| P1 | Native player parity | TODO | tracks/quality/aspect/episodes/title/gestures; emulator instrumentation |
| P1 | Navigation, history and cold restore | TODO | React/native bridge; browser + emulator |
| P1 | Library parity and metadata | TODO | favorites/watch-later/home/covers/backup; local tests |
| P1 | Phone/tablet/TV layout | TODO | tokens/insets/focus; actual screenshots |
| P1 | Security/dependencies/foreground lifecycle | TODO | manifests, WebView, plugins, lint/audit |
| P1 | Long playback/network/performance | TODO | emulator actual playback/metrics; no physical claims |
| P1 | Physical TV verification | TESTING | User authorized 2026-12-05; serial 192.168.3.142:5555, preserve original data |
| P1 | Final APK/report | TODO | signed local build if key available; no publishing/push |

The historical checks below describe the previous candidate only. Current evidence: ANDROID_QA.md; resume state: ANDROID_PROGRESS.md; parity: DESKTOP_PARITY.md.

## Выполнено и проверено на Tanix
- [x] Обновление WebView и устранение чёрного запуска.
- [x] D-pad, единый контур фокуса, ввод по OK, вставка Android Clipboard.
- [x] Native Media3: локальный MP4, пауза, seek, немедленное освобождение.
- [x] TextureView: реальное изображение и rendered frames.
- [x] Реальный медленный torrent -> HTTP Range -> Media3 до полной загрузки.
- [x] MKV с двумя AAC-дорожками: обнаружение и выбор второй дорожки.
- [x] Встроенные SRT в MKV: обнаружение, декодирование текста, включение и отключение (Tanix, 13.202 с).
- [x] Пересоздание Activity: позиция 15с, пауза и освобождение старой поверхности (Tanix, 4.973 с).
- [x] TypeScript и 34 Node tests; debug и instrumentation сборки.
- [x] Публичная раздача Sintel: видео, пауза, seek в обе стороны, release (12.108 с); main engine + debug player instrumentation.

## Реализовано; требуется сквозная проверка
- [x] Холодный импорт контролируемого native torrent checkpoint в UI-историю: Tanix, совместный прогон 4/4 (22.241с).
- [ ] Native checkpoint каждые 5с и импорт в историю: запись на диске после force-stop проверена; полный UI-импорт после process death ещё не проверен.
- [ ] Android Back, возврат к карточке, auto-next и сохранение истории.
- [ ] Debounce 400 мс, защита от устаревших ответов поиска.
- [ ] Foreground-service остановка при конфликте порта.
- [ ] Fullscreen и возврат ориентации.

## Осталось
- [ ] Внешние субтитры, качество, aspect ratio, touch-жесты, PiP и блокировка касаний.
- [ ] Durable progress и восстановление после process death.
- [ ] Сеть: потеря, восстановление, медленные источники, отмена подготовки.
- [ ] Повторные открытия, 20-minute soak, CPU/RAM и очистка ресурсов.
- [ ] Полный поиск -> карточка -> источник -> файл -> плеер -> возврат.
- [ ] Мобильные размеры, insets, увеличенный шрифт и клавиатура.
- [x] Лицензии Media3, актуализация README/архитектуры.
- [x] Подписанный кандидат 0.6.3-rc.1: lint, сертификат, ARM32/64, 16KiB; установлен на Tanix.
- [x] GitHub-публикация 0.6.3-rc.1 с RU/EN описанием, APK, SHA256SUMS и лицензиями; удалённый SHA256 APK совпал с локальным.

Подробные доказательства: ANDROID_AUDIT_2026-12-03.md.

## Rust security follow-up — 2026-12-11
- [x] Resolve seven RustSec vulnerabilities and rustix unsoundness; zero vulnerability audit.
- [x] Root Rust offline tests3/3 and formatting.
- [x] uTP76 standard tests PASS; loss5 PASS, loss20 baseline-reproduced FAIL documented; all-ABI rebuild PASS.
- [ ] Reinstall rebuilt APK and repeat Russian TV regression before publication.
- [x] Chrono maintenance warning and severe-loss limitation retained in RU/EN release notes.

## Final release gate — 2026-12-12 (supersedes pending checkpoints above)
- [x] Final signed APK read back from TV; SHA256 ae009829... matches.
- [x] Entire Russian TV suite11/11 PASS167.288s after diagnostic harness correction.
- [x] Same APK20min ArtPlayer PASS:40samples,1172.068s timeline,1wrap,0bad samples.
- [x] Final phone8/8, live RuTube picture/fullscreen/portrait/persistence, Rust/npm audits0; remaining limitations recorded.
- [x] Published v0.6.3-rc.7 prerelease with APK/checksum/RU-EN notes/licenses; remote APK digest matches ae009829... (source5af04bd).
- Physical-phone/handoff, real disk-full, spoken voice and API37 stripes remain unverified; stable0.6.2 unchanged.

## Active rc8 — 2026-12-12
- [x] Diagnose incorrect fatal-network codec error, raw playback errors, cancelled-prepare spinner.
- [x] Implement localized errors and explicit Retry; preserve position before first successful seek, dispose old player/HLS.
- [x] Typecheck and60Node tests PASS (before final position guard; recheck pending).
- [ ] HLS retry/pre-ready saved-position/device regressions and full signed TV suite.
- [ ] New signed APK,20min soak, Russian/right-monitor visual checks, release RU/EN and digest verification.
- rc7 remains published; rc8 not yet built/published.

- [x] rc7 baseline with owned HLS fixture reproduces fatal-network misclassification (FAIL50.852s). Earlier attempt failed in cleanup and is not counted; cleanup now uses Back and preserves original failures.
- [x] Revised retry ownership in SystemPlayer refreshes source and preparation; child guards initial saved position and suppresses delayed ArtPlayer auto-reconnect URL resets; hls.js retries retained.
- [x] Independent revised-code review: no important remaining issues; mechanical design detector0findings.

- [x] Initial rc8 HLS recovery passed standalone32.273s and3repeats31.752/31.244/38.763s;2earlier quality stalls retained as failures, root cause not declared proven.
- [x] Use next-fragment quality switch (nextLevel) and monotonic30s playback-stall watchdog;61Node/typecheck pass; independent review no important defects.
- [ ] Final watchdog/nextLevel APK revalidation (earlier local e844ecc... build predates final monotonic clock-only edit).

- [x] Watchdog/next-fragment HLS standalone PASS76.676s on local e844ecc... build; final monotonic-clock build is cd8260a5... .
- [x] Final cd8260a5... installed; HLS recovery first scenario PASS in12-case TV suite; remaining cases/20min pending.
- [ ] API35 debug phone9-case suite active (8existing+HLS retry/watchdog); owned public Sintel imported paused through loopback API for test shell.
- No new publication yet; rc7 unchanged.

## Final rc8 gate (supersedes pending rc8 checkpoints above)
- [x] Signed d436c183... TV12/12 PASS200.498s including actual torrent playback.
- [x] API35 same-source debug phone9/9 PASS240.855s including explicit IME dismissal.
- [x] Typecheck/61Node/fresh npm audit; signed APK hash, no instrumentation media in public APK.
- [x] Earlier cd826...20min PASS1443.721s documented separately; final binary has no repeated20min certification.
- [ ] Publish rc8 prerelease and verify GitHub asset digest.
- Stable0.6.2 and previously documented unverified physical-phone/network/disk-full/speech limits remain.

- [x] Published v0.6.3-rc.8 from67b4e4a; remote uploaded APK digest matches d436c183... . README points to new prerelease; stable0.6.2 unchanged.

## Stable-gate follow-up (published binary)
- [x] Exact published rc8 APK20min PASS1219.049s;40samples,1171.958s timeline,1wrap,0bad.
- [x] Added native background,10HLS quality switches, HLS lifecycle/fullscreen portrait restore and real emulator network outage/recovery tests.
- [x] No-peer/sparse/reserve/symlink-safe-cleanup/root exit5/5; Rust fmt/unit3/3/audit0 repeated.
- [ ] TV10-quality-cycle repeat completing.
- [ ] Physical-phone lifecycle/lock/network and uncached rebuffering; no USB phone currently attached.
- [ ] Real ENOSPC remains unverified (guard/reserve checks passed, disk not filled).
- Prerelease retained pending physical coverage; no duplicate APK release needed for test/docs-only changes.

- [x] TV10-quality-cycle +retry/watchdog/native background repeat2/2 PASS93.054s.
- [x]20min final-binary metrics and new test results saved in bilingual stable-gate report; release notes updated without replacing APK.
- Remaining stable gates above are open, not claimed PASS.

## Physical phone — 2026-12-12
- [x] Signed rc8 clean install/hash and Russian first-run UI via Computer Use/scrcpy.
- [x] Full13/13 PASS206.542s incl IME/tabs/import/native/HLS/lock/rotate/bridge result/real torrent.
- [x] Unbuffered HLS real503/recovery1/1 PASS6.207s; storage/exit5/5 PASS4.957s; magnet metadata/restoration.
- [x] Equivalent production-bridge result tests replace hanging AndroidX trampoline; no runtime/APK changes.
- [ ] Real physical Wi-Fi/mobile handoff needs USB (phone currently wireless ADB); actual ENOSPC and spoken voice unverified.

## Stable0.6.3 candidate
- [x] USB real physical handoff/outage/recovery1/1 PASS34.683s (cellularHTTPS200; media may be buffered).
- [x] Dedicated QA emulator actual low-space pause/kernelENOSPC/space recovery1/1 PASS13.057s.
- [ ] Build signed0.6.3/version74; repeat phone/TV and20min on final binary; publish onlyafterPASS.
- No real phone storage filled; spokenvoice remains unverified optional capability.

- [ ] USER fullscreen control clipping blocker confirmed by native-window geometry baselineFAIL; candidate74 not publishable.
- [ ] Version75 measured nativeinsets+fullscreen-onlyCSS controls/settings fix; rebuild, visualphone andbounds regression, repeat finalchecks beforepublication.

- [x] Final79 phone14/14 andfull-screen5min PASS; fullscreen bounds/initialDpadverifiedphone+TV.
- [x] Final79 realtorrentFULLSCREEN20min PASS40samples/0bad.
- [ ] BLOCKER: finalTV14/15; HLSmanual480p rendition switch stalls withbuffer15s (code79-tv-full-soak.txt). Stablepublication prohibiteduntilfixedandretested.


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
