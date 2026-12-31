# Spec: Juggernaut rework (Bulwark, continuous Momentum, Charge)

Status: done (ADR-0042, commit 3053d94; review fixes follow-up)

## Problem Statement

The Juggernaut started vanilla and its bar paid nothing until 15 stacks (150
damage dealt), then only armor/slow/knockback at 15/30/45. Points 45–60 were
dead reserve, and Burden's always-on x1.15 made damage a chassis fact instead
of something Momentum earns. Offload spent 5 from the reserve, so spending
cost the checkpoints nothing.

## Solution (locked by grill, recorded in ADR-0042)

- **Bulwark chassis** replaces Burden: always-on +2 armor, +1 toughness,
  -0.01 move speed, -0.2 attack speed, deal mult 1.0. Starts tanky and slow.
- **Momentum pays continuously, tiers deleted**: every point adds +0.5% melee
  damage (1 + stacks x0.005, x1.3 at cap, read by the melee plan pre-feed),
  +0.05 armor, and stacks/60 knockback resistance. Earn unchanged (dealt hits
  only, 1 per 10 damage), cap 60, 5s grace, 1/s bleed.
- **Charge replaces Offload**: spend 15 Momentum, +0.02 move speed for 6s,
  12s lane. Speed window only — no dash. `Lane.OFFLOAD` renamed `CHARGE`
  in place (same enum position, status wire unchanged).
- Class name/id stay Juggernaut; one active per class (ADR-0041) stands.

## Out of scope

Dash/velocity, Charge extension-on-hit, taken-damage earning, max-HP bonus,
class rename.

## Verification

- `./gradlew test` green (Momentum continuous rates, Charge gate/arm/spend,
  melee-plan momentum mult + identity gate + over-cap clamps, sweep ids).
- In-game hand checks pending (no live instance on the dev box): Bulwark
  stats/slow visible, spear thrust earns, shield-eaten hit earns/spends
  nothing, Charge speed + HUD rider, picker card without tier rows.
- `MeleePlan.java` is 172 lines, past the AGENTS.md ~150-line
  architecture-review trigger — flagged for `/improve-codebase-architecture`,
  not acted on this round (judgement call J2 from the standards re-review).
