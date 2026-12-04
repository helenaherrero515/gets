<p align="center">
  <img src="docs/design/Sus.svg" alt="Sus, the Imposter mascot" width="140">
</p>

<h1 align="center">Imposter</h1>

<p align="center">
  <b>Pass the phone. Give clues. Find the imposter.</b><br>
  An offline, one-phone, pass-and-play social-deduction word game for Android,<br>
  for 3–20 players. No internet, no accounts, no ads before the first word.
</p>

<p align="center">
  <a href="https://kotlinlang.org/"><img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Android-7F52FF?style=flat&logo=kotlin&logoColor=white"></a>
  <a href="https://developer.android.com/jetpack/compose"><img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat&labelColor=1F2A44&logo=jetpackcompose&logoColor=white"></a>
  <a href="https://developer.android.com/training/data-storage/room"><img alt="Room" src="https://img.shields.io/badge/Room-SQLite-3DDC84?style=flat&labelColor=1B3B2A&logo=android&logoColor=white"></a>
  <a href="https://developer.android.com/"><img alt="Android 8.0+" src="https://img.shields.io/badge/Android-API%2026%2B-3DDC84?style=flat&labelColor=1B3B2A&logo=android&logoColor=white"></a>
  <a href="https://junit.org/junit5/"><img alt="JUnit" src="https://img.shields.io/badge/JUnit-Tested-25A162?style=flat&labelColor=1B3B2A&logo=junit5&logoColor=white"></a>
  <a href="https://github.com/helenaherrero515/larolaro/blob/main/docs/build-and-release.md"><img alt="Gradle" src="https://img.shields.io/badge/Gradle-Build-02303A?style=flat&logo=gradle&logoColor=white"></a>
</p>

<p align="center">
  <img alt="Offline" src="https://img.shields.io/badge/Offline-Always-245C43?style=flat-square&labelColor=26332D">
  <img alt="Pass and Play" src="https://img.shields.io/badge/Pass%20and%20Play-One%20Phone-6B9B72?style=flat-square&labelColor=26332D">
  <img alt="3 to 20 Players" src="https://img.shields.io/badge/3%E2%80%9320%20Players-Social%20Deduction-98D746?style=flat-square&labelColor=26332D">
  <img alt="No Internet" src="https://img.shields.io/badge/No%20INTERNET%20Permission-Private-B7F9ED?style=flat-square&labelColor=26332D">
  <img alt="Release v1.0" src="https://img.shields.io/badge/Release-v1.0.0-245C43?style=flat-square&labelColor=26332D">
</p>

<p align="center">
  <a href="#about">About</a> ·
  <a href="#the-story">Story</a> ·
  <a href="#what-you-can-play">Play</a> ·
  <a href="#tech-stack">Tech Stack</a> ·
  <a href="#getting-started">Getting Started</a> ·
  <a href="#documentation">Documentation</a> ·
  <a href="#status">Status</a> ·
  <a href="#author">Author</a>
</p>

---

## About

**Imposter** is a pass-and-play word game for one Android phone. The civilians
each get a secret word; the imposter(s) only get a clue that hints at it. Players
take turns giving clues, discuss, vote, and try to unmask the imposter before
they work out the word.

It is built around three ideas:

| Pillar | What it means |
| :-- | :-- |
| **Offline** | The app ships without the `INTERNET` permission. Playing, custom words, scores and history all work in airplane mode. |
| **Private** | Each secret card is shown one player at a time, so nobody else at the table sees it. |
| **Party-ready** | One phone, a group of friends, and a few minutes of bluffing. |

---

## The Story

It started with a game of Imposter on a friend's phone. We were playing a
popular version, and I got annoyed: before I could even see the first word,
an ad popped up. Every round, the same wait.

I said it would be nice to just play it without the ads. My friend said,
*"You can just recreate it."*

So I did.

This app is for my friends. The wrong accusations, the laughs at the SM Sta.
Mesa, the "GETS" every time, the dramatic plot twist, and the laughter every
time someone was caught out. I built it so we can play again, with no ads in
the way.

**This one is for you, friends. I miss laughing with you guys.** 💚

For Angel, Jeya, Gracelyn, Ares, Albert, TG, Jaron, Ericka and Nica.

---

## What you can play

- 🕵️ **Secret cards:** each player sees their own word privately, one at a time.
- 🗣️ **Clue rounds:** take turns giving clues, then discuss.
- 🗳️ **Voting:** vote out the suspect. Ties and revotes are handled.
- 🎯 **Final guess:** the imposter gets one last chance to name the word.
- 🏆 **Scoreboard and history:** track points and past games on the device.
- 📚 **Word Vault:** use the built-in word pairs or add your own.
- 🤣 **Meme reactions:** "MALI!" cards for wrong votes and guesses. Add your own images (see [memes](docs/memes.md)).
- ⚙️ **Settings:** choose whether your custom words are included in a game.

---

## Tech Stack

| Category | Technology | Purpose |
| :-- | :-- | :-- |
| **Language** | [Kotlin](https://kotlinlang.org/) | Application code and game logic |
| **UI** | [Jetpack Compose](https://developer.android.com/jetpack/compose) + [Material 3](https://m3.material.io/) | Declarative screens and the design system |
| **Navigation** | [Navigation Compose](https://developer.android.com/jetpack/compose/navigation) | Screen routing and the NavHost |
| **Storage** | [Room](https://developer.android.com/training/data-storage/room) + [DataStore](https://developer.android.com/topic/libraries/architecture/datastore) | Word data, history and settings, stored on the device |
| **Serialization** | [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization) | Reading the bundled word list |
| **Architecture** | MVVM, manual `AppContainer` | No DI framework ([ADR 0002](docs/adr/0002-manual-dependency-injection.md)) |
| **Testing** | [JUnit](https://junit.org/junit5/) + on-device tests | Engine and scoring unit tests, and full-app flow tests |
| **Build** | Gradle + Android Gradle Plugin | Debug and signed release APKs |

### Architecture & Quality

- **Pure domain layer:** the game engine and scoring have no Android imports, so they are fast to test.
- **Offline by design:** no `INTERNET` permission, so nothing leaves the phone.
- **Shared-device secrecy:** secret words are only shown to the player whose turn it is. See [offline and privacy](docs/offline-and-privacy.md).
- **Tested flows:** tie, revote, final guess, back button and background-hide are covered on device.

---

## Getting Started

### Prerequisites

- **Android Studio** (latest stable) or **JDK 17+**.
- **Android SDK platform 37.2.**
- A device or emulator running **Android 8.0 (API 26)** or later.

### Installation & Run

```bash
# Clone the repository
git clone https://github.com/helenaherrero515/larolaro.git
cd larolaro

# Run the unit tests
./gradlew test

# Build a debug APK
./gradlew assembleDebug
```

Open the repository root in Android Studio, let Gradle sync, and run the `app`
configuration on a device or emulator. Players who only want the game can
follow the [install guide](docs/install.md).

### Verification & Scripts

| Command | Description |
| :-- | :-- |
| `./gradlew test` | JVM unit tests (engine, scoring, setup, word selection) |
| `./gradlew connectedDebugAndroidTest` | On-device tests (Room/DataStore, card parity, full-app flows) |
| `./gradlew assembleDebug` | Debug APK |
| `./gradlew assembleRelease` | Signed release APK (see build-and-release) |
| `./gradlew assembleDebug -Pimposter.allowScreenshots=true` | Debug build that allows screenshots for UI review (`FLAG_SECURE` is otherwise on) |

Building a signed APK is described in [build-and-release.md](docs/build-and-release.md).

---

## Documentation

| Doc | What it covers |
| --- | --- |
| [Install guide](docs/install.md) | Installing the APK, updating, playing |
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

### Project Layout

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

---

## Status

**v1.0 is feature-complete** per [Revision 1](docs/implementation-plan.md#19-revision-1-2026-12-05):
every screen in the plan is built on the design system, the game works fully
offline, and a signed release APK builds from this repo.

**Tests:** 31 JVM unit tests (engine, scoring, setup, word selection) and 13
on-device tests (Room/DataStore, card parity, and full-app flows including tie,
revote, final guess, back-button and background-hide).

---

## Author

| GitHub | Project |
| :-- | :-- |
| [@helenaherrero515](https://github.com/helenaherrero515) | Imposter — offline pass-and-play word game for Android |

---

<p align="center">
  <b>Imposter</b><br>
  Pass the phone. Give clues. Find the imposter. 🕵️<br>
  <i>For my friends. I miss you all.</i>
</p>
