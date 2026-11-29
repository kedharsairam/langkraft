> **HISTORICAL RECORD — NOT CURRENT STATE.** Written for an earlier revision of the app. Do not treat its claims as live; verify against source and `data/shared-kb/langkraft/improvement-plan-2026-11-29.md`.

# LangKraft — Apple-language redesign proposal

**Status: APPROVED 2026-11-27 and FULLY IMPLEMENTED, including all five polish items.
Nothing is committed.**

Implementation outcome: one Inter-based type scale with serif reserved for phrase hero and
wordmark; one 14dp radius; one button base and one press language; four fixed tabs; briefing
as a dismissible sheet with the bar always visible; grouped lists without the dot texture;
destructive actions in system red with confirmation; Dynamic Type verified at 2.0×.
Full gates: content lint, 19 content gates, 4 tests, debug + release builds, 0 FATALs.

Requested by Kedhar 2026-11-27: step back, audit every screen/feature/button/function,
and define the optimal design of the whole app using Apple's design language — including
bottom-bar membership, which screens appear, transitions, every button press, and the
inconsistent fonts.

---

## 0. Research basis (and how honest it is)

Three parallel passes:

1. **Screen audit** — all six screen files, the briefing and lesson modes of `LanguageScreen`,
   all view models, repository and models, with file:line evidence.
2. **Component/nav audit** — all of `Kraft.kt` (20+ composables), all four theme files,
   `MainActivity.kt`, manifest and resources.
3. **Apple HIG research** — retrieved from Apple's published Markdown endpoints
   (`developer.apple.com/design/human-interface-guidelines/<slug>.md`) because the in-app
   browser was disconnected and web search returned HTTP 402. Sources used: **Tab bars**,
   **Tab views**, **Toolbars**, **Typography**, **Modality**, **Sheets**, **Action sheets**,
   **Alerts**, **Motion**, **Accessibility**, **Feedback**, **Buttons**, **Toggles**, **Icons**,
   **SF Symbols**, **Search fields**, **Lists and tables**, **App icons**, **Launching**,
   **Going full screen**, **Multitasking**, **UITabBarController**, plus App Review Guidelines.

**What HIG does not state** (so I am not pretending it does): exact animation durations for
button presses / tab switches / sheets; a hard "3–5 tabs" rule; star/bookmark-specific rules;
list hairline and row-height rules. The only Apple-documented timing numbers are API defaults:
SwiftUI `easeInOut` = 0.35 s, default spring = response 0.55 / damping 1.0. Every numeric
duration below is my proposal derived from those defaults, labelled as such.

**Hard constraint:** this is an **Android** app in Kotlin/Compose, shipped on Pixel and Realme.
SF Pro and SF Symbols are Apple-licensed and cannot be embedded legally. "Apple design language"
here means adopting HIG *principles and behaviour*, using Inter as the legal stand-in for SF Pro
and a single stroke icon set (Tabler) as the stand-in for SF Symbols.

---

## 1. Diagnosis — why the app feels badly designed

The app was not designed as one system; each screen was added under a different instruction.
Measured problems, with evidence:

| Problem | Evidence |
|---|---|
| **Three font families** at once | `Type.kt:13-23`: Source Serif 4, Inter, Source Code Pro. Home has Serif brand + Inter rows + Mono labels; Lesson has Serif hero + Inter tip + Mono counter; dialogs mix all three. |
| **Same content at four different sizes** | Romanization: `RomanizationStyle` 36sp in lesson (`Kraft:261`), Serif 21 in Search (`SearchScreen:104`), Serif 18 in Hard (`HardScreen:199`), Serif 18 in Numbers (`NumbersScreen:50`). You-say: 26 / 18 / 18 / 18 sp. |
| **Four corner radii, no rule** | 16dp (`kraftPanel`), 10dp (`KPrimary`, `KActionButton`, `KStepArrow`), 8dp (icon tiles), 6dp (counter, group header). |
| **Three button implementations with opposite press behaviour** | `KPrimary` darkens bg on press; `KActionButton` lightens bg and inverts fg; `KSecondary` has no animation at all. |
| **Most taps have zero feedback** | `kraftClick` uses `indication = null` (`Kraft:66`); used on nearly every row, top-bar icon, search clear, section card, and Options item. |
| **Two navigation systems on every sub-screen** | Custom back arrow (`KTopBar`) **and** the global bottom bar, both live at once. |
| **All-caps Mono for sentences and errors** | `LOADING…`, `SEARCHING…`, `COULD NOT LOAD NUMBERS.`, `FIRST 60 SHOWN — NARROW YOUR SEARCH`, `V2.0.0…`, plus all CTA labels use `MonoLabelStyle` 12–13sp with 1sp tracking. |
| **Accessibility actively defeated** | `KLabel` shrinks to 10sp when `fontScale > 1.3` (`Kraft:84-85`); touch targets of 32dp (`SearchScreen:56`), 40dp (`LanguageScreen:110-118`), 52dp (`Kraft:301`). |
| **No authored navigation transitions** | Every `composable(...)` in `MainActivity` is plain; the only motion in navigation is the tab indicator. State swaps (lesson↔list, list↔detail, loading↔ready, section expand) are instant. |
| **Two icon families + a hand-drawn glyph + a text glyph** | Tabler + Material `Icons.Filled.Star` in the same bottom bar and same toggle; `HandshakeIcon` Canvas (`LanguageScreen:262-285`); `"123"` as a fake icon. |
| **Affordance lies** | Inert gold star in Hard top bar (`HardScreen:64-67`); bordered Number cells that do nothing; section cards with a chevron that only expand in place. |
| **Inconsistent confirmation ethics** | Reversible single unstar asks for confirmation; irreversible Clear All looks identical to Cancel; Exit app has none. |
| **Bar visibility leak** | `onBriefing = { barVisible = !it }` — backing out of the briefing with the top-bar arrow leaves `barVisible = false` permanently (no reset on route change). |

The information architecture itself is sound (Languages → index → phrase, plus Search / Hard /
Numbers / About). The failures are in *presentation language*, navigation model, and motion.
That means this is a redesign of the shell and components, not a content rebuild.

---

## 2. The four conflicts you must decide (HIG vs your explicit requests)

I will not silently override anything you asked for. These are the places where "Apple design
language" and your earlier instructions disagree:

| # | Your request | Strict HIG position | My recommendation |
|---|---|---|---|
| 1 | **Options as a 4th bottom-bar tab** | "Use a tab bar to support navigation, not to provide actions." Options opens a menu — it is an action, so HIG would put it in the toolbar (ellipsis/More button). | **Keep it as the 4th tab.** You chose it deliberately, it is stable, and deviating would reintroduce churn. Document as a conscious deviation. Alternative if you want purity: 3 tabs + trailing ⚙ in the nav bar. |
| 2 | **Exit app in Options** | No HIG exit control exists; leaving an app is a system gesture. App Review 2.5.8/2.5.9 prohibits replacing system behaviours. | **Keep it.** Android has no unified "home gesture to quit" convention, and `finishAffinity()` is legal here. Document as platform-appropriate, not Apple-pure. |
| 3 | **Brand wordmark + icon as the Home header** | "Don't title windows with your app name." | **Keep the brand mark**, but make the visible nav title `Languages` (large title), with the mark as a 44pt leading button → About. The wordmark can remain as a decorative hero *above* the list, just not as the navigation title. |
| 4 | **Source Serif 4 for the phrase hero** | HIG: "Minimize the number of typefaces" — but Apple's own NY serif is permitted as an editorial second voice. | **Keep one serif only for the phrase hero and wordmark.** Delete Mono from all UI text; use Inter for everything else. This resolves "fonts are annoying" without losing the phrasebook's character. |

If you disagree with any of these, say so before I implement.

---

## 3. Information architecture and navigation model

### 3.1 Bottom bar — final membership

**Four permanent tabs, never hidden, never disabled, identical on every screen:**

| Tab | Icon (one stroke family) | Label | Destination | Behaviour on re-tap |
|---|---|---|---|---|
| Languages | filled globe | `Languages` | root `home` | pop to root (Apple `UITabBarController` rule: re-tap always shows root, even if already selected) |
| Search | filled magnifier | `Search` | `search` | pop to root, keep query |
| Hard | filled star | `Hard` | `hard` | pop to root |
| Options | filled gear | `Options` | **not a route** — opens the panel above the bar | toggles the panel closed if already open |

HIG basis: "A tab bar lets people navigate between top-level sections… while preserving the
current navigation state within each section"; "Don't disable or hide tab bar buttons, even
when their content is unavailable"; "Make sure the tab bar is visible when people navigate to
different sections"; "Include tab labels… use single words". Badges are reserved for critical
info — the Hard tab may show a count badge only if starred > 0 (optional, decide later).

Numbers is **not** a tab: it is a per-language reference reached from Options with the language
line shown in the row (`Opens SPA numbers`) — no ambiguity, and no tab ever moves.

### 3.2 Screen inventory and what changes

| Screen | Keep / change | Decision |
|---|---|---|
| Home / Languages | Keep | Rename nav title to `Languages`; remove "Committed/Bench" jargon from user-facing labels → `Ready` / `More languages` (or plain section headers). Remove `[459]` brackets → plain count. |
| Language index | Keep | Sections become standard disclosure rows (animated chevron rotation). Lessons become a **real pushed destination** instead of an inline state swap, so Back works natively and the nav title shows the lesson name. |
| Briefing | Keep, **convert to a sheet** | No longer a full-screen gate that hides the bar. Presented as a medium sheet on first language open with `Not now` + `Acknowledge`. Reachable from the language nav bar's sound icon. Bar stays visible. |
| Lesson / phrase | Keep | One canonical type recipe; phrase card on ground, not a bordered panel; counter integrated in nav bar subtitle or bottom stepper (one place, not two). |
| Numbers | Keep | Use language **name** in title, not `SPA` code; consistent cell heights (remove `fillMaxHeight()`); show the `note` field already in the data; title-size recipe unified. |
| Search | Keep | Standard search field with 44pt clear; `Idle/Loading/Ready` become animated, not instant; sentence-case status text; results use the same type recipe as lesson. |
| Hard | Keep | Remove the inert top-bar star; Clear All becomes a destructive action sheet with red styling; cards deep-link to the exact phrase. |
| About | Keep | Version derived from BuildConfig; catalogue counts derived from data; credits become tappable rows where content exists. |
| Options panel | Keep | Already anchored above the bar; add swipe-down dismissal and a proper Cancel affordance. |

### 3.3 One navigation model

- **Bottom tab bar = top-level navigation.** Always visible, all four items present.
- **Nav bar = per-screen title + Back + at most one trailing action.** Back is a standard chevron
  icon (no text label, per HIG), shown only on pushed screens: lesson, numbers, search-from-study,
  about. Home has no Back.
- **Detail screens are pushed routes**, not in-screen state swaps: `lang/{code}/lesson/{n}`,
  `numbers/{code}`, `about`. System back and the nav-bar back do the same thing.
- **Sheets for scoped tasks** (briefing, Options) — always dismissible by swipe, scrim tap, or
  explicit Cancel; never a one-way gate.
- **No competing BackHandlers.** One handler per active layer, gated: panel > sheet > screen.

---

## 4. Typography — the actual fix for "fonts are annoying"

### 4.1 One family, one scale

**Inter** for all UI text (legal offline stand-in for SF Pro). **Source Serif 4** retained only
for the phrase romanization hero and the wordmark — Apple's NY serif precedent. **Source Code
Pro is deleted from the UI entirely.** No all-caps tracked labels, no 12sp status text.

| HIG text style (Large) | Compose token | Size / leading | Weight | Used for |
|---|---|---|---|---|
| Large Title | `LgLargeTitle` | 34 / 41 | Semibold | Home `Languages` title, sheet titles |
| Title 1 | `LgTitle1` | 28 / 34 | Bold | Wordmark, briefing headline |
| Title 2 | `LgTitle2` | 22 / 28 | Semibold | Nav bar titles, group headers |
| Title 3 | `LgTitle3` | 20 / 25 | Semibold | Lesson english prompt |
| Headline | `LgHeadline` | 17 / 22 | Semibold | Section titles, buttons |
| Body | `LgBody` | 17 / 22 | Regular | All body copy, search field, status text |
| Callout | `LgCallout` | 16 / 21 | Regular | Card secondary text |
| Subhead | `LgSubhead` | 15 / 20 | Regular | Tips, notes, captions |
| Footnote | `LgFootnote` | 13 / 18 | Regular | Meta, counts, provenance — sentence case |
| Caption | `LgCaption` | 12 / 16 | Regular | Rare, never for errors or CTAs |
| Phrase hero (custom) | `LgRomanization` | 36 / 44 | Bold, Serif | The romanized phrase — one place only |
| Pronunciation (custom) | `LgYouSay` | 26 / 34 | Bold Italic, Serif | The `youSay` line — one place only |

HIG: default 17pt, minimum 11pt, prefer Regular→Bold and avoid Thin/Light. Every token above
complies. `MonoLabelStyle`, `PhraseSizes`, `MonoNumeric`, `labelMedium/labelLarge` and the
fontScale downgrade in `KLabel` are deleted.

### 4.2 Dynamic Type

- Never shrink text when `fontScale` rises. `KLabel`'s 10sp downgrade is an accessibility bug.
- Layouts reflow at ≥1.5×: single column, hero wraps, metadata moves below text, no fixed heights.
- Tab labels scale with the system; 44pt targets remain fixed.
- All text styles are `TextStyle` objects with `fontSize` in sp, so Android's font scale applies.

---

## 5. Colour, layout, materials

- **Keep** the navy palette and single gold accent: `#0A1220` ground, `#121F33` surface,
  `#17253C` inset, `#F5F1E8` ink, `#9AA8BE` muted, `#E6B870` gold, `#263954` border.
- **Add one semantic colour**, Apple system red `#FF453A`, used *only* for destructive action
  sheet buttons and Clear All. HIG: "Use the destructive style for buttons that perform
  destructive actions" and "Don't assign the primary role to a destructive action."
- **One radius**: 14dp for all panels/cards/buttons/sheets (continuous corners, no 6/8/10 zoo).
- **One border recipe**: 1dp `#263954`; used only on genuinely discrete objects (cards, fields,
  sheets), never on list rows. Lists use system-style separators, not hand-drawn hairlines.
- **8pt grid** with 4pt half-steps: 4 / 8 / 16 / 24 / 32. Screen inset 20dp → 16dp.
- **44pt minimum targets** (HIG); app's 56dp `MinTarget` kept for primary CTAs and steppers.
- **Remove** `worldMapDots()` behind text (clarity) — keep it only behind the Home hero area,
  or delete entirely. Decide with me.
- **App icon**: HIG says "include text only when it's essential… text in icons doesn't support
  accessibility". The current icon has baked-in `L`/`K`. Optional future revision; you explicitly
  chose this asset, so I will not touch it without approval.

---

## 6. Screen-by-screen specification

### Home — `Languages`
- Nav bar: 44pt brand mark (leading, → About), large title `Languages`, no trailing action.
- Search field promoted inline at top of the list? No — Search is a tab; keep a tappable
  `Search phrases` row as the first list item (HIG: standard search tab + discovery).
- `Ready` list: plain rows, 56dp, name 17sp Inter, trailing count as 13sp Footnote, chevron.
  No brackets, no numbering, no cards. Sections: `Ready` / `More languages`, plain headers.
- Loading: centred activity indicator + `Loading languages` in Body 17; retry is a standard
  bordered button with press state.
- Press: row highlights Liquid-Glass-style (navy surface tint) for the duration of the touch.

### Language index — `Spanish`
- Nav bar: back chevron, large title `Spanish`, trailing sound-check icon (44pt, outline).
- Sections are grouped rows with disclosure triangles that **rotate 90° over 250ms**;
  lesson rows animate in with a short fade/slide.
- Lessons show `01 Meeting someone` + count; tapping pushes a real lesson route.

### Briefing — sheet
- Medium detent sheet (≈half screen), grabber, leading `Not now`, trailing `Acknowledge`.
- Title `Be ready for any destination` as one heading (Title 1), body in Body 17.
- Three stacked blocks with icons and Body/Subhead text. Acknowledge persists as today.
- Bar stays visible; sheet swipes down to dismiss; no unskippable gate, no `barVisible` state.

### Lesson / phrase
- Nav bar: back chevron, title = lesson name, subtitle = `01 / 18` in Footnote (one counter).
- Phrase card on bare ground: English (Title 3), romanization hero (Serif 36), you-say
  (Serif italic 26 gold), then a divider, then tip/note with icons in Subhead.
- Stepper pinned bottom: two 56pt buttons with press-scale, chevrons; phrase content
  crossfades (200ms) + slides 8dp horizontally in the direction of travel.
- Star toggle: **one icon family** (Tabler outline → filled), spring scale 1.12, gold tint,
  44pt circular halo, semantic `toggle` role + state description. No icon-family swap.
- Source/provenance as Footnote at the bottom of the card — always visible.

### Numbers
- Nav bar: back chevron, title = `Numbers · Spanish` (name, not code).
- Two-column grid, equal heights, 14dp radius cards; numeral `LgTitle2`, word `LgBody`,
  you-say `LgYouSay` scaled to 20sp **max** in grids (one documented compact variant).
- Note field shown when present. Cells are static — remove the card border treatment so they
  don't imply tappability, or make them tappable to show the note. Decide.

### Search
- Tab root: large title `Search`, standard search field pinned under the nav bar with a
  44pt clear button and sentence-case placeholder `English, romanization, or you say`.
- Search starts as you type (already debounced 200ms); results grouped by language with
  plain grouped-list headers, one type recipe shared with Lesson.
- Idle: `Search across 19 languages.` in Body. Loading: activity indicator. Truncation:
  sentence-case Footnote `Showing first 60 results — narrow your search.`
- Result tap pushes the exact phrase (deep link already exists; remove the 50ms busy-wait loop
  in `LanguageScreen:96` and use a state-driven effect).
- Star toggle in each result uses the same component as everywhere else.

### Hard
- Nav bar: back chevron, title `Hard`, subtitle `Your starred phrases` in Footnote.
- Grouped list by language; rows use the Lesson recipe; star toggles **remove** directly
  (reversible → no confirmation, HIG: "avoid alerts for common, undoable actions").
- `Clear All` → **destructive action sheet**: red `Clear All` on top, `Cancel` at bottom.
- Card tap deep-links to the exact phrase (wire the already-declared `onOpenPhrase`).
- Remove the inert top-bar star entirely.

### About
- Nav bar: back chevron, title `About`.
- Version/counts derived from BuildConfig and catalogue.
- Credits as plain grouped rows; if a credit has a destination, show a disclosure chevron.
- Same background treatment as every other screen.

### Options panel (above the bar)
- Medium sheet anchored above the bar; grabber; scrim over content only; swipe-down and
  scrim-tap dismissal; three rows with one icon family; fade/slide 300ms; no `123` glyph —
  use a filled calculator/hash symbol or a single-line label.
- Numbers row shows the resolved language; About and Exit behave as today, Exit with a
  simple `Close LangKraft?` action sheet if you want consistency with Clear All.

---

## 7. Motion and interaction — every switch, every press

Apple's HIG: "Don't add motion for the sake of adding motion… generally avoid adding motion to
UI interactions that occur frequently… aim for brevity and precision… let people cancel motion."

**Master timing set (my proposal, derived from Apple's 0.35s ease-in-out / 0.55 response spring
defaults — not HIG-mandated numbers):**

| Token | Value | Used for |
|---|---|---|
| `LgTap` | `tween(100)` to highlight / `spring(1.0f, 300f)` scale 0.97 | every button and row press |
| `LgPressScale` | 0.97 for buttons, 0.94 for icon buttons | press feedback |
| `LgRoute` | `tween(350, FastOutSlowIn)` crossfade + 8dp horizontal slide | screen push/pop |
| `LgTab` | crossfade 200ms; indicator `spring(1.0f, 300f)` | tab switch |
| `LgSheet` | slide-in 350ms + scrim fade 200ms | Options panel, briefing sheet |
| `LgDisclosure` | `tween(250)` chevron rotation + `AnimatedVisibility` fade/slide | section expand |
| `LgPhrase` | 200ms crossfade + 8dp directional slide | stepper next/prev |
| `LgState` | 150ms crossfade | loading → ready → error |

**Per-interaction contract:**

| Interaction | Feedback |
|---|---|
| Any list row / card tap | immediate 100ms surface highlight; then route transition |
| Nav-bar back / system back | route pop, 350ms; interactive swipe-back where platform supports it |
| Tab tap | slide indicator spring, content crossfade, scroll state preserved, re-tap pops root |
| Options tap | panel slides up 350ms, scrim fades 200ms; bar stays bright; tap outside / swipe down / Back dismisses |
| Star toggle | spring scale 1.12 + tint crossfade 150ms + circular halo; no glyph-family swap; semantic state |
| Stepper arrows | scale 0.97 on press; phrase crossfades in travel direction; disabled arrow has no feedback and no role |
| Section disclosure | chevron rotates 90° over 250ms; rows fade/slide in |
| Search field focus | border/background tint 100ms; clear button appears with 150ms fade |
| Primary CTA (`Acknowledge`) | scale 0.97, background tint 100ms; label sentence case |
| Clear All / destructive | action sheet; red button; Cancel present and never default |
| Loading | activity indicator (never a tiny all-caps label) |
| Reduce Motion on | all slides → fades, springs tightened to no bounce, durations effectively 0–100ms; no essential info conveyed by motion alone |

HIG warnings being honoured: no gratuitous animation; motion does not block input; direction of
motion matches the gesture (sheet slides up → swipes down); Reduce Motion is respected.

---

## 8. Accessibility (non-negotiable)

- 44pt minimum hit regions everywhere (currently 32dp clear button and 40dp icons fail).
- `role = Button` / `Role.Checkbox` with `stateDescription` on every clickable; no duplicate
  announcements (tab icon contentDescription + visible label currently double up).
- `heading()` semantics on nav titles and section headers.
- Star toggle exposes on/off state, not just an icon.
- Dynamic Type supported at AX5; no font downgrade; truncate only where a detail view exists.
- Scrim tap target has an explicit label (`Dismiss options`).
- Sentence case everywhere — uppercase text is read letter-by-letter by some TTS engines.

---

## 9. Implementation phases (only after you approve the design)

1. **Foundation** — one type scale, one radius, one button component, one press-feedback
   modifier, one icon family; delete dead tokens and components. No visual change intended
   beyond consistency.
2. **Navigation shell** — tab bar spec finalised, all screens keep the bar, route-based detail
   screens, single BackHandler stack, remove `barVisible` leak.
3. **Screens in order** — Home → Language index → Lesson → Briefing sheet → Search → Hard →
   Numbers → About → Options panel. Verify each on device before moving on, as before.
4. **Motion pass** — wire the timing table, Reduce Motion, and press feedback everywhere.
5. **Accessibility pass** — roles, state descriptions, headings, 44pt targets, 2.0× font scale.
6. **Gates** — lint, 19 content gates, 4 tests, debug + release builds, device sweep, 0 FATALs.

---

## 10. What I need from you before any code changes

1. **Approve or reject the four conflicts in §2** (Options tab, Exit, Home title, serif hero).
2. **Fonts**: confirm *Inter everywhere + serif hero only* (my recommendation), or tell me to
   drop serif entirely for a single-family app.
3. **Background dots**: keep behind Home hero only, or remove everywhere?
4. **Number cells**: static without card borders, or tappable to reveal the note?
5. **Exit confirmation**: add `Close LangKraft?` action sheet, or keep the single deliberate tap?
6. If all of the above are "as recommended", say **"approved, build it"** and I will start at
   Phase 1 — one screen at a time, with your visual sign-off between screens.

*Research artefacts: `/tmp/opencode/audit_montage.png` (all screens), full audit reports from the
three subagents, and HIG source URLs listed in §0. All app source files remain untouched.*
