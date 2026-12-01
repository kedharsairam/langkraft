> **HISTORICAL RECORD — NOT CURRENT STATE.** Written for an earlier revision of the app. Do not treat its claims as live; verify against source and `data/shared-kb/langkraft/improvement-plan-2026-11-29.md`.

# LangKraft Options screen — research and expert recommendation (2026-11-28)

Research only. No code changed. Question: what useful things can go on the Options screen,
and what can LangKraft borrow from WallKraft's Settings screen?

## 1. Sources

- **Apple HIG — Settings** (`developer.apple.com/design/human-interface-guidelines/settings.md`).
  Full text retrieved. Key lines quoted below.
- **WallKraft Settings source**, fetched from the public GitHub repo
  (`kedharsairam/wallkraft`, `master`) — `SettingsScreen.kt`, `SettingsComponents.kt`,
  and all seven section files. Fetched to `/tmp/opencode/wallkraft-src/`.

## 2. What Apple actually says about settings screens

Verbatim rules that decide most of this:

1. "**Minimize the number of settings you offer.** … too many settings can make the experience
   feel less approachable, while also making it hard to find a particular setting."
2. "**Put general, infrequently changed settings in your custom settings area.** People must
   suspend what they're doing to open an app's … settings area, so you want to include options
   that people don't need to change all the time."
3. "**When possible, prefer letting people modify task-specific options without going to your
   settings area.** … Putting this type of option in a separate settings area disconnects it
   from its context."
4. "**Respect people's systemwide settings and avoid including redundant versions of them in
   your custom settings area.**" (This kills the font-size-slider idea definitively — we
   already follow the system's Dynamic Type.)
5. "Aim to provide default settings that give the best experience to the largest number of
   people." (No setup questions the app can answer itself.)

**The honest implication for LangKraft:** a settings screen is the wrong home for most of the
initial ideas. The app has almost nothing to *configure* — it is deliberately fixed: dark navy
only, offline only, one content set. HIG says a settings area should hold general, infrequently
changed preferences. LangKraft has no real preferences. What it actually needs on Options is
**information, reference, and account of the data** — which is fine, but should be understood
as such and not padded out with controls nobody asked for.

## 3. WallKraft's Settings screen — what it actually contains

Fetched from source. Seven section files, deliberately split out of a former 780-line god
object:

| Section | Real rows |
|---|---|
| Browsing | Categories, Purity, Sorting, Top range, Orientation (default search filters) |
| Data | Data saver toggle; Clear cache with live size readout (`formatBytes`, computed on IO thread) |
| History | Opens search history |
| Advanced | Wallhaven API key with live validation states (blank / verifying / valid / invalid) |
| Support | Buy Me a Coffee card with a press-scale animation that honours Reduce Motion |
| About | Developer credit + avatar, version from `BuildConfig`, Check for updates (with progress/available states), GitHub, Privacy policy, Licenses, Share crash log, Delete crash logs |
| Danger zone | Delete all data, with confirmation dialog and an in-progress state |

**Reusable UI patterns in WallKraft that are worth stealing:**
- `SettingsGroup(title)` — uppercase section label + a grouped rounded Surface card with
  hairline dividers. LangKraft's Options already uses plain section headers; grouping rows
  into a card would make it read as a deliberate settings surface rather than a list page.
- `AboutRow(title, subtitle, trailing, onClick)` — one row component with optional subtitle
  and a trailing slot used for live state (spinner, dot). LangKraft's `OptionRow` is the same
  idea but without the trailing-slot concept; adding it costs nothing and enables e.g. a
  "last opened · Spanish" status.
- `cacheSizeText` computed on `Dispatchers.IO` on launch — honest, live information rather
  than a made-up number.
- Haptics on rows (`KraftHaptics.buttonPress`, `TextHandleMove`) and Reduce Motion awareness
  on the one animated element.
- Destructive action placed in its own **Danger zone** section with a confirmation dialog —
  a clearer semantics than LangKraft's current "Exit" section.
- Every string is a `stringResource` (not needed for one-user LangKraft, but the discipline of
  one label per row is).

**What must NOT be borrowed** (context-specific to WallKraft, not transferable):
- API key, data saver, cache clearing — LangKraft has no network and no cache.
- Browsing filters, rotation scheduler, wallpaper-target options — different product.
- Check for updates / GitHub / crash logs / Buy Me a Coffee — all imply network or a store;
  LangKraft's brief forbids network.
- Privacy policy link — LangKraft's privacy is a fact to state inline, not a web document.

## 4. Expert recommendation for LangKraft Options

Apply HIG honestly: keep it short, put reference/information here, don't duplicate task
controls, don't add settings the app doesn't have. Final recommended structure:

**1. Reference** (first, as you asked)
- **Numbers** → `Opens <LANG> numbers` (already implemented)

**2. Guide** — one new screen, static copy, no data
- Reading the notation: CAPS = stress, hyphens = syllables, gold italic = you say, star = hard
- Why no audio / no native scripts / no quizzes (answers from the locked brief)
- Why some languages are on bench
- Can be split into rows inside the Guide screen or one scroll; no network, no permission

**3. Your data** — honest account of what the app stores, all on-device
- Starred phrases count (live, from existing state)
- Sound checks acknowledged — with a **Reset** row that clears acknowledgements only,
  in its own section with a confirmation. This is genuinely useful and not duplicated by
  Hard's "Clear all": it restores the briefings, which currently cannot be reset per language.
  (Earlier I argued against a generic "Reset"; this narrower one is different and earned.)
- Privacy statement: zero manifest permissions, no INTERNET, no analytics, no backup

**4. About** — at the end, as you specified
- Wordmark, tagline, version from BuildConfig
- Credits (existing route, reads bundled ATTRIBUTION.txt)
- Licenses — can be a row inside Credits rather than a new row

**5. Danger zone** — last
- Exit app (confirmation already implemented)

**UI changes worth making, borrowed from WallKraft:**
- Group rows into a single `SettingsGroup`-style card per section with hairline dividers,
  instead of bare rows on ground — makes the screen read as a settings surface.
- Add an optional trailing state slot to `OptionRow` (spinner/dot/label) — future-proof and
  matches WallKraft's `AboutRow`.
- Press feedback already exists via `kraftClick`; add haptics only if the device supports it
  and keep it subtle. Reduce Motion is already handled by our tween-based motion.
- Live counts (starred total) computed from existing state, never invented numbers.

**What I would still refuse to add:** font-size slider (HIG rule 4), check-for-updates / share /
rate / GitHub (no network), sync or accounts (brief), theme picker (dark only), progress stats
(misleading — position is progress, not "learned"), another language picker (Home already has
all 19).

## 5. Decision needed

Recommended minimum worth building now: **Guide screen**, **Your data** section with starred
count + reset-acknowledgements, **grouped-row UI** borrowed from WallKraft. Keep About at the
end as already built. Everything else in this document is explicitly rejected.
