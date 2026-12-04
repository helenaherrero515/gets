# 4. Seed built-in words from a bundled JSON asset into Room

Status: Accepted (2026-12-05)

## Context

Built-in word pairs must ship with the APK, and users can add custom pairs
and categories. Both need to be queried together (by category, difficulty,
custom toggle).

## Decision

Built-in categories and pairs live in `app/src/main/assets/word_pairs.json`
with a top-level `version`. On startup `WordSeeder` compares that version with
the one stored in DataStore; if newer (or first launch), it replaces all rows
where `isCustom = false` in one transaction. Custom rows are never touched.
Built-in IDs are stable strings from the JSON, so history referencing a pair
stays valid.

## Consequences

- Editing the word list is a JSON change plus a version bump; no migration.
- Seeding happens off the main thread on first launch; the setup screen
  waits on the word Flow, which is local and fast.
- A pre-packaged `.db` asset was rejected: harder to review in diffs and to
  edit by hand.
