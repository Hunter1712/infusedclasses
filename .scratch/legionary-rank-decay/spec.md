# Legionary rank earning rework — locked spec

Decided by grill-with-docs (2026-12-29); supersedes the earning rule in
`.scratch/legionary-rank/spec.md` and ADR-0039 point 2. Terms in `GLOSSARY.md`
(**Legionary rank**); implementation records the move in ADR-0040.

Status: done

## Problem Statement

As a Legionary player, rank points today come only from your direct melee
killing blow (`max(1, floor(maxHealth / 20))` for a monster, 5 for a player).
Doing 90% of the fighting and letting someone else land the kill pays 0, so
the climb feels arbitrary, kill-stealing decides progress, and rank is the
only earner in the mod that does not follow damage dealt — Momentum and Hot
Hand both earn by damage dealt (ADR-0038). Killing blows are the worst moment
to measure: they also land through the saved-pool path and skip the settle.

## Solution

Rank points follow damage dealt, like every other earner:

- 1 point per 10 damage dealt by direct melee, fractions kept inside (4
  damage = 0.4 points held; the HUD shows points held to one decimal). Bonus damage
  counts on ordinary hits (crit x1.25, oath, stance mults): a stronger rank
  deals more, so it earns faster — kept deliberately. A killing blow earns
  by its pool lost, like every other earner (ADR-0038/0040); the settle
  bonus itself pays nothing extra.
- Gates move to the new pace: **Optio at 60 total points, Centurion at 200**,
  where points stop. Roughly 5 minutes of active fighting to Optio, 15 to
  Centurion with an iron sword.
- Targets: damage to monsters and players pays; damage to animals, neutrals
  and ambient pays 0. A hit fully eaten by a raised shield deals 0 damage and
  pays 0 points, like Momentum.
- **Decay:** after 2 minutes with no damage dealt, lose 1 point every 10
  seconds. Decay can drop ranks (Optio 60 back to Tiro). No decay while
  logged out; points save as they were, and the 2-minute grace restarts on
  login.
- **Silent:** no chat message and no sound on rank-up or rank-down. The HUD
  is the only signal.
- **Persistence unchanged:** rank and points survive logout; death and a
  class change still wipe to Tiro 0 (full wipe, re-confirmed in the grill).
- **HUD:** rank name, dot, points held to one decimal — `Tiro · 50.0`, `Centurion · 200.0`
  at the top. Same shape every rank, no MAX word.

## User Stories

1. As a Legionary, I want rank points for every point of damage I deal, so
   that fighting well always moves my climb even when someone else lands the kill.
2. As a Legionary, I want small hits to count fractionally, so that no damage
   I deal is silently wasted under a whole-point threshold.
3. As a Legionary, I want bonus damage on ordinary hits (crits, oath) to
   count toward rank, so that my best hits are rewarded the most; a killing
   blow banks by pool lost like every other earner.
4. As a Legionary, I want damage to monsters and players to pay, so that the
   climb works in both PvE and PvP.
5. As a Legionary, I want damage to animals and neutrals to pay nothing, so
   that I cannot rank up by farming cows instead of fighting.
6. As a Legionary, I want a shield-blocked hit to pay nothing, so that the
   rule matches what the hit actually dealt.
7. As a Legionary, I want Optio to open at 60 points of damage dealt, so
   that the first rank takes about 5 minutes of active fighting.
8. As a Legionary, I want Centurion to open at 200 points, so that the full
   climb takes about 15 minutes of fighting.
9. As a Legionary, I want points to stop at 200, so that there is nothing to
   grind past the top rank.
10. As a Legionary, I want stronger ranks to earn faster because they deal
    more damage, so that ranking up is itself a reward.
11. As a Legionary, I want my points to decay 1 per 10 seconds after 2 idle
    minutes, so that an old rank must be kept by fighting.
12. As a Legionary, I want decay to be able to drop me below a gate, so
    that Optio 60 can fall back to Tiro when I stop fighting.
13. As a Legionary, I want no decay while I am logged out, so that taking a
    break does not punish my saved rank.
14. As a Legionary, I want the 2-minute grace to restart on login, so that
    returning starts the decay clock fresh.
15. As a Legionary, I want death to wipe my rank to Tiro 0, so that dying
    still costs the climb (kept deliberately, not softened).
16. As a Legionary, I want a class change to wipe my rank, and switching
    back to start at Tiro, so that rank stays a Legionary-only climb.
17. As a Legionary, I want my rank and points saved across logout exactly,
    so that Optio 137 returns as Optio 137.
18. As a Legionary, I want rank-up and rank-down to be silent, so that the
    HUD is my only signal and chat stays quiet.
19. As a Legionary, I want the HUD to read `Tiro · 50.0` (rank, dot, points
    held), so that the number means the same thing at every rank.
20. As a Legionary, I want the top rank to read `Centurion · 200.0`, so that
    the HUD shape is consistent where MAX would end it.
21. As a Legionary, I want rank changes to apply the stance numbers at once,
    so that earning back a rank restores the stronger stance immediately.
22. As a Legionary, I want the picker card to name the 60/200 gates, so
    that the card promises match the damage rule.

## Implementation Decisions

- **Earning moves into the melee plan.** The plan already computes damage
  dealt (normal hit: landed estimate × combined mult; killing blow: pool
  lost — ADR-0038). Rank points are `dealt / 10` when the victim is a paying
  target, else 0. The plan decides the class gate (Legionary only); the hook
  decides the target value, as today.
- **Target classification stays in the hook:** player or hostile monster
  pays; `Enemy` minus `NeutralMob` (animals, neutrals, ambient pay 0).
  Spawner monsters count, as today. The old per-kill values
  (`pointsForMonsterKillingBlow`, `PLAYER_KILL_POINTS`) are deleted.
- **Points are fractional internally.** The persisted total and the runtime
  mirror keep fractions: the NBT key stores a double, the wire carries a
  double, the HUD shows the whole part. Saving mid-fight never loses a
  fraction. Gates compare against the fractional total (60.0 / 200.0).
- **Decay is a tick rule on the Legionary's tick, not a stack bleed.** The
  runtime stamps the last damage dealt; past the 2-minute grace the applier
  removes 1.0 point per 10 seconds of idle time, all owed time at once,
  floored at 0 and capped at 200. Writing the decayed total back to the
  persisted choice keeps relog exact. Rank-downs change stance numbers on
  the next tick through the existing family.
- **Death and class change stay full wipes** through the existing paths
  (respawn copy resets; accepted pick resets persisted and runtime). No
  offline decay: the grace stamp is session state, so relog restarts it.
- **Silent** — no announcement on any rank change, up or down. The HUD text
  is the only announcement: `<Rank> . <points held to one decimal>`, top rank
  `Centurion · 200.0`.
- **Copy follows the table:** rank gates in picker copy build from the
  rank constants (60/200), never literals.

## Testing Decisions

- Good tests assert behavior through the public seams, never internals:
  the pure rank table (gates at 60/200, HUD words), the melee plan (damage
  dealt banks `dealt/10`, non-paying victims bank 0, shield-eaten hits bank
  0, bonus damage counts), the runtime seed/bank/decay arithmetic
  (fractional banking, grace boundary at 120s, 1-per-10s bleed, gate
  crossing both ways), persisted round-trip including fractions, and the
  wire round-trip with a fractional total.
- Seams under test (highest first): `MeleePlan` (one test file covers
  earning), `LegionaryRank` table + HUD words, `PlayerRuntime`/`AbilityState`
  seed-bank-decay, `PlayerClasses` persistence/reset, `PlayerStatusPayload`
  codec, `StatusHud` rank line.
- Prior art: `LegionaryRankTest`, `MeleePlanTest`, `PlayerClassStateTest`,
  `StatusHudTest`, `ProtocolTest` already pin these seams from the
  killing-blow round; they are rewritten in place, not duplicated.

## Out of Scope

- Stance numbers per rank (the Optio/Tiro/Centurion matrix) — unchanged.
- Death/class-change wipe semantics — unchanged (full wipe kept).
- Non-Legionary rank systems, leaderboards, or cross-player rank display.
- Chat announcements or sounds for rank changes — explicitly rejected.
- Offline decay — explicitly rejected.

## Further Notes

- Supersedes ADR-0039 point 2 (earning rule) when implemented; the
  implementation records the move in a new ADR (next free number) and
  updates `GLOSSARY.md` (**Legionary rank**, **Stack** avoid-list,
  **Melee plan**), the guide pages, and the CHANGELOG in the same round.
- In-game hand checks still owed on the live instance (spear thrust,
  shield-eaten hit) carry over to this round's verification.
