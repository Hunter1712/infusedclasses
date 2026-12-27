# 02: Hot Hand replaces Streak

**What to build:** The Gambler's ramp is Hot Hand: a non-crit hit (betrayal included) adds
1.0 x charge points; crit chance is base + 15 points per point, capped at 95%, with points
stopping at the cap (5.3); a crit resets points to 0; after 5s without a hit, points decay
1.0/s under the shared decay rule. All In changes nothing but the crit multiplier. The word
Streak, its card lines, HUD row, and state leave with it; Hot Hand shows one decimal.

**Blocked by:** 01 (part gain and fractional counts land first)

**Status:** ready-for-agent

- [x] Non-crit hit grows points by charge (0.65 hit = +0.65); betrayal counts as non-crit
- [x] Crit chance = base + 15pp per point, locked at 95%; points stop at 5.3 (no over-bank)
- [x] Crit resets points to 0; movement at partial charge asserted at the boundary
- [x] 5s quiet then 1.0/s decay to 0, catch-up all owed at once; wiped on switch/respawn/relog
- [x] All In interaction unchanged apart from crit multiplier; universal rule stays flat, no ramp
- [x] HUD shows Hot Hand points with one decimal; snapshot round trip carries fractional points
- [x] No Streak identifiers, copy, or tests remain (grep clean outside ADR history notes)
- [x] `./gradlew test` green

## Comments

Implemented: Hot Hand points (charge-scaled, capped where the band locks,
crit resets, shared 5s-grace decay) replace Streak in rule, runtime,
snapshot, HUD and card lines. Cap is derived from the rule
((0.95 - base) / step = 5.33..., shown as 5.3). `./gradlew test` green.
