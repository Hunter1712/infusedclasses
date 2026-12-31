# 01 — Juggernaut rework (single ticket)

Status: done
Spec: `.scratch/juggernaut-rework/spec.md`

## What

Replace the Juggernaut kit per ADR-0042: Bulwark chassis for Burden, continuous
per-point Momentum for checkpoints, Charge for Offload (speed window, no dash).
Review-fix round applied the code-review findings (stale comments, guide pages,
Momentum identity gate + local caps, payoff Optional).

## Done when

`./gradlew test` green; glossary/ADR-0042/guide updated in the same change;
in-game hand checks listed in the spec seen by a human on a live instance.
