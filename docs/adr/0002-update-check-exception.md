# ADR 0002 — One INTERNET permission for a manual update check

Date: 2026-11-29, restated 2026-12-01. Status: accepted by owner.

## Context
The original brief required zero permissions and no network. The owner asked for WallKraft-parity
update checks.

## Decision
Declare exactly one `INTERNET` permission. Use it only for a user-initiated GitHub Releases request;
no background checks, telemetry, accounts or in-app installer. Validate the JSON, match the asset
name, cache with ETag, verify SHA-256 before the browser hand-off, and state this precisely in
Privacy and README.

## Consequences
Offline-first and brief-compliance scores stay at 8/10. Those deductions are approved exceptions and
must not be reported as bugs to fix.
