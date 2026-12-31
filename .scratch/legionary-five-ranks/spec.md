# Legionary five ranks, fixed downsides, Rotate 3s — decided spec

Decided by grill-with-docs (2026-12-31); ADR-0043 records it. Terms in
`GLOSSARY.md` (**Legionary rank**, **Gladius**, **Scutum**, **Rotate**).

Status: implemented in code + tests; in-game hand checks owed (below).

## Complaint

Three ranks meant long stretches where points moved the HUD and nothing
else. At max rank Rotate felt useless: Tiro/Centurion downsides had shrunk
(Gladius taken x1.30→x1.10, Scutum dealt x0.85→x0.95), so both stances were
good at everything and switching mattered least at the top. The 8s Rotate
lock was a leftover of the retired flip-buff era.

## Decided

- **Five discrete ranks**, total climb unchanged at 200 points (1 per 10
  damage dealt): Tiro 0, Miles 50, Hastatus 100, Princeps 150, Centurion 200.
- **Consistent linear scaling** (new rule in `CODING_STANDARDS.md`): every
  good part moves exactly a quarter of its Tiro→Centurion climb per rank —
  Gladius dealt x1.05→x1.30, attack speed +0.1→+0.5; Scutum armor +1→+5,
  toughness +0→+2, taken x1.10→x0.85.
- **Downsides fixed at every rank**: Gladius taken x1.30, Scutum dealt
  x0.85, Scutum move speed -0.015. The stance tradeoff deepens with rank.
- **Rotate lock 3s** (`Lane.ROTATE` 8_000 → 3_000).
- **Decay**: grace 30s without dealing damage, then 1 point per 30 seconds;
  can drop ranks; no decay while logged out. Death/class change still reset
  to Tiro 0. HUD shape unchanged (`Rank · points`, top `Centurion · 200.0`).
- Saved point totals need no migration: rank derives from the total.

## Verification

- JUnit at the existing seams: `LegionaryRankTest` (gates, HUD, 30s/30s
  decay), `MeleePlanTest.everyStancePartScalesWithRank` (full literal
  matrix), `CooldownsTest` (3_000 lane), `BalanceBudgetTest` (rows),
  full `./gradlew test`.
- Owed in game (melee-touching round, per `AGENTS.md`): full-charge spear
  thrust earns like a sword; shield-eaten hit earns/spends nothing with
  Rotate staying put; seed a rank, see stance numbers swap on the tick;
  deploy jar to the live instance and grep its log. The tuning itself was
  taken on gut feel per the grill — re-feel in play after shipping.

## Out of scope

- Earning rate (1 per 10 damage dealt), paying targets, death/class reset,
  HUD shape — all unchanged.
- Continuous per-point scaling — rejected in the grill for discrete ranks.
