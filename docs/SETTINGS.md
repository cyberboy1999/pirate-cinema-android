# Settings refinement — 2026-12-05

The SettingsPanel component replaces the long connection-first settings page with a compact task-oriented screen. Playback, language, phone/TV controls and Cinemeta are immediately visible. Storage/backups and engine diagnostics use native disclosure rows. Updates and destructive history clearing remain at the bottom.

No preference is hidden behind an unlabeled icon. All actions keep a minimum 44px touch target (48px at wider widths), switches expose aria-checked, segmented choices expose aria-pressed, and disclosure summaries are keyboard/D-pad focusable. No text field is activated automatically. The local engine address is shown as text because saveServer restores the fixed loopback endpoint; the previous editable field implied unsupported custom-server behavior.

EngineStorage retains its existing safety-limit controls and now names the separate 384 MiB streaming LRU correctly. The mpv installation check is marked optional rather than suggesting it is an application dependency.

Validation:
- pnpm run mobile:typecheck: PASS.
- Impeccable detector on SettingsPanel.tsx, settings.module.css and EngineStorage.tsx: [] (no findings).
- Real Chromium renders inspected: 390px Russian phone panel and 900px English TV-width panel. No overlap or horizontal clipping observed in the isolated component harness.
- Images are local ignored QA outputs: release-local/settings-phone.png and release-local/settings-tv.png.
- Integration with the complete app stylesheet and physical D-pad/checkbox/action checks remain required after the parent integrates the component. These are not claimed as passed by the component-only render check.
