# 01: Part gain everywhere, taken stacks gone

**What to build:** Every landed hit counts by its swing charge. A 65% hit feeds 0.65 of its trigger
amount, can crit or betray at the rule's unchanged chances, and pays 2 x charge inside Onslaught.
Stack counts are fractional end to end (bar, tiers at 15.0/30.0/45.0, exact spends keeping the
remainder, snapshot wire, HUD one decimal). A 0-damage (shield-blocked) hit still earns, rolls, and
prices nothing. Being hit earns 0 stacks; the taken trigger and its feed path are deleted.
The full-swing gate module is deleted. Driven by TDD at the existing decision seams.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

- [x] A dealt hit at charge c feeds amount x c; boundary charges 0.0 / 0.65 / 1.0 asserted
- [x] Tiers read at >= 15.0/30.0/45.0 (14.9 below Steady); cap 60.0 holds
- [x] Offload spends exactly 5.0 and keeps the remainder; Onslaught starts at >= 10.0
- [x] Onslaught price is 2.0 x charge per landed hit; blocked hit prices 0 and ends nothing
- [x] Crit and betrayal roll at unchanged chances on weak hits; blocked hit rolls nothing
- [x] Decay: 5s grace, then 1.0/s fractional catch-up in one step
- [x] No taken feed anywhere; no gate module or call sites remain (grep clean)
- [x] Snapshot wire and HUD carry fractional counts with one decimal; round trip pinned
- [x] `./gradlew test` green; `tools/doc-flags.sh` clean for the round

## Comments

Implemented: fractional counts end to end, part-gain feed, taken feed and
FullSwing deleted, blocked hits earn/roll/price nothing. Decay keeps the
whole-second step timing with fractional amounts (1.0/s, all owed seconds
in one step). `./gradlew test` green (270 tests); `tools/doc-flags.sh`
clean.
