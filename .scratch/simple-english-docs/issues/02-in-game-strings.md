# 02 — In-game strings in simple English

Status: done

Rewrote all player-visible Java strings (hardcoded literals kept):
ability/passive `desc()` generators, Momentum rules/tier lines, Crooked
Dice/Streak lines, class taglines, picker subtitle/headers/footer, and
the "Not enough Momentum" chat line. Numbers still generate from the
same constants. Pinning tests updated (`MomentumTest`,
`ClassRegistryTest`, `ClassPresentationTest`, `CritRollTest`,
`LegionaryTest`, `OffloadAbilityTest`, `OnslaughtAbilityTest`,
`RouletteAbilityTest`, `AllInAbilityTest`). Roulette desc shortened to
keep the 200-char card limit in `ClassRegistryTest`.
