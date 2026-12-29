# ADR-0038: Earnings follow damage dealt

Status: accepted

## Context

ADR-0037 replaced the full-swing gate with charge-scaled per-hit rewards: a hit earned
its trigger amount × swing charge. Charge refills at vanilla attack speed, so empty
hands (4.0 speed) earn roughly three times faster per second than a sword (1.6) —
punch to full Momentum or a locked crit band, then swap weapons. No held-item check
exists anywhere, and Burden's attack-speed cost exists to be paid; fists bypass it
entirely. Fixing hit-rate earnings with a weapon list would mean classifying every
weapon. Damage dealt needs no list: vanilla already prices it.

## Decision

1. **Gain, price and banking follow damage dealt.** A landed hit earns damage/10
   Momentum stacks, pays damage/5 inside Onslaught, and banks damage/10 Hot Hand
   points on a non-crit hit. Damage is health truly lost: the landed estimate after
   armor, Resistance and protection, times the plan's combined multiplier so bonus
   damage (Burden, crit) counts; absorption-soaked damage counts. No charge
   multiplier, no per-hit minimum, no per-hit cap — one rule for fists, swords,
   spears and maces alike.
2. **Killing blows earn by pool lost.** The pool (health + absorption) is saved per
   victim at `ALLOW_DAMAGE` and spent at `AFTER_DEATH` as the lethal basis; no saved
   pool means zero gain, price and banking. The synthetic lethal amount is deleted.
   A totem save counts as a normal hit.
3. **Rates are tunable placeholders.** 1 per 10 damage for Momentum and Hot Hand,
   1 per 5 for the Onslaught price; cap 60, tiers 15/30/45, grace and bleed
   unchanged. Numbers get fixed in playtesting, not here.

Crit and betrayal chances, dice outcomes and stance effects are unchanged (ADR-0037
stands there); a shield-blocked hit still earns, rolls and prices nothing.

## Consequences

- Supersedes ADR-0037 points 1 and 4 (charge-scaled feed, price and Hot Hand
  movement); the swing-charge capture (`SwingChargeAccess`) is deleted with them.
  Fractional stacks, no taken stacks, Hot Hand itself and generated copy stand.
- Hands now fill slower per second than a sword for both Momentum and Hot Hand, and
  punch-then-swap gains nothing: earning is fixed at hit time by damage dealt.
- The landed estimate overstates true health lost against absorption — accepted by
  decision: absorption damage counts, on kills (pool) exactly as on normal hits.
- Sword pacing slows versus ADR-0037 numbers by design; the 1-per-10 rate is a
  placeholder for playtesting, per-hit rewards now scale with weapon damage.
