# Classes

There are three classes. The card in the picker shows every ability with
its exact numbers. This page explains what each ability does. For points,
stances, and what is saved, see [Stances and passives](stances-passives.md).

- A **passive** is always active. You do not press a key for it.
- An **ability** is active when you press its key. Every class uses the
  one skill key, `V` by default. You can change it in the controls settings.
- After you use an ability, you wait before you can use it again. This
  wait is a **cooldown**. The status display shows the time left.

## Juggernaut

### Passive: Bulwark (always active)

You start armored: +2 armor and +1 toughness. But you walk and swing a
little slower. This is always active. You cannot turn it off.

### Passive: Momentum (always active)

A points bar, max 60. You gain 1 point per 10 damage your hits deal.
Every point makes your hits hit harder, gives armor, and stops knockback.
See [Stances and passives](stances-passives.md) for how it is gained,
lost, and saved.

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

Your good stance numbers grow with your rank. You start as a **Tiro**. Deal
melee damage to earn rank points:

- 1 point for every 10 damage you deal. Bonus damage counts too.
- Damage to monsters and players pays. Damage to animals and other
  peaceful mobs pays 0.

You become a **Miles** at 50 total points, a **Hastatus** at 100, a
**Princeps** at 150, and a **Centurion** at 200, and points stop. Each
rank grows the good numbers by the same step. The bad points never get
smaller. Rank changes apply at once, even in your current stance. There is no
message or sound when your rank changes.

If you deal no damage for 30 seconds, you start losing 1 point every
30 seconds. This can drop your rank. Points do not go down while you
are logged out. The status display shows your rank and points, for
example `Miles · 50.0`.

Your rank and points are saved when you log out. Dying or changing class
starts you back at Tiro with 0 points.

The card in the picker shows the exact number for every rank and stance.
See [Stances and passives](stances-passives.md) for what is saved.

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
