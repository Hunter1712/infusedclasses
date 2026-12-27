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

Code review (`code-review` skill, fixed point 467f455) follow-ups landed
on top: CritRoll's dead charge parameter deleted, one-decimal formatting
deduped onto ConditionalPassive.oneDecimal, TickPass re-reads state after
the applier so snapshots carry decayed Hot Hand the same tick, fractional
wire values pinned in ProtocolTest, stale SwingChargeAccess/CritRule
rationale fixed, glossary/ADR-0028 point-1 drift corrected. Accepted as
judgement calls, unchanged: the 5s grace exists in two units (passive
seconds vs Hot Hand millis) beside its shared decay step; bumpHotHand
threads (amount, now, cap) — the runtime seam is the glossary's endorsed
shape and the amount is the plan's charge by design; "power" in picker
copy mirrors the pre-existing simple-English round's wording.
