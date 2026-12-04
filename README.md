# Imposter

An offline, one-phone, pass-and-play social-deduction word game for Android
(3–20 players). Civilians get a secret word; the imposter(s) only get a clue
that hints at it. Give clues, discuss, vote, and find the imposter before they
work out the word.

> **Offline is a hard requirement.** The app ships without the `INTERNET`
> permission. Every feature — playing, custom words, scores, history — works
> in airplane mode.

## Status

Version 1.0 is in development, following [Revision 1](docs/implementation-plan.md#19-revision-1-2026-12-05)
(the imposter knows their role and gets a clue word, plus the new design system).

Done: the clue-word engine (31 unit tests), 326 main/clue word pairs in 14
categories, the design system (bundled Nunito, the Sus mascot), and the full
play loop. That covers Game setup, Pass the Phone, the Secret Card (one
composable for both roles), Discussion with a timer, Private Vote, ties,
Final Guess, the "MALI!" meme reactions, and resuming an interrupted game.
Still to do: Results styling, Scoreboard/History, Word Vault, Settings,
bottom navigation, and release signing. See the
[v1.0 issues](https://github.com/helenaherrero515/larolaro/milestone/1).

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

Requirements: Android Studio (latest stable) or JDK 17+, plus the Android SDK platform 37.2.

1. Open the repository root in Android Studio and let Gradle sync, or use the
   committed wrapper from a terminal.
2. Run the `app` configuration on a device or emulator (API 26+).
3. Unit tests: `./gradlew test`. Device tests: `./gradlew connectedDebugAndroidTest`.

UI review screenshots: `FLAG_SECURE` blocks screenshots, so build a debug APK
with `./gradlew assembleDebug -Pimposter.allowScreenshots=true`. Release builds
ignore this.

Building a signed APK is described in [build-and-release.md](docs/build-and-release.md).
