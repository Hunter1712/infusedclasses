# ADR-0044: Gambler Roulette rework — casino bands, Bust deleted, Double Down

Status: accepted

## Context

ADR-0041 deleted All In and kept Roulette as the Gambler's one Active with
its old numbers: a free 25s spin over six bands (Edge, Ward, Haste,
Jackpot, Bust, Zero). Juggernaut (ADR-0042) and Legionary (ADR-0043) then
got full reworks; the Gambler was the last class on its placeholder skill.
The kept wheel had two flaws players could feel: Bust (10%) cut melee
damage for 10 seconds, so a free voluntary press could punish the spinner,
and the bands had no casino identity beyond their names — the wheel was a
random stat table next to a dice class.

## Decision

1. **Seven casino bands, one effect each (Jackpot excepted).** High Roller
   (18%) melee dealt x1.3, Bodyguard (18%) +3 armor, Cash Out (18%) +0.03
   move speed, Iron Chips (18%) +0.5 knockback resistance, Double Down
   (18%) Hot Hand gain x2, Jackpot (5%) damage + armor + speed, Zero (5%)
   nothing. New bands touch one thing; Jackpot remains the one multi-stat
   band. Sizes are a mild step up from the old Edge x1.25 / Ward +2 /
   Haste +0.02.
2. **Bust is deleted; Zero stays.** No band weakens the spinner. Bust's
   10% spreads to the five single bands: they sit at an equal 18% each,
   Jackpot drops from 10% to 5%, Zero keeps 5%.
3. **Lane 20s, window 10s.** The wheel's own clock shortens from 25s; the
   outcome window is unchanged. The press stays free and the odds do not
   read Hot Hand.
4. **Double Down is the one wheel–dice link.** While it is live, banked
   Hot Hand points double (still by damage dealt, betrayal included). A
   crit still resets Hot Hand to 0, the 60% band cap stands, and betrayal
   stays fixed at 5%.

## Consequences

- `RouletteAbility` gains an Iron Chips window modifier (the window
  family's full set grows with it, so sweep-off cannot drift) and a
  `hotHandGainMult` read the melee plan applies to the Hot Hand bank.
- Removing Bust and raising Edge retires the only negative deal mult on
  the wheel; expected in-window damage rises and is pinned by the band,
  odds and desc tests. The movement budget row moves from Haste +0.02 to
  Cash Out +0.03 (`BalanceBudgetTest`).
- Crooked Dice bands, betrayal and Hot Hand's base rules (ADR-0037/0038)
  stand unchanged. Supersedes ADR-0041 point 3's Gambler numbers only.
