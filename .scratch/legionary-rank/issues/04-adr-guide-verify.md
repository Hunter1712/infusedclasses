# 04: ADR, guide, changelog, in-game verification

**What to build:** The rework is recorded and player-facing docs match the shipped behaviour, verified in game rather than only in tests.

**Blocked by:** 02 Remove flip buffs — Rotate becomes a pure toggle; 03 Stance numbers scale with Legionary rank.

**Status:** ready-for-agent

- [ ] New ADR supersedes ADR-0010's flip-buff decision (and notes ADR-0011's flip-buff home is gone), indexed in the ADR index
- [ ] Player guide stance/passive pages describe ranks, point earning, and per-rank stance numbers; no flip-buff promises remain
- [ ] CHANGELOG entry for the client-visible rework
- [ ] `tools/doc-flags.sh` and `tools/arch-flags.sh` clean for the round
- [ ] In game: full-charge spear thrust earns like sword; a hit fully eaten by a raised shield earns no rank points; DamageSettle lands hit plus bonus as one hurt
- [ ] Jar built, copied into the live instance mods folder, picker reopened with `/class select <player>`, and that instance's `logs/latest.log` grepped for `infusedclasses`/exceptions
