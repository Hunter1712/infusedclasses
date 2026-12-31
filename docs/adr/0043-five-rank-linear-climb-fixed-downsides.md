# ADR-0043: Legionary rank — five linear steps, fixed downsides, Rotate at 3s

Status: superseded by ADR-0047

## Context

ADR-0039/0040 left three ranks (60, 200) whose stance numbers change only at
the gates: long stretches of fighting move the HUD number and nothing else.
At the top the downsides had shrunk away (Gladius taken x1.10, Scutum dealt
x0.95), so the two stances converged and switching stance mattered least
exactly where the climb peaked. Rotate's 8s lock was a leftover of the
retired flip-buff era (ADR-0039 retired the buffs, kept the lock), and decay
(2-minute grace, 1 point per 10 seconds) was paced for three wide bands.

## Decision

1. **Five ranks, same total climb.** Tiro 0, Miles 50, Hastatus 100,
   Princeps 150, Centurion 200, where points stop. Earning (1 point per
   10 damage dealt), death/class-change reset, silent rank changes and the
   HUD shape (`Rank · points`) are ADR-0040's, unchanged.
2. **Consistent linear scaling; downsides fixed.** Every good part scales
   linearly from its Tiro value to its Centurion value, each rank exactly a
   quarter of the climb: Gladius dealt x1.05→x1.30, attack speed +0.1→+0.5;
   Scutum armor +1→+5, toughness +0→+2, taken x1.10→x0.85. *(Endpoints
   retuned by ADR-0045: dealt →x1.22, speed →+0.45, armor →+3, taken
   x1.05→x0.90; the curve and fixed downsides stand.)* Downsides never
   shrink: Gladius taken x1.30, Scutum dealt x0.85 and Scutum move speed
   -0.015 at every rank. Supersedes ADR-0039 point 3 (three ranks, downsides
   shrunk) and the CODING_STANDARDS scaling rule records the curve choice.
3. **Rotate lock 3s.** The pure stance toggle re-arms after 3 seconds
   (`Lane.ROTATE`), still a commitment, no longer the flip-era tax.
4. **Decay: 30s grace, 1 point per 30s.** After 30 seconds without dealing
   damage, points bleed 1 per 30 seconds and can drop ranks; no decay while
   logged out. Supersedes ADR-0040 point 3's numbers.

## Consequences

- Saved point totals need no migration: rank derives from the total, so a
  former Optio at 60 points now reads Miles.
- Falling one 50-point band by decay takes ~25 idle minutes past the grace,
  where the old 140-point Optio→Centurion band took ~23 minutes to fall.
- The stance tradeoff deepens with rank instead of washing out: at
  Centurion, Gladius dealt x1.30 against its fixed x1.30 taken, Scutum
  taken x0.85 against its fixed x0.85 dealt.
