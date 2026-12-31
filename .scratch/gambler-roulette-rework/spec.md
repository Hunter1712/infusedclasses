# Gambler Roulette rework — casino bands, Bust deleted, Double Down — decided spec

Decided by grill-with-docs (2026-12-31); ADR-0044 records it. Terms in
`GLOSSARY.md` (**Gambler**, **Roulette**, **Crooked Dice**, **Hot Hand**,
**Betrayal**).

Status: implemented in code + tests (commit `e282461`, review fixes on
top); in-game hand checks owed (below).

## Complaint

ADR-0041 kept Roulette as a placeholder when All In was deleted.
Juggernaut (ADR-0042) and Legionary (ADR-0043) got full reworks; the
Gambler was last. The kept wheel's flaws: Bust (10%) cut damage for 10s,
so a free voluntary press could punish the spinner, and the six bands
(Edge/Ward/Haste/Jackpot/Bust/Zero) had no casino identity and no link
to the dice class around them.

## Decided

- **Keep Roulette, replace its bands only.** Crooked Dice and Hot Hand
  passives are untouched; betrayal stays a fixed 5% x0.5, never removable;
  no always-on chassis for Gambler.
- **Seven casino bands**: High Roller (18%) damage x1.3, Bodyguard (18%)
  armor +3, Cash Out (18%) move speed +0.03, Iron Chips (18%) knockback
  resistance +0.5, Double Down (18%) Hot Hand gain x2, Jackpot (5%)
  damage + armor + speed, Zero (5%) nothing. Window 10s.
- **Bust deleted, Zero stays.** Bust's odds spread so the five single
  bands sit equal at 18% each; Jackpot drops 10% → 5%. New bands touch
  one thing each; Jackpot is the one multi-stat exception.
- **Lane 20s** (was 25s). Press stays free; wheel odds do not read Hot
  Hand.
- **Double Down is the one wheel–dice link**: while live, banked Hot
  Hand points double (non-crit hits, by damage dealt, betrayal included).
  A crit still resets Hot Hand to 0; cap 4.5 / 60% band unchanged.

## Verification

- JUnit at the existing seams: `RouletteAbilityTest` (band cuts, equal
  18% odds, free gate-and-arm fire, stat-window membership, desc pin),
  `MeleePlanTest` (Double Down gain, betrayal banking, cap clamp, window
  expiry, crit reset), `CooldownsTest` (20_000 lane),
  `BalanceBudgetTest` (Cash Out +0.03 row), `ClassSwitchCleanupTest`
  (wheel sweep ids), full `./gradlew test`.
- Owed in game (client-visible round, per `AGENTS.md`): jar deployed to
  the live instance; reopen the picker with `/class select <player>`,
  spin Roulette, and grep that instance's `logs/latest.log` for
  `infusedclasses` or exceptions before trusting the change.
