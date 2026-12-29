# 03: Stance numbers scale with Legionary rank

**What to build:** Every stance number reads the player's current Legionary rank, so a fresh Tiro is weak with big downsides, an Optio fights with exactly today's numbers, and a Centurion is stronger with downsides shrunk. Rank-up applies instantly, even mid-stance.

**Blocked by:** 01 Rank points — earn, persist, show.

**Status:** ready-for-agent

- [ ] Gladius by rank (deal / attack speed / taken): Tiro x1.05 / +0.1 / x1.30; Optio x1.15 / +0.3 / x1.20; Centurion x1.22 / +0.4 / x1.10
- [ ] Scutum by rank (armor / toughness / speed / deal / taken): Tiro +1 / +0 / -0.012 / x0.85 / x1.10; Optio +3 / +1 / -0.005 / x0.9 / x1.0; Centurion +4 / +2 / -0.002 / x0.95 / x0.92
- [ ] All three parts scale: written stats, melee dealt mult, melee taken mult
- [ ] Rank-up swaps the current stance's numbers immediately without a flip; a flip applies the current rank's numbers at once
- [ ] Card/HUD copy values come from the same tables the behaviour reads, so copy cannot drift from numbers
- [ ] Tests pin the per-rank matrix at the 20- and 50-point boundaries for both stances
