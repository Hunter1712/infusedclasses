# Spec: Architecture review round 16, candidate 1 — Legionary rank session copy

Status: done

## Goal

The Dec 31 2026 architecture review (report: `/tmp/architecture-review-20261231-132949.html`,
candidate 1) lands as one commit on `main`. The session copy of Legionary rank gets one
module owning seeding, banking, decay, reset and the persisted write-back trigger, so
adapters stop reaching into it from three places. Player-visible behavior is unchanged:
ADR-0043 numbers (30s grace, 1 point per 30s, gates 0/50/100/150/200, fractions kept),
the wire shape and the HUD words are pinned by the existing tests plus the new ones below.

## Decisions

- **One module.** `LegionaryRankSession` holds the mirrored total, the idle clock, the
  seed flag and the persisted baseline. `AbilityState` keeps stance, band and Hot Hand
  only. `PlayerRuntime` forwards the surviving verbs and adds `drainRankPersisted()`.
- **Seed inside the seam.** `InfusedClasses.runtime` seeds on every lookup without
  checking `rankSeeded()` first; the session answers once per lifetime. The read-only
  `rankSeeded()` verb dies.
- **Drain instead of read.** `MeleeHook` and `PassiveApplier` drain after a hit and
  after the tick's decay; a moved total writes back once, an unmoved one never does.
  `rankPointsTotal()` dies. The applier's drain runs for every classed tick, so a
  same-class re-pick reset persists on the next tick.
- **One clamp.** `PlayerClasses.readRankPoints` delegates to `setRankPoints`; the
  session spells the clamp through `LegionaryRank.clamp` (was spelled three ways).
- **Decay stays its own.** Bars bleed 1.0/s (ceil) and rank bleeds 1pt/30s (floor);
  only the grace-arming shape is shared, so `PassiveStacks.nextDecay` is untouched.

## Review

Two-axis review (Standards + Spec) ran inline after both review sub-agents failed
(model-pool refusal, then WARP handshake). One docs-compliance fix: this spec file,
required by CODING_STANDARDS.md "Docs move with behavior".
