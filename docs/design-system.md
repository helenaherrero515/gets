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
| Chips | 44dp tall, radius 22, 2dp border; selected = `primary` fill and border |
| Segmented control | `track` container, padding 4; selected segment `primary` fill with a white label |
| Secret card | 300 × 380dp, radius 36, 3dp `border` stroke, `cardDots` pattern, deep drop shadow |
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

The Secret Card shows the mascot the same way for both roles (`SUS`, 72dp),
even though the mockups differ. See
[design/README.md](design/README.md#where-the-mockups-differ-from-the-rules).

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
- **Bottom bar**: a floating white bar with rounded corners. The selected tab
  gets a soft violet tile and its icon lifts and tilts. Play is a raised round
  button with a white ring. The bar slides away as a whole during a game.

## Motion

| Where | What |
| --- | --- |
| Opening | `ui/intro/IntroAnimation.kt`: outline traced from the SVG path, pop with rings and confetti, SUS → SHOCK → WINK, title letters spring in, orange underline. Tap to skip |
| Sus | `ui/mascot/Sus.kt`: body, eyes and mouth layers. SUS floats, blinks and side-eyes; HAPPY hops; SHOCK jumps then trembles; WINK tilts and sways. A mood change squashes and stretches |
| Screens | Slide + fade forward, reversed on Back; tabs cross-fade |
| Controls | Buttons scale on press and their bottom edge compresses; chips and segments animate colour |
| Lists | `Modifier.enterStagger(index)`: fade and rise |
| Votes | Bars grow in, staggered |
| Cards | Reveal pops in. **Hiding is instant**, with no fade, for privacy |

Looping animations must be read only inside `graphicsLayer {}` or a draw
lambda, never in composition. Everything checks `LocalReducedMotion`.

## Sound

`tools/build_sounds.py` synthesises the effects (sine tones with pitch glides)
into `app/src/main/res/raw/`. `ui/feedback/Feedback.kt` plays them through a
`SoundPool`.

| File | Used for |
| --- | --- |
| `sfx_tap` | Any button |
| `sfx_select` | Chips, tabs, segments |
| `sfx_pop` | A card flips open (identical for every role) |
| `sfx_lock` | A vote or final guess is locked in |
| `sfx_alarm` | Clue timer ends |
| `sfx_start` | Cards are dealt |
| `sfx_win` | Results screen |
| `sfx_wrong` | "MALI!" |
