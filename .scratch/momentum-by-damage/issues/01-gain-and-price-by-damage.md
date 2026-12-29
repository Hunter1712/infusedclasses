# 01: Gain, Onslaught price, and Hot Hand by damage dealt

**What to build:** Earnings now follow damage dealt, for every weapon under one rule — no fast-weapon list, no held-item check. A landed hit dealing damage earns damage/10 Momentum stacks (4 damage = 0.4); while Onslaught is live the same hit pays damage/5 (4 damage = 0.8); a Gambler's non-crit hit banks damage/10 Hot Hand points (4 damage = 0.4 points). Charge no longer multiplies any of them. Empty hands now fill Momentum and build Hot Hand slower per second than a sword, and punch-then-swap gains nothing because earning is fixed at hit time by damage.

**Blocked by:** None (can start immediately).

**Status:** implemented — in-game checks owed

- [x] 4 damage dealt gives 0.4 Momentum outside Onslaught, pays 0.8 inside Onslaught, and banks 0.4 Hot Hand points on a Gambler non-crit hit.
- [x] Fist-rate hits (~1 damage) earn ~0.1 each, so hands fill Momentum and build Hot Hand slower per second than sword hits; no special hands case exists in code.
- [x] Part-charge hits earn and bank by their (lower) damage only — no charge multiplier on top.
- [x] Damage basis is after armor/resistance/protection, bonus damage (Burden, crit) counts, absorption-soaked damage counts; no minimum per hit and no per-hit cap (a huge smash earns big, a tickle earns near zero).
- [x] Fully shield-blocked hits still earn, bank, and price nothing; being hit still earns 0.
- [x] Crit still resets Hot Hand to 0, Hot Hand cap and crit band unchanged, betrayal banks by damage actually dealt; crit/betrayal chances, dice outcomes, and stance effects are unchanged.
- [ ] Manual in-game checks: a full-charge spear thrust earns by its dealt damage like a sword hit; a shield-eaten hit leaves Onslaught pending with no price paid; fist Gambler builds Hot Hand slower per second than sword Gambler against a dummy.

## Comments

Implemented with 02 in one round (tests green; jar built at
`build/libs/infusedclasses-0.6.0+26.4.1.jar` — no live instance found on this machine).
The manual item above is owed: it needs an in-game pass (spear thrust, shield-eaten
hit, fist-vs-sword Hot Hand rate against a dummy) and a log read.
- [x] Cap 60, tiers 15/30/45, bleed, Offload's exact 5.0 spend, and Hot Hand decay are unchanged.
