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
| Screenshots / screen recording / recents thumbnail blocked | `FLAG_SECURE` is required on the card and vote screens (Revision 1). `MainActivity` currently sets it for the whole app, which covers that |
| Card hidden when the app goes to background | Card screen observes lifecycle `ON_STOP` and calls `GameEngine.hideCurrentCard` (keeps the player's turn, re-hides the word) |
| Card hidden before the next player's turn | `GameEngine.hideCard` sets `isRevealed = false` before advancing the index |
| Civilian and imposter cards look identical from a distance | One `SecretCard` composable for both roles; only the text differs (the imposter card says "Imposter"). No role-dependent size, colour, mascot, animation, sound or haptic |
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
