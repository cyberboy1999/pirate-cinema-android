# Android dependency resolution

The Android binary owns the authoritative lockfile: ../../rust/Cargo.lock.
Cargo ignores a dependency library own lockfile when resolving the application.
The copied upstream Cargo.lock was removed on2026-12-12 because it pinned a
separate, stale dependency graph (22 advisory findings) that was not used for
APK builds. No application dependency was removed or advisory suppressed.

Build and audit through android/rust/Cargo.toml and android/rust/Cargo.lock.
The root manifest patches librqbit-utp to the local security update using
ringbuf0.5.3. See docs/ANDROID_RUST_SECURITY_2026-12-11.md at the repository root.
