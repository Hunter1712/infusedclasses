# ADR-0046: Minimal picker and player docs

Status: accepted

## Context

The picker repeated itself: a tagline under each class name, a subtitle
line above the card, and a footer line under the dots, all saying what
the title, the class name, and the labelled Select button already say.
The guide repeated the same facts in several pages and carried exact
number tables that drifted from the generated card copy (ADR-0045
numbers were still stale in the guide and the store listing).

## Decision

1. **Bare picker chrome.** The tagline is deleted as data
   (`ClassDefinition` carries no tagline), along with the picker
   subtitle and footer lines. The card body lines, title, arrows, dots,
   and Select button stay.
2. **Player docs point, not repeat.** Each topic has one home in the
   guide; other pages link to it. The exact rank and Roulette tables
   leave the guide: the in-game card, generated from the same
   constants, shows the Roulette bands and the abilities' numbers
   (ADR-0036); for rank it shows the gates and the Tiro stance
   numbers, so the guide keeps the full per-rank stance numbers in
   prose. The store
   listing stays complete on its own.
3. **Internal docs sync, not shrink.** Wrong facts are fixed (stale
   `.scratch` statuses, glossary entries for deleted picker elements);
   ADR history and done specs stay.

## Consequences

- Adding a class needs no tagline; card copy is name plus detail lines.
- Guide numbers that remain (costs, cooldowns, thresholds) are checked
  against the code constants when they change.
