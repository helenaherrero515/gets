# Testing

## Layers

| Layer | Tool | Location | Runs on |
| --- | --- | --- | --- |
| Game engine, scoring, validation | JUnit 4 | `app/src/test/` | JVM (`./gradlew test`) |
| Room DAOs, repositories, seeding | AndroidX Test + Room in-memory DB | `app/src/androidTest/` | Device/emulator (`./gradlew connectedAndroidTest`) |
| Screens and flows | Compose UI testing | `app/src/androidTest/` | Device/emulator |

Current state: 31 JVM unit tests and 13 instrumented tests (run them one class at a time with
`-Pandroid.testInstrumentationRunnerArguments.class=…` if a combined run is interrupted):
`SecretCardTest` (civilian and imposter cards have identical bounds; long words
fit), `DataLayerTest` (seeding and reseeding keep custom words, custom pair and
category CRUD with cascade, scores only when tracking, persistence across
reopen, active-game round trip) and `GameFlowTest` (tabs, setup validation,
hide on background, a full game with a tie, revote, final guess and scoreboard
clear, and back-button confirmation).

Domain code takes a `kotlin.random.Random` parameter so tests pass a seeded
instance and get deterministic shuffles.

## Required coverage

### Unit (domain)

Run after every roadmap phase (Revision 1): assignment, voting, ties, win
conditions, scoring, final guess.

- Setup validation: 2 and 21 players rejected; blank and duplicate names
  rejected; imposter cap `(n−1)/2` for n = 3…20.
- Word selection: respects category, difficulty fallback, custom toggle,
  avoids recent pairs when alternatives exist, still picks when none do.
- Assignment: every player assigned once; exactly `k` imposters; civilians get
  the main word, every imposter gets the same clue word; works for 3 and 20 players.
- Card flow: reveal/hide sequencing; `hideCard` always conceals before
  advancing; last card moves to discussion.
- Voting: self-vote, duplicate vote, eliminated voter/target rejected;
  tally correct; tie → no elimination and new round.
- Win conditions: civilians win on last imposter out; imposters win at parity.
- Final guess: case/whitespace-insensitive; correct → imposters win; wrong →
  game continues or ends per win check.
- Scoring: each table row in [game-rules.md](game-rules.md#scoring), no
  double awards across rounds, multiple imposters.

### Database

- Seed runs once; reseeds built-ins on asset version bump without touching
  custom data.
- Custom pair CRUD; category create/rename/delete (delete cascades pairs).
- Scores and history persist across database reopen.
- Active game snapshot save → load round-trips; cleared on finish.

### UI

- Home navigation to every destination.
- Setup validation messages and Start enablement.
- Card reveal/hide; card hidden after backgrounding; civilian and imposter cards
  render with the same size and layout (only text differs).
- Discussion timer start/pause/reset.
- Private voting flow, tie → revote.
- Results, scoreboard, clear-with-confirmation.

## Device and offline checklist (manual, before each release)

- [ ] Airplane mode on: fresh install, first launch seeds words, full game playable
- [ ] Wi-Fi off / mobile data off separately
- [ ] Force-close mid-game → reopen → resume works, card is hidden
- [ ] Lock screen while a card is revealed → unlock → card hidden
- [ ] Screenshot attempt during card reveal is blocked
- [ ] 3-player game, 20-player game, game with maximum imposters
- [ ] Small (≈5") and large (tablet) screens, portrait
- [ ] Merged manifest contains no `INTERNET` permission (`app/build/intermediates/merged_manifests/`)
