# Screen designs

The visual reference for v1.0 is the design canvas
**[Imposter App Mobile Design](https://claude.ai/artifact/SUT1BQu8aXUanKL898a8RY#page-dcb81aee8d83)**.
It has seven phone screens at 390 × 844 plus the mascot. Tokens are in
[../design-system.md](../design-system.md).

**Colour note:** the mockups are dark. Since Revision 2 the app uses a light
theme around white, orange, violet and pink, so use the mockups for layout,
sizes and copy only.

| File | What it is |
| --- | --- |
| `Sus.svg` | Mascot source, `SUS` mood, 120 × 120 viewBox. Rebuild it as a Compose `ImageVector`. |
| `mockups/*.dc.html` | A snapshot of each artboard's source taken on 2026-12-05, for exact sizes, colours and copy. They don't render outside the canvas (they need its `support.js`); use the link above to see them. |

The mockups load Nunito from Google Fonts. **The app must not.** It bundles
the .ttf files in `res/font` ([ADR 0003](../adr/0003-offline-only-no-internet-permission.md)).

## Screens

| Screen | Mockup | Key elements |
| --- | --- | --- |
| Home | `Main.dc.html` | Header: Sus (sus, 50) + "Imposter" (34sp/900) + trophy pill (amber). Player rail: avatars on an inset `track` pill, names above, dashed "Add" circle. "Next round" card: dotted progress arc, Sus (wink, 40), big "1 of 5" + "imposter hiding in your crew", settings line, **Start game** (primary) + **Edit setup** (raised). Word vault card with fanned cards (Apple / Orchard / ?), **Open vault**. Leader card: Sus (happy, 60) "Maria leads · 24 pts · 3 imposter wins". Bottom nav with fade. |
| Game setup | `Setup.dc.html` | Back button (44 circle), title, Sus (sus, 44). Players as removable chips ("5 of 20") + name input (52 tall) + add button. Imposters stepper card ("1 vs 4 civilians · max 2"). Category chips (Random, Food, Animals, Places, Filipino Culture, Technology, Sports, My words). Difficulty segmented control on `track`. Pinned **Deal the cards →** (62 tall). |
| Pass the phone | `Pass.dc.html` | "CARD 3 OF 5" + segment progress (done green, current accent, rest border). "Pass the phone to" + name (60sp/900). Hidden card 300 × 380, radius 36, dotted pattern, Sus (sus, 150), "Tap to reveal" pill with lock icon. Amber eye-off privacy note. **I'm Bea, show me**. |
| Secret card: civilian | `Reveal.dc.html` | "Keep it secret," + name. Card: "YOUR WORD" · word (58sp) · accent divider · "Give a clue about it without saying the word." Info note. **Hide & pass to <next>**. |
| Secret card: imposter | `ImposterReveal.dc.html` | Same frame. Card: "YOU ARE THE" · "Imposter" (46sp) · divider · "YOUR CLUE" · clue (30sp) · "Blend in and work out the word from everyone's clues." Note: "If you're caught, you get one guess at the word to steal the win." |
| Private vote | `Vote.dc.html` | "Round 1 · Vote" pill, "2 of 5 voted". Sus (shock, 76) + "Your turn, Jun" / "Who's the imposter?". Player rows 68 tall, radius 22, radio on the right. Selected row: accent border, `#2A2156` fill, soft ring. Own row is dashed and disabled ("Jun · that's you"). **Lock in vote for Bea** + "Votes stay hidden until everyone's done." |
| Results | `Results.dc.html` | Sus (happy, 104, **green body** for a civilian win), "Civilians win!", "Paolo was the imposter". Two tiles: CIVILIANS *Apple* / IMPOSTER CLUE *Orchard*. Vote bars with counts + "Paolo eliminated in round 1". Points per avatar (+5, +5, +5, +3, 0). **Play again** + **Home**. |
| Mascot | `Sus.dc.html` | Props: `size` 24–400, `mood` sus/happy/shock/wink (each mood is a face layer), `color` (default `#8B5CF6`; swatches violet, green, pink, blue). |

No mockup, so these were built from the design system: **Discussion** (timer),
**Final Guess**, **Scoreboard/History**, **Word Vault** and **Settings**.

## Where the mockups differ from the rules

The rules win in each case:

1. **Secret card mascot.** The civilian card uses Sus *wink* at 72 and the
   imposter card uses Sus *sus* at 60. The app keeps one size and spot for both
   (72, pinned to the top). Since [ADR 0006](../adr/0006-imposter-card-is-red.md)
   made the imposter's face red, civilians get `HAPPY` and the imposter `SUS`.
2. **The tip under the card differs by role.** The civilian card says "The
   imposter only has a clue…" and the imposter card says "If you're caught…".
   That's text only, so it's allowed, but keep the note box the same height
   for both.
3. **Word vault counts** ("312 pairs · 13 categories") are placeholders. The
   app shows live counts from the database.
4. **Fonts** are loaded from Google Fonts in the mockups; the app bundles them.
