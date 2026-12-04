# Architecture

Imposter is a single-module Android app with three layers. The rule that
matters most: **game rules live in `domain/` as pure Kotlin**, so they can be
unit-tested on the JVM with no emulator and no Android framework.

```text
┌──────────────────────────── ui/ (Compose + ViewModels) ───────────────────────────┐
│ home · setup · cards · discussion · voting · finalguess · results · scoreboard   │
│ words · settings · theme · components · mascot · memes · game                    │
└───────────────┬───────────────────────────────────────────────┬──────────────────┘
                │ calls                                          │ observes Flows
┌───────────────▼────────────── domain/ (pure Kotlin) ──────────┐ │
│ models/   Player, WordPair(mainWord, clueWord), Category, …    │ │
│ game/     GameEngine, GameSession, GamePhase, SetupValidator, │ │
│           WordPairSelector, VoteCounter, WinChecker           │ │
│ scoring/  ScoreCalculator                                     │ │
└───────────────▲───────────────────────────────────────────────┘ │
                │ maps to/from domain models                      │
┌───────────────┴────────────── data/ ────────────────────────────▼─────────────────┐
│ database/   Room: entities, DAOs, ImposterDatabase                               │
│ repository/ WordRepository, ScoreRepository, ActiveGameRepository                │
│ settings/   SettingsRepository (DataStore)                                       │
│ words/      WordSeeder (reads assets/word_pairs.json on first launch)            │
└──────────────────────────────────────────────────────────────────────────────────┘
```

## Dependency rules

| Layer | May depend on | Must not depend on |
| --- | --- | --- |
| `domain` | Kotlin stdlib, kotlinx.serialization | `android.*`, `androidx.*`, `data`, `ui` |
| `data` | `domain`, Room, DataStore | `ui` |
| `ui` | `domain`, `data` (via `AppContainer`) | Room entities / DAOs directly |
| `navigation` | `ui` | `data` |

Room entities never leave `data/`; repositories map them to domain models.

## Game state

A game in progress is one immutable `GameSession` value. `GameEngine` exposes
pure functions that take a session and return the next session; the UI never
mutates game state directly. This makes every transition testable and lets the
whole session be serialized for crash recovery.

```mermaid
stateDiagram-v2
    [*] --> CardDistribution: createGameSession()
    CardDistribution --> CardDistribution: revealCard() / hideCard()
    CardDistribution --> Discussion: last card hidden
    Discussion --> Voting: startVoting()
    Voting --> Voting: submitVote()
    Voting --> VoteReveal: last vote submitted
    VoteReveal --> Discussion: tie, or game continues
    VoteReveal --> FinalGuess: imposter eliminated & final guess on
    VoteReveal --> Finished: win condition met
    FinalGuess --> Finished: correct guess or win condition met
    FinalGuess --> Discussion: wrong guess, game continues
    Finished --> [*]
```

Phases (`domain/game/GamePhase.kt`):

| Phase | Shown on screen | Secret info visible? |
| --- | --- | --- |
| `CardDistribution(index, isRevealed)` | `ui/cards` (Pass the Phone → Secret Card) | Only the current player's word or clue, only while `isRevealed` |
| `Discussion(round)` | `ui/discussion` | No |
| `Voting(round, votes)` | `ui/voting` | No; individual votes never shown |
| `VoteReveal(round)` | `ui/voting` | Tally and eliminated player's role |
| `FinalGuess(imposterId)` | `ui/finalguess` | No |
| `Finished(result)` | `ui/results` | Yes — both words and all roles |

## Data flow

1. **Setup**: `ui/setup` (`SetupViewModel`) builds the player list and
   `GameSettings`, including the category and difficulty. `SetupValidator` reports problems before Start is enabled.
2. **Start** — `GameViewModel` loads eligible pairs from `WordRepository` and
   recently used pair IDs, then calls `GameEngine.createGameSession(...)`.
3. **Play** — each user action calls one engine function; the new session is
   held in a `StateFlow` and written to `ActiveGameRepository` (single-row Room
   table, JSON) so an accidental close can resume.
4. **Finish** — on `Finished`, `ScoreRepository` records history and (if score
   tracking is on) updates player totals; the active game row is cleared.

## Persistence

| Store | Technology | Contents |
| --- | --- | --- |
| `ImposterDatabase` | Room | categories, word pairs (built-in + custom), player profiles / scores, game history, active game snapshot |
| `settings` | Preferences DataStore | sound, haptics, reduced motion, default imposters, default timer, default rule toggles |
| `assets/word_pairs.json` | APK asset | built-in categories and word pairs, seeded into Room on first launch and on asset version bump |

## Dependency wiring

`AppContainer` (created once in `ImposterApp`) constructs the database,
repositories and settings store. ViewModels receive dependencies through
factories that read the container. See
[ADR 0002](adr/0002-manual-dependency-injection.md).

## Package map

```text
com.imposter.party
├── MainActivity.kt          FLAG_SECURE, edge-to-edge, hosts ImposterNavHost
├── ImposterApp.kt           Application; owns AppContainer
├── AppContainer.kt          Manual DI
├── navigation/              Routes, ImposterNavHost
├── domain/
│   ├── models/              Player, WordPair, Category, Difficulty, Role, Team, GameSettings, Vote, PlayerAssignment
│   ├── game/                GameEngine, GameSession, GamePhase, SetupValidator, WordPairSelector, VoteCounter, WinChecker
│   └── scoring/             ScoreCalculator, ScoringRules
├── data/
│   ├── database/            ImposterDatabase, entities, DAOs
│   ├── repository/          WordRepository, ScoreRepository, ActiveGameRepository
│   ├── settings/            SettingsRepository, AppSettings
│   └── words/               WordSeeder, bundled JSON model
└── ui/
    ├── theme/               Design-system tokens (design-system.md), Nunito, ImposterTheme
    ├── components/          Pill buttons, SecretCard, PlayerAvatar, BottomNav, PlaceholderScreen
    ├── mascot/              Sus ImageVector with mood (SUS/HAPPY/SHOCK/WINK) and body colour
    ├── game/                GameViewModel — holds the session for all play screens
    ├── memes/               MemePicker, captions, MemeDialog ("MALI!" reactions)
    └── home/ setup/ cards/ discussion/ voting/ finalguess/ results/ scoreboard/ words/ settings/
```
