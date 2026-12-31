# ADR-0039: Legionary rank — climb by killing blows, flip buffs retired

Status: superseded by ADR-0047

## Context

ADR-0010 paid for the flip, not the camp: switching to Gladius armed an Impetus
one-shot, switching to Scutum opened a Testudo catch, and ADR-0011 homed both
on `RotateAbility`. The flip bonuses taxed the one decision Rotate exists to
make — when to swap — and tied the Legionary's power to a timer instead of to
fights won. The Legionary had no progression at all: a fresh recruit fought
with the same numbers as a veteran. Agreed direction: retire the flip buffs,
make Rotate a pure toggle, and pay the Legionary in a climb that scales every
stance number.

## Decision

1. **Rotate is a pure stance toggle.** Flipping Gladius/Scutum off the 8s lock
   announces the new stance and arms nothing. No one-shot, no timed catch, no
   flip-window factor in the melee plan. Supersedes ADR-0010 point 2; ADR-0011's
   flip-buff home is gone with it (its stance folding stands).
2. **Three ranks, points from killing blows only.** Tiro to Optio at 20 total
   points, Optio to Centurion at 50, where points stop. A monster kill pays
   `max(1, floor(maxHealth / 20))` with no cap; spawner monsters count. A player
   kill pays 5. Animals, neutrals and ambient pay 0; fall, fire, projectiles
   and other players' kills pay 0. Only a direct melee killing blow by the
   Legionary earns.
3. **Every stance part scales with rank.** Written stats, dealt mult and taken
   mult all read the current rank. Optio carries the pre-rework numbers; Tiro
   is weaker with bigger downsides; Centurion stronger with downsides shrunk.
   New numbers apply at once on rank-up, even mid-stance.
4. **Rank and points survive logout; death and a class change reset both to
   Tiro at 0.** Points persist beside the class choice (player NBT) and mirror
   into the transient runtime once per session by seeding; killing blows write
   the settled total straight back. Rank points are not stacks: no decay, no
   cap above the climb's top gate.
5. **The HUD shows the climb and nothing else.** Rank name plus total toward the
   next gate beside the stance word (`Tiro 7/20`, `Optio 35/50`, `Centurion
   MAX`). No rank-up announcement or sound. The picker card carries one
   generated rank line under Passives, numbers from the same table.

## Consequences

- The rotate lane carries only its lock: `Lane.ROTATE` windows, the flip record
  and the one-shot spend all retire from the runtime, the snapshot and the
  roster. Charge copies that promised a next-hit bonus go with them.
- A fresh Legionary at Tiro is deliberately weaker than today's Legionary;
  Optio restores today's numbers at 20 points. Balance moves from "stance
  pick at spawn" to "fight to rank up".
- Aequilibrium is unchanged and stacks over the rank stance as today.
