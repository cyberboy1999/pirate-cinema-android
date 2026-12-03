# Android audit — 2026-12-03

Work in progress; this is not a release approval. Desktop is read-only reference.
Android checkout: `C:\android rust`, baseline `0aecd3d` plus local changes.
Physical target: Tanix W2, Android 11/API 30, 192.168.3.142.

## Functional comparison from source

| Area | Android | Desktop | Action / limitation |
| --- | --- | --- | --- |
| Torrent runtime | JNI + embedded librqbit 9.0.1 | Rust embedded librqbit | Keep Android sparse 384 MiB LRU and loopback Range server |
| Player | New Media3 native Activity; external chooser retained | ArtPlayer + FFmpeg/HLS | Direct native decoding first; no heavy software transcode by default |
| History | localStorage keyed by torrent/file | SQLite per-file records | Preserve data; SQLite migration not implemented |
| Resume | Native position returned on Activity exit | Player controller progress | Native lifecycle test added; full process-death history not yet verified |
| Episodes | Existing file/season grouping | File/season grouping | Native completion now routes to next episode when enabled |
| Tracks | Media3 controls/capabilities | FFmpeg-selected tracks | MKV two AAC tracks and embedded SRT verified on Tanix |
| Search | Native local RuTor index, Cinemeta lookup | Rust catalog/search | Race cancellation, relevance and debounce audit incomplete |
| Metadata | Cinemeta, optional TVmaze | Wider Rust metadata pipeline | Reuse normalization/confidence rules, not desktop UI code |
| Navigation | React/Capacitor + TV spatial focus | Dioxus desktop | Android Back now closes editor/dialog/player before leaving |
| Updates | Standalone GitHub repository | Desktop repository | Corrected URL and universal ARM APK recognition |
| Backup | Local JSON with rollback | SQLite/profile migration | Keep format and existing history intact |
| TV | WebView interface and D-pad | Desktop layout | One focus outline, row-aligned focus, flex sizing fixes |

## Observed and fixed

- WebView 84 produced black startup screen. Google Play update to WebView 158
  restored rendering on Tanix; no reset of user data required.
- Right from Russian on onboarding jumped to Start. Prefer overlapping rows/columns.
- TV focus changed anchored controls to relative position. Preserve absolute placement.
- Duplicate visual halos: removed focus shadow/zoom, kept single mint outline.
- Search results used conflicting fixed heights. Use flex within viewport.
- Editing arrows were intercepted by menu navigation. Leave cursor/selection to IME.
- Back only understood the player hash. Added editor/modal/section handling.
- Android updates queried Desktop and rejected universal ARM artifacts. Fixed both.
- RESULT_OK from external player falsely implied watched completion. Require actual duration/position.
- Player launch discarded the detail card. Keep it behind playback for return.

## Evidence

- 2026-12-04 public Sintel swarm (08ada5a7a6183aae1e09d831df6748d566095a10),
  actual file index5, NativePlayerTest passed12.108s: rendered frames, pause,
  forward/back seek and release. Source engine ran in production package,
  Media3 in .dev, so this is not a full single-package UI acceptance test.
  Later stats showed129302391/129302391 bytes complete; incomplete playback
  is proven separately by the rate-limited owned torrent test above.

- Controlled torrent->loopback Range->native Media3 test passed on Tanix:
  11.225s, actual rendered frames, pause and seeking both directions, release.
  Owned 19,338,809-byte video, seeder rate 64KiB/s, only 1,578,553 bytes
  obtained at observation and finished=false. This verifies incomplete-file
  streaming, not the full search/detail/selection UI chain.

- Resumed physical run: TvFocusTest + NativePlayerTest passed together,
  OK (2 tests), 16.611 seconds. Clipboard paste and immediate player detach
  after finish are now confirmed on Tanix after the releasePlayer fix.

- Node regression suite: 31 passed before adding standalone-update regression.
- TypeScript and debug APK build passed with Media3 1.9.4.
- Physical native instrumentation: `NativePlayerTest` passed (1 test, 10.549 s),
  actual owned local video start, pause, forward/back seek, resume, detach on exit.
- Initial public Google sample returned HTTP 403 on this network; test failed honestly
  and was replaced by the existing owned fixture. This did not prove torrent streaming.
- Android keyboard opens on OK; typed Sintel survives keyboard dismissal.
- Clipboard instrumentation passed; full Back navigation coverage remains pending.

## Remaining release blockers

20-minute soak, network loss/recovery, full process-death UI restoration, mobile
viewports/gestures, PiP, full navigation/back/focus tests and resource measurements
remain incomplete. Publication is authorized as a prerelease, not stable.

## Final publication review — 2026-12-04

After installing the final signed APK, a repeat Sintel test initially failed its 60-second startup assertion: the restored torrent was paused with zero cached bytes (payload cache is intentionally reset between engine runs). The test had omitted the resume step. After POST /start, the same render/pause/forward-and-back seek/release test passed in 19.362 seconds. This verifies the updated production engine with the separate debug instrumented player; it does not prove a full signed-app UI navigation flow.

Source review found that clearing history could recover the last native checkpoint at next startup. Fixed by deleting native preferences and storing a recovery cutoff in localStorage (also prevents an already pending startup response from restoring cleared history). The recovery regression assertions pass in the 34-test Node suite. Signed release rebuilt successfully with release lint, certificate and ABI/alignment checks; full device UI clearing flow is still unverified.
