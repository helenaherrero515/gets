# Imposter

An offline, one-phone, pass-and-play social-deduction word game for Android
(3–20 players). Civilians get a secret word; the imposter(s) only get a clue
that hints at it. Give clues, discuss, vote, and find the imposter before they
work out the word.

> **Offline is a hard requirement.** The app ships without the `INTERNET`
> permission. Every feature — playing, custom words, scores, history — works
> in airplane mode.

## Status

Version 1.0 is in development. **The docs reflect Revision 1** (the imposter
knows their role and gets a clue word, plus the new design system). The code
still uses the original decoy-word rules and theme until it is updated. The repository currently contains the
documentation, the Android project skeleton, the pure-Kotlin game engine with
unit tests, the local data layer, and navigation with placeholder screens.
A sample 5-player game is already playable end to end (Play → Next →
Start sample game); setup, styling and the remaining screens are placeholders.
The built-in word list has 326 pairs in 14 categories, including Pinoy Memes &
Internet Humor. Wrong votes and wrong guesses trigger [meme reactions](docs/memes.md). See the [roadmap](docs/implementation-plan.md#14-development-roadmap)
for what remains.

## Documentation

| Doc | What it covers |
| --- | --- |
| [Implementation plan](docs/implementation-plan.md) | The v1.0 product and delivery plan; §19 Revision 1 overrides earlier sections |
| [Design system](docs/design-system.md) | Colours, Nunito type, shapes, avatars, bottom nav, the Sus mascot |
| [Screen designs](docs/design/README.md) | Mockups per screen, the `Sus.svg` source, and where mockups differ from the rules |
| [Architecture](docs/architecture.md) | Layers, packages, data flow, state machine, dependency rules |
| [Game rules](docs/game-rules.md) | Exact rules the engine implements, including every decision the plan left open |
| [Offline & privacy](docs/offline-and-privacy.md) | Offline guarantees and shared-device secrecy rules, with how each is enforced |
| [Testing](docs/testing.md) | Test strategy, what each layer must cover, offline/device checklist |
| [Build & release](docs/build-and-release.md) | Toolchain, building debug/release APKs, signing-key handling |
| [Meme reactions](docs/memes.md) | "MALI!" cards on wrong votes and guesses; adding your own meme images |
| [Decision records](docs/adr/) | Why the key technical choices were made |

## Tech stack

Kotlin · Jetpack Compose (Material 3) · MVVM · Navigation Compose · Room ·
DataStore · kotlinx.serialization · JUnit. No DI framework (manual
`AppContainer`, see [ADR 0002](docs/adr/0002-manual-dependency-injection.md)).

## Project layout

```text
app/src/main/java/com/imposter/party/
├── domain/      Pure Kotlin. Models, game engine, scoring. No Android imports.
├── data/        Room database, DataStore settings, repositories, word seeding.
├── ui/          Compose screens, one package per screen, plus theme/ and components/.
├── navigation/  Routes and the NavHost.
├── AppContainer.kt
├── ImposterApp.kt
└── MainActivity.kt
app/src/main/assets/word_pairs.json   Bundled offline word database (generated).
tools/build_word_pairs.py             Source of the built-in word list; regenerates the JSON.
```

## Getting started

Requirements: Android Studio (latest stable), JDK 17+, Android SDK 35.

1. Open the repository root in Android Studio and let Gradle sync.
   (The wrapper JAR is not committed yet; Android Studio uses
   `gradle/wrapper/gradle-wrapper.properties`. To generate it from a CLI with
   Gradle installed: `gradle wrapper`.)
2. Run the `app` configuration on a device or emulator (API 26+).
3. Run unit tests: `./gradlew test`.

Building a signed APK is described in [build-and-release.md](docs/build-and-release.md).
