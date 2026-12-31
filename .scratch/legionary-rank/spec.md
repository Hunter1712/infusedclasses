# Legionary rank rework — locked spec

Status: superseded (by ADR-0040, then ADR-0043 five ranks)

Decided by grill-with-docs; terms in `GLOSSARY.md` (**Legionary rank**).

- Flip buffs (Impetus/Testudo) are removed. Rotate is a pure stance toggle: 8s lock,
  announces the new stance, nothing on landing.
- Three Legionary ranks: **Tiro → Optio → Centurion**. Session-persistent across logout;
  death and class change reset to Tiro at 0 points.
- Points only from direct melee killing blows by the Legionary: monster =
  `max(1, floor(maxHealth / 20))`, no cap; player kill = 5; animals/neutrals = 0;
  spawner monsters count. Optio at 20 total points, Centurion at 50, then points stop.
- All stance parts scale with rank (written stats, dealt mult, taken mult). Optio =
  today's numbers. New numbers apply instantly on rank-up, even mid-stance.
- HUD only: rank name + total toward next gate (`Tiro 7/20`, `Optio 35/50`,
  `Centurion MAX`). No rank-up announcement or sound.
- Aequilibrium unchanged, stacks over the rank stance as today.

| Stance | Tiro | Optio (today) | Centurion |
|---|---|---|---|
| Gladius deal / atk speed / taken | x1.05 / +0.1 / x1.30 | x1.15 / +0.3 / x1.20 | x1.22 / +0.4 / x1.10 |
| Scutum armor / tough / speed / deal / taken | +1 / +0 / -0.012 / x0.85 / x1.10 | +3 / +1 / -0.005 / x0.9 / x1.0 | +4 / +2 / -0.002 / x0.95 / x0.92 |
