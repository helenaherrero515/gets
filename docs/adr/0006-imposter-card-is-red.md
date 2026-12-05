# 6. The imposter's card is red

Status: Accepted (2026-12-05). Supersedes the "identical colours and mascot"
part of [ADR 0005](0005-imposter-knows-role-and-gets-clue-word.md).

## Context

ADR 0005 kept both roles' secret cards identical apart from their text, so a
bystander couldn't tell the roles apart from across the room. We now want the
opposite: the imposter's card should turn red, so finding out you're the
imposter feels like a moment.

## Decision

- Both roles keep one card frame: the same size (300 × 380), shape, flip and
  timing, and the **same sound and haptic**. Sound and vibration reach people
  who can't see the screen, so they never depend on the role.
- The faces differ. Civilians get a white face, a happy Sus and their word.
  The imposter gets a red face (`ImposterRed` → `ImposterRedDeep`), a
  side-eyeing Sus, "Imposter" stamped across it and the clue on a white tag.
  As the face lands, sparks burst in the face's colours and the red card
  gives a short shake.
- Hiding stays instant: the red disappears with the word.

## Consequences

- Anyone who can see the screen at an angle can tell red from white more
  easily than they could read the text. Secrecy still rests on the holder
  shielding the phone, so the "Only <name> looks." note stays on the hand-off.
- `SecretCardTest` still checks that both cards have identical bounds; it no
  longer claims they look the same.
- If groups find the colour gives players away, add a setting that turns it
  off rather than reverting this record.
