# Spec: Gain by damage dealt (Momentum, Onslaught price, Hot Hand)

Status: implemented — in-game checks owed (AGENTS.md melee done-gate open)

Architecture flag: `MeleePlan.java` crossed the ~150-line trigger in this round
(161 → 173 before review fixes); re-flag for `/improve-codebase-architecture`
when it next changes.

Problem Statement
Empty hands (and any fast weapon) stack Momentum much faster than a sword. Today Momentum earns
1.0 x swing charge per dealt hit (`Momentum.java:26`, scaled in `PassiveStacks.java:48`), and
charge refills at vanilla attack speed — fists refill roughly 3x faster than a sword, so a
Juggernaut reaches the 15/30/45 tiers in seconds by punching, then swaps to a sword to spend.
No held-item check exists anywhere (`MeleeHook.java:74` sees only a direct player melee hit;
`MeleePlan.java:81` receives no item), so hands simply ride the fast charge refill. This is a bug
to fix, not a fist build: Burden's -0.4 attack speed was meant to make Juggernaut swing slow for
x1.15 damage, and fists bypass that cost entirely. Punch-then-swap is cheating and must gain
nothing. The same charge-scaling shape exists in the Gambler: Hot Hand points grow by charge per
hit (`MeleePlan.java:134`), so a fist Gambler locks the high crit band about 3x faster per second
than a sword Gambler. Crit/betrayal rolls (every landed hit, charge not counted,
`MeleePlan.java:102`) and Legionary Impetus (spent on any landed hit) share the hit-rate shape
but are not earnings that accumulate over time, and stay unchanged.

Solution
Earnings follow damage dealt, for all weapons under one rule — no fast-weapon list, no
held-item classification. Momentum gain for a landed hit = total damage dealt by that hit / 10
(4 damage gives 0.4 stacks). "Damage" is health truly lost: damage after armor/resistance/
protection, bonus damage counted (Burden x1.15, crit x1.25), absorption-soaked damage counted
(the existing landed estimate is pre-absorption, and that stays). Swing charge no longer
multiplies Momentum gain — vanilla damage already falls at low charge, so part hits earn less
through their damage. There is no per-hit minimum and no per-hit cap: a fist tickling strong
armor earns almost nothing, a mace fall smash earns big. Onslaught price follows the same
damage at twice the gain rate (1 stack per 5 damage; a 4-damage hit pays 0.8 while the window
is live). The Gambler's Hot Hand follows the same damage at the gain rate: a non-crit landed
hit banks damage/10 points (4 damage = 0.4 points), crit still resets Hot Hand to 0, the cap
and crit band are unchanged, and a betrayal banks by the damage it actually dealt. A killing
blow earns by the pool lost (health + absorption pre-hit), not by the full hit — for Momentum
gain, Onslaught price, and Hot Hand banking alike. Cap 60 and tiers 15/30/45 stay. Crit and
betrayal chances, dice rolls, and Legionary stance effects do not change; a fully
shield-blocked hit still earns, rolls, and prices nothing (ADR-0037 part gain otherwise stays
for crit-reset timing only insofar as Hot Hand now moves by damage). The exact rate (1 per 10)
is a tunable placeholder for both currencies — the mechanics are the goal, numbers can be
fixed in playtesting.

User Stories
1. As a Juggernaut punching with empty hands, I want each hit to earn about 0.1 stacks (1 damage
   x Burden), so that hands fill Momentum slower per second than a sword instead of faster.
2. As a Juggernaut landing a full iron sword hit (about 6.9 health lost with Burden on an
   unarmored mob), I want about 0.69 stacks, so that sword pacing is slower than today but the
   weapon choice matters by damage.
3. As a Juggernaut landing a weak part-charge hit, I want gain by its low damage, so that spam
   earns slowly without a charge multiplier double-counting.
4. As a Juggernaut in Onslaught landing a 4-damage hit, I want to pay 0.8 stacks, so that fast
   weak hits price proportionally to what they deal.
5. As a Juggernaut landing a huge mace smash, I want big gain from big damage, so that one
   heavy hit pays like heavy damage.
6. As a Juggernaut killing a mob with 1 health left, I want gain by that 1 health, so that
   finishing blows on weak mobs cannot farm full-hit gain.
7. As a Juggernaut hitting a shield-blocked target, I want zero gain and zero Onslaught price,
   so that eaten hits never pay (unchanged ADR-0037 rule).
8. As a Juggernaut stack-then-swapping after punching a dummy to high Momentum, I want no
   advantage, so that earning is fixed at hit time by damage dealt.
9. As a Gambler landing non-crit hits with fists, I want Hot Hand to grow by damage (about 0.1
   points per fist hit) instead of by charge, so that fists no longer lock the crit band about
   3x faster than a sword; a crit still resets Hot Hand to 0.
10. As a Gambler killing a mob with a non-crit hit, I want Hot Hand banked by pool lost, so
    that finishing blows bank no more than the damage they dealt.

Implementation Decisions
- One damage rule for every weapon, including spear thrusts and mace smashes (their damage
  routes already feed the same plan via `stabAttack` charge capture). No weapon taxonomy is
  added; hands need no special case.
- Damage basis: the landed estimate `HitMitigation.landedOn` (after armor, Resistance,
  protection; before absorption) times the plan's combined multiplier, so bonus damage counts
  and absorption-soaked damage counts. The plan decides before the bonus hurt lands
  (`MeleeHook.java:116` before `DamageSettle` at :128), so the basis is computed from the
  estimate, not measured after the fact. No new health-before/after tracking for normal hits.
- Plumbing: today the pure plan receives pre-armor `damageTaken` and only sign-checks it
  (`MeleePlan.java:83`). The adapter (MeleeHook) computes the damage basis and passes it in;
  the decision stays pure and the adapter applies it (ADR-0001 seam). Momentum feeding leaves
  the generic charge-scaled trigger feed (`PassiveStacks` amount x charge) and Hot Hand
  movement leaves its charge scaling (`MeleePlan.java:134`): gain, Onslaught price, and Hot
  Hand banking are computed from damage in the plan and applied as exact movements (stacks like
  Offload/Onslaught spends today; Hot Hand points via the existing bump by the computed amount).
  The crit roll itself (`CritRoll.roll`) is untouched — Hot Hand read for the roll is the value
  before this hit, as today.
- Killing blow (resolved by grilling): gain is by damage lost, capped at the mob's pool. A hit
  dealing 20 damage to a mob with 11 pool (health + absorption) gains from 11 — the mob cannot
  lose more than it had. `AFTER_DEATH` carries no amount and health is already clamped to 0
  there, so the pool is saved at Fabric's `ALLOW_DAMAGE` event (registered beside
  `AFTER_DAMAGE` in `ServerEvents.java`; fires pre-hit for every route — sword, sweep secondaries,
  spear/mace stab loops — no new mixin): store per victim `getHealth() + getAbsorptionAmount()`,
  ignoring the nested settle bonus hurt while `DamageSettle.isResolving()`. The snapshot is
  consumed and cleared on both exits: `AFTER_DAMAGE` (normal hit, shield-blocked 0, totem save —
  totem counts as a normal hit) and `AFTER_DEATH` (basis = saved pool, for gain, Onslaught
  price, and Hot Hand banking; a crit kill still resets Hot Hand). No snapshot at a kill
  means basis 0 — no gain, no price, no banking — the synthetic `LETHAL_DAMAGE = 1.0`
  (`MeleeHook.java:19,63-71`) is deleted, never fallen back to. Absorption counts in the pool,
  matching the normal-hit rule.
- Constants (tunable, mechanics first): Momentum gain 1 stack per 10 damage; Onslaught price
  1 stack per 5 damage (2x the gain rate); Hot Hand 1 point per 10 damage. Cap 60, tiers
  15/30/45, grace 5s then 1.0/s bleed, Offload exact 5.0 spend, Hot Hand cap and 95% band —
  all unchanged.
- Docs in the same round: update GLOSSARY Momentum/Hot Hand/part-gain wording (gain no longer
  "up to +1 per hit at full charge" for Momentum, Hot Hand no longer moves by charge), a new
  ADR recording gain/price/Hot Hand by damage superseding those parts of ADR-0037, its README
  index line, and a CHANGELOG entry. Run `tools/doc-flags.sh`.

Testing Decisions
- Keep the decision seams (melee plan, passive stacks, momentum tests). Tests assert: 4 damage
  gives 0.4 gain and 0.8 Onslaught price; fist-rate hits earn ~0.1 each; part-charge hits earn
  by damage with no charge multiplier; huge hit earns uncapped; near-zero damage earns
  near-zero (no minimum); blocked hit earns and prices nothing; killing blow at 1 health left
  earns by 1 (pool basis incl. absorption); crit bonus damage counts toward the basis;
  absorption-soaked damage counts; Gambler non-crit 4-damage hit banks 0.4 Hot Hand points,
  fist builds slower per second than sword, crit still resets, cap unchanged, non-crit kill
  banks by pool.
- Prior art to update: `MeleePlanTest` charge-scaled feed/price asserts
  (`resolveBumpsByCharge`, `aWeakLandedHitRollsAndFeedsByCharge`, Onslaught price family,
  blocked-hit family at damageTaken values, Hot Hand bump asserts),
  `ConditionalPassiveStacksTest` (Momentum feed), `MomentumTest` (per-hit 1.0 earn),
  `CritRollTest` (Hot Hand amounts feeding the roll stay consistent).
- Not unit-testable here (house convention, manual dev pass): spear thrust and shield-eaten
  in-game contracts in AGENTS.md, a hands-vs-sword stacking-rate sanity check against a dummy
  (hands must now fill slower per second than sword, for both Momentum and Hot Hand), and
  killing-blow pool behaviour on sweep/spear multi-target routes.

Out of Scope
- Balance retuning beyond the placeholder 1-per-10 rate; numbers get fixed in playtesting.
- Crit/betrayal chance changes for fast weapons (rolls stay per landed hit, ADR-0037).
- Dice outcomes beyond Hot Hand banking by dealt damage; stance/Impetus changes.
- Any held-item or weapon classification.
- Being-hit earning of any kind (ADR-0037 stands).

Further Notes
- Decided by grilling (three sessions): bug not build; all weapons one rule; damage = health
  lost after armor incl. bonus, absorption counts; no charge multiplier, no minimum, no
  per-hit cap; Onslaught price by damage at 2x gain rate; killing blow by pool lost; crit
  rolls/dice/stance untouched; rate 1 per 10 damage for Momentum gain and Hot Hand points
  (4 damage = 0.4), replacing the earlier iron-sword-pacing anchor; mechanics over numbers.
- Vanilla references (26.4.1 merged jar): fist 1 damage / 4.0 speed; iron sword 6 / 1.6;
  iron axe 9 / 0.9; spear base attribute only 1-4 damage (KineticWeapon thrust bonus not
  decoded — spear gain follows its real dealt damage by construction).
- Risk: the landed estimate overstates true health lost when the target has absorption —
  accepted by decision (absorption damage counts). Killing-blow measurement is resolved: the
  `ALLOW_DAMAGE` pool snapshot (health + absorption, per victim) caps lethal gain/banking at
  damage actually lost; no snapshot means zero gain, price, and banking.
