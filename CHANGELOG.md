# Changelog

## 2.12.0 — 2026-12-03

- Added fail-capable domain Result tests, unknown emergency/numbers deep-link tests and compare-mode
  coverage; unknown emergency codes now show a visible failure state.
- ADR 0007 records Apple-alignment boundaries: locked product decisions stay divergent.
- Verified on Pixel 8a and RMX3998: adaptive bar, keyboard hiding, Home tiles, phrase/Hard steppers
  and sound-check action all clear the floating bar at 1x and 2x.

## 2.11.0 — 2026-12-02

- Home situation chips (Basics through Travel & emergency) jump into the current language.
- Language catalogue is now a compact two-column tile grid (one column at 2x font scale), separate
  from the detailed Continue and Recently used rows. Bench languages use outlined tiles.
- Search: relevance ranking, language and situation filters, lesson/situation-name matching,
  and a "Compare languages" mode showing the same English phrase across languages.
- `youSay` stress chunks are underlined/bold; phrase rows show source and checked date.
- Continue resumes the exact saved phrase; "Show to a local" shows the language name and larger text.
- Language index shows a context card, labelled sound-check replay and conversation-kit chips.
- Conversation kits: read-only sequences built from existing phrases in a situation.
- Build-time provenance cross-check against ATTRIBUTION.txt; screenshot gates at 1x and 2x.
- Bottom bar now uses safe-drawing insets and a measured height instead of OEM-dependent
  navigation-bar padding; all screen reserves follow the measured value, not fixed dp constants.
- Labelled rhythm/register rows in the language context card; reduced Home's trailing spacer.
- 2x polish: top-bar titles wrap to two lines instead of truncating; glass pill is slightly more
  opaque so content behind it stays quiet.
- Keyboard: the floating bar hides and its reserve drops to zero while the IME is visible; content
  uses `imePadding` so nothing jumps under the keyboard.
- Language index: Search/Hard top-bar duplicates removed; rhythm/register collapsed to one line;
  conversation kits moved into their expanded sections so categories dominate the screen.
- Sound-check Acknowledge restored as the gold primary button; no surrounding panel.
- CI repository mirror added to avoid Maven Central 429 failures.

## 2.10.0 — 2026-12-02

- Restored LangKraft's approved visual identity after owner feedback: navy palette, serif reading
  hero, gold italic pronunciation, rounded cards, quiet borders and directional transitions. The
  glass bar, grouped Home, recents, accessibility semantics, tests and validation work are kept.
- Fixed bottom-bar clearance on fixed action rows that the earlier scroll-container pass missed:
  the sound-check `Acknowledge` button and the lesson `Show to a local` / stepper row.
- Replaced the single bottom reserve with per-screen values measured on device at 420 dpi:
  104dp for ordinary screens, 132dp for dense lists, 128dp for the lesson row, 120dp for the
  briefing action. Measured clearance is now 33–59 dp across the app.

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
