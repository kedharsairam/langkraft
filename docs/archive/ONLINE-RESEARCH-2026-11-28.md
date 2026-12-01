# LangKraft — online research for improvement (2026-11-28)

Requested: "go online and do extensive research for improving this app in any way possible."
Research only — no code was changed during this phase.

## Method / sources

`websearch` returned HTTP 402 throughout; all research used direct URLs via webfetch.
Three parallel tracks: (1) offline phrasebook UX / Play Store / academic, (2) Android Compose
technical quality (developer.android.com), (3) Apple HIG (20 pages via the `.md` endpoints).
Failed URLs and caveats are recorded inside each track; nothing below is invented.

Sources used heavily:
- Apple HIG: typography, accessibility, motion, buttons, search-fields, lists-and-tables,
  toolbars, tab-bars, sheets, alerts, action-sheets, modality, feedback, icons, sf-symbols,
  loading, onboarding, color, layout, playing-haptics.
- Android Developers: architecture, state, side-effects, state-saving, stateholders,
  navigation, multi-back-stacks, predictive-back, type-safety, compose accessibility
  (semantics, testing), testing fundamentals, compose testing, baseline profiles, stability,
  lists, insets, adaptive layouts.
- UX: NN/g (mobile UX, search visible and simple, no-results SERPs, visibility of system
  status, progressive disclosure), Wikipedia (phrasebooks, pronunciation respelling,
  IPA, spaced repetition), Wikivoyage phrasebooks (French, Japanese), Anki docs,
  Crossref/arXiv, and Google Play listings for Google Translate, iTranslate, Bravolol,
  My Travel Phrasebook, Travel Phrasebook Pro, SeQuoia Phrasebook, ENDEVLAB, Memrise,
  Duolingo.

---

## Cross-cutting findings (where all three tracks agree)

1. **State must survive interruption.** NN/g: "average mobile session is 72 seconds … design
   for interruptions … save state at all times." Android: `rememberSaveable` / `SavedStateHandle`
   for input, navigation and scroll state. LangKraft currently keeps search query (now fixed),
   Hard selection, expanded section, briefing dismissals, and confirmExit in `remember`/plain
   state — lost on process death.
2. **Search is the primary path and must succeed on the first query.** NN/g: mean query 2.0 words;
   first-query success 51%, second 32%, third 18%; "almost half … gave up immediately", users
   "almost never look beyond the second page". Play listings (My Travel Phrasebook, Bravolol)
   advertise "instant search" in English, target language, or phonetic spelling. LangKraft
   searches all three fields already (good) but has no recents, no suggestions, no scope filter,
   and no no-results recovery beyond a plain "No matches."
3. **Situational categories + fast favorites.** Phrasebooks are "divided into thematic chapters
   according to the purpose of communication" (Wikivoyage); reviews describe showing the phone
   to a driver/waiter; favorites must be local and instant. LangKraft already has 7 situational
   sections and a Hard tab — aligned. Hard is a binary star; research suggests a confidence tag
   (easy / needs practice / hard) with a read-and-repeat queue is more useful than a quiz.
4. **Romanization needs a legend and honest limits.** Wikipedia's respelling convention:
   hyphens for syllables, CAPS for stress, doubled vowels for length; Wikivoyage French openly
   says guides are "open to interpretation" and gives "not X" examples (Japanese: "not
   *kounneeCHEEua*"). LangKraft uses CAPS + hyphens correctly but shows no legend on the
   phrase card and no "common misreading" notes; the Guide screen explains notation but is
   buried in Options.
5. **Reduce motion + haptics semantics.** HIG: make motion optional, supplement with haptics,
   "avoid overusing haptics", selection haptics for steppers; Android: persist motion preference
   in DataStore. LangKraft has custom `KraftHaptics` on every tap with no off switch and reads
   `Settings.Global.ANIMATOR_DURATION_SCALE` directly (not persisted/testable).
6. **Politeness is a user requirement, not a detail.** Bravolol reviewer: "would be so useful if
   it actually taught you the polite versions first … inconsistent"; Wikivoyage French: *tu*
   with a stranger "may offend". LangKraft's content is polite-first and the audit confirmed it —
   this is a real strength to surface, not hide.

---

## Findings by track

### A. Phrasebook UX / domain
- **Show-to-local is a first-class use case** (Bravolol: play audio to a waiter; travel reviews
  about showing an address to a driver). With audio forbidden by LangKraft's brief, the large
  you-say text must be legible at arm's length — a "show to local" presentation mode could be
  added without breaking the brief (pure text, bigger type).
- **Offline as a promise** (My Travel Phrasebook: "no Wi‑Fi or mobile data needed … no data
  collected"; a Bravolol reviewer calls offline-behind-paywall a trust failure). LangKraft is
  fully offline with zero permissions — but does not state this anywhere except Options → Your
  data. A low-key, persistent "works offline" signal on Home would convert an invisible strength
  into trust.
- **Progressive disclosure ≤2 levels** (NN/g). LangKraft's one-phrase lesson with a stepper is
  compliant; the Guide → Credits hierarchy is also fine.
- **Empty states** (NN/g): "clearly explain no matches, offer starting points, keep the original
  query, suggest similar queries, offer a browse fallback." LangKraft's "No matches." is the
  bare minimum — could keep query (already does) + add "Browse lessons" fallback.
- **Spaced repetition without quizzes** exists: confidence-based review (Wikipedia), Anki's
  "flag/bury" model, Wikivoyage's "5 words a day for a month" advice. LangKraft's Hard tab is a
  manual pile; a lightweight "review queue" that cycles starred phrases in reading order (no
  scoring) would fit the brief. Note the risk: gamification complaints about Duolingo streaks —
  do not add scores/streaks.

### B. Android Compose technical quality
- **P0 bottom-tab back stacks**: official pattern requires `launchSingleTop = true`,
  `restoreState = true`, `popUpTo(graph.findStartDestination().id) { saveState = true }`.
  LangKraft's `openTab` has all three pieces except it hardcodes `"home"` instead of
  `findStartDestination()`, and Search/Hard opened from a lesson pop that lesson. Nested graphs
  per tab are the documented structure.
- **P0 state ownership**: no state writes/composition side effects; collect flows with
  `collectAsStateWithLifecycle()`; hoist state to ViewModels; `rememberSaveable` for transient UI
  state. LangKraft's `currentLang` composition write was already removed in the audit fixes.
- **P0 tests inverted**: official guidance says test ViewModels, data and domain. LangKraft's
  unit tests historically targeted unused helpers; 7 viewmodels, navigation and UI untested; no
  `androidTest`. Compose 1.8+ `ui-test-junit4-accessibility` + `enableAccessibilityChecks()` is
  the right automated accessibility check.
- **P1 type-safe routes** (Navigation 2.8+ `@Serializable` routes) instead of 11 string literals.
- **P1 baseline/startup profiles** — ~30% faster first launch; no profile exists.
- **P1 replace `Settings.Global` reduce-motion** with a DataStore preference + `CompositionLocal`
  — testable and persistent, matching existing infrastructure.
- **P2 adaptive layouts**: window size classes, `NavigationSuiteScaffold` (bar → rail),
  `ListDetailPaneScaffold` for large screens; Android 15 edge-to-edge with targetSdk 35 needs
  insets consumed via Scaffold/`safeContent`. LangKraft has a single phone layout and no
  tablet/foldable treatment.
- **P2 list hygiene**: stable keys (LangKraft uses them), `contentType` for heterogeneous rows,
  `cacheWindow`, `derivedStateOf` only for thresholds.

### C. Apple HIG (as the design reference)
- **P0 Dynamic Type**: custom fonts must "implement the same behaviors" as system fonts; layout
  must adapt to 200%; keep hierarchy consistent. LangKraft uses sp and was verified at 2×, but
  `maxLines=1` in several places still truncates at large sizes.
- **P0 color variants**: even dark-only apps should supply increased-contrast colors; do not
  convey state by color alone. LangKraft's star is tint+scale (good) but tabs use color only for
  selected state — the `stateDescription` was added in the audit fix, so non-visual users are
  covered; sighted low-vision users still need a shape/weight cue.
- **P0 escape routes and titles**: standard Back, concise (<15 char) titles, no app name in the
  nav title. LangKraft's detail screens have a visible back chevron and `KTopBar` titles —
  mostly compliant; "Lesson" was replaced with the lesson name (good).
- **P0 destructive confirmations**: alerts sparingly, Cancel never default, specific verb
  button titles, no alert for undoable actions. LangKraft confirms Clear All and Exit; the
  unstar action is now immediate (undoable) — aligned.
- **P1 search**: live results as you type (already live via debounce), suggested/recent terms,
  scope bar, keep query on no-results. No suggestions/scope yet.
- **P1 haptics**: system patterns, selection haptics for steppers, haptics optional. LangKraft
  has custom haptics with no off switch — add a toggle in Options.
- **P1 briefing/onboarding**: "fast, fun, optional"; context-specific tips; easy to find later.
  LangKraft's briefing is dismissible with "Not now" and reachable from the wave icon + Guide;
  close.
- **P2 icons**: consistent stroke/vector, alt text, filled for tabs, outline for toolbars;
  LangKraft uses Tabler throughout with filled star for tabs; the book icon is a raster PNG
  (launcher art) — acceptable for brand, not for UI icons.

---

## Prioritized recommendations for LangKraft

### P0 — correctness and resilience
1. State persistence for interruption: `rememberSaveable`/`SavedStateHandle` for Hard selection,
   expanded section, briefing dismissals; `collectAsStateWithLifecycle()` everywhere.
2. Adopt official tab back-stack pattern with `findStartDestination()` and consider nested graphs.
3. Rebalance tests: ViewModels with fakes, 2–3 Compose smoke/navigation tests, enable
   accessibility checks. Add test tags.
4. DataStore-backed Reduce Motion and haptics toggle; expose via `CompositionLocal`.

### P1 — high user value
5. Search recovery: keep query, show "No matches for '<query>'", suggest a lesson browse fallback,
   consider recent searches — all local, no network.
6. A "review queue" for Hard based on confidence tags (no scores), cycling starred phrases.
7. Pronunciation legend accessible from every phrase card (one tap to Guide section), plus
   "common misreading" notes where data supports it.
8. Low-key offline/privacy signal on Home; surface polite-first register in the Guide.
9. Adaptive layouts for tablets/foldables (window size classes, navigation rail, list-detail).

### P2 — polish
10. Type-safe navigation routes; baseline/startup profiles; `contentType`/`cacheWindow` in lists.
11. Increased-contrast color variants and a non-color selected cue on tabs.
12. Icon pass (vector, consistent stroke, labels); audit `maxLines=1` at 2×.
13. An arm's-length "show to local" presentation of the you-say line (text-only, no audio).

## What research says NOT to do
- Audio/TTS, mic, recording, auto-scored pronunciation — forbidden by the brief; Memrise's review
  shows the failure mode of scoring.
- Gamification (streaks, points, badges) — Duolingo reviews show the trust cost; retired feature.
- Network sync, accounts, downloadable packs — offline-first is the product.
- Quiz-gated reveal — retired; LangKraft is a reference, not a course.
- Paywalling offline or emergency categories — a documented trust failure in reviews.

Full subagent reports are preserved in the session transcript; this document is the synthesis.
