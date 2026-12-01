# ADR 0004 — Bottom reserve on every scrollable screen

Date: 2026-12-01. Status: accepted.

## Context
The floating bar covers the last rows of scrollable screens unless content reserves space below it.

## Decision
`Spacing.BarReserve` is applied as LazyColumn content padding or scroll-column bottom padding on all
twelve scrollable screens. The value is 104dp: 96dp left the Search footer only 3px above the pill
on the Pixel 8a, so one 8dp step was added.

## Consequences
Home, Emergency languages, Emergency, Language, Search results, Hard, Options, Numbers picker,
Numbers, Guide, Privacy and Credits were verified by scroll-to-bottom sweeps. Content still draws
behind the glass; only the scroll extent reserves space.
