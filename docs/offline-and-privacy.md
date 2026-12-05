# Offline and privacy requirements

Two properties are architectural, not features: the app works with no network,
and secret words are only ever visible to the player they belong to. Each rule
below names where it is enforced so reviewers can check it.

## Offline

| Rule | Enforced by |
| --- | --- |
| No `INTERNET` / `ACCESS_NETWORK_STATE` permission | `AndroidManifest.xml` declares none; `tools:node="remove"` guards against libraries merging them in |
| Word database ships in the APK | `app/src/main/assets/word_pairs.json`, seeded by `data/words/WordSeeder` |
| All user data stays on device | Room (`ImposterDatabase`) and DataStore only; no backend, accounts, Firebase, analytics or ads |
| No runtime downloads of fonts/images | Nunito is bundled as .ttf in `res/font`; no downloadable Google Fonts, no remote image loaders |
| Backups don't leave the device | `android:allowBackup="false"` |
| Meme images are bundled, not fetched | `assets/memes/` (user-supplied, git-ignored), read by `MemePicker` — see [memes.md](memes.md) |
| Nothing waits on a server | No network client dependency exists in `libs.versions.toml` |

Review checklist for any new dependency: does it need network, does it add a
permission (check the merged manifest), does it phone home?

## Shared-device secrecy

Since Revision 1 the imposter card says "Imposter" on it, so anyone who
glimpses a revealed card learns that player's role. Keeping the screen hidden
from others is what protects the game.

| Rule | Enforced by |
| --- | --- |
| Screenshots / screen recording / recents thumbnail blocked | `FLAG_SECURE` is required on the card and vote screens (Revision 1). `MainActivity` sets it for the whole app, which covers that (only a debug build made with `-Pimposter.allowScreenshots=true` skips it) |
| Card hidden when the app goes to background | Card screen observes lifecycle `ON_STOP` and calls `GameEngine.hideCurrentCard` (keeps the player's turn, re-hides the word) |
| Card hidden before the next player's turn | `GameEngine.hideCard` sets `isRevealed = false` before advancing the index |
| Card size, sound and vibration don't give a role away | One `SecretCard` frame for both roles: same size, flip, sound and haptic. The faces differ by colour (the imposter's is red, [ADR 0006](adr/0006-imposter-card-is-red.md)), so the holder shields the screen; the hand-off says "Only <name> looks." |
| Reveal state cleared before the next player | Hand-off (Pass the Phone) screen sits between every card; `isRevealed` is reset before the next name is shown |
| Words never on unrelated screens | Only `ui/cards` (own card, while revealed) and `ui/results` (`Finished` phase) read `assignedWord` / `WordPair` |
| No secrets in logs | Never log `GameSession`, `PlayerAssignment` or `WordPair`; `GameSession.toString()` is overridden to redact |
| No secrets in notifications | The app posts no notifications in v1.0 |
| Individual votes stay private | Only the tally is shown, after every vote is in |
| Players reminded to shield the screen | Hand-off screen copy: "Pass the phone to *Name*. Make sure no one else can see the screen." |

Android cannot stop someone photographing the screen with another device; the
UI reminder is the mitigation.

## Active game snapshot

To survive an accidental close, the in-progress `GameSession` (which includes
the secret words) is stored as JSON in Room. It never leaves the device
(`allowBackup="false"`), and it is deleted when the game finishes or is
abandoned. On resume during card distribution, the current card starts hidden.

## Audit log

### 2026-12-05: issue #7, debug build on emulators (Android 17 / API 37 and Android 8.0 / API 26)

| Check | Result |
| --- | --- |
| Screenshot of a revealed card (`adb screencap`) | Black frame: blocked by `FLAG_SECURE` |
| Recents / app switcher with a card revealed | Black frame |
| Home button with a card revealed, then reopen | Card hidden; same player's turn, on the hand-off screen |
| Screen lock (`KEYCODE_SLEEP`) with a card revealed, then unlock | Card hidden |
| Force-close mid-game, reopen | Home offers Resume / Discard; resume lands on the hand-off with the card hidden |
| Reveal state before the next player | "Hide & pass" hides the card before the next name is shown |
| Secrets in the app's logcat (`--pid`, all words, clues, "Imposter") | None; the only matches were the package name |
| `Log`/`println` calls in `app/src/main` | None |
| Merged manifest permissions | No `INTERNET` or `ACCESS_NETWORK_STATE` |
| Civilian vs imposter card | Same `SecretCard`, identical bounds (instrumented `SecretCardTest`), same mascot and haptic. The tip box is fixed at two lines for both |
| Individual votes | Never shown; the tally appears only after the last vote |

Not covered on an emulator: an incoming phone call. That also triggers
`ON_STOP`, the same path as the Home button. Debug builds built with
`-Pimposter.allowScreenshots=true` skip `FLAG_SECURE`; release builds never do.
