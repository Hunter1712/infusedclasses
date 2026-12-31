# ADR-0047: Legionary Last Stand — lethal save and Morale, rank deleted

Status: accepted

## Context

ADR-0043/0045 left the Legionary with five ranks (Tiro..Centurion) scaling
stance numbers. The owner asked for a lethal-hit save ("at lethal hit leave
me at half a heart") plus a kill reward, and to remove the rank climb.

Grilling (2026-12-31) settled: any damage source except void/`/kill` saves,
both stances, before a held totem; a melee killing blow on a player or hostile
monster raises a short small-all buff ("Morale"); the save re-arms on a
60-second timer (not on kills); ranks are fully deleted including the persisted
total; stance numbers freeze at mid values pending the balance script.

## Decision

1. **Rank deleted whole.** `LegionaryRank`/`LegionaryRankSession`, the
   persisted `LegionaryRankPoints` save field, earning/decay, the wire field
   and the HUD rank chip are gone. Saved totals are abandoned unread; no
   migration. Stances carry fixed constants (Gladius dealt x1.15 / swing +0.2 /
   taken x1.30; Scutum armor +2 / toughness +1 / taken x0.95 / dealt x0.90 /
   speed -0.015), retuned by `.scratch/balance-pass/model.py` v4 (below).
2. **Last Stand save.** At the head of vanilla `checkTotemDeathProtection`
   (called only when the hit left the holder dead-or-dying, after damage,
   knockback and hurt feedback), the adapter sets health to 1 when
   `LastStand.saves` says ready — or when the hit is the mod's own settle bonus
   churned in the same chain as a just-fired save, which re-saves without
   consuming. Excluded: `FELL_OUT_OF_WORLD` (void) and `GENERIC_KILL`
   (`/kill`). Fires before a totem. Announce `Last Stand!` gold + cast sound.
   Re-arms after 60s; transient, so death/respawn/relog/class-change re-arm.
3. **Settle-bonus swallow.** A settle bonus hurt that would kill a just-saved
   holder (same chain, health at half a heart) is swallowed at the head of
   `hurtServer`: the bonus belongs to the hit the save already answered. The
   attacker keeps the plan's crit/momentum, which already ran before the settle.
   A later independent hit still kills normally once the grace passes.
4. **Morale.** A melee killing blow on a player or hostile monster (the old
   rank-paying victim shapes) stamps 5s of x1.10 dealt (read by the melee
   plan), +1 armor, +0.01 move, +0.1 swing — written through its own
   `WindowFamily` marked by Rotate. Refresh on kill, never stacks. HUD: the
   Last Stand row shows re-arm seconds; Morale rides worded (`· Morale 4s`).

## Consequences

- ADR-0039, ADR-0040 and ADR-0043 are superseded whole; ADR-0045 points 1-2
  (rank endpoints/band) fall with them, its dice/Momentum points stand.
- The vanilla contracts in AGENTS.md still hold (shield-hit earns nothing;
  settle bonus lands) — Last Stand only intercepts at death protection, after
  the hit hurt, so blocked hits and discounts are untouched.
- Balance retune (model v4, same round): the model went rank-free (one
  Gladius row, one Scutum row; Last Stand/Morale unpriced — the dummy never
  dies) and the judged band returned to ±10% of the set mean, bare and iron
  (ADR-0045 widened it only for the rank span, now gone). Two one-notch
  moves center every row (worst deviation 7.5%): Scutum dealt x0.85 → x0.90
  and Crooked Dice crit mult x1.4 → x1.3 (superseding ADR-0045 point 3's crit
  mult only). All other constants stand; `BalanceBudgetTest` pins the two
  moved rows and the spec records the table.
