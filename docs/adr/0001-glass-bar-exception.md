# ADR 0001 — Floating glass bottom bar

Date: 2026-12-01. Status: accepted by owner.

## Context
The locked Neo-Brutalism system forbids glassmorphism, translucency and blur-behind, and fixes the
corner radius at 0dp. Kedhar asked for the bottom navigation to match WallKraft's floating glass
pill.

## Decision
Ship the AGSL displacement glass bar as the app's navigation surface. The rest of the app was brought onto the locked system on 2026-12-01 (tokens, 0dp radius, 2dp
borders, mono spoken text, 150ms fade motion); only the bar departs from it. Record the deviation in `data/shared-kb/neo-brutalism-system.md` §11 so
another session does not "fix" it.

## Consequences
Design-system compliance scores 4/10 against the document as written. This is a deliberate owner
override, not a defect. Every scrollable screen reserves `Spacing.BarReserve` so the last row clears
the pill.
