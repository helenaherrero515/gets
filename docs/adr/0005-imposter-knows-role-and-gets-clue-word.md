# 5. The imposter knows their role and gets a clue word

Status: Accepted (2026-12-05). Supersedes the "role knowledge" decision
originally in `game-rules.md`. The identical card colours and mascot are
superseded by [ADR 0006](0006-imposter-card-is-red.md).

## Context

The original plan followed Undercover rules: imposters got a related decoy
word and didn't know they were imposters. Revision 1 of the plan
(`implementation-plan.md` §19) switches to the "Imposter" style of play.

## Decision

- Imposters are told they are the imposter and receive a **clue word** that
  hints at the main word without giving it away (Apple → Orchard).
- `WordPair.imposterWord` is renamed `clueWord` everywhere (domain, Room
  column, JSON asset, generator script).
- All imposters get the same clue word and aren't told who the others are.
- Both roles use one `SecretCard` composable. Only its text differs; size,
  colours, mascot, animation and haptics are identical.

## Consequences

- The card text now reveals the role, so secrecy depends entirely on the
  screen being hidden from others: hand-off screens, hide-on-background,
  `FLAG_SECURE`, and clearing reveal state before the next player.
- The bundled word list must be rewritten: every second word becomes a clue
  word, not a look-alike. The 326 decoy-style pairs need review, and IDs stay
  stable.
- The final guess becomes more central: imposters actively try to deduce the
  main word from the clues.
- Requires a Room schema change (column rename) and a word-asset version
  bump. Before v1.0 ships, editing the v1 schema in place is fine.
