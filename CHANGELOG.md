# Changelog

## 2.9.0 — 2026-12-01

- Floating WallKraft-style glass bottom bar with a ported AGSL displacement engine; every scrollable
  screen reserves space so its last row clears the bar.
- Home rebuilt as a scannable grouped list: Continue, Recently used, Languages, More languages.
  Recent languages persist and travel in backup/import. Phrase counts removed from list rows.
- Non-bar UI brought onto the locked Neo-Brutalism system: `#0B0B0C`/`#F2F1EE` tokens, 0dp radius,
  2dp ink borders, 56dp targets, mono spoken text and numbers, 150ms fade-only motion.
  The glass bar remains the recorded owner exception.
- Espresso 3.7.0 closes the Android 17 test gap; 28 JVM and 16 device tests now pass locally.
  Content validator hardened and a gate self-test proves six injected defects are detected.
- Reduced-motion follows live system changes; DataStore writes are serialized; bottom-bar role
  semantics added; unused dependencies removed; architecture, contributing and ADR docs added.

Verification: lint, 19 content gates, gate self-test, 28 unit tests, 16 instrumented tests,
debug/release builds, signed and aligned APK, 0 FATALs on Pixel 8a / Android 17.
Final score record: `docs/SCORE-2026-11-30.md` (47 dimensions, 9.11/10).

## 2.8.0 — 2026-11-30

Robustness, verification and accessibility fixes; signed release with checksums.
