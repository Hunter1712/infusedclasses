# 02: Killing blow gains and banks by pool lost

**What to build:** A killing blow earns from damage actually lost, capped at the victim's pool — health plus absorption saved just before the damage lands. A 20-damage hit on a mob with 11 pool (1 health + 10 absorption) gains Momentum from 11 (1.1 stacks), pays Onslaught price from 11, and a Gambler's non-crit kill banks 1.1 Hot Hand points from 11; a crit kill still resets Hot Hand. The saved pool works for every hit route (sword, sweep secondaries, spear and mace stab routes). If no pool was saved, the kill gains, pays, and banks 0. The old fixed lethal amount is deleted, not used as a fallback.

**Blocked by:** 01 (gain, price, and Hot Hand by damage dealt).

**Status:** implemented — in-game checks owed

- [x] Pool (health + absorption) is saved per victim immediately before damage, for sword, sweep, spear, and mace routes alike.
- [x] Killing blow basis is the saved pool — health + absorption lost — so absorption counts on kills exactly as on normal hits, for Momentum gain, Onslaught price, and Hot Hand banking.
- [x] No saved pool at a kill means basis 0: gain 0, Onslaught price 0, Hot Hand banking 0.
- [x] Snapshot is consumed and cleared on normal hits, shield-blocked hits, and totem saves (a totem save counts as a normal hit); the nested bonus settle hit never overwrites or consumes it.
- [x] The synthetic fixed lethal amount is gone from the death path.
- [ ] Manual in-game checks: killing blow by sword, by sweep on a second victim, and by spear thrust each gain/bank by pool lost; a crit kill resets Hot Hand; a totem save earns by normal damage basis with no stale pool left behind.

## Comments

Implemented with 01 in one round (tests green; jar built at
`build/libs/infusedclasses-0.6.0+26.4.1.jar` — no live instance found on this machine).
The manual item above is owed: it needs an in-game pass (sword/sweep/spear kills,
crit-kill reset, totem save) and a log read. `DamagePool` snapshots at
`ALLOW_DAMAGE`, ignoring the nested settle while `DamageSettle.isResolving()`.
