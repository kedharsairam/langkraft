# Contributing to LangKraft

## Before changing anything

Read `data/shared-kb/INDEX.md`, `preferences.md` → "LangKraft non-negotiable product rules", and
`data/shared-kb/langkraft/improvement-plan-2026-11-29.md`. Product rules are constraints, not
suggestions: no audio/TTS, microphone, typing drills, exercises, self-grading, streaks, points,
gamification, native scripts in visible fields, accounts, telemetry or runtime content. All four
documented exceptions are listed in `docs/ARCHITECTURE.md`.

Never propose F-Droid or store submission. Never add a `Co-Authored-By` or similar attribution
trailer to a commit. Ask before committing, pushing or tagging.

## Gates (all of them, every change)

```bash
node pipeline/lint.mjs
for c in $(python3 -c 'import json;print(" ".join(x["code"] for x in json.load(open("app/src/main/assets/langkraft/catalog.json"))))'); do
  python3 pipeline/validate_content.py "$c" || exit 1
done
python3 pipeline/gate_selftest.py
./gradlew testDebugUnitTest assembleDebug assembleRelease
./gradlew connectedDebugAndroidTest
```

Then install the fresh debug APK on the phone, launch it, and check version and FATALs. Gates
passing is not a substitute for the app being on the device. CI is authoritative for the full
Espresso suite on API 35; the local Pixel runs Android 17, where two Espresso smoke tests cannot run.

## Code rules

- Pure logic goes in `domain` and gets a JVM test. Android state goes in a ViewModel with an explicit
  sealed `UiState`.
- Every scrollable screen reserves `Spacing.BarReserve` so its last row clears the floating bar.
- Shared UI primitives live in `presentation/components`; do not hand-roll a second press language.
- Adding a language is a data change: add its JSONL, numbers and sound-check files, a catalog entry,
  flag drawable, and emergency lines; then run all 19 gates. Do not add a language code to CI.

## Releasing

Version and signing stay manual and require approval. Build the signed release, run
`pipeline/make_release_assets.sh`, then `python3 pipeline/release_notes.py` for the release body.
Attach the APK, `SHA256SUMS.txt` and `RELEASE-VERIFY.txt`. Never submit to a store.

## Documentation

`docs/INDEX.md` labels which audit documents are current and which are historical. Update the shared
KB tracker in the same session as any change. `docs/SCORE-2026-11-30.md` is the evidence-based score
record; update it with measured results, not aspirations.
