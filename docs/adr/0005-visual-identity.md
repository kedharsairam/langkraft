# ADR 0005 — LangKraft visual identity is owner-authoritative

Date: 2026-12-02. Status: accepted by owner.

## Context
v2.9.0 followed the generic Neo-Brutalism document literally and scored 9/10 against it, but the
owner rejected the result: near-black ground, 0dp radius, mono pronunciation and fade-only motion
looked worse. The document is a reference for Kraft apps, not a substitute for the owner's eye.

## Decision
LangKraft's approved identity is: navy ground `#0A1220`, surface `#121F33`, ink `#F5F1E8`, muted
`#9AA8BE`, gold `#E6B870`, 14dp radius, 1dp quiet borders, 48dp tap targets, 16dp screen padding,
serif 36sp romanization hero, italic serif gold `youSay`, and directional transitions that collapse
to fades under Reduce Motion. The floating glass bar remains the recorded exception.

## Consequences
Score the app against this identity, not against generic Neo-Brutalism. Generic compliance is
recorded separately (4/10) as a reference number only. Functional work from 2.9.0 — glass bar,
grouped Home, recents, bar reserves, semantics, tests — stays.
