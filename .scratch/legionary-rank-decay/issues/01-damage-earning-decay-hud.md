# 01: Rank points from damage dealt, decay, HUD

**What to build:** A Legionary earns fractional rank points for melee damage
dealt (1 point per 10 damage, bonus damage counting), Optio opens at 60 total
points and Centurion at 200 where points stop. Damage to animals and neutrals
pays 0; a shield-blocked hit pays 0. After 2 minutes with no damage dealt,
points decay 1 per 10 seconds — decay can drop ranks — with no decay while
logged out. The HUD shows rank, dot, points held to one decimal (`Tiro · 50.0`,
`Centurion · 200.0`), silently on every rank change. Death and class change
still wipe to Tiro 0; points (with fractions) survive logout. Kill-only
earning (per-kill monster values, player-kill 5) is deleted.

**Blocked by:** None (can start immediately).

**Status:** done

- [x] Normal and killing hits bank `damageDealt / 10` points, fractions kept; bonus (crit/stance/oath) damage counts
- [x] Non-Legionary attackers, animals, neutrals and shield-eaten hits bank 0; spawner monsters pay
- [x] Optio opens at 60 total points, Centurion at 200; banking stops at 200; fractions survive logout and relog exactly
- [x] Decay starts after 2 idle minutes at 1.0 point per 10 seconds, can cross gates downward, floors at 0; no decay while logged out; dealing damage restarts the grace
- [x] Death and class change still reset to Tiro 0 (same-class re-pick included); switching back starts at Tiro
- [x] HUD reads `<rank> . <points held to one decimal>` at every rank including the top; no chat message or sound on any rank change
- [x] Picker copy names the 60/200 gates from the same constants the behaviour reads
- [x] Tests cover earning fractions, bonus counting, target exclusions, gate boundaries, decay grace/bleed, persistence with fractions, and HUD/wire words
