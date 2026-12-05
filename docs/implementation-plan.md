# Imposter --- Android App Implementation Plan

**Project:** Imposter\
**Release:** Version 1.0\
**Platform:** Android\
**Distribution:** Installable APK for personal use\
**Gameplay:** Offline, one-phone pass-and-play\
**Players:** 3--20\
**Visual direction:** Modern, dark, stylish gaming interface

------------------------------------------------------------------------

## 1. Project Goal

Build a complete Android party game inspired by the social-deduction
word game commonly known as Imposter or Undercover.

A group shares one Android phone. Each player privately views a secret
word. Most players receive the same word, while one or more imposters
receive a different but related word. Players give clues, discuss, vote,
and try to identify the imposter(s).

The deliverable is a working Android application that can be installed
from an APK. This is a personal-use app, not a commercial service.

## 2. Non-Negotiable Offline Requirement

**The entire app must work offline after installation. Internet access
must not be required for any core feature.**

Implementation requirements:

-   Bundle the initial word-pair database inside the APK.
-   Store custom word pairs, categories, settings, scores, and game
    history locally.
-   Use a local database such as Room.
-   Use DataStore or equivalent local preferences for settings.
-   Do not require accounts, registration, sign-in, cloud saves, or a
    backend.
-   Do not require Firebase or another online service.
-   Do not download words, images, fonts, or other required game assets
    at runtime.
-   Do not include online multiplayer in version 1.0.
-   Do not include analytics, advertising, or telemetry that requires
    network access.
-   Avoid requesting the Android `INTERNET` permission unless a later,
    explicitly approved feature genuinely requires it.
-   Verify core gameplay with Wi-Fi and mobile data turned off.

The app must remain usable in airplane mode, including starting a new
game, playing all rounds, editing custom words, viewing scores, and
reviewing game history.

## 3. Version 1.0 Scope

### Included

-   One phone passed between players.
-   Support for 3--20 players.
-   Configurable number of imposters.
-   Random word-pair selection.
-   Secret word assignment.
-   Private card reveal and hide flow.
-   Word categories.
-   Custom word pairs and custom categories.
-   Discussion phase and optional timer.
-   Private, sequential voting.
-   Tie handling and revoting.
-   Player elimination.
-   Civilian and imposter victory conditions.
-   Optional final word guess by an identified imposter.
-   Results screen.
-   Score tracking and local leaderboard.
-   Local game history.
-   Dark, modern visual design.
-   Offline operation.
-   Installable APK.

### Not included in version 1.0

-   Online multiplayer.
-   User accounts.
-   Cloud synchronization.
-   Remote database.
-   Social sharing features that require a server.
-   Subscription or payment features.

## 4. Recommended Technology Stack

  Area                   Technology           Purpose
  ---------------------- -------------------- ----------------------------------------
  Language               Kotlin               Android application development
  UI                     Jetpack Compose      Native Android interface
  Architecture           MVVM                 Separation of UI and application logic
  Navigation             Navigation Compose   Screen navigation
  Local database         Room                 Persistent local data
  Preferences            DataStore            Settings and preferences
  Dependency injection   Hilt (optional)      Dependency management
  Unit testing           JUnit                Game logic tests
  UI testing             Compose UI testing   Screen and interaction tests
  Build system           Gradle               APK generation

Use stable, mutually compatible dependency versions when implementation
begins. Keep the project straightforward and avoid unnecessary
libraries.

## 5. Screens and User Flows

### Screen 1 --- Home

Elements: - App title and logo. - Play Game. - Custom Words. -
Categories. - Scoreboard. - Game History. - Settings.

### Screen 2 --- Player Setup

Features: - Add player. - Edit player name. - Remove player. - Support
3--20 players. - Validate the minimum player count. - Select the number
of imposters. - Show a clear explanation of the selected game settings.

### Screen 3 --- Word and Category Selection

Features: - Select a built-in category. - Select a custom category. -
Choose Random category. - Choose difficulty: Easy, Normal, or Hard. -
Optionally enable or disable custom word collections. - Do not reveal
the selected secret words on this screen.

Suggested built-in categories: - Food. - Animals. - Places. -
Technology. - Sports. - Movies and Entertainment. - Household Objects. -
Professions. - Transportation. - School and Education. - Nature. -
Filipino Culture. - Random Mixed Words.

### Screen 4 --- Private Card Distribution

This is one of the most important screens because the phone is shared.

Flow: 1. Show whose turn it is. 2. Ask that player to take the phone. 3.
Show a neutral hidden-card screen. 4. Player taps to reveal their word.
5. Display only that player's assigned word and role information,
according to the chosen game rules. 6. Player taps Continue or Hide. 7.
Conceal the word before showing the next player's turn. 8. Repeat until
every player has viewed their card.

Privacy requirements: - Use the same card design for civilians and
imposters. - Do not use role-specific colors, animations, sounds, card
sizes, or layouts that reveal a role to bystanders. - Hide the card
immediately when Continue is pressed. - Hide sensitive content when the
app goes into the background. - Use Android secure-window protection
where practical to discourage screenshots and screen recording. - Never
show the previous player's word during the next player's turn. - Avoid
displaying secret words in notifications, logs, or unrelated screens.

### Screen 5 --- Discussion

Features: - Show player names and clue-giving order. - Optional timer:
Off, 30, 45, 60, or 90 seconds. - Start, pause, and reset timer. - Allow
the host to proceed to voting. - Never display assigned words or roles.

### Screen 6 --- Private Voting

Voting flow: 1. Show the current voter's name. 2. Show eligible players
as selectable targets. 3. Do not allow self-voting. 4. Confirm the
selection. 5. Hide the selection after confirmation. 6. Pass the phone
to the next voter. 7. Repeat until all eligible players have voted. 8.
Reveal vote totals only after voting is complete.

Prevent duplicate votes. Define clearly whether eliminated players may
vote; recommended default is that only active players vote.

### Screen 7 --- Results

Display: - Winning team. - Identified imposter(s). - Each player's
role. - Both secret words. - Vote distribution. - Eliminated players. -
Points earned. - Play Again and Return Home actions.

Optional rule: - After being identified, an imposter may get one final
attempt to guess the civilians' word. - If correct, the imposter team
may win, according to the configured rules.

### Screen 8 --- Scoreboard and History

Display: - Player rankings. - Total points. - Civilian wins. - Imposter
wins. - Games played. - Recent game history.

Allow the user to clear scores and history with a confirmation step.

## 6. Game Rules and Logic

### 6.1 Word Pair Model

Each word pair contains: - Unique ID. - Main word for civilians. -
Alternate word for imposters. - Category. - Difficulty. - Optional tags.

Example:

  Role        Word
  ----------- --------
  Civilians   Apple
  Imposter    Orange

The words should be related enough to make clue-giving interesting, but
different enough to create uncertainty.

### 6.2 Assignment Algorithm

When a game starts:

1.  Validate the player count and imposter count.
2.  Select an eligible word pair from the selected category.
3.  Avoid the most recently used pair when alternatives exist.
4.  Shuffle the player list using a reliable random generator.
5.  Select the configured number of distinct players as imposters.
6.  Assign the main word to all civilians.
7.  Assign the alternate word to all imposters.
8.  Save the assignments in the active game session.
9.  Start private card distribution.

All players must receive exactly one role and one word. No player may be
assigned twice.

### 6.3 Suggested Configuration

  Setting                  Default Options
  ---------------------- --------- -------------------------------------
  Players                        5 3--20
  Imposters                      1 Configurable, subject to validation
  Category                  Random Built-in or custom
  Difficulty                Normal Easy, Normal, Hard
  Clue timer                   Off Off, 30, 45, 60, 90 seconds
  Voting                        On On
  Score tracking                On On/Off
  Final imposter guess          On On/Off

Validate team balance before starting. Do not allow a configuration that
leaves no meaningful civilian-versus-imposter game.

### 6.4 Discussion and Voting

-   Players give clues about their words without saying the exact word.
-   The group discusses who may have a different word.
-   Each active player submits one private vote.
-   Votes are revealed together after all eligible players have voted.
-   The player with the most votes is eliminated.
-   If the highest vote count is tied, no one is eliminated by default;
    start another discussion and revote.

### 6.5 Victory Conditions

Recommended default rules: - Civilians win when all imposters have been
eliminated. - Imposters win when the number of active imposters is equal
to or greater than the number of active civilians. - Check victory
conditions after every elimination. - A tie does not eliminate anyone
unless a separate tie-break rule is explicitly enabled. - If the
final-guess rule is enabled, resolve the imposter's final guess
according to the configured rule before finalizing the result.

### 6.6 Suggested Scoring

  Achievement                                                   Points
  -------------------------------------------------- -----------------
  Civilian votes for an imposter who is eliminated                  +2
  Civilian team wins                                                +3
  Imposter team wins                                   +5 per imposter
  Imposter correctly guesses the main word                    +2 bonus

Define scoring consistently in code and test it against edge cases.
Avoid awarding the same achievement more than once.

## 7. Word Database

Bundle an initial collection of at least 300 curated word pairs in the
application assets.

Example pairs:

  Main Word   Imposter Word   Category
  ----------- --------------- ------------------
  Apple       Orange          Food
  Pizza       Burger          Food
  Lion        Tiger           Animals
  Cat         Dog             Animals
  Beach       Island          Places
  Laptop      Desktop         Technology
  Football    Basketball      Sports
  Jeepney     Tricycle        Filipino Culture
  Adobo       Sinigang        Filipino Culture
  Jollibee    McDonald's      Food / Brands

Custom word features: - Add a word pair. - Edit a word pair. - Delete a
word pair. - Create and rename categories. - Enable or disable custom
collections. - Validate that both words are present. - Avoid duplicate
pairs where practical. - Store all changes locally.

Do not require internet access to browse, add, edit, or use words.

## 8. Architecture and Project Structure

Use a simple layered architecture so game rules can be tested
independently from the UI.

``` text
Imposter/
├── app/
│   └── src/main/
│       ├── java/com/example/imposter/
│       │   ├── data/
│       │   │   ├── database/
│       │   │   ├── repository/
│       │   │   └── words/
│       │   ├── domain/
│       │   │   ├── models/
│       │   │   ├── game/
│       │   │   └── scoring/
│       │   ├── ui/
│       │   │   ├── home/
│       │   │   ├── setup/
│       │   │   ├── categories/
│       │   │   ├── cards/
│       │   │   ├── discussion/
│       │   │   ├── voting/
│       │   │   ├── results/
│       │   │   └── scoreboard/
│       │   ├── navigation/
│       │   └── MainActivity.kt
│       └── assets/
│           └── word_pairs.json
└── build.gradle.kts
```

### Core Data Models

  Model              Important fields
  ------------------ ----------------------------------------------------
  Player             id, name, score
  WordPair           id, mainWord, imposterWord, categoryId, difficulty
  Category           id, name, isCustom
  GameSession        id, settings, status, selectedWordPairId
  PlayerAssignment   playerId, role, assignedWord
  Vote               voterId, targetPlayerId
  GameResult         winner, eliminatedPlayers, finalScores

Use Room for persistent data such as custom words, settings where
appropriate, scoreboard, and game history. Keep active game state in a
dedicated game-session component and persist enough state locally to
recover safely from accidental app closure.

## 9. Game State Machine

``` mermaid
flowchart TD
    A["Home"] --> B["Player Setup"]
    B --> C["Word and Category Selection"]
    C --> D["Create Game Session"]
    D --> E["Private Card Distribution"]
    E --> F["Discussion"]
    F --> G["Private Voting"]
    G --> H{"Tie?"}
    H -->|Yes| I["Discuss and Revote"]
    I --> G
    H -->|No| J["Eliminate Player"]
    J --> K{"Game Over?"}
    K -->|No| F
    K -->|Yes| L["Results"]
    L --> M["Update Local Scores"]
    M --> N{"Play Again?"}
    N -->|Yes| B
    N -->|No| A
```

### Core Game Engine Functions

``` kotlin
createGameSession()
selectRandomWordPair()
assignPlayerRoles()
assignSecretWords()
revealPlayerCard()
hidePlayerCard()
startDiscussion()
submitVote()
calculateVotingResults()
eliminatePlayer()
checkWinningCondition()
calculateScores()
saveGameResult()
resetGame()
```

## 10. Local Storage and Offline Data

Use Room for: - Players. - Word pairs. - Categories. - Custom word
collections. - Game history. - Scoreboard.

Use DataStore for: - Sound preferences. - Haptic preferences. - Theme
preferences. - Default game settings. - Timer preferences.

Offline data requirements: - Seed the initial word database from a
bundled JSON or equivalent asset. - Ensure database initialization works
without a network connection. - Do not use remote APIs for game logic. -
Do not depend on remote fonts or images. - Do not make any core screen
wait for a server response. - Keep all user-created content on the
device. - Provide a local data reset option.

## 11. Visual Design

Visual direction: modern, dark, stylish, and suitable for a party game.

Suggested design system:

  Element      Design
  ------------ -------------------------
  Background   Deep navy or near-black
  Primary      Purple
  Accent       Electric violet
  Success      Emerald green
  Warning      Amber
  Cards        Rounded corners
  Buttons      Large, high contrast
  Typography   Modern sans-serif
  Motion       Smooth and subtle

UX requirements: - Large touch targets. - Clear player-turn
instructions. - Minimal distractions during gameplay. - Consistent
layouts for civilian and imposter cards. - Responsive layouts for
different Android screen sizes. - Accessible text sizes and contrast. -
Reduced-motion option.

## 12. Privacy and Device Behavior

This is a shared-device game, so secret information must be handled
carefully.

-   Do not display secret words outside the private card flow and final
    results.
-   Hide secret content when the app enters the background.
-   Hide the card before moving to the next player.
-   Use secure-window protection where practical.
-   Do not place secret words in notifications.
-   Do not print secret assignments in production logs.
-   Do not reveal roles through different card styling.
-   Clear temporary reveal state when a player finishes viewing their
    card.
-   Provide a clear instruction to keep the screen private.

Android cannot prevent someone from photographing the display using
another device. The UI should therefore remind players to keep the
screen out of view of others.

## 13. Testing and Quality Assurance

### Unit Tests

Test: - Random word-pair selection. - Role assignment. - Multiple
imposter assignment. - No duplicate player assignments. - Word
assignment correctness. - Voting validation. - Vote counting. - Tie
handling. - Elimination logic. - Winning conditions. - Score
calculations.

### Database Tests

Test: - Save and retrieve custom words. - Edit and delete word pairs. -
Create and delete categories. - Persist scores. - Persist game
history. - Recover active game state where supported.

### UI Tests

Test: - Home navigation. - Player setup and validation. - Card reveal
and hide. - Discussion timer. - Private voting flow. - Results
display. - Scoreboard. - App backgrounding and resuming.

### Device and Offline Tests

Test on compatible Android devices and emulators: - Wi-Fi disabled. -
Mobile data disabled. - Airplane mode enabled. - App force-closed and
reopened. - Screen locked during card viewing. - Small and large
screens. - 3-player game. - 20-player game. - Multiple imposters.

### Release Acceptance Criteria

Version 1.0 is ready when: - All primary screens work. - A full game can
be completed. - Word assignments are correct. - Multiple imposters
work. - Voting and elimination work. - Victory conditions work. - Custom
words persist locally. - Scores and history persist locally. - Secret
cards are hidden correctly. - The game works fully offline. - No
critical crashes occur in tested flows. - A signed APK installs and
launches successfully.

## 14. Development Roadmap

### Phase 1 --- Project Foundation

-   Create Android Studio project.
-   Configure Kotlin and Jetpack Compose.
-   Configure navigation.
-   Establish theme and reusable UI components.
-   Set up local database dependencies.

**Deliverable:** Running Android application shell.

### Phase 2 --- Home and Player Setup

-   Build home screen.
-   Implement player management.
-   Add player-count validation.
-   Add imposter-count configuration.
-   Build category selection.

**Deliverable:** Working game configuration flow.

### Phase 3 --- Game Engine and Cards

-   Create word-pair data model.
-   Bundle initial word database.
-   Implement random selection.
-   Implement role assignment.
-   Implement secret card distribution.
-   Implement privacy behavior.

**Deliverable:** Working secret-word gameplay.

### Phase 4 --- Discussion and Voting

-   Build discussion screen.
-   Implement timer.
-   Build private voting flow.
-   Implement vote counting.
-   Implement tie and revote behavior.
-   Implement elimination and victory rules.

**Deliverable:** Complete playable game loop.

### Phase 5 --- Results and Persistence

-   Build results screen.
-   Implement scoring.
-   Build scoreboard and history.
-   Implement Room persistence.
-   Implement custom words and categories.

**Deliverable:** Complete game with saved local data.

### Phase 6 --- Polish and Testing

-   Add animations and optional sound/haptics.
-   Refine UI.
-   Test privacy behavior.
-   Run unit and UI tests.
-   Test with network connections disabled.
-   Fix bugs.

**Deliverable:** Release candidate.

### Phase 7 --- APK Generation

-   Configure release build.
-   Create and securely back up signing key.
-   Generate signed APK.
-   Install and test APK on an Android device.
-   Verify offline operation.
-   Prepare installation instructions.

**Deliverable:** Signed, installable Android APK and source project.

## 15. Estimated Development Effort

  Phase                     Estimated effort
  ----------------------- ------------------
  Foundation                      3--5 hours
  Player setup                    3--5 hours
  Game engine                     5--8 hours
  Discussion and voting           4--6 hours
  Results and database            4--6 hours
  Polish and testing              5--8 hours
  APK packaging                   1--2 hours
  **Total**                 **25--40 hours**

These are approximate development estimates and may change as
implementation and testing uncover additional work.

## 16. APK and Final Deliverables

Required deliverables: 1. `Imposter.apk` --- signed, installable release
APK. 2. Android Studio source project. 3. Bundled offline word database.
4. Build and installation instructions. 5. Release signing configuration
and secure backup guidance.

Recommended Android configuration: - Minimum Android version: Android
8.0 (API 26), subject to dependency compatibility. - Target SDK: Latest
stable Android target at release. - Portrait-first responsive
interface. - No unnecessary permissions. - No internet permission for
the offline-only version. - Package name: `com.imposter.party` (subject
to availability and project setup).

Keep the release signing key secure. Future APK updates should use the
same signing identity.

## 17. Possible Version 2.0 Features

These are optional future enhancements and must not delay the offline
first release: - Additional local game modes. - More built-in word
categories. - More language packs bundled with the app. - Additional
visual themes. - More detailed player statistics. - Export and import of
custom word collections using local files. - Optional online
multiplayer, only if explicitly requested later.

## 18. Final Implementation Priorities

The recommended order is:

1.  Build the Android project and visual foundation.
2.  Implement player setup and game configuration.
3.  Implement and test the game engine.
4.  Build private card distribution.
5.  Implement discussion, voting, elimination, and winning conditions.
6.  Add custom words, local storage, scores, and history.
7.  Test every core feature with the device offline.
8.  Polish the interface and generate the signed APK.

**Most important requirement:** This is a personal Android app that must
be fully playable offline. Treat offline functionality as a core
architectural requirement from the beginning, not as an optional feature
to add later. The final goal is a complete, polished, locally stored,
installable APK that works without accounts, servers, or an internet
connection.

------------------------------------------------------------------------

## 19. Revision 1 (2026-12-05)

This revision **overrides the sections above where they conflict**. The other
docs (`game-rules.md`, `design-system.md`, `offline-and-privacy.md`,
`architecture.md`) have been updated to match; see
[ADR 0005](adr/0005-imposter-knows-role-and-gets-clue-word.md) for the rule
change.

Build the Imposter Android app described in this plan. Use the screen designs
as the visual reference ([docs/design/](design/README.md)). Follow the plan's
stack: Kotlin, Jetpack Compose, MVVM, Navigation Compose, Room, DataStore. The
app must work fully offline with no `INTERNET` permission.

### 19.1 Rule change

-   The imposter is told they are the imposter. They do not get a second
    word.
-   Rename `WordPair.imposterWord` to `clueWord`. A clue word hints at the
    main word without giving it away (Apple → Orchard, Adobo → Vinegar,
    Jeepney → Route).
-   Civilian card: "YOUR WORD" + main word + "Give a clue about it without
    saying the word."
-   Imposter card: "YOU ARE THE" + "Imposter" + "YOUR CLUE" + clue word +
    "Blend in and work out the word from everyone's clues."
-   Multiple imposters all get the same clue word. Imposters are not told
    who the other imposters are.
-   Both cards must use the exact same composable: same size, colours,
    mascot, animation and haptics. Only the text changes.
-   If an imposter is voted out, they get one guess at the main word (final
    guess setting on by default). A correct guess wins it for the imposters
    and earns the +2 bonus. Match the guess ignoring case and extra spaces.
-   Bundle at least 300 main word / clue word pairs in
    `assets/word_pairs.json`, spread across the plan's categories, including
    Filipino Culture.

### 19.2 Design system

Match the screenshots. Full tokens are in [design-system.md](design-system.md).

-   Font: Nunito (bundle the .ttf files in `res/font`, never download them),
    weights 700/800/900. Headings 900.
-   Colours: background `#0B0A14`, card `#191530`, raised surface `#262046`,
    inset track `#16122B`, border `#2E2752`, primary button `#7C4DFF`,
    accent `#A78BFA`, success `#34D399`, warning `#FBBF24`, pink `#F472B6`,
    blue `#60A5FA`, text `#F4F1FF`, secondary text `#C9C2E8`, muted text
    `#A49DC4`.
-   Shapes: pill buttons 60–62dp tall, cards 24–36dp corner radius, touch
    targets at least 44dp. Primary buttons have a subtle darker inner bottom
    edge (a "pressable" look).
-   Player avatars: coloured circles with the initial in dark `#1B1433`,
    colours cycling violet, green, amber, pink, blue.
-   Bottom nav: Home, Words, a big round Play button in the centre, Scores,
    Settings. Fade the content out behind the nav.

### 19.3 Mascot "Sus"

-   Rebuild it as a Compose `ImageVector` (or a VectorDrawable) from
    `Sus.svg`. Add a mood parameter (`SUS`, `HAPPY`, `SHOCK`, `WINK`) and a
    colour parameter for the body (default `#8B5CF6`).
-   Where it appears: home header (sus), next-round card (wink), scoreboard
    card (happy), pass-the-phone card (sus, large), vote screen (shock),
    results (happy, green body when civilians win).

### 19.4 Screens

Home, Game Setup, Pass the Phone, Secret Card (one composable for both
roles), Discussion (timer), Private Vote, Final Guess, Results,
Scoreboard/History, Word Vault (custom words), Settings.

### 19.5 Privacy

`FLAG_SECURE` on the card and vote screens. Hide the card when the app goes
to the background or the screen locks. Clear the reveal state before showing
the next player. Never log or notify secret words.

### 19.6 Delivery process

Work in the plan's phase order. After each phase, run the unit tests
(assignment, voting, ties, win conditions, scoring, final guess) and give a
short summary before starting the next phase. Finish with a signed release
APK and install instructions.

------------------------------------------------------------------------

## 20. Revision 2 (2026-12-05)

Overrides the colours in §11 and §19.2. The UI is now a **light theme built
around white, orange, violet and pink**: warm-white backgrounds, white cards,
violet primary buttons, orange and pink as accent fills, and deep-violet ink
for text. Everything else in §19 stays: Nunito, shapes, the pressable button
edge, the bottom nav, Sus and its moods, and identical cards for both roles.
Tokens are in [design-system.md](design-system.md#colour). The dark mockups in
`docs/design/` remain the reference for layout, sizes and copy, not for colour.

------------------------------------------------------------------------

## 21. Revision 3 (2026-12-05)

-   **Name:** the app is called **GETS** (launcher label, Home title, opening
    animation). The package name stays `com.imposter.party`, and "Imposter"
    remains the name of the role on the secret card.
-   **Style:** less text, more graphics. Screens open with an illustrated hero:
    a solid brand colour with turning sunburst rays, drifting clouds and a
    cloud-shaped edge, a large Sus, one big number and chunky stat tiles.
    Sentences are replaced by icon chips and icon pills.
-   **Motion:** an opening animation (Sus is traced from its SVG path, pops
    in, acts SUS → SHOCK → WINK, and the title springs up), an animated Sus
    for every mood, a floating bottom bar whose selected tab lifts, slide and
    fade screen transitions, press-scale buttons, staggered card entrances and
    growing vote bars. All of it is skipped with Reduce motion.
-   **Sound:** eight short, cute effects synthesised by
    `tools/build_sounds.py` and bundled in `res/raw` (no downloads, nothing to
    license). They follow the Sound setting and never differ by role.
-   **Responsiveness:** looping animations run in the draw phase only, so they
    don't recompose the screen. On tablets and unfolded foldables the app sits
    in a centred column at most 600dp wide.

Details are in [design-system.md](design-system.md).
