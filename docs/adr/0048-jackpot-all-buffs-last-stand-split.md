# ADR-0048: Jackpot 1% all-buffs, Last Stand split, Scutum x0.85

Status: accepted

## Context

The owner asked for three things in one round: Jackpot must include all
buffs, Last Stand must divide into two separate passives, and the classes
must be rebalanced (followed by: Jackpot at 1%, the rest of the chances
balanced). The picker-card copy round already in the tree (uncommitted)
is the base this round builds on.

## Decision

1. **Jackpot is every buff.** The 1% band carries x1.3 damage (High
   Roller), +3 armor (Bodyguard), +30% speed (Cash Out), +50% knockback
   resistance (Iron Chips) and x2 Hot Hand gain (Double Down) for the
   wheel's 10s window. The five regular win bands go 18% → 19% each and
   Zero 5% → 4%, keeping whole percents that fill 100.
2. **Last Stand splits.** `LastStand` keeps the lethal save (ready stamp,
   settle re-save, gold announcement). The kill buff moves to its own
   module, `Morale` (rows, window family, dealt mult, card copy), with its
   own card line and its own HUD row instead of riding Last Stand's row
   after a dot. Storage stays in `AbilityState`; the runtime verbs keep
   their names (`stampMorale`, `consumeLastStand`). No behavior change.
3. **Rebalance.** Morale is priced in the budget model for the first time
   (flat +10% DPS on both stance rows, the kill-chain upper bound). The
   wheel change alone nets out; with Morale priced only Scutum iron fails
   (1.14), fixed by one notch at the owner's pick: Scutum dealt x0.90 →
   x0.85. Model v5 tables in `.scratch/balance-pass/spec.md`; all ten
   judged rows pass ±10%.

## Consequences

- `LastStand.MORALE_*`, `moraleRows()` and `LastStand.windowFamily()` are
  gone; their replacements live on `Morale` (`WINDOW_MS`, `DEAL_MULT`,
  `rows()`, `windowFamily()`).
- The HUD gains a row: a live Morale no longer needs the Last Stand row to
  be counting to draw.
- Jackpot's card line spells all five buffs from the band constants, so it
  cannot drift from the wheel.
