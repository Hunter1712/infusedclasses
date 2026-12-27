# Spec: Ponytail audit 02 — pause-safe clock, death protection, and three nits

Status: ready-for-agent

## Problem Statement

A whole-repo audit found six things worth fixing, one of which changes how the mod
plays for its default user.

Pausing a single-player world silently destroys class state. The mod times every
cooldown, window and grace off a monotonic wall clock, but vanilla stops ticking the
integrated server while the pause menu is open — the clock does not stop. On resume
the stack bleed folds every owed second into one tick, so a 30-second pause empties a
full Momentum bar, and the Offload window, the Testudo catch and the Rotate lock are
all gone. Vanilla never does this to potions or its own cooldowns.

A blow that a Totem of Undying turns into a 1 HP save is handled as an ordinary
landed hit. The victim is fed a Momentum stack for a hit that ended them, and the
stance, crit and chassis multipliers settle into the totem's fresh absorption shield,
chewing it; a bonus larger than that shield still kills through the save. Every real
killing blow is already handled as state-only, but a totem save never looks like one
from the hit hook's side.

The picker's Rotate line sells Scutum as free armor — +3 armor, +1 toughness, a
hair slower — and never says it hits 10% softer. Scutum is the stance every Legionary
starts in, and the picker is the only place the game explains it, so the class's
central trade-off is invisible where it matters most.

Three smaller things: the 26.3 jar ships a 12 KB image nothing references; the
picker's page dots show the previous page's dot for one frame after a page change;
and the status snapshot converts a class id to text when it is already text.

## Solution

Give the mod the world's own clock, teach the hit hook to recognise a death-protection
save, and clear the three nits.

- The server clock becomes the running world's game time, in millis at vanilla's
  50 ms tick. It is still monotonic, and it now freezes with the world, so a pause
  costs the player nothing and a lag spike pays back only the seconds the world
  actually advanced. The client's countdown clock moves to the same source so the two
  sides agree across a resume.
- A hit that a totem saved is routed down the branch every killing blow already takes:
  the plan still moves the attacker's state and plays the crit cue, and the settle and
  the victim's own bar are left alone — no second helping of damage against a player
  the game just decided should live.
- Scutum's picker line names the damage multiplier it already applies.
- The stray image goes; the dots refresh before the frame that draws them; the
  redundant conversion goes.

## User Stories

1. As a single-player Juggernaut, I want my Momentum bar to survive a pause, so that checking my keybinds or answering the door does not throw away the bar I built up.
2. As a single-player Legionary, I want my Offload window and my stance's flip buff to still be live after a pause, so that the press I made just before pausing still pays.
3. As a single-player Legionary, I want my Rotate lock to still be cooling after a pause, so that the mod's timers behave like potions and vanilla cooldowns do.
4. As a single-player Gambler, I want my All In and Roulette windows to survive a pause, so that a big press is not wasted by a menu.
5. As a player on a laggy server, I want the Momentum bleed to pay back only the time the world actually ran, so that a tick stall does not empty my bar in a single tick.
6. As a server admin running `/tick freeze`, I want class timers to freeze with the world, so that a frozen world is genuinely frozen.
7. As a player who presses Escape mid-fight, I want to come back to the fight state I left, so that pausing is never a way to lose and never a way to cheat.
8. As a player fighting someone holding a Totem of Undying, I want the totem to actually save them, so that a kill I did not earn cannot be taken anyway by a crit.
9. As a player holding a Totem of Undying, I want the totem's absorption shield to stay mine, so that the item delivers the full save I bought.
10. As a player who just consumed a totem, I want my Momentum bar not to gain a stack from the blow that would have killed me, so that a near-death does not pay out like a clean hit.
11. As a player who lands a totem-forcing blow, I want my own earned state — Momentum, Streak, the Onslaught price, the Impetus spend, the crit cue — to still move exactly once, so that a blow that did its job is rewarded like one.
12. As a player in a crowded fight, I want a totem save on a mob (a fox, a wolf, a pet holding one) to behave the same way, so that the rule is about death protection and not about players.
13. As a Legionary reading the picker, I want Scutum's card line to name the damage it gives up, so that I choose a stance knowing both halves.
14. As a player switching to Scutum mid-fight, I want the softer hit to be expected rather than a surprise, so that I trust the card.
15. As the mod author, I want the picker copy generated from the constant that drives the behaviour, so that the line cannot drift from the stance again.
16. As a player on 26.3, I want the jar to contain only what the mod references, so that the download is honest about its size.
17. As a player paging through the picker, I want the dots to match the page I am on as soon as I get there, so that the navigation reads as one gesture instead of a glitch.
18. As the mod author, I want the status snapshot to build from values it already has, so that the wire path stays free of conversions that do nothing.
19. As the maintainer of two version modules, I want the death-protection fix to live in one shared place, so that the versions cannot disagree about it.
20. As a reviewer, I want the clock change recorded as a decision with its consequences, so that the earlier "monotonic wall clock" choice is visibly reversed rather than quietly contradicted.
21. As a reviewer, I want the mixin target proven against both supported versions, so that a version bump cannot silently break the totem routing.
22. As a player, I want nothing else about the three classes to change, so that this round ships as a fix and not as a rebalance.

## Implementation Decisions

### The clock (finding 1)

- The entry's clock source becomes the running server's overworld game time,
  expressed in millis at vanilla's 50 ms tick. Nothing else reads a clock: the "one
  clock" rule stands.
- The running server is captured once when a server starts and released when it
  stops; a read outside that window answers zero, which no decision does.
- The client's HUD elapsed clock moves to the client level's game time, so a paused
  client and a paused server agree about how much of a countdown is left. The HUD
  keeps interpolating locally from the snapshot's receipt time; only the source of
  "since when" changes.
- No decision module changes. `PlayerRuntime.state(now)`, the lane reads, the windows,
  the bleed and the cooldowns keep taking `now` as a parameter; this is an adapter-only
  change and the existing decision tests keep their meaning untouched.
- Accepted consequences, to be written down: timers now advance in world ticks, so
  `/tick freeze` and a reduced tick rate slow them exactly as they slow the world; a
  lag spike makes the world clock fall behind rather than jump, so the stack bleed's
  catch-up pays back only elapsed world seconds; a cooldown that was cooling when the
  world paused is still cooling on resume.
- This reverses a decision recorded in the changelog ("monotonic millis, so a clock
  step can neither expire a cooldown early nor freeze one"). The round owes a new ADR
  at the next free number recording the reversal, its reason (a paused world is not
  running, so wall time is the wrong unit) and the consequences above, plus a
  changelog entry for the release that ships it.

### Death protection (finding 2)

- The mod learns about a totem save at the vanilla seam it already mixes into: for the
  duration of one damage call, record whether `checkTotemDeathProtection` answered
  true. The flag is cleared at the head of every damage call, so it cannot leak into a
  later, unrelated hit.
- It is exposed the way the mod exposes every other vanilla field it needs — a small
  accessor interface implemented by the mixin and read through a static cast, matching
  the swing-charge and class accessors.
- The melee hook treats a totem-saved hit as lethal: the plan resolves as it does for
  any hit (state movements and the crit cue), and the victim feed, the settle and
  anything else that prices further damage stay off. The hook already has that branch;
  this is one more condition feeding it, not a new decision module.
- The flag is per entity, not per player, so a mob's totem counts.
- The implementation lives in the shared source set. Both supported versions carry the
  same `damage` entry and the same `checkTotemDeathProtection` signature (confirmed by
  reading both merged jars), so one implementation serves both; `tools/mixin-targets.sh`
  is run after the build to resolve the new target.
- No new seam: the lethal branch already exists and is exercised by every real kill.

### Rotate copy (finding 3)

- Scutum's clause names its melee-dealt multiplier beside its armor, toughness and
  weight, generated from the same constant the hook applies.
- The Legionary copy test gains the assertion beside its Gladius number assertions.

### Nits (findings 4–6)

- Delete the unreferenced image from the 26.3 resources; nothing is added to replace
  it and the jar's manifest icon stays as it is.
- Refresh the picker's dot labels before the widget pass draws them, in both version
  screens.
- Drop the redundant conversion in both version payloads; the id is already a string.

## Testing Decisions

- A good test here drives one pure decision through its public seam and asserts on the
  answer, with no Minecraft object and no mock — the shape every existing decision test
  already has.
- The copy change is covered by the existing Legionary copy test, which already pins
  the generated Rotate line's Gladius numbers; the Scutum deal multiplier joins them.
- No new seam is needed and none is added. The ideal number of seams is zero new here:
  every remaining change is an adapter, a render order or an asset, and this repo
  verifies adapters in game rather than in JUnit (no game objects in the test suite).
- No test is added for the clock source, the totem routing, the dot order or the
  removed conversion. The clock decision is "which value the entry passes"; the pure
  modules already prove that the same `now` freezes everything, and the existing
  catch-up and cooldown tests stay valid unchanged because they pass `now` explicitly.
- In-game verification, per the repo's adapter rule: pause and resume a single-player
  world with a partially full Momentum bar and a live Offload window (bar keeps its
  stacks, window survives, Rotate lock survives); force a totem save with a Juggernaut
  swing (victim's absorption untouched by the settle, victim's bar unchanged, attacker
  state moves once, crit cue plays once); read the Rotate card (Scutum names the
  downside); page the picker (the dot switches on the same frame).
- The build and both module test suites stay green, and `tools/mixin-targets.sh`
  resolves the new target after the shared mixin is added.

## Out of Scope

- Everything the audit checked and found healthy: the settle's mitigation arithmetic,
  the crit bands, lane ownership, class-switch cleanup, server-side validation of
  client input, per-player state lifetimes.
- Any balance change. The three classes' numbers are untouched.
- The two version modules' duplicated adapters; ADR-0033 pays for that deliberately.
- HUD layout, card layout and the picker's visual design.
- The working tree's file modes (the wrapper and tool scripts running without their
  exec bit locally); that is a local environment matter.

## Further Notes

- Finding mapping: 1 clock / 2 death protection / 3 Rotate copy / 4 stray asset /
  5 dot order / 6 payload conversion.
- The totem finding is the one item not observed in game; it was derived from the
  event's own delivery rule (the damage event fires for any survivor) and from the
  totem path in both merged jars. The manual check above is the first time it should be
  seen, and a Juggernaut swing is the cheapest way to see it because its chassis
  multiplier applies to every hit.
- The totem's absorption pool is large (ten hearts at the level the totem applies), so
  the visible symptom in the common case is a chewed shield, not a death. The check
  should read absorption before and after, and the bar, not just survival.
- The clock change touches a recorded decision, so the ADR is part of the round rather
  than a follow-up; `tools/doc-flags.sh` will flag the changelog either way.
