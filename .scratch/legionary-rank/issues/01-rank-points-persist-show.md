# 01: Rank points — earn, persist, show

**What to build:** A Legionary earns rank points only from direct melee killing blows and can always see the climb. Monster kills give `max(1, floor(maxHealth / 20))` points with no cap, a player kill gives 5, and Optio opens at 20 total points, Centurion at 50. The HUD shows rank name plus total toward the next gate (`Tiro 7/20`, `Centurion MAX`) with no rank-up announcement or sound. Rank changes no stance numbers yet — that is ticket 03.

**Blocked by:** None (can start immediately).

**Status:** ready-for-agent

- [ ] Only a direct melee killing blow by the Legionary earns points: last-hit/fall/fire deaths, projectiles, and other players' kills earn 0
- [ ] Monster points follow max health `max(1, floor(maxHealth / 20))` with no per-kill cap; player kill = 5; animals and neutrals = 0; spawner monsters count
- [ ] Points stop accumulating at Centurion; HUD shows `Centurion MAX`
- [ ] Rank and points survive logout and relog exactly (e.g. Optio 35/50 returns as Optio 35/50)
- [ ] Death/respawn resets rank and points to Tiro at 0
- [ ] Class change away from Legionary resets rank and points to Tiro at 0; switching back starts at Tiro
- [ ] HUD updates on the next tick after a kill with no announcement or sound on rank-up
- [ ] Tests cover points formula boundaries, kill-credit exclusions, logout persistence, death reset, class-change reset, and HUD/wire progress
