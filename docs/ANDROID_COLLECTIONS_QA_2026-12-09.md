# Android collections follow-up — 2026-12-09

Local signed candidate71/0.6.3-rc.6. Public prerelease remains rc.4.

## Implementation
Favorites and Watch later are two canonical, deduplicated torrent-hash lists in
pirate-cinema-mobile-collections. No history/metadata copies, remote persistence
or new dependencies. At most10000 hashes per list. Detail toggles expose
aria-pressed; existing library chips filter entries. Query/genre/sort filters
still apply. Cache eviction/restart does not remove collection membership.

Backup schema3 stores both lists; legacy1/2 parse and do not replace current
membership during restore. New-format malformed collections are rejected.
Export and restore-safety snapshots use one currentBackup function. A reviewer
caught a missing collections field in the original safety snapshot; fixed before
final physical acceptance. Quota failure keeps previous stored data and the UI
only updates after a successful transaction.

## Evidence
- TypeScript and59Node tests PASS, including list serialization/validation,
  schema3 roundtrip/corruption, legacy parsing and quota rollback.
- Signed rc.6 TV instrumentation5/5 PASS57.2s. New CollectionsTest uses D-pad OK,
  WebView reload, both library filters, remove-membership, actual UI export,
  import of the same captured backup with empty lists and Undo exact membership.
  File-picker transport is mocked; no actual file chosen/written. Original local
  collections and safety-backup key restored in finally and UI reloaded.
- Same batch: RuTube deterministic mocked response race/Back, real .torrent
  upload paused, root exit/cache cleanup, real public Sintel decode/seek/fullscreen.
- Build/release lint, permanent signer, ARMv7+ARM64, ZIP/ELF16KiB checks PASS.
- scrcpy visual inspection: compact filters fit the TV viewport, detail actions
  use existing horizontal scrolling group; no redesign or extra focus halos.
- First attempted batch was invalid: setup exec timed out in auto-review before
  creating test/version files; retry only built oldrc.5. CollectionsTest was not
  found and rc.6 install path absent. Recorded as failed, not device coverage.
  Setup corrected and later rc.6 batch passed.

## Long run / limitations
rc.6 20-minute signed-main ArtPlayer soak PASS1/1,1237.419s total including preparation and final fullscreen/Back checks. Trace40samples, observed timeline1173.581s,28294decoded frames,1loop wrap;0paused/error/hidden samples. This is the actual final rc.6 APK, not rc.3 coverage. The14:48 Sintel MP4 was muted and looped; audible audio, episode auto-next and20minutes of peer downloading are not proved (the129302391byte torrent completed early).
Physical phone, Wi-Fi/mobile handoff, real disk-full and spoken phrase remain
unverified. RuTube UI regression mocks HTTP responses, not provider availability.
CollectionsTest currently uses Russian collection labels on the Russian TV
profile; English UI has translated labels, but English-profile UI test not run.

APK SHA256:38c3c02fa49f08c5bc99f0d70071071b90e711ade6b225de5662c81dcb3108f4.
Local artifact release-local/android/0.6.3-rc.6/Pirate-Cinema-Android-0.6.3-rc.6-arm32-arm64.apk.

Full npm audit subsequently found32 build-tool advisories; scoped overrides reduce them to0. Rebuild is bit-identical to the installed rc.6, so ongoing soak covers the final artifact. Details: ANDROID_DEPENDENCIES_QA_2026-12-09.md.

## Resource samples and final receipt
Main-process PSS sampled about206–217MiB,1Activity/1WebView. /proc10s CPU deltas
69.9%,67.3%,71.4% of one core, verified CLK_TCK100. These are not whole-app-plus-
renderer/codec totals, instantaneous peaks or zero-leak proof. No main-process
resource growth trend in these samples. Crash buffer empty; no matching app
ANR/crash in captured5000event buffer. Temporary instrumentation removed; only
main71/rc.6 installed. Device base.apk sha256 equals the local candidate hash.
Earlier long-run failures did not reproduce; their original cause is still
unproven. No stable certification or new public release.

An initial single top snapshot showed162% app CPU; later explicit10s /proc deltas were67–71%. This does not claim a low startup peak or a universal resource budget for other boxes.
