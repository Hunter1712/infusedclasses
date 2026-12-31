# Spec: Balance pass — one unit per stat family

Status: done — shipped in 0.4.0 (beta); hand checks seen in the 1.21.11 client log.
Model v3 report added 2026-12-31; tuning round applied the same day (below, ADR-0045).

## Problem Statement

Three units for the same kinds of knobs, and one copy contradiction:

1. **Copy contradiction on movement speed**: Momentum says `-2%/-4%/-7%`, Scutum `about -6%`, Offload `+10%`, Roulette `+0.02` — one stat, three renderings, all `ADD_VALUE` flats against the 0.1 base.
2. **Damage power is split**: pre-mitigation attribute flats (`Burden`/`Gladius`/`Aequilibrium` `+1`, gone through the tick writer) versus post-mitigation settle mults (stances, wheel, dice). A flat is kit-dependent (`+1` ≈ x1.25 on a wood sword, x1.12 on netherite) and cannot be compared across classes or kits.
3. **The charged bonus curve is dead math**: its only caller (`MeleePlan`'s Onslaught price) is gated on `isFullSwing` first, so `bonusFor` always evaluates at full charge. The gate is the real timing rule; the curve is a leftover from when a flat chip paid at any charge.

The first-cut budget model (method below, superseded by v2) showed the class scores spread 0.89–1.26 of the mean — outside the ±10% target the grill locked; the tuning round closed it.

## Decisions (user-set, grill 2026-10-19)

- **Target**: the 3 live classes plus the classless baseline; no class outside ±10% expected payout, checked at the bare and iron-armored references; niches keep their shape.
- **Unit rule**: damage power = `x`; attribute stats = flat; chances = `%`; stacks = int; seconds. One unit per family, forever.
- **Conversions**: `Burden`, `Gladius`, `Aequilibrium`, `Onslaught` `+1` damage → `x1.15` each; all fold multiplicatively into the melee plan's combined mult.
- **Onslaught**: the mult pays any charge; the 2-stack price stays per full-swing hit; the window and bar rules (15s or bar emptied, no feed while live) are unchanged.
- **Movement**: stays flat (`ADD_VALUE`); copy goes flat everywhere; values rounded now: Momentum `-0.005/-0.01/-0.015`, Scutum `-0.005`, Offload `+0.01`, Roulette `+0.02`; `ConditionalPassive.percent` deleted.
- **BonusCurve**: deleted, `bonusFor` and its tests included; every "charged bonus" doc line goes; the gate moves to `FullSwing.isFull(charge)`.
- **Process**: the pass proceeds on top of the uncommitted round already in the tree (user's call).

## Budget method (v2)

- Reference kit: iron sword (6 damage, 1.6 attacks/s), no armor, no effects, 20 HP, flat melee.
- Offense **and** defense are measured on the same 600s timeline (user's call), both reported:
  - Offense: sustained full-charge DPS; kit windows fire on their lanes and pay their prices (Onslaught needs 10 Momentum and spends 2 a full swing, Offload spends 5, Roulette spins free, All In on cooldown), so the bar's spend and the feed suppression are priced in.
  - Defense: effective HP vs the classless iron attacker, armor read per hit — Momentum ramps its checkpoints (and sheds them passing through Onslaught), Scutum reads plate + Testudo on its 8s flip cycle, Roulette Ward rides its window. Armor DR via the 1.21.11 `CombatRules` formula: `reduction = clamp(armor - damage/(2 + toughness/4), armor*0.2, 20)/25`, max 80%.
- Score = DPS x EHP. The **official band is ±10% around the mean of the five rows** (user's call); the pairwise max/min is printed for context.
- Not priced yet: knockback resistance, mobility, lane collisions, multiple attackers, off-class gear. `.scratch/balance-pass/model.py` recomputes the table.

## Budget table (after the tuning round)

| class | DPS | EHP | score | rel mean |
|---|---|---|---|---|
| classless | 9.83 | 20.0 | 196.8 | 0.94 |
| Juggernaut (swing -0.4) | 9.52 | 21.2 | 201.5 | 0.96 |
| Legionary Gladius (take x1.2) | 13.82 | 16.7 | 230.6 | 1.10 |
| Legionary Scutum | 9.10 | 21.3 | 193.3 | 0.92 |
| Gambler (crit 15%, All In x1.75) | 11.43 | 20.1 | 229.5 | 1.09 |

Candidate mean 210.4; the ±10% band is 189.3–231.4 — every row inside (worst pair 1.19, Gladius/Scutum). Measured rows for reference: Juggernaut today (swing -0.5) 185.8 (0.88); Gladius today (take x1.1) 251.1 (1.19); Gambler today (crit 20%, All In x2.0) 234.6 (1.12); Gladius with alacrity +0.1 instead 223.7 (1.06).

## Tuning round (issue 05, user's calls 2026-10-19)

- Metric: offense and defense both measured (band around the mean is official).
- Juggernaut: Burden swing -0.5 → **-0.4** (keeps the slow-heavy read, gives back rate).
- Gladius: glass tax x1.1 → **x1.2** (sharpens the trade; alacrity +0.1 was the runner-up at 1.06).
- Scutum: **unchanged** — Testudo's cycle and the plate put it at 0.92 once defense is priced.
- Gambler: crit base 20% → **15%**, All In x2.0 → **x1.75** (Streak step and betrayal stay).

## Implementation Decisions

- New `FullSwing.java` (`isFull(charge)`) replaces `BonusCurve`; `PassiveStacks`, `CritRoll`, `MeleePlan` and `ServerEvents` call through it.
- `ClassDefinition.AlwaysOn` gains `dealMult` (default 1.0): the chassis row's melee mult. `Burden` is the first carrier; the plan reads each always-on row's mult.
- `RotateAbility`: Gladius aura drops the damage attribute and gains `GLADIUS_DEAL_MULT` x1.15 read by `dealMult(stance)`; Scutum stays x0.9; `SCUTUM_WEIGHT` -0.005.
- `AequilibriumAbility`: window aura keeps only armor; gains `DEAL_MULT` x1.15, read while the oath window is live.
- `OnslaughtAbility`: `HP_PER_HIT` becomes `DEAL_MULT` x1.15; `MeleePlan` pays it on any landed hit while live and prices 2 stacks on full swings only.
- `MeleePlan.HitPlan` loses `onslaughtHp` and gains the price flag; `combined` = chassis x stance x wheel x oath x onslaught, with take and dice as today. `Landed` carries verdict + combined only; `DamageSettle.dealBonus` is deleted with its last caller.
- Copy renders each family in its unit: `x1.15 damage`, `-0.005 speed`, `%` stays chances only.

## User Stories

1. As a player reading the picker, I want every movement row in one unit, so that I can compare kits.
2. As a player, I want a class's damage power to read the same at every weapon tier, so that a mid-game pick does not secretly change power.
3. As the maintainer, I want one home for the full-swing gate and no dead curve code, so that the timing rule cannot drift.
4. As the maintainer, I want a budget table and pinned constants, so that the next rebalance starts from numbers.

## Testing Decisions

- Pure JUnit: `FullSwing` gate exactness; converted constants (x1.15 x4, flat grid); plan composition (chassis x stance x wheel x oath x onslaught); Onslaught any-charge pay + full-swing price; Aequilibrium window mult; flat copy generation; Momentum tiers.
- `BalanceBudgetTest` pins the declared constants (not a simulation).
- In-game hand checks per `AGENTS.md`: melee round touching spear thrust and shield-eaten hits (both contracts), and the `DamageSettle` guarded hurt (a x1.15 extra lands as one blow: one sound, flash, knockback, combined `lastHurt`).

## Tickets

- `01-full-swing-module` — delete the curve, move the gate. (implemented)
- `02-damage-mult-conversion` — the four conversions, plan composition, price split, settle cleanup. (implemented)
- `03-movement-flats` — values, flat copy, helper deletion. (implemented)
- `04-docs-and-changelog` — GLOSSARY, guide, CHANGELOG, ADR-0028. (implemented)
- `05-tuning-round` — budget table reconciliation with the user (settled: knobs above; pinned in `BalanceBudgetTest`).

## ADR-0042 update (Juggernaut rows only)

The Juggernaut rows above are the ADR-0028-era snapshot. Current declared
constants (ADR-0042): Bulwark swing -0.2, move -0.01, armor +2, toughness +1;
Momentum at 30 points = x1.15 damage (the iron-sword match), x1.3 at cap,
+0.05 armor per point; Charge spends 10 Momentum, +0.02 move speed for 6s,
12s lane. `BalanceBudgetTest` pins these.

## Budget model v3 (2026-12-31, report only)

Grill-settled method (`model.py` rewritten in place; the v2 table above
stays as the historical record): current rules only — ADR-0041 deletions,
ADR-0042 Bulwark/continuous Momentum/Charge, ADR-0043 five linear ranks with
fixed downsides, ADR-0044 Roulette bands; damage-based earning throughout.
Scaling per `CODING_STANDARDS.md`: rank tables derive from one curve between
endpoints (linear today); Momentum and Hot Hand per-point payouts are
continuous, not tables, and stay linear as decided. Candidate set stays the
five rows (classless, Juggernaut, Gladius, Scutum, Gambler), judged at Tiro
and at Centurion (rank fixed per row), middle ranks context-only. The
iron-armored check the Decisions above promised is now implemented: full
iron (15 armor) worn by both fighters, band must pass there too. Charge and
Roulette fire on their lanes and pay their prices; speed/knockback stay
unpriced. Rows average seeds 11–20. No constants were changed this round;
tuning is a later grill round.

Tuning round (2026-12-31, ADR-0045): the owner widened the judged band
±10% → ±20% (at ±10% the iron Tiro/Centurion means differ by 28%, more
than a fixed row can span) and ordered a tune to all four sets passing.
Moved endpoints/slopes only (linear quarters and fixed downsides stand):
Gladius dealt Centurion x1.30 → x1.22, speed +0.5 → +0.45; Scutum armor
Centurion +5 → +3, taken x1.10→x0.85 → x1.05→x0.90; crit mult x1.5 →
x1.4, band cap 60% → 55%, Hot Hand step +10pp → +8pp (cap 5 points);
Momentum deal slope +0.005 → +0.0055/pt (x1.33 at cap). Everything else
unchanged. `BalanceBudgetTest` pins the new rows.

Bare, Tiro set (mean 184.7, band 147.8–221.7):

| class | DPS | EHP | score | rel mean |
|---|---|---|---|---|
| classless | 9.83 | 20.0 | 196.7 | 1.06 PASS |
| Juggernaut | 8.96 | 20.4 | 182.8 | 0.99 PASS |
| Gladius Tiro | 10.97 | 15.4 | 168.9 | 0.91 PASS |
| Scutum Tiro | 8.35 | 19.2 | 160.5 | 0.87 PASS |
| Gambler | 10.69 | 20.1 | 214.6 | 1.16 PASS |

Bare, Centurion set (mean 204.2, band 163.4–245.0):

| class | DPS | EHP | score | rel mean |
|---|---|---|---|---|
| classless | 9.83 | 20.0 | 196.7 | 0.96 PASS |
| Juggernaut | 8.96 | 20.4 | 182.8 | 0.90 PASS |
| Gladius Centurion | 15.36 | 15.4 | 236.5 | 1.16 PASS |
| Scutum Centurion | 8.35 | 22.8 | 190.3 | 0.93 PASS |
| Gambler | 10.69 | 20.1 | 214.6 | 1.05 PASS |

Iron (15 both sides), Tiro set (mean 196.1, band 156.9–235.3):
classless 196.7 (1.00 PASS), Juggernaut 226.2 (1.15 PASS), Gladius Tiro
168.9 (0.86 PASS), Scutum Tiro 172.5 (0.88 PASS), Gambler 216.2 (1.10 PASS).
DPS/EHP: classless 5.11/38.5, Juggernaut 4.66/48.6, Gladius 5.70/29.6,
Scutum 4.34/39.7, Gambler 5.49/39.4.

Iron, Centurion set (mean 226.5, band 181.2–271.8):
classless 196.7 (0.87 PASS), Juggernaut 226.2 (1.00 PASS), Gladius Centurion
236.5 (1.04 PASS), Scutum Centurion 256.9 (1.13 PASS), Gambler 216.2
(0.95 PASS). All 20 judged rows PASS; worst deviation 16%.

Middle ranks, bare (score, rel to bare Tiro mean): Gladius Miles 184.7
(1.00), Hastatus 201.2 (1.09), Princeps 218.6 (1.18); Scutum Miles 167.1
(0.90), Hastatus 174.3 (0.94), Princeps 182.0 (0.99). Iron context: Gladius
184.7 / 201.2 / 218.6 (0.94 / 1.03 / 1.11); Scutum 189.6 / 209.0 / 231.2
(0.97 / 1.07 / 1.18), rel to iron Tiro mean.

## Budget model v4 tuning round (2026-12-31, ADR-0047)

Ranks deleted, so the model is rank-free: one Gladius row and one Scutum
row at their fixed ADR-0047 numbers, judged bare and iron against a
reinstated ±10% band (ADR-0045 widened it only for the rank span). Last
Stand's save and Morale are unpriced (the dummy never dies). The ADR-0047
placeholders already passed ±20% everywhere and ±10% except Gambler bare
(+10.7%); two one-notch round moves center all ten rows (worst 7.5%):
Scutum dealt x0.85 → x0.90, Crooked Dice crit mult x1.4 → x1.3 (worst
row 7.5% at the tune). Every other constant stands (Gladius was already
anchor-perfect). No third notch tried beat this by more than 0.1pp.

Bare (mean 202.2, band 182.0–222.4):

| class | DPS | EHP | score | rel mean |
|---|---|---|---|---|
| classless | 9.83 | 20.0 | 196.7 | 0.97 PASS |
| Juggernaut | 10.36 | 21.2 | 219.7 | 1.09 PASS |
| Gladius | 12.72 | 15.4 | 195.9 | 0.97 PASS |
| Scutum | 8.84 | 21.4 | 189.4 | 0.94 PASS |
| Gambler | 10.43 | 20.1 | 209.4 | 1.04 PASS |

Iron (15 both sides; mean 210.4, band 189.4–231.5):
classless 196.7 (0.93 PASS), Juggernaut 220.8 (1.05 PASS), Gladius 195.9
(0.93 PASS), Scutum 227.1 (1.08 PASS), Gambler 211.6 (1.01 PASS). All 10
judged rows PASS at ±10%; worst deviation 8.7% (Juggernaut bare).

Charge cost settled at 10 at the owner's call after this tune (it was 15
at the tune above: Juggernaut 182.8 bare / 226.2 iron; 5 fails at 243.1 /
266.2). The bar earns ~12 stacks per 12s lane bare, so costs above income
keep it draining below cap while lower costs pin it at cap — 10 is the
highest passing cost, and the table above is priced at it.

## Budget model v5 (2026-12-31, ADR-0048)

Owner's round: Jackpot at 1% carrying every buff, the five win bands at
19% each and Zero at 4%; Last Stand split into the save and Morale. Morale
is priced for the first time (flat +10% DPS on both stance rows — the
kill-chain upper bound; a 20–100 HP target sim showed +4–10%). The wheel
change alone nets out (Gambler 209.4 → 208.2 bare). With Morale priced,
only Scutum iron failed (1.14); one notch at the owner's pick fixed it:
Scutum dealt x0.90 → x0.85 (iron 1.09, bare 0.95). Everything else stands.

Bare (mean 207.4, band 186.6–228.1):

| class | DPS | EHP | score | rel mean |
|---|---|---|---|---|
| classless | 9.83 | 20.0 | 196.7 | 0.95 PASS |
| Juggernaut | 10.36 | 21.2 | 219.7 | 1.06 PASS |
| Gladius | 13.99 | 15.4 | 215.5 | 1.04 PASS |
| Scutum | 9.19 | 21.4 | 196.8 | 0.95 PASS |
| Gambler | 10.38 | 20.1 | 208.2 | 1.00 PASS |

Iron (15 both sides; mean 215.7, band 194.2–237.3):
classless 196.7 (0.91 PASS), Juggernaut 220.8 (1.02 PASS), Gladius 215.5
(1.00 PASS), Scutum 236.0 (1.09 PASS), Gambler 209.7 (0.97 PASS). All 10
judged rows PASS at ±10%; worst deviation 9% (Scutum iron).
