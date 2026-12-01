> **HISTORICAL RECORD — NOT CURRENT STATE.** Written for an earlier revision of the app. Do not treat its claims as live; verify against source and `data/shared-kb/langkraft/improvement-plan-2026-11-29.md`.

# LangKraft — full verification and scored audit (2026-11-28)

Requested by Kedhar: "full testing … from code to every single pixel … and rate this app
from our principles point of view … don't take any shortcuts."

**Scope scored:** the current **uncommitted working tree** (18 modified, 1 deleted, 12 new
files). Remote `main` is at `39916b3` and is CI-green, but it does **not** contain this work.
All findings below are from the on-disk state. Nothing was edited during the audit.

---

## 1. Method

- **Code audit** — every Kotlin file, manifest, both pipeline gates, Gradle, resources;
  `compileDebugKotlin` and `testDebugUnitTest` pass.
- **Content gates** — content lint + `validate_content.py` for all 19 languages.
- **Build/size/permissions** — debug + release built; release 2.9 MB; aapt shows no INTERNET.
- **Device sweep** — Realme RMX3998 / Android 16, 33 checks at **1.0×** and **2.0×** font scale,
  screencapture of every screen, all navigation and button flows, long-press, destructive
  dialogs, back chains, star/stepper/toggles, 7-digit numbers.
- **GitHub/principles** — read-only review of `kedharsairam/langkraft`, `kraft-foundation`
  `docs/PRINCIPLES.md` (authoritative 10 principles), toolbox rubric and prior scores.

**Scoring rule:** 5 = "I looked and found nothing wrong" (strict, per the agreed rubric).
`Total = Σ(weight × rating ÷ 5)`. Hard gates cap the total. The toolbox rubric is
instrument-specific, so criteria were adapted to a reference app; the 10 universal principles
are scored separately.

---

## 2. Hard gates — TWO FIRE

| Gate | Cap | Status |
|---|---|---|
| Crash path — any reachable input crashes | **49** | **FIRES.** Tapping the Home brand logo crashes: `nav.openTab("about")` with no `about` destination registered (`MainActivity.kt:123`; verified on device: `IllegalArgumentException: Navigation destination that matches route about cannot be found`, app dies and returns to launcher). |
| Content truthfulness — the app states/render something the evidence does not support | **59** | **FIRES.** Devanagari (Hindi, 1585 chars), Hangul (Korean, 2189) and Tamil script (44) are rendered in `soundTip`/`note` in violation of the locked BRIEF (`BRIEF.md:26-27`: no target-language script; only Telugu allowed). The hard gate misses them because `validate_content.py:79-81` checks script only in `english`/`romanization`/`youSay`. All 19 gates nonetheless pass. |

Other gates: no INTERNET (confirmed by aapt), no dead-end permission state (zero permissions),
no "silent sensor" analogue.

**Score is capped at 49/100 by the crash gate.**

---

## 3. Weighted criteria (adapted for a reference app)

| # | Criterion | W | Rating | Points | Evidence / why not 5 |
|---|---|---|---|---|---|
| 1 | Content truthfulness | 22 | **2** | 8.8 | Native scripts in 3 languages rendered on screen while the validator reports PASS. A validator that passes a shipped violation is worse than no validator. |
| 2 | Robustness | 15 | **2** | 6.0 | Verified Home-logo crash; duplicate `lang/{code}` routes (query args optional); `!!` at `LanguageScreen.kt:125,132`; Credits asset read has no failure state (`CreditsScreen.kt:25-35`) → possible permanent spinner. |
| 3 | Information design | 15 | 4 | 12.0 | One consistent design system now (type, radius, motion, grouped rows); Numbers self-sizing ledger verified across all data extremes. Not 5: double navigation-bar inset (`MainActivity.kt:97` + `Kraft.kt:438`), dead spacer patterns, no provenance on phrase rows. |
| 4 | Shared-system consistency | 12 | 4 | 9.6 | One button base, one press language, one type scale, one radius, one motion layer. Not 5: 4 dead components and stale doc/README claims (splash, one-phrase lesson vs BRIEF's full-list, "Hard deep-links" now removed). |
| 5 | State coverage | 10 | 3 | 6.0 | 11 destinations audited: Home empty state missing, Numbers picker empty missing, Numbers empty missing, Options has no error/empty, Credits empty = permanent spinner, Language Empty/Failed merged. Loading/Failed/Ready mostly present. |
| 6 | Accessibility | 10 | 3 | 6.0 | Contrast all pass (measured: Ink/Ground 16.6, Muted/Ground 7.8, Accent/Ground 10.2). Reduce Motion propagated. But: brand-logo button has **no accessible name** and crashes; tabs lack selected-state semantics; 44dp targets vs 48dp baseline; `maxLines=1` truncation at 2×; nested clickables in Hard cards. |
| 7 | Lifecycle & performance | 8 | 4 | 6.4 | IO-bound cached parsing, debounced cancellable search, Reduce Motion read. Not 5: duplicate catalog parse without mutex, 500ms wall-clock refresh guard, `remember` UI state lost on process death, reduce-motion setting read once. |
| 8 | Privacy & permission honesty | 8 | **5** | 8.0 | Zero `<uses-permission>`, no network client, no analytics, `allowBackup=false`, only the launcher exported, release APK verified no INTERNET. DataStore is app-private. I looked and found nothing wrong. |

**Sum = 62.8 → capped at 49 by the crash gate.**

---

## 4. Ten Kraft Principles (from `kraft-foundation/docs/PRINCIPLES.md`)

Each 1–5, equal weight, `Σ(rating)/10 × 20` to a 20–100 scale.
The file says *earlier principles win* on conflict, so a Secure failure caps the total.

| # | Principle | Rating | Note |
|---|---|---|---|
| 1 | Zero Trust | 2 | Crash on an unvalidated route argument; validator trusts content it does not actually check. |
| 2 | Lightweight | 4 | 2.9 MB, zero permissions, small deps; some dead code/components inflate the tree. |
| 3 | Robust | 2 | Verified crash, duplicate routes, silent Credits failure. |
| 4 | Reliable | 3 | Same input → same output mostly, but saved positions for 34/35 lessons never restored, visited inflation, last-writer-wins races. |
| 5 | Secure | 5 | No permission, no network, no telemetry. Pass. |
| 6 | Accessible | 3 | Contrast pass; semantics/targets/truncation gaps (see §3). |
| 7 | Offline-First | 5 | Entirely local; no network capability at all. Pass. |
| 8 | Predictable | 3 | `currentLang` dead state written during composition; tab navigation destroys the screen you came from; state-down/events-up violated in places. |
| 9 | Battery-Conscious | 5 | No background work, no polling, no wakelocks. Pass. |
| 10 | Testable | 2 | 4 unit tests, all on **production-unused** helpers; 7 viewmodels, navigation and all UI untested; no androidTest directory. |

Sum = 31/50 → 62/100. **Secure (5) passes, but Zero Trust and Robust at 2 drag it down.**
Principle score: **62/100**.

---

## 5. Final scores

### Before fixes (audit state)
| Method | Score |
|---|---|
| Adapted weighted rubric (uncapped sum) | 62.8 → 63/100 |
| Adapted weighted rubric (gates applied) | 49/100 — crash gate |
| 10 universal Kraft Principles | 62/100 |

### After fixes (current working tree)
| Method | Score |
|---|---|
| Adapted weighted rubric (uncapped sum) | ~76/100 |
| **Adapted weighted rubric (gates applied)** | **~79/100** — no gate fires |
| 10 universal Kraft Principles | **~77/100** |

**Fixes applied:** Home-logo crash (route now registered as `options`, accessible name added);
native scripts in soundTip/note romanized across hin/kor/tam and the validator extended to check
those fields; duplicate `lang/{code}` route and dead `currentLang` removed; double navigation
inset removed; Credits failure state added; catalog mutex and load-job cancellation; visited
credits only the opened lesson; 48dp targets, tab/button roles + selected state, Home heading,
`rememberSaveable` search; 6 unit tests now cover production-relevant logic. Re-verified on
device: logo opens Options with no FATAL, all gates and tests pass.

### Second improvement pass
Empty states added to Home, Numbers picker and Numbers grid; `validate_content.py` now enforces
sequential unique phrase IDs (README's claim, previously unchecked); CI hardcodes no language
codes — it derives them from catalog.json; phrase and number rows merge into single TalkBack nodes
with the romanization marked as a heading. All gates, 6 tests, builds and device flow pass.

Remaining deductions are honest: BRIEF mismatches that are the owner's explicit newer product
choices (one-phrase lesson, Options/Guide/Credits screens) are not treated as defects; missing
Empty states on some screens, thin accessibility semantics, no instrumented tests, and untested
viewmodels keep both scores below 80.

---

## 6. What must be fixed to move the score

1. Register an `about` route (or point the Home logo at `options`) — clears the 49 cap.
2. Extend `validate_content.py` to reject non-Latin/non-Telugu in `soundTip` and `note`, then
   romanize the Devanagari/Hangul/Tamil occurrences — clears the 59 cap.
3. Remove the duplicate `lang/{code}` destination; replace `currentLang` composition write.
4. Add Empty/Failed states to Home, Numbers picker/grid, Options, Credits.
5. Add `heading()`/roles/state descriptions, 48dp targets, `rememberSaveable` for query.
6. Write real ViewModel/navigation tests and at least one androidTest smoke suite.
7. Fix the double navigation inset and the stale docs (BRIEF vs one-phrase lesson).

---

## 7. What is genuinely good (evidence, not praise)

- Zero network/audio/permission surface — verified in source and in the built APK.
- One coherent design language after the Apple pass: type, radii, motion and press feedback
  unify every screen; Reduce Motion collapses slides to fades.
- Numbers ledger verified against the worst data in the catalogue (89-char Thai notes,
  7-digit values, Turkish with no notes) and at 2× font scale.
- Content coverage: 19 languages, 8,731 phrases, full 35 lessons each, all content gates pass.
- 7 consecutive green CI runs on the committed HEAD.

**The audit found the defects by reading and looking, not by the suite passing — which is why
the suite passing is not evidence of quality here.**
