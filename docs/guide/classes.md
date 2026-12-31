# Classes

There are three classes. The card in the picker shows each class's
abilities with their numbers (for Legionary rank, the starting numbers
and gates; top-rank numbers are in this guide). This page explains what
each ability does. For points, stances, and what is saved, see
[Stances and passives](stances-passives.md).

- A **passive** is always active. You do not press a key for it.
- An **ability** is active when you press its key. Every class uses the
  one skill key, `V` by default. You can change it in the controls settings.
- After you use an ability, you wait before you can use it again. This
  wait is a **cooldown**. The status display shows the time left.
- A **critical hit** is a stronger hit that deals extra damage.

## Juggernaut

### Passive: Bulwark (always active)

You start armored: +2 armor and +1 toughness. But you walk and swing a
little slower. This is always active. You cannot turn it off.

### Passive: Momentum (always active)

Juggernaut's points bar. See [Stances and passives](stances-passives.md)
for how it is gained, lost, and saved.

### Ability: Charge (skill key)

Spend 15 Momentum. For 6 seconds you run faster. Ready again after
12 seconds. Spending also loses the damage and armor those points were
giving you, until you earn them back.

If you have less than 15 Momentum, nothing happens and nothing is spent.
Your Momentum bar on screen shows your count. If Charge is still waiting
(on cooldown), nothing happens and nothing is spent.

## Legionary

A Legionary starts in the **Scutum** stance. Scutum is the safe stance.

### Stances (switch with Rotate, skill key)

Rotate switches your stance. Nothing else happens when you switch. Ready
again after 3 seconds.

- **Gladius** (fast stance): you deal more damage and swing faster, but
  you take more damage.
- **Scutum** (safe stance, the start stance): you get more armor, you
  move a little slower, and you deal less damage.

Only the current stance is active. When you change class, both stances
turn off.

### Rank (Tiro, Miles, Hastatus, Princeps, Centurion)

Your good stance numbers grow with your rank, from **Tiro** to
Centurion. The picker card shows the Tiro numbers and the points each
rank needs. Gates, decay, top-rank numbers, and what is saved: see
[Stances and passives](stances-passives.md).

## Gambler

### Passive: Crooked Dice (always active)

On a hit:

- 15% chance: a critical hit for x1.4 damage.
- 5% chance: a weak hit for x0.5 damage.

### Passive: Hot Hand (always active)

A hit that is not a critical hit adds Hot Hand points by the damage
it dealt: 1 point per 10 damage. Each point adds +8% critical chance,
up to 55%. A weak hit counts too. A critical hit resets Hot Hand to 0. After 5 seconds without
a hit, you lose 1.0 points per second. Hot Hand is not saved. It clears
when you log out, die, or change class.

### Ability: Roulette (skill key)

Spin once. The result lasts 10 seconds. Ready again after 20 seconds. A
spin costs nothing. Your health does not change. No result makes you
weaker.

The card in the picker lists every result, its chance, and its effect.

## Rules for every class

- **Hits earn by damage dealt.** Every hit that lands gains Momentum
  (1 point per 10 damage) and rolls a critical hit. Quick weak hits earn
  less, not nothing. Being hit gains nothing.
- **Bonuses multiply.** When two bonuses apply to the same hit, their
  multipliers multiply together. For example, Gladius damage and a
  critical hit multiply.
- **Shields block everything.** A hit that a raised shield fully blocks
  gains nothing for either player: no Momentum, no critical hit roll.
  Bonuses you already have stay active.
- **Critical hits for everyone.** Any hit that lands has a 10% chance to
  be a critical hit for x1.25 damage, even with no class. The Gambler's
  Crooked Dice replaces these chances.
