# ADR 0003 — Pure rules in domain, Android state in ViewModels

Date: 2026-12-01. Status: accepted.

## Context
Home's recently-used ordering lived inside a ViewModel coroutine, so it could only be tested with a
device and DataStore. Several decisions were embedded in composables and untestable on the JVM.

## Decision
Move ordering and numbering rules into `domain` as pure functions with JVM tests. ViewModels own
`StateFlow<UiState>` and cancel superseded work. DataStore access stays in `data`.

## Consequences
Recents has six JVM cases plus device tests; test breadth and testability scores improved. New pure
rules must carry a test before they are wired into a ViewModel.
