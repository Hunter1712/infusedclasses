# ADR-0037: Part gain instead of the gate, no taken stacks, Hot Hand

Status: accepted

## Context

The full-swing gate (`FullSwing.isFull`, exact `>= 1.0F`) guarded three consumers — the dealt
stack feed, the crit roll (with its Streak movement) and the Onslaught price — by denying every
partial swing all three. Its original reason (ADR-0006) was flat per-hit rewards making spam
DPS beat timing; ADR-0028 deleted the dead curve but kept the gate. Plain deletion at today's
numbers is not safe either: per-hit rewards (`+1` stacks, Gambler `+15` points of crit chance)
scale with hit rate, so ungated spam would reach the Onslaught minimum and a 95% crit band in
seconds. The victim feed also ran on a fake charge of `1.0F`, so taken stacks ignored power while
dealt stacks demanded it. Streak never decayed: a loaded pocket survived any pause, and the
vanilla charge clamp (`Math.clamp(..., 0, 1)`) made the gate's overcharge case unreachable.

## Decision

1. **Part gain replaces the gate.** The swing charge scales every per-hit reward linearly and
   deletes the gate: a hit at charge `c` earns its trigger amount × `c`, rolls crit and betrayal
   at the rule's unchanged chances (damage is already low at low charge), moves Hot Hand by
   `c`, and prices Onslaught at 2 × `c`. `FullSwing` is deleted; the charge is still captured
   once per swing (`SwingChargeAccess`).
2. **Stacks are fractional.** Bar counts, earns, costs and tiers are real numbers: Momentum caps
   at 60, tiers read at 15.0/30.0/45.0, Offload spends exactly 5.0 and keeps the remainder,
   Onslaught starts at ≥ 10.0 — balance targets unchanged, re-checked later. Decay stays one
   rule for every decaying count: 5s grace, then 1.0 per second, losing all owed time in one
   step. Player-facing counts show one decimal.
3. **No taken stacks.** `ON_HIT_TAKEN` is deleted with its feed path; only dealt hits feed
   Momentum. Being hit earns 0.
4. **Hot Hand replaces Streak.** A non-crit hit (betrayal included) adds 1.0 × charge points;
   crit chance is the rule's base plus 15 points per point, capped at 95%; points stop at the
   cap (no over-bank); a crit resets them to 0; after 5s without a hit they decay with the shared
   rule. All In changes nothing but the crit multiplier; the universal rule stays flat with no
   ramp.
5. **Rules text stays generated.** Every changed line reads from the new numbers (part gain,
   decay, one decimal) so copy cannot claim a condition that no longer exists.

## Consequences

- Reverses ADR-0006 point 2 and ADR-0028 point 4 (the gate) and ADR-0028 point 3's Onslaught
  price and ADR-0027's taken feed; Streak leaves the glossary for Hot Hand, `FullSwing` and
  `Stack gate` retire with it, and ADR-0006's "the stack gate stands" note falls.
- Spam earns slowly, not zero: balance must be re-run before numbers are declared final, and
  every class's expected payout moves a little (per-hit rewards now scale with charge).
- One decay rule now governs Momentum and Hot Hand, so gap tactics (pause to shed Hot Hand)
  affect both bars the same way.
- A blocked hit (`damageTaken <= 0`) still earns, rolls and prices nothing.
