# 02: ADR, guide, changelog, in-game verification

**What to build:** The earning-rework is recorded and player-facing docs
match the shipped behaviour, verified in game rather than only in tests.

**Blocked by:** 01 Rank points from damage dealt, decay, HUD.

**Status:** ready-for-agent

- [ ] New ADR supersedes ADR-0039's killing-blow earning point, indexed in the ADR index
- [ ] Player guide rank pages describe damage earning, decay, and the HUD words; no killing-blow points remain
- [ ] GLOSSARY Legionary rank entry describes the damage rule, decay, and HUD shape
- [ ] CHANGELOG entry for the client-visible earning rework
- [ ] `tools/doc-flags.sh` and `tools/arch-flags.sh` clean for the round
- [ ] In game: full-charge spear thrust earns like sword; a hit fully eaten by a raised shield earns no rank points; DamageSettle lands hit plus bonus as one hurt
- [ ] Jar built, copied into the live instance mods folder, picker reopened with `/class select <player>`, and that instance's `logs/latest.log` grepped for `infusedclasses`/exceptions
