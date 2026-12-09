# Android npm build-tool security follow-up — 2026-12-09

Production-only pnpm audit initially reported0advisories. A subsequent full audit
including devDependencies found32 advisories:1critical,24high,7moderate. These
were in the Capacitor CLI build-tool chain, not imported Android runtime modules.
This distinction does not make the Windows build risk acceptable.

## Scoped fixes
pnpm-workspace.yaml overrides, pinned in pnpm-lock.yaml:
- @capacitor/cli>tar8.0.2
- @ionic/utils-subprocess>cross-spawn7.1.1
- rimraf>glob14.0.6 (resolves patched minimatch11.0.8)
- xcode>uuid11.1.1

Examples from the audit database:
[cross-spawn Windows command injection](https://github.com/advisories/GHSA-ghv9-86vm-4v8m),
[cross-spawn command-path injection](https://github.com/advisories/GHSA-w3gc-668g-rf8f),
[tar memory/CPU exhaustion](https://github.com/advisories/GHSA-7c32-79xj-j3jp),
[glob ignore handling](https://github.com/advisories/GHSA-c6wh-w8c3-cv3g),
[uuid buffer bounds](https://github.com/advisories/GHSA-w5hq-g745-h8pq).
Pinned patched versions were verified against registry manifests and audit ranges.
No CLI/core major upgrade or Android runtime dependency change. Node>=22.13
already satisfies the updated tool requirements. CJS exports remain supported.

## Validation
- Full pnpm audit after install:0advisories across production/dev/optional tree.
- Frozen lockfile install with scripts disabled PASS.
- TypeScript59Node, Capacitor Android sync, release build/lint/signature/16KiB PASS.
- CJS smoke: Capacitor tar.extract and xcode uuid.v4 available.
- Compiled WebView JS hashes unchanged after tool fix.
- Rebuilt APK hash exactly matches the installed long-test APK:
  38c3c02fa49f08c5bc99f0d70071071b90e711ade6b225de5662c81dcb3108f4.
- No need to restart or replace the APK while the20-minute test is active.

Limits: audit is the npm advisory database at this run, not proof of no unknown
vulnerabilities. It does not cover Maven/Rust/Android firmware. Existing Android
sync/build is exercised; creating a new iOS project/unpacking arbitrary archives
is not an acceptance scenario. Recheck scoped overrides when updating Capacitor.
Ignored local receipts: rc6-dependency-audit-all.json, rc6-dependency-audit-fixed.json,
rc6-tooling-release-build.txt, rc6-runtime-assets-before-tooling.json.
