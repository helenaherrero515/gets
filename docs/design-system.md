# Design system

Source: plan Revision 1 (§19.2–19.3) and the screen designs in
[design/](design/README.md)
([canvas](https://claude.ai/artifact/SUT1BQu8aXUanKL898a8RY#page-dcb81aee8d83)).
Tokens live in `ui/theme/`. Light theme only (Revision 2).

## Colour

**Light theme built around white, violet, orange and pink** ([Revision 2](implementation-plan.md#20-revision-2-2026-12-05)).
Every text colour clears WCAG AA (4.5:1) on `background` and `card`. `accent`
is for icons, strokes and progress only.

| Token | Hex | Use |
| --- | --- | --- |
| `background` | `#FFF8F3` | App background (warm white) |
| `card` | `#FFFFFF` | Cards, sheets, dialogs |
| `surfaceRaised` | `#F4ECFF` | Secondary buttons, chips, stepper buttons |
| `track` | `#F6EEF8` | Inset tracks: toggles, segmented controls, progress, timer ring, notes |
| `border` | `#ECDDF3` | Card and input borders, dividers |
| `dashed` | `#D5C2E6` | Dashed "add" circles, empty radio rings |
| `selected` | `#EFE4FF` | Selected vote row |
| `cardDots` | `#F0E4F6` | Dot pattern on the secret card |
| `panel` | `#FFF0E6` | Peach panel behind the vault illustration |
| `primary` | `#7C3AED` | Primary buttons, Play, selected chips and segments (white text: 5.7:1) |
| `accent` | `#8B5CF6` | Icons, progress, arcs, dividers, selected borders |
| `orange` | `#FF8A3D` | Fills: avatars, illustrations (ink text on it, never white) |
| `pink` | `#FF5FA2` | Fills: avatars, illustrations, blush (ink text on it) |
| `warning` | `#C2410C` | Text-safe orange: clue word, timer warning, trophy |
| `pinkText` | `#BE185D` | Text-safe pink |
| `success` | `#15803D` | Civilians win, correct guess |
| `danger` | `#B91C1C` | Errors, destructive actions, "MALI!" |
| `imposterRed` / `imposterRedDeep` | `#DC2626` / `#A3141B` | The imposter's card face and imposter tokens (white text: 4.8:1 / 7.9:1) |
| `imposterRedLight` | `#FF6B5E` | Sparks and glows around the imposter card |
| `text` | `#24123F` | Primary text (deep violet ink) |
| `textSecondary` | `#4B3B66` | Secondary text |
| `textMuted` | `#6B5B84` | Hints, captions, inactive nav |
| `onAvatar` | `#24123F` | Initial inside player avatars |
| `mascotBody` | `#8B5CF6` | Sus body (default) |

System bars are transparent with dark icons.

## Typography

Nunito, bundled as .ttf in `app/src/main/res/font/` (never downloaded).
Weights 700 (Bold), 800 (ExtraBold) and 900 (Black). Headings use 900. Body
and labels use 700–800.

## Shape and size

| Element | Spec |
| --- | --- |
| Pill buttons | Fully rounded, 60–62dp tall |
| Primary button | `primary` fill, white label, with a darker inner bottom edge: inset 0 −4 to −5dp black at 22% (pressable look). It compresses on press. Hero buttons also get a soft `primary` glow below |
| Secondary button | `surfaceRaised` fill, same pill shape, no edge |
| Danger button | `danger` fill, white label (6.5:1), same pressable edge. Destructive confirms only: leave a game, clear, reset, delete |
| Circle buttons | 44–52dp. On a `primary` fill the icon is white, never ink (ink on violet is about 3:1; white is 5.7:1) |
| Chips | 44dp tall, radius 22, 2dp border; selected = `primary` fill and border |
| Segmented control | `track` container, padding 4; a `primary` thumb slides to the selected segment, which has a white label |
| Secret card | 300 × 380dp, radius 36, inset 12dp inner border, deep coloured shadow. Back: violet gradient, diamond lattice, corner twinkles, Sus on a light medallion, white "Tap to reveal" pill; the vote hand-off uses the same back as a sealed ballot. Civilian face: white, `cardDots`, "YOUR WORD" violet pill, squiggle divider. Imposter face: `imposterRed` → `imposterRedDeep` with faint stripes, "Imposter" tilted, the clue on a white tag ([ADR 0006](adr/0006-imposter-card-is-red.md)). Sus is pinned to the top of both faces |
| Inputs | `PillTextField`: pill, 52–60dp, white fill, 2dp `border`; `accent` border and a soft halo while focused, `danger` on error |
| Dialogs | `ImposterDialog`: white card, radius 32, Sus, centred title and text, actions stacked full width (confirm on top, `Danger button` when destructive). No stock Material dialogs |
| Cards | Corner radius 24–36dp (24 for list cards, 36 for the Secret Card and hero cards) |
| Touch targets | At least 44dp |

## Player avatars

Filled circle with the player's initial in `onAvatar` (`#1B1433`), Nunito 900,
with a darker inner bottom edge (inset 0 −4dp black at 20%). Sizes: 46 (home
rail), 44 (vote rows), 32 (chips).
Colours cycle by player position: violet `#A78BFA` → orange `#FF8A3D` →
pink `#FF5FA2` → lavender `#C4B5FD` → peach `#FFB47A` → repeat. Ink initials
clear 6:1 on every one.

## Bottom navigation

Five slots: **Home · Words · Play · Scores · Settings**. Play is a large round
`primary` button raised in the centre. Content scrolls under the bar and fades
out behind it with a gradient from transparent to `background`. Hidden during
gameplay (pass the phone, card, discussion, vote, final guess).

## Mascot "Sus"

A Compose `ImageVector` rebuilt from [`design/Sus.svg`](design/Sus.svg)
(120 × 120 viewBox). The body, shading, hat, scarf, mask and blush are shared.
Each mood swaps only the face layer; the face geometry for HAPPY, SHOCK and WINK
is in [`design/mockups/Sus.dc.html`](design/mockups/Sus.dc.html).

```kotlin
@Composable
fun Sus(mood: SusMood = SusMood.SUS, bodyColor: Color = MascotBody, modifier: Modifier = Modifier)
enum class SusMood { SUS, HAPPY, SHOCK, WINK }
```

| Where | Mood | Body |
| --- | --- | --- |
| Home header | `SUS` | default |
| Next-round card | `WINK` | default |
| Scoreboard card | `HAPPY` | default |
| Pass-the-phone card | `SUS`, large | default |
| Vote screen | `SHOCK` | default |
| Results | `HAPPY` | default violet on the pink hero when civilians win; orange on the violet hero when imposters win |

The Secret Card shows Sus at 72dp in the same spot for both roles: `HAPPY` on
the civilian face, `SUS` on the imposter's red face
([ADR 0006](adr/0006-imposter-card-is-red.md)).

## Screens

Home · Game Setup · Pass the Phone · Secret Card (one composable for both
roles) · Discussion (timer) · Private Vote · Final Guess · Results ·
Scoreboard/History · Word Vault (custom words) · Settings.

## Heroes, icons and less text (Revision 3)

Reference style: playful illustrated apps with a coloured hero, a big mascot
and very little copy.

- **Hero** (`components/Decor.kt`): `HeroBackdrop(color)` draws the colour,
  twelve sunburst rays turning slowly, two clouds, and a cloud-shaped bottom
  edge in `background`. `Hero { }` sizes it to its content; `HeroTitle` is the
  compact title version. Hero colours: Home and Word Vault pink, card screens
  and Scores orange, Settings lavender, Results pink (civilians) or violet
  (imposters, with an orange Sus). Text on pink, orange and lavender is `text`
  ink; on violet it is white.
- **Stat tiles** (`StatTile`): icon in a white square, big value, tiny label.
- **Icons instead of sentences**: `SectionHeader` (icon chip + title),
  `IconChip`, and `InfoPill` (icon + a number or one word). Rule of thumb: if
  a line only reports a setting or a count, make it a pill.
- **Icon set**: Jiggicons, duotone with a 2.0 line, and solid for the selected
  tab, Play and the imposter tokens. Every control with an icon plays that
  icon's own motion and sound when tapped (`AppIcon`, `Feedback.tapIcon`). The
  set is licensed and built locally, never committed; without it the app falls
  back to its own drawings and plain tap sounds ([icons.md](icons.md)).
- **Bottom bar**: a floating white bar with rounded corners. One soft violet
  tile slides to the selected tab (passing under Play when it crosses it) and
  the tab's icon lifts and tilts. Play is a raised round button with a white
  ring. The bar slides away as a whole during a game.
- **Category art** (`components/CategoryArt.kt`): a 48 × 48 sticker per
  built-in category (flat fills, a chunky ink outline, kawaii faces with Sus's
  blush) and a colour set: `fill`, a darker `edge`, a same-hue `ink` for text
  and a pastel `soft`. Custom categories get a smiling star, coloured by id.
  Category chips on Setup and in the pair dialog show the sticker too.
- **Word Vault**: square category tiles (art on a soft halo, the name in the
  category's ink, a count badge, a pressable bottom edge) open into the
  category's own hero. Word pairs are folders: the main word on the front
  pocket with one to three difficulty stars and the category sticker on its
  lip; the clue is on a ruled paper inside, blacked out until the folder is
  tapped. The first folder is a dashed "Add pair".
- **Crew tokens** (`CrewTokens`): the players as small round tokens, the
  imposters red with a mask. The imposter steppers on Home and Setup use them
  instead of counts in pills.

## Motion

Tokens live in `ui/theme/Motion.kt`, reusable modifiers in
`ui/components/MotionModifiers.kt`.

- **Curves.** Entrances and anything answering a tap use `Motion.EaseOut`
  (cubic-bezier 0.23, 1, 0.32, 1): it moves at once and settles softly.
  Movement across the screen uses `Motion.EaseInOut`; bars sliding in from an
  edge use `Motion.EaseDrawer`. Never ease-in: it feels slow to respond.
- **Durations.** UI feedback stays under 300 ms (`PRESS` 110, `SHORT` 180,
  `MEDIUM` 260). Only rare moments run longer: the card flip, the vote verdict
  and the win. Exits are quicker than entrances.
- **Springs.** `Motion.press()` (no bounce) for press feedback,
  `Motion.snappy()` for sliding thumbs and tiles, `Motion.bouncy()` for rare
  pops.
- **Never from nothing.** Pops start at 60–90% scale with a fade, not zero.

| Where | What |
| --- | --- |
| Opening | `ui/intro/IntroAnimation.kt`: outline traced from the SVG path, pop with rings and confetti, SUS → SHOCK → WINK, title letters spring in, orange underline. Tap to skip. As it lifts away it opens `LocalEntranceGate`, so Home's cards cascade in instead of finishing unseen beneath it |
| Sus | `ui/mascot/Sus.kt`: body, eyes and mouth layers. SUS floats, blinks and side-eyes; HAPPY hops; SHOCK jumps then trembles; WINK tilts and sways. A mood change squashes and stretches |
| Screens | Drilling in (Home → Setup) slides a tenth of the width and fades; Back reverses it. Between scenes of a game (deal, clues, vote, final guess, results) a fade-through: the old screen fades out in 110 ms and the next settles in from 94%. Tabs cross-fade. The bottom bar slides away as a whole during a game |
| Buttons | Shrink to 97% on press while the dark bottom edge compresses from 5 to 2dp and the label travels down with it. Enabling or disabling fades |
| Icons | Tapping a button, tab or chip plays its Jiggicon's own motion (baked at 60 fps, about a second) with its sound instead of the plain tap; a selected tab fades from duotone to solid as it plays. Reduce motion keeps the sound only |
| Selection | Segmented controls slide their thumb; the white labels are a second layer clipped to the thumb, so text turns white exactly as the thumb passes. The bottom bar slides one tile between tabs. Chips and ballot rows fade their colours; the ballot's check springs out of its ring |
| Numbers | `RollingNumber`: a stepper's count rolls up when it grows and down when it shrinks. Vote counts tick up with their bars |
| Inputs | Focus fades in a violet border and halo; the placeholder dims so the cursor stays clear |
| Lists | `Modifier.enterStagger(index)`: fade and a 14dp rise, 40 ms apart (capped). `Modifier.popIn()` for hero elements and new player chips. `Modifier.dealIn(index)` for tiles and folders: dealt in from 85% with an 18dp rise and a turn that wobbles out, 35 ms apart. Decorative: they never block a tap |
| Word Vault | Category art bobs and sways, out of step tile to tile. Opening a category flies its art from the tile into the header (shared element) while the grid zooms away and the folders are dealt in; Back reverses it, and the grid is not dealt again. A folder's paper springs up to show the clue as the marker bars fade, and drops back on a second tap |
| Steppers | Imposter tokens pop and fade to red or white as the count changes. A capped "+" shakes and a hint slides in ("5+ players for 2 imposters") instead of sitting disabled |
| Backgrounds | `Modifier.decorBackground(seed)`: three soft blobs and a few confetti shapes drifting near the top of screens without a hero (setup, clues, ballot, vote reveal, final guess) |
| Scrolling | `Modifier.fadingEdges(state)`: content fades at an edge that has more to scroll, instead of a hard cut above a pinned button, and under the status bar on screens that scroll beneath it |
| Cards | Face down, the card bobs, glows softly and a band of light sweeps across its back. Revealing turns it over in 3D (spring, about 300 ms to flat with a slight overshoot), lifting mid-turn. The secret face is only composed once the card is past edge-on, and the tip under it fades in with the face. As the face lands, a ring ripples out and sparks burst in the face's colours; the civilian's word pops in from 80%, the imposter's "Imposter" stamps down from 160% and the red card shakes. Sound and haptics are identical for both roles. **Hiding is instant**, with no animation, for privacy. The next player's name rises in |
| Vote reveal | Staged like a game show: "The votes are in…", the bars grow while the counts tick up, then the verdict pops in (`VERDICT_LANDS_MS`) and Sus reacts. Everything is in the layout from the start, so nothing jumps and TalkBack reads it at once. A wrong vote's "MALI!" waits for the verdict and is skipped if the players have already moved on. Ballots swap without a cross-fade, so a locked-in vote never lingers |
| Timer | The ring sweeps continuously (one linear animation over the time left, read only when drawing); the last ten seconds pulse; the ring shakes once at zero. The card eases to its new height when the ring appears |
| Results | Sus pops in, the cards cascade, the bars grow, then `ConfettiBurst` fires once from both sides (about 2.6 s, draw phase only). All of it waits until a "MALI!" card is closed |
| Dialogs | Grow from 92% with a fade, from the centre (dialogs aren't anchored to a trigger). "MALI!" bounces in and the word shakes its head |

Looping animations must be read only inside `graphicsLayer {}` or a draw
lambda, never in composition. Everything checks `LocalReducedMotion`. With
Reduce motion on, movement stops but cross-fades stay, because they help you
follow what changed: screens and the bottom bar fade, the card and numbers swap
in place, and there is no intro, stagger, pop or confetti.

## Sound

`tools/build_sounds.py` synthesises the effects (sine tones with pitch glides)
into `app/src/main/res/raw/`. `ui/feedback/Feedback.kt` plays them through a
`SoundPool`.

| File | Used for |
| --- | --- |
| `sfx_tap` | Any button without an icon (with the Jiggicons pack, a button with an icon plays the icon's own sound instead) |
| `sfx_select` | Chips, tabs, segments (likewise replaced by the icon's sound for chips and tabs with an icon) |
| `sfx_pop` | A card flips open (identical for every role) |
| `sfx_lock` | A vote or final guess is locked in |
| `sfx_alarm` | Clue timer ends |
| `sfx_start` | Cards are dealt |
| `sfx_win` | Results screen |
| `sfx_wrong` | "MALI!" |
