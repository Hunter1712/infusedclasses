# Classes

There are three classes. When you pick a class, a card shows all its
abilities. This page keeps the numbers you need to choose an ability.
The card shows every number, including the exact amounts for Momentum.
This page explains what each ability does and which key you
press.

Words used on this page:

- A **passive** is always active while you have the class. You do not press
  a key for it.
- An **ability** is active when you press its key. Every class uses the
  one skill key. It is `V` by default. You can change it in the Minecraft
  controls settings; the name stays the same.
- After you use an ability, you must wait before you can use it again.
  This wait is a **cooldown**. The status display shows the time left.
- The attack bar above your hotbar shows your **swing charge**. Points
  come from the damage your hits deal: 1 point per 10 damage.
- A **critical hit** is a stronger hit that deals extra damage.

## Juggernaut — fights close and hits hard

### Passive: Bulwark (always active)

You start armored: +2 armor and +1 toughness. But you walk and swing a
little slower. This is always active. You cannot turn it off.

### Passive: Momentum (always active)

Momentum is a points bar. You gain 1 point per 10 damage your hits deal.
Being hit gains nothing.

- Maximum: 60 points. Every point makes your hits hit harder, gives you
  armor, and stops knockback. At 60 points your hits deal x1.3 damage.
- If you do not gain a point for 5 seconds, you lose 1.0 points per second.
- Momentum is not saved. It clears when you log out, die, or change class.

### Ability: Charge (skill key)

Spend 15 Momentum. For 6 seconds you run faster. Ready again after
12 seconds. Spending also loses the damage and armor those points were
giving you, until you earn them back.

If you have less than 15 Momentum, nothing happens and nothing is spent.
Your Momentum bar on screen shows your count. If Charge is still waiting
(on cooldown), nothing happens and nothing is spent.

## Legionary — sword and shield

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

| Stance | Rank | You deal | Speed | You take |
|--------|------|----------|-------|----------|
| Gladius | Tiro | x1.05 | +0.1 attack speed | x1.30 |
| Gladius | Miles | x1.1125 | +0.2 attack speed | x1.30 |
| Gladius | Hastatus | x1.175 | +0.3 attack speed | x1.30 |
| Gladius | Princeps | x1.2375 | +0.4 attack speed | x1.30 |
| Gladius | Centurion | x1.30 | +0.5 attack speed | x1.30 |
| Scutum | Tiro | x0.85 | +1 armor, no toughness bonus, slower | x1.10 |
| Scutum | Miles | x0.85 | +2 armor, +0.5 toughness, slower | x1.0375 |
| Scutum | Hastatus | x0.85 | +3 armor, +1 toughness, slower | x0.975 |
| Scutum | Princeps | x0.85 | +4 armor, +1.5 toughness, slower | x0.9125 |
| Scutum | Centurion | x0.85 | +5 armor, +2 toughness, slower | x0.85 |

## Gambler — your hits depend on luck

### Passive: Crooked Dice (always active)

On a hit:

- 15% chance: a critical hit for x1.5 damage.
- 5% chance: a weak hit for x0.5 damage.

### Passive: Hot Hand (always active)

A hit that is not a critical hit adds Hot Hand points by the damage
it dealt: 1 point per 10 damage. Each point adds +10% critical chance,
up to 60%. A weak hit counts too. A critical hit resets Hot Hand to 0. After 5 seconds without
a hit, you lose 1.0 points per second. Hot Hand is not saved. It clears
when you log out, die, or change class.

### Ability: Roulette (skill key)

Spin once. The result lasts 10 seconds. Ready again after 20 seconds. A
spin costs nothing. Your health does not change. No result makes you
weaker.

| Result | Chance | Effect for 10 seconds |
|--------|--------|-----------------------|
| High Roller | 18% | Your hits deal x1.3 damage |
| Bodyguard | 18% | +3 armor |
| Cash Out | 18% | +0.03 move speed |
| Iron Chips | 18% | +0.5 knockback resistance |
| Double Down | 18% | Hot Hand points build two times faster |
| Jackpot | 5% | High Roller, Bodyguard, and Cash Out together |
| Zero | 5% | Nothing happens |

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
