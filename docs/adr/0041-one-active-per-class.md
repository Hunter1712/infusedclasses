# ADR-0041: One active skill per class, on the V bind

Status: accepted

## Context

Each class carried two pressable actives: a Signature skill on `R` and an
Ultimate on `V`. Coming up with a second skill per class was hard, and
balancing the pair was harder: the three ultimates (Onslaught,
Aequilibrium, All In) were all the same shape — a timed window buff — while
the three signatures *were* each class's identity (Offload spends the
Momentum bar, Rotate switches stance, the Roulette wheel is the Gambler's
play). Two skills per class meant every new class needed two designs and
every balance pass tuned two cooldowns.

## Decision

1. **One Active per class.** Actives are pressable skills; passives are
   unchanged, since they need no press. Each class keeps one Active:
   Juggernaut keeps Offload, Legionary keeps Rotate, Gambler keeps
   Roulette for now. A new Gambler skill may replace Roulette later; that
   is a separate decision, not this one.
2. **The V bind stays; the R bind goes.** The one key keeps the
   `ultimate` key id so existing keybindings survive, and the words
   Signature and Ultimate retire with the two-slot vocabulary — player
   copy and the controls label say "skill"; only the key id keeps the
   old word. The slot wire carries nothing: `SlotPayload` is an empty
   intent whose strict codec rejects any byte, so a stale client's
   slot name fails decode instead of firing. A classless press fires
   nothing.
3. **Kept skills keep their numbers.** Offload pays the same 5 Momentum
   on the same 10s lane; Rotate keeps its 8s lock; Roulette keeps its
   bands and 25s lane. Only the bind changes.
4. **The ultimates are deleted fully** — code, lanes, roster rows, card
   copy, HUD rows, and their tests: Onslaught (with its Momentum price,
   drained-window ends, and the no-feed rule while live), Aequilibrium
   (with the oath lane and plate family), All In (with the ×1.75 crit
   window). Momentum is now earned on every hit, and crits always pay the
   crit rule's own mult.

## Consequences

- `Slot`/`BindMorph.Shape` collapse to the one value each class already
  carried; nothing walks slots, and a second skill is a roster-row
  question, not a bind question.
- The Momentum reserve above the last checkpoint (45.0) now has a single
  spender: Offload's flat price. Past 45.0 the bar stays Rooted and the
  reserve is headroom, not a second skill's fuel.
- ADR-0016's two binds, ADR-0026's printed fallbacks, and ADR-0029's slot
  walk are superseded in what they describe: one bind, one row, no
  fallback. The roster row still owns lane, word, riders, fanfare and
  fire, and that stands.
- The status wire keeps every lane field; deleting the dead lanes is a
  protocol break with everything else in this change, but nothing reads
  them, so they stay until a wire-shape pass.
