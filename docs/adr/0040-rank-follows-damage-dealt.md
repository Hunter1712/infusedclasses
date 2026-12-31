# ADR-0040: Rank follows damage dealt, idle points decay

Status: superseded by ADR-0047

## Context

ADR-0039 made the Legionary climb ranks on points from direct melee killing
blows only (monster `maxHealth/20`, player kill 5, Optio at 20, Centurion
at 50). Rank was the only earner that did not follow damage dealt (ADR-0038):
doing 90% of the fighting and letting someone else land the kill paid 0, so
progress hinged on kill-stealing and the kill hook's valuation. The climb
also had no idle pressure: once earned, points sat forever.

## Decision

1. **Rank points follow damage dealt.** A direct melee hit banks
   `damageDealt / 10` points, fractions kept inside, bonus damage (crit,
   stance, oath) counting — stronger ranks earn faster, deliberately.
   Monsters and players pay; animals, neutrals and ambient pay 0; a
   shield-blocked hit deals 0 and pays 0. Spawner monsters count.
   Supersedes ADR-0039 point 2's killing-blow rule.
2. **Gates move to the damage pace:** Optio at 60 total points, Centurion
   at 200, where points stop.
3. **Idle decay:** after 2 minutes with no damage dealt, lose 1 point per
   10 idle seconds, all owed time at once, floored at 0. Decay can drop
   ranks. No decay while logged out — the grace restarts on login and
   points save as they were. Death and class change still wipe to Tiro 0.
4. **Silent:** no chat message or sound on rank-up or rank-down. The HUD
   shows rank, dot, points held to one decimal (`Tiro · 50.0`, `Centurion · 200.0`),
   the same shape at every rank.

## Consequences

- The killing-blow valuation (`pointsForMonsterKillingBlow`,
  `PLAYER_KILL_POINTS`) is deleted; the hook now only marks paying
  victims, and the plan banks from the damage it already priced.
- Points are fractional everywhere they persist: player NBT and the
  status wire carry doubles; the HUD floors for display.
- Decay writes back through the tick like earnings do, so a relog mid-bleed
  saves the decayed total exactly.
- A settle-bonus kill still banks by the base hit's damage (ADR-0012
  guard stands: the bonus settle's own death earns nothing extra).
