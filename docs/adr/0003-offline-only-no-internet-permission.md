# 3. Offline-only: no INTERNET permission

Status: Accepted (2026-12-05)

## Context

Version 1.0 must be fully playable in airplane mode. The plan forbids
accounts, backends, Firebase, analytics, ads and runtime asset downloads.

## Decision

The app does not request `android.permission.INTERNET`. The manifest
explicitly removes it (`tools:node="remove"`) so a transitive library cannot
merge it back in. All words ship in `assets/word_pairs.json`; all user data is
in Room and DataStore; `allowBackup` is off.

## Consequences

- Offline operation is enforced by the OS, not by discipline.
- Any future online feature (e.g. multiplayer in v2.0) requires a new ADR
  that supersedes this one.
- Libraries that require network (remote fonts, crash reporters, image
  loaders with network fetchers) are off the table.
