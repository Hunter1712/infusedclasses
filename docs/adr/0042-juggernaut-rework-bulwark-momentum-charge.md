# ADR-0042: Juggernaut rework — Bulwark chassis, continuous Momentum, Charge

Status: accepted

## Context

The Juggernaut started vanilla (Burden's swing tax aside) and its bar paid nothing
until 15 stacks (150 damage dealt), then only armor, slowness and knockback
resistance at 15/30/45; points 45–60 were spend reserve. Offload spent 5 from
that reserve, so spending cost the checkpoints nothing. The class was neither
tanky early nor offensive from Momentum, and Burden's always-on x1.15 made damage
a chassis fact rather than something the bar earned.

## Decision

1. **Bulwark replaces Burden as the chassis (new meaning of a retired name).**
   Always-on +2 armor, +1 toughness, -0.01 move speed, -0.2 attack speed, deal
   mult 1.0. Tanky and slow from the first tick; the swing tax is half Burden's
   -0.4. The name was the retired Warrior passive before ADR-0004; it returns
   here as the Juggernaut's chassis word.
2. **Momentum pays continuously; checkpoints are deleted.** Earn, cap, grace and
   bleed are unchanged (1 per 10 damage dealt, 60 cap, 5s grace, 1/s bleed).
   Every point pays: deal mult +0.005 (read by the melee plan as
   1 + stacks x0.005, x1.3 at cap), +0.05 armor, and stacks/60 knockback
   resistance. The `Tier` record, tier picker copy, the HUD checkpoint word and
   the card `TIER` indent are deleted with the checkpoints. Cap totals match the
   old Rooted armor/knockback budget (+3 Momentum armor on Bulwark's +2 makes
   +5, knockback +1.0), redistributed per point; the x1.3 damage at cap is new.
3. **Charge replaces Offload as the one active.** Spend 15 Momentum, +0.02 move
   speed for 6s, on a 12s lane. `Lane.OFFLOAD` is renamed `CHARGE` in place
   (same enum position, so the status wire is unchanged). Spending now gives up
   the points' damage and armor payments until they are re-earned — the price
   is real, where Offload's reserve spend was free.
4. **Class identity otherwise stands.** The Juggernaut name and id are
   unchanged, one active per class (ADR-0041) stands, and dealt-only earning
   (ADR-0037/0038) stands.

## Consequences

- `MeleePlan` multiplies `Momentum.dealMult` (read before the hit feeds the bar)
  into every hit's deal; gains still follow damage dealt, so filling accelerates
  as the mult grows — the same feedback shape as Hot Hand and Legionary rank.
- A shield-eaten hit still earns nothing. Charge's price is paid at press, and a
  blocked hit never feeds the bar toward it.
- Balance pins move with the kit: Bulwark -0.2 swing / -0.01 move, Charge +0.02,
  and Momentum at 30 points matches the iron-sword x1.15 reference the old
  Burden chassis used to pay always-on.
- Supersedes ADR-0027 points 2–5 (checkpoints, Burden, and the Offload shape)
  and ADR-0041 point 3's Juggernaut numbers only.
