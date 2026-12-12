# Rust security remediation — 2026-12-11

The production Cargo.lock previously contained seven RustSec vulnerabilities: ringbuf (RUSTSEC-2026-0293), rustls-webpki (0382), serde_json (0649,0650,0659), url (0592), webpki-root-certs (0383). Updated to ringbuf0.5.3, rustls-webpki0.103.17, serde_json1.0.157, url2.5.9 and webpki-root-certs1.0.12. Also upgraded unsound rustix1.1.5 to1.1.6 and yanked serde/pin-project-lite releases.

Registry librqbit-utp0.7.0 requires ringbuf0.4. Its source is now vendored unchanged with its Apache2 license and provenance; only its ringbuf manifest constraint changes to0.5.2. The root Cargo patch selects exactly one uTP/ringbuf implementation. No advisory suppression was added.

Fresh cargo-audit0.23.0 report: **0 vulnerabilities**. Remaining informational warning: chrono0.4.46 is unmaintained (RUSTSEC-2026-0543), pulled through librqbit-dht9.0.1. This is not a claim that the dependency tree is risk-free. Replacing DHT time serialization requires a separate compatible upstream change.

Root cargo fmt --check and cargo test --locked --offline: PASS,3/3 tests. Upstream uTP library tests: PASS76,2 upstream ignored loss-simulation cases. Tests include data integrity, IPv4/IPv6/dual-stack, libutp interoperability and graceful/abrupt resource cleanup. Signed Android rebuild and release lint PASS (5m30s). APK SHA256:5530b97695a15b6362759ef39ad7bb023098428d27c9449661f07dc28f347038. Rebuilt TV regression pending. Prior rc7 APK/tests predate these Rust changes and do not validate them.

Reports are local ignored files: release-local/dec11-rust-audit-fixed.json, dec11-rust-security-tests.txt, dec11-utp-security-tests.txt, dec11-security-release-build.txt. Do not commit generated binaries or caches.

Extended ignored tests were explicitly enabled:5-percent packet loss PASS;20-percent FAIL (remote inactive timeout). An isolated unmodified upstream0.7 baseline with ringbuf0.4.8 also FAILS with the same timeout. This is an existing upstream high-loss limitation, not evidence that the ringbuf update caused it. No timeout or assertion was weakened. Keep this failure visible; severe loss recovery is not certified.

A final web-only rebuild localized RuTube network/link errors. Final APK SHA256:ae009829c4e7a37ac5f1c1c7a03cb67afd1fefe63c0d3dc07d5cd98a615e57d3. Rust lock/native security fixes unchanged. Phone repeat8/8 PASS187.703s; final Russian TV suite+20min soak active. The preceding soak was intentionally interrupted after about7minutes for this web-copy fix; instrumentation reported process crashed because the test target was explicitly force-stopped, not a spontaneous app crash.

2026-12-12 repository-lock audit also found22 advisories in the copied upstream librqbit library Cargo.lock. Cargo does not use this library lock when building the Android binary. Removed that stale nonproduction lock and ignored standalone regeneration; the authoritative android/rust/Cargo.lock is retained and freshly audited at0 vulnerabilities. This metadata cleanup does not change the tested APK/native bytes. No suppression added.

2026-12-12 fresh RustSec audit:0 vulnerabilities; only chrono maintenance warning. Root cargo fmt --check and locked/offline unit tests3/3 repeated PASS after unused vendor-lock removal. npm audit also0advisories. Reports: release-local/dec12-rust-audit.json, dec12-rust-tests.txt, dec12-npm-audit.json.

Independent read-only review found no important issues in the uTP patch/provenance, localized error handling or removal of the unused library lock. Device instrumentation was not modified to bypass failures.

Final20min ArtPlayer PASS on Dec12 (40samples,1172.068416s timeline,1wrap,0bad samples). Complete suite initially10/11 because new RuTube test counted player-option requests as catalog requests. Diagnostic confirmed4URLs; test now selects the retry search by query instead of global request index. Runtime APK unchanged. Whole-suite rerun pending.

Final whole TV suite after harness correction:11/11 PASS167.288s, same APK bytes.20min result remains PASS. See RELEASE_ANDROID_0.6.3-rc.7.md for final evidence and limitations.
