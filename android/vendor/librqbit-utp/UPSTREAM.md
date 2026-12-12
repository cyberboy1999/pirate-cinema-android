# librqbit-utp local security patch

- Source: crates.io librqbit-utp 0.7.0 (Apache-2.0).
- Upstream: https://github.com/ikatson/librqbit-utp
- Upstream commit: c26f57b2debbe35ed0ace1ad419de529f7a5bf95.
- Registry package checksum: 4f3bfdc73944bc76cab24d5690a98816770040a654c449edf5ff2b9ba22626aa.
- Production change: ringbuf dependency constraint 0.4.7 -> 0.5.2, resolving 0.5.3 in the application lockfile, to fix RUSTSEC-2026-0293. Rust source is unchanged.
- Source, examples, test resources and license are retained. Registry cache metadata is omitted. A local .gitignore excludes the standalone test lock/target; the application Cargo.lock is authoritative for APK builds.

Regression: 76 upstream library tests pass. Explicit loss simulations:5% passes;20% fails with remote inactivity, also reproduced using unmodified upstream with ringbuf0.4.8. No test/timeouts were weakened. See docs/ANDROID_RUST_SECURITY_2026-12-11.md in the application repository for the complete verification record.
