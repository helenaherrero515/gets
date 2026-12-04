# 2. Manual dependency injection instead of Hilt

Status: Accepted (2026-12-05)

## Context

The plan lists Hilt as optional and asks to avoid unnecessary libraries. The
app has one database, one settings store, three repositories and roughly ten
ViewModels.

## Decision

Use a hand-written `AppContainer` created in `ImposterApp.onCreate()`.
ViewModels get dependencies through `viewModelFactory { initializer { … } }`
reading the container from the `Application`.

## Consequences

- No annotation processing for DI, faster builds, less to learn.
- Wiring is explicit and lives in one file.
- If the graph grows substantially (v2.0), migrating to Hilt is mechanical:
  the container's constructors become `@Provides` methods.
