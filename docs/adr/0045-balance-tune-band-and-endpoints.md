# ADR-0045: Balance tune — ±20% band, rank endpoints, dice and Momentum slopes

Status: superseded by ADR-0047

## Context

The v3 budget model (`.scratch/balance-pass/model.py`, ADR-0041–0044 rules)
judged five rows at Tiro and Centurion, bare and in full iron, against a
±10% band. Two rows failed bare (Scutum Tiro low, Gambler high) and six
failed iron. The iron Tiro and Centurion set means differ by 28%, wider
than a fixed row (classless) can span inside ±10% of both — so the band,
not only the constants, had to move. The owner widened the band to ±20%
and ordered a tune to all four judged sets passing.

## Decision

1. **Band ±20%, four sets judged.** Candidate rows (classless, Juggernaut,
   Gladius, Scutum, Gambler) must sit within ±20% of their set mean at
   Tiro and Centurion, bare and both-wear-iron. Middle ranks stay context.
2. **Rank endpoints move; curve and downsides stand.** Gladius dealt
   x1.05→x1.22 (was →x1.30), attack speed +0.1→+0.45 (was →+0.5); Scutum
   armor +1→+3 (was →+5), taken x1.05→x0.90 (was x1.10→x0.85). Every step
   stays an exact linear quarter (CODING_STANDARDS scaling rule);
   toughness +0→+2, Gladius taken x1.30 and Scutum dealt x0.85 are
   unchanged. Supersedes ADR-0043 point 2's endpoint numbers only.
3. **Dice and Momentum slopes move.** Crooked Dice crit mult x1.5→x1.4,
   band cap 60%→55%, Hot Hand step +10pp→+8pp (cap at 5 points); crit
   base 15%, betrayal 5% ×0.5 unchanged. Momentum deal slope
   +0.005→+0.0055 per point (x1.33 at cap, x1.165 at 30); armor slope,
   Bulwark rows and Charge unchanged. Supersedes ADR-0042 point 2's deal
   slope and ADR-0037/0044's dice numbers where they differ.

## Consequences

- `BalanceBudgetTest` and the stance/dice/copy pins carry the new rows;
  `ConditionalPassive.amount` snaps near-integers so 55% copy reads whole.
- All 20 judged rows pass at ±20% (worst 16%); the tuned table lives in
  `.scratch/balance-pass/spec.md` (model v3, tuning round).
- Rank growth is smaller but still real: Gladius deal climb +17 points,
  Scutum armor climb +2, taken discount now spans x1.05→x0.90.
