# Spec: Jackpot 1% all-buffs, Last Stand split, rebalance (ADR-0048)

Status: done (numbers verified in model v5; in-game hand check pending —
no launcher instance in this environment).

## Goal (owner's calls, 2026-12-31)

1. **Jackpot is every buff at once** — x1.3 damage, +3 armor, +30% speed,
   +50% knockback resistance, x2 Hot Hand gain. Previously it carried only
   damage/armor/speed.
2. **Jackpot at 1%**, the rest of the wheel rebalanced: the five win bands
   19% each, Zero 4% (was 18/18/18/18/18/5/5).
3. **Last Stand splits into two passives**: `LastStand` (the lethal save)
   and `Morale` (the kill buff) — separate card lines, separate HUD rows,
   separate modules. No behavior change: same stamps, same rows, same
   re-arm; only the seam moves.
4. **Rebalance the classes** on the existing budget method
   (`.scratch/balance-pass/model.py`, score = DPS x EHP, ±10% band).

## Balance

Morale is now priced in the model (flat +10% DPS upper bound on both stance
rows — kill-chain sim at 20–100 HP targets showed +4–10%). The wheel change
alone nets out (Gambler 209.4 → 208.2 bare). With Morale priced, all rows
pass except Scutum iron at 1.14. One notch on Scutum only (owner's pick):
**dealt x0.90 → x0.85**. Final model v5 tables in
`.scratch/balance-pass/spec.md`; worst rows: Juggernaut bare 1.06,
Scutum iron 1.09, Gladius iron 1.00, Gambler 1.00/0.97.

## Touch list

- `RouletteAbility`: band tops 0.19/0.38/0.57/0.76/0.95/0.96; Jackpot
  `dealMult` + `hotHandGainMult` + all three stat rows; card copy regenerated.
- `Morale` (new) / `LastStand` (save only): `WindowFamily`, `AbilityState`,
  `MeleePlan`, `ClassPresentation`, `StatusHud` (two rows), `PlayerRuntime`
  unchanged (stamps keep their names).
- `RotateAbility.SCUTUM_DEAL_MULT` 0.85.
- Tests: band cuts/odds, jackpot aura size + gain, morale module seam,
  card lines, HUD rows, stance pins. `BalanceBudgetTest` pins x0.85.
- Docs: GLOSSARY entries, guide pages, ADR-0048, model v5 in balance spec.
