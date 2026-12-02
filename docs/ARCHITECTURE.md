# LangKraft architecture

Current as of 2026-12-01. Describes the shipped tree, not an aspiration.

## Layers

```
presentation/screens  →  presentation/viewmodels  →  domain  →  data
        ↑                          ↑
 presentation/components   presentation/theme
```

- **screens** own composition and navigation callbacks only. Every scrollable screen and fixed action
  row reserves `LocalBottomBarReserve`, the measured height of the floating bar plus a gap.
- **viewmodels** are `AndroidViewModel`s holding a `StateFlow` of an explicit sealed UI state
  (`Loading` / `Ready` / `Failed`). They cancel superseded loads; Search cancels its debounce.
- **domain** holds pure rules (`nextIndex`, `progressLabel`, `orderRecent`) with JVM tests. No Android
  imports in this package.
- **data** owns `ContentRepository` (cached asset parsing), `UserStateRepository` (DataStore) and
  `BackupCodec` (versioned, validated JSON). Import is explicit Merge or Replace.
- **navigation** declares typed routes. `MainActivity` maps them to screens and to the four tabs.

## Content

`app/src/main/assets/langkraft/` is the source of truth: one JSONL file per language (~460 rows),
per-language numbers and sound-check JSON, one shared emergency card and a catalog. Content is
parsed once and cached; Home reads only catalog counts, so a cold start does not parse 8,731 rows.

`pipeline/validate_content.py` is a hard gate per language: sequential IDs, 35 lessons, Latin-only
visible text (Telugu allowed only in sound-reference fields), anchors, provenance, cross-field
consistency, reviewed-row regression guards, auxiliary data shape, catalog agreement and emergency
card agreement. `pipeline/lint.mjs` checks the corpus as a whole. `pipeline/gate_selftest.py` injects
six defects into a temporary copy and fails if the gate does not name each one.

## State and privacy

All user state is local DataStore: stars, positions, visited lessons, acknowledgement set, last and
recent languages, and accessibility preferences. Backups are exported as versioned JSON; import
validates the schema before touching state. `allowBackup=false`. The only permission is `INTERNET`,
used solely by the manual, opt-in GitHub Releases check; its JSON and asset checksum are validated.

## Verification

Every change runs the same gates: lint, 19 content gates, gate self-test, JVM unit tests, debug and
release builds, device ViewModel and backup instrumented tests, APK permission/signature/alignment
checks, then a device install and smoke with 0 FATALs. CI runs the full suite on an API 35 emulator.
The local Pixel 8a is on Android 17, where the pinned Espresso cannot call
`InputManager.getInstance`; that is a test-toolchain limitation, not an app failure.

## Known exceptions (owner decisions, not defects)

- The bottom bar is a WallKraft-style floating glass pill with an AGSL displacement shader; this
  departs from the locked Neo-Brutalism document's "no glassmorphism" rule, recorded in the shared KB.
- The manual update check adds `INTERNET` despite the original zero-permission brief.
- Search accepts a typed query; the typing ban applies to answers and translation input.
- Telugu characters appear only in sound-reference fields.
