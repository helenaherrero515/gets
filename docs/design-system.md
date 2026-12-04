# Design system

Source: plan Revision 1 (§19.2–19.3) and the screen designs in
[design/](design/README.md)
([canvas](https://claude.ai/artifact/SUT1BQu8aXUanKL898a8RY#page-dcb81aee8d83)).
Tokens live in `ui/theme/`. Dark theme only.

## Colour

| Token | Hex | Use |
| --- | --- | --- |
| `background` | `#0B0A14` | App background |
| `card` | `#191530` | Cards, sheets |
| `surfaceRaised` | `#262046` | Raised surfaces, chips, secondary buttons |
| `track` | `#16122B` | Inset tracks: toggles, sliders, progress, timer ring |
| `border` | `#2E2752` | Card and input borders, dividers |
| `primary` | `#7C4DFF` | Primary buttons, centre Play button |
| `accent` | `#A78BFA` | Highlights, links, selected states |
| `success` | `#34D399` | Civilian win, confirmations |
| `warning` | `#FBBF24` | Timer warning, caution |
| `pink` | `#F472B6` | Avatars, decorative accents |
| `blue` | `#60A5FA` | Avatars, decorative accents |
| `text` | `#F4F1FF` | Primary text |
| `textSecondary` | `#C9C2E8` | Secondary text |
| `textMuted` | `#A49DC4` | Hints, captions, disabled |
| `onAvatar` | `#1B1433` | Initial inside player avatars |
| `mascotBody` | `#8B5CF6` | Sus body (default), first avatar colour |

Extra values used in the mockups:

| Token | Hex | Use |
| --- | --- | --- |
| `navInactive` | `#8C85AD` | Inactive bottom-nav items, placeholders |
| `input` | `#120F22` | Text field fill (border `border`, 2dp) |
| `dashed` | `#4A4170` | Dashed "add" circles, empty radio rings |
| `selected` | `#2A2156` | Selected vote row fill (accent border + 4dp ring at 18% accent) |
| `cardDots` | `#2A2350` | Dot pattern on the secret card (1.6dp dots, 18dp grid) |
| `panel` | `#211A3E` | Illustration panel on the Word Vault card |
| `accentHover` | `#C4B5FD` | Pressed/hover accent |

## Typography

Nunito, bundled as .ttf in `app/src/main/res/font/` (never downloaded).
Weights 700 (Bold), 800 (ExtraBold) and 900 (Black). Headings use 900. Body
and labels use 700–800.

## Shape and size

| Element | Spec |
| --- | --- |
| Pill buttons | Fully rounded, 60–62dp tall |
| Primary button | `primary` fill with a darker inner bottom edge: inset 0 −4 to −5dp black at 22% (pressable look). It compresses on press. Hero buttons also get a soft `primary` glow below |
| Secondary button | `surfaceRaised` fill, same pill shape, no edge |
| Chips | 44dp tall, radius 22, 2dp border; selected = `primary` fill and border |
| Segmented control | `track` container, padding 4; selected segment `text` fill with `onAvatar` label |
| Secret card | 300 × 380dp, radius 36, 3dp `border` stroke, `cardDots` pattern, deep drop shadow |
| Cards | Corner radius 24–36dp (24 for list cards, 36 for the Secret Card and hero cards) |
| Touch targets | At least 44dp |

## Player avatars

Filled circle with the player's initial in `onAvatar` (`#1B1433`), Nunito 900,
with a darker inner bottom edge (inset 0 −4dp black at 20%). Sizes: 46 (home
rail), 44 (vote rows), 32 (chips).
Colours cycle by player position: violet `#8B5CF6` → green `#34D399` →
amber `#FBBF24` → pink `#F472B6` → blue `#60A5FA` → repeat.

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
| Results | `HAPPY` | `success` green when civilians win, default otherwise |

The Secret Card shows the mascot the same way for both roles (`SUS`, 72dp),
even though the mockups differ. See
[design/README.md](design/README.md#where-the-mockups-differ-from-the-rules).

## Screens

Home · Game Setup · Pass the Phone · Secret Card (one composable for both
roles) · Discussion (timer) · Private Vote · Final Guess · Results ·
Scoreboard/History · Word Vault (custom words) · Settings.
