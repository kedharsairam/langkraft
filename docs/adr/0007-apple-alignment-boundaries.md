# ADR 0007 — Apple-alignment boundaries

Date: 2026-12-02. Status: accepted.

## Context
An Apple-lens review found roughly 20 aligned, 17 partial and 10 deliberate divergences across 47
dimensions. Some divergences are platform facts (SwiftUI vs Compose, SPM vs Gradle); others are the
owner's locked product rules.

## Decision
Do not break locked rules to chase an "A" score. These stay divergent by decision:
- no audio/TTS or microphone, where Apple would use Speech/AVFoundation;
- romanization-only visible text, where Apple would render native scripts;
- GitHub-only distribution and a manual update check, instead of App Store updates;
- no accounts, telemetry, cloud or iCloud sync;
- custom navy/serif/gold identity and Tabler icons, instead of system materials, SF type and SF Symbols;
- English-only interface;
- no stores, no IAP/ads/subscriptions.

Where Apple practice can be followed without breaking those rules, do it: typed state, explicit
error states, Result pattern, accessibility semantics, system insets, dynamic type, fail-capable
gates, clean CI, and broad tests. Unknown input ends in a visible state, never a blank screen.

## Consequences
Test breadth and edge-state coverage move closer to Apple expectations. The remaining divergences
are documented product choices, not defects.
