# Desktop / Android parity — source audit

| Area | Desktop reference | Android baseline | Work |
| --- | --- | --- | --- |
| Engine | embedded librqbit, FFmpeg HLS | JNI librqbit, loopback Range, 384 MiB sparse LRU | Preserve; audit Range/cancellation |
| Player | ArtPlayer/HLS controls | ArtPlayer/hls.js + Media3 + external chooser | Browser-compatible ArtPlayer restored; native lifecycle/track selection checked |
| Library/history | SQLite, per-file progress | localStorage + native checkpoint | Preserve identifiers and migration; test cold recovery |
| Search | local RuTor / optional Torznab | native local RuTor + existing sources | Audit stale requests, retry, index promotion |
| Navigation | persistent desktop shell | React detail and player screens | Preserve query/results/scroll/focus on Back |
| Favorites/watch later | local named lists | Not exposed in baseline mobile library | TODO |
| Posters/descriptions | local cache, provider identity confidence | Cinemeta + optional TVmaze, local cache | Audit ambiguity, fallback covers, privacy |
| Series | seasons, per-file resume, next | episode grouping; React auto-next | Native stable episode IDs and aspect recreation PASS |
| Online video/playlists | local RuTube library/history | RuTube section, API-resolved playback | Audit recovery and async cancellation |
| Backup/diagnostics | local backup, diagnostics | JSON backup/rollback, local checks | Preserve and extend new local fields |
| TV | desktop keyboard/remote | spatial D-pad, read-only fields until OK | Emulator tests; physical Tanix testing authorized and performed |
| Branding | graphite; actual accent #f5c451 | graphite, desktop gold #f5c451 | Phone/TV styling and compact settings implemented; current QA report linked in PROJECT |

Reference: current Desktop source in the separate download-center worktree. No Desktop files are modified by this task.

Current source and physical verification audit: [2026-12-09](ANDROID_AUDIT_2026-12-09.md). RuTube cancellation/playlist identity/Back fixes are in local rc.5; favorites/watch later and configurable Torznab remain absent.
