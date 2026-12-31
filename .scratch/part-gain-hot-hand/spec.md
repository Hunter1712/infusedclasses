# Spec: Part gain, no taken stacks, Hot Hand

Status: done (shipped as ADR-0037/0038)

Problem Statement
The full-swing gate (charge >= 1.0) denies every partial swing all per-hit rewards: dealt stacks,
crit and betrayal rolls with Streak movement, and the Onslaught price. Its reason (ADR-0006, kept
by ADR-0028) was that flat per-hit rewards scale with hit rate, so spam would out-earn timing.
Plain deletion at today's numbers is not safe either: +1 stacks and +15 points of crit chance per
hit would reach the Onslaught minimum and a 95% crit band in seconds of spam. The victim feed
runs on a fake charge of 1.0F, so taken stacks ignore power while dealt stacks demand it. Streak
never decays, so a loaded pocket survives any pause. Vanilla clamps charge to [0, 1], so the
gate's overcharge case cannot happen in game.

Solution
Charge scales every per-hit reward linearly (ADR-0037). A hit at charge c feeds its trigger
amount x c, rolls crit and betrayal at the rule's unchanged chances (damage is already low at
low charge), moves Hot Hand by c, and prices Onslaught at 2 x c. Stacks are fractional end to
end: Momentum caps at 60, tiers read at 15.0/30.0/45.0, Offload spends exactly 5.0 and keeps
the remainder, Onslaught starts at >= 10.0, and a blocked hit (0 damage taken) earns, rolls,
and prices nothing. Being hit earns 0 stacks: ON_HIT_TAKEN and its feed path are deleted.
Streak becomes Hot Hand: a non-crit hit (betrayal included) adds 1.0 x charge points, crit
chance is base + 15 points per point capped at 95%, points stop at the cap (5.3, no
over-bank), a crit resets to 0, and after 5s without a hit points decay 1.0 per second under
the one decay rule shared with Momentum (grace 5s, then 1.0/s, all owed time lost in one step).
All In changes nothing but the crit multiplier; the universal rule stays flat with no ramp.
Counts show one decimal in the HUD. Balance numbers stay as they are for now; the balance sheet
is re-run later (user decision).

User Stories
1. As a Juggernaut landing a 65% charge hit, I want 0.65 stack, so that partial hits count
   without spam out-earning timed swings.
2. As a Juggernaut spamming weak hits, I want stacks to come slower than timed hits, so that
   rhythm still wins.
3. As a Juggernaut, I want tiers at 15.0/30.0/45.0 and exact spends (Offload keeps the
   remainder), so that part stacks are real currency, not hidden rounding.
4. As a Juggernaut in Onslaught, I want each hit priced at 2 x charge, so that weak hits cost
   less and full hits cost full price.
5. As a player blocked by a raised shield (0 damage taken), I want the hit to earn, roll, and
   price nothing, so that eating a hit never pays.
6. As a classless player, I want the flat 10% crit at x1.25 on any landed hit, so that the
   universal baseline needs no ramp state.
7. As a Gambler landing a weak non-crit hit, I want Hot Hand to grow by charge x 1.0 point,
   so that weak hits build crit chance slowly.
8. As a Gambler landing a crit, I want Hot Hand points reset to 0, so that the next crit needs
   a rebuild.
9. As a Gambler pausing 5s+ between hits, I want points to decay 1.0/s, so that max crit
   cannot be banked across fights.
10. As a Gambler, I want points to stop at the cap, so that decay lowers crit at once instead
    of burning hidden over-bank first.
11. As a Gambler in All In, I want Hot Hand rules unchanged, so that the ultimate bends only
    crit damage.
12. As any player, I want Momentum counts with one decimal on the HUD, so that part stacks
    are visible.
13. As a player reading the picker card, I want rules text generated from the new numbers
    (part gain, decay, one decimal), so that copy cannot claim a full-charge condition that
    no longer exists.

Implementation Decisions
- Delete the Full swing gate module and its five call sites (dealt feed, crit roll, Onslaught
  price, roll draw). The swing-charge capture stays: supports, mace smashes, and spear thrusts
  all read the one captured charge.
- Stack counts become fractional through the passive, its storage, the runtime reads, abilities
  (Offload spend, Onslaught start and price), the snapshot wire shape, and the HUD text.
  Equality for tiers and thresholds uses >= at the floor value (15.0); no epsilon widening.
- One decay rule for Momentum and Hot Hand: grace 5s, then lose 1.0 per second, catching up
  all owed seconds in one step (today's whole-second step generalized to fractional counts).
- Hot Hand replaces Streak in the crit rule, the runtime state, the snapshot, the HUD row,
  and the card lines. Movement carries the charge-scaled amount; reset and cap are pure
  decisions beside the crit rule.
- Taken stacks deleted: the trigger enum value, the victim feed path in the plan and hook,
  and the passive's taken earn. Momentum reads dealt hits only.
- Rules text stays generated from the same constants (part gain wording, decay rate, cap).
  Numbers unchanged this round; balance re-run is later.

Testing Decisions
- Keep the existing decision seams (passive feed, crit roll, melee plan, runtime state): they
  are the highest test points and need no new seam. Tests assert external behavior: earned
  amounts at boundary charges, tier reads at 14.9 vs 15.0, exact-remainder spends, Onslaught
  price at partial charge, crit/betrayal chances unchanged at low charge, Hot Hand grow/reset/
  cap/decay, blocked-hit emptiness, and one-decimal HUD text.
- Prior art: MeleePlanTest (planHitGatesTheBumpOnFullCharge becomes part-gain asserts),
  CritRollTest (boundary rolls), ConditionalPassiveStacksTest (feed/decay), MomentumTest,
  OnslaughtAbilityTest/OffloadAbilityTest (prices), StatusHudTest/PlayerStatusTest (wire/HUD),
  ProtocolTest (round trip). FullSwingTest is deleted with the module.
- Not unit-testable here (house convention, manual dev pass): the mixer capture sites for
  spear/mace routes and the in-game spear-thrust and shield-eaten contracts in AGENTS.md.

Out of Scope
- Balance retuning and expected-payout re-check (later round, per user decision).
- Taken-side earning of any kind.
- New classes, weapons handling, or charge-capture changes beyond deleting the gate.
- Code implementation in grill sessions; this spec is the build input.

Further Notes
- ADR-0037 records the decision; it revises ADR-0006 point 2, ADR-0027's taken feed, and
  ADR-0028 points 3-4. GLOSSARY Part gain and Hot Hand entries are the vocabulary.
- Vanilla clamps charge to [0, 1] (javap-verified), so no overcharge rule is needed.
- The live risk is balance drift: per-hit rewards now scale with charge, so class expected
  payouts move a little until the sheet is re-run.
