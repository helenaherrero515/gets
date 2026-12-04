# 1. Game rules live in a pure-Kotlin domain layer

Status: Accepted (2026-12-05)

## Context

The game's correctness — role assignment, voting, ties, win conditions,
scoring — is the core of the app and has many edge cases (3–20 players,
multiple imposters, revotes, final guess). Testing those through the UI or on
an emulator is slow and brittle.

## Decision

All game rules live in `com.imposter.party.domain` with no Android imports.
A game in progress is a single immutable `GameSession`; `GameEngine` is a set
of pure functions `(GameSession, input) -> GameSession`. Randomness is injected
as `kotlin.random.Random`.

## Consequences

- Rules are covered by fast JVM unit tests with seeded randomness.
- ViewModels are thin: hold a `StateFlow<GameSession>`, call engine functions.
- The session is trivially serializable (kotlinx.serialization) for crash
  recovery.
- Domain models are separate from Room entities, so repositories map between
  them. This is a small amount of extra code, accepted for the isolation.
