# 04: ADR, guide, changelog, in-game verification

**What to build:** The rework is recorded and player-facing docs match the shipped behaviour, verified in game rather than only in tests.

**Blocked by:** 02 Remove flip buffs — Rotate becomes a pure toggle; 03 Stance numbers scale with Legionary rank.

**Status:** implemented — in-game checks owed (AGENTS.md melee done-gate open)

- [x] New ADR supersedes ADR-0010's flip-buff decision (and notes ADR-0011's flip-buff home is gone), indexed in the ADR index
- [x] Player guide stance/passive pages describe ranks, point earning, and per-rank stance numbers; no flip-buff promises remain
- [x] CHANGELOG entry for the client-visible rework
- [x] `tools/doc-flags.sh` clean; `tools/arch-flags.sh` flags RotateAbility (cohesive table, deferred)
- [ ] In game: full-charge spear thrust earns like sword; a hit fully eaten by a raised shield earns no rank points; DamageSettle lands hit plus bonus as one hurt
- [x] Jar built and copied into the live instance mods folder (`/mnt/c/Users/Ancent/AppData/Roaming/ElyPrismLauncher/instances/26.4.1 Fabric/minecraft/mods/`, 205,977 bytes); picker reopen + log grep owed after the next launch
