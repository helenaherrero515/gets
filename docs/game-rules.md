# Game rules (v1.0)

This is the rulebook `domain/` implements. Where the
[implementation plan](implementation-plan.md) left a choice open, the decision
is recorded here and marked **Decision**. Change the code and this file
together.

## Setup

| Setting | Default | Allowed |
| --- | --- | --- |
| Players | 5 | 3–20, names non-blank and unique (case-insensitive, trimmed) |
| Imposters | 1 | 1 … `(players − 1) / 2`, minimum 1 |
| Category | Random | any built-in or custom category, or Random |
| Difficulty | Normal | Easy, Normal, Hard |
| Include custom words | On | On / Off |
| Clue timer | Off | Off, 30, 45, 60, 90 s |
| Score tracking | On | On / Off |
| Final imposter guess | On | On / Off |

**Decision — imposter cap.** Imposters must be strictly fewer than civilians
at the start, otherwise imposters would win immediately. With `n` players the
maximum is `(n − 1) / 2` (integer division): 3–4 players → 1, 5–6 → 2,
… 19–20 → 9.

## Word selection

1. Candidates = pairs in the chosen category (all categories if Random),
   filtered by difficulty, excluding custom pairs if custom words are off.
2. If no candidate matches the difficulty, fall back to all difficulties in
   that category. If still none, setup is invalid.
3. Exclude pairs used in the last 10 games when at least one other candidate
   remains.
4. Pick uniformly at random.

## Role and word assignment

1. Shuffle players with the session's `Random`.
2. The first `imposterCount` shuffled players are imposters; the rest are
   civilians.
3. Civilians receive `mainWord`; imposters receive `clueWord`.
4. Every player gets exactly one assignment.
5. All imposters get the same clue word and are not told who the other
   imposters are.

**Role knowledge (Revision 1, [ADR 0005](adr/0005-imposter-knows-role-and-gets-clue-word.md)).**
Imposters are told they are the imposter. They get a clue word that hints at
the main word without giving it away (Apple → Orchard, Adobo → Vinegar,
Jeepney → Route), never a second "decoy" word.

## Secret cards

Both roles use the same `SecretCard` frame: same size, flip, sound and
haptics. The civilian face is white; the imposter face is red
([ADR 0006](adr/0006-imposter-card-is-red.md)).

| Role | Card text |
| --- | --- |
| Civilian | "YOUR WORD" · *main word* · "Clue it. Don't say it." |
| Imposter | "YOU ARE THE" · "Imposter" · "YOUR CLUE" · *clue word* · "Blend in. Guess the word." |

## Card distribution

Players view cards in the original setup order (not shuffled order, which
would leak information). Each card: hidden → reveal → hide → next player.

## Discussion

Clue order is a rotation of the active players; round `r` starts with the
`(r − 1)`th active player so the same person does not always go first. The
timer is advisory; the host moves to voting whenever ready.

## Voting

- **Decision — who votes.** Only active (non-eliminated) players vote.
- Voters go in the same order as the clue order for the round.
- A voter may choose any active player except themself.
- Each voter votes exactly once per round; votes are hidden until all are in.
- The player with strictly the most votes is eliminated.
- **Tie:** nobody is eliminated; the game returns to discussion and a new
  voting round starts. There is no automatic tie-break in v1.0.

## Final imposter guess

On by default. When an imposter is voted out they get one guess at the main
word before the game continues.

- Comparison ignores case and leading/trailing whitespace.
- Correct guess: the imposter team wins immediately and the guesser earns the
  +2 bonus.
- Wrong guess: play continues and the win check below applies.

## Win conditions

Checked after every elimination (and after a wrong final guess):

1. All imposters eliminated → **civilians win**.
2. Active imposters ≥ active civilians → **imposters win**.
3. Otherwise → next discussion round.

## Scoring

| Achievement | Points | Who |
| --- | --- | --- |
| Voted for an imposter who was eliminated that round | +2 | each civilian voter who did so, once per elimination |
| Civilian team wins | +3 | every civilian, eliminated or not |
| Imposter team wins | +5 | every imposter, eliminated or not |
| Correct final guess | +2 | the guessing imposter (on top of the team win) |

Points are recorded only when score tracking is on. Game history is always
recorded.
