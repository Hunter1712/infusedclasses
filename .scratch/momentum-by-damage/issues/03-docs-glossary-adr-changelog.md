# 03: Docs for gain by damage (glossary, ADR, changelog)

**What to build:** The written record matches the new mechanic. The glossary's Momentum definition no longer claims gain of up to +1 per hit at full charge, its Hot Hand definition no longer says points move by charge, and part-gain wording is scoped to what charge still does (nothing for Momentum/Hot Hand earnings). A new ADR records why Momentum gain, Onslaught price, and Hot Hand banking follow damage dealt (superseding those parts of the part-gain ADR), and the changelog announces the change to players.

**Blocked by:** 01, 02.

**Status:** done

- [x] Glossary Momentum entry describes gain by damage dealt at the tunable rate, killing-blow basis by pool lost, and the unchanged cap/tiers/bleed.
- [x] Glossary Hot Hand entry describes banking damage/10 points per non-crit hit (killing blow by pool lost), crit reset and cap unchanged.
- [x] Glossary part-gain wording no longer covers Momentum feed, Onslaught price, or Hot Hand movement.
- [x] New ADR records the trade-off (damage basis over charge basis; absorption counts; numbers tunable) and states which earlier ADR points it supersedes; ADR index lists it.
- [x] Changelog entry describes the player-visible change (hands no longer out-fill swords; Momentum and Hot Hand follow damage).
- [x] Docs drift check passes with no flags for the touched classes.
