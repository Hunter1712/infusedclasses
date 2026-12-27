# 03: Rules text follows numbers, full verify

**What to build:** Every player-facing line that named the old gate now states the new rule from
the same constants: part gain ("Land a hit: +power (up to +1)"), Onslaught price by charge,
Hot Hand grow/reset/decay, and the Momentum decay line. Guide and listing text match. Then the
full round check: tests, flag tools, built jar to the live instance, picker reopened in game,
instance log read. Balance numbers stay as-is; the sheet re-run is a later round.

**Blocked by:** 01, 02

**Status:** ready-for-agent

- [x] Card and guide lines generated or pinned against the new constants; no "full-charge hit" claim remains in player text
- [x] Copy length and wording pins updated (CritRule, Onslaught, ConditionalPassive descs)
- [x] `./gradlew test` and `./gradlew build` green
- [x] `tools/doc-flags.sh` and `tools/arch-flags.sh` run; drift fixed or reported
- [x] Jar copied to live instance (md5 matches build output)
- [ ] `/class select <player>` reopened in game; instance log grepped for `infusedclasses` / exceptions
- [ ] Manual contracts seen in game: full-charge spear thrust earns like a sword; shield-eaten hit earns nothing and leaves Impetus armed

## Comments

Implemented and verified headlessly: `./gradlew test` and
`./gradlew build` green; `tools/doc-flags.sh` clean; `tools/arch-flags.sh`
reports four files over the ~150 line flag (MeleePlan shrank 178 -> 161;
PassiveStacks, PlayerRuntime and PlayerStatusPayload were already over)
— drift reported here, no new architecture round opened. Built jar copied
to the live instance mods folder. NOT done: reopening the picker in game
and the two manual melee contracts (spear thrust earns like a sword;
shield-eaten hit earns nothing with Impetus pending) need a human at the
client; no GUI control was available in this session.
