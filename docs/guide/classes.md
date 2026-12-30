# Classes

There are three classes. When you pick a class, a card shows all its
abilities. This page keeps the numbers you need to choose an ability.
The card shows every number, including the exact amounts for Momentum
levels. This page explains what each ability does and which key you
press.

Words used on this page:

- A **passive** is always active while you have the class. You do not press
  a key for it.
- An **ability** is active when you press its key. Abilities use two
  keys: the **Signature** key and the **Ultimate** key. They are `R` and
  `V` by default. You can change them in the Minecraft controls
  settings; the names stay the same.
- After you use an ability, you must wait before you can use it again.
  This wait is a **cooldown**. The status display shows the time left.
- The attack bar above your hotbar shows your **swing charge**. A hit at
  full charge is strongest. A weaker hit earns less, by its charge: a hit
  at 65% charge earns 0.65 points.
- A **critical hit** is a stronger hit that deals extra damage.

## Juggernaut — fights close and hits hard

### Passive: Burden (always active)

You hit harder, but you swing slower. This is always active. You cannot
turn it off.

### Passive: Momentum (always active)

Momentum is a points bar. You gain points when your hits land, by their
swing charge: a hit at full swing charge gains 1 point, a hit at 65% charge gains
0.65 points. Being hit gains nothing.

- Maximum: 60 points.
- If you do not gain a point for 5 seconds, you lose 1.0 points per second.
- At 15, 30, and 45 points you reach a new level: **Steady**, **Braced**,
  and **Rooted**. Higher levels give more armor and more knockback
  resistance (you are pushed back less), but your movement speed goes
  down. The card shows the exact amounts.
- Momentum is not saved. It clears when you log out, die, or change class.

### Ability: Offload (Signature key)

Spend 5 Momentum. For 5 seconds you swing faster and move faster. Ready
again after 10 seconds.

If you have less than 5 Momentum, you see "Not enough Momentum" in chat.
Nothing is spent. If Offload is still waiting (on cooldown), nothing
happens and nothing is spent.

### Ability: Onslaught (Ultimate key)

Needs 10 Momentum. For 15 seconds, your hits deal x1.15 damage. Each
hit costs Momentum by its swing charge: up to 2 points at full charge,
less on weaker hits. You gain no new Momentum while Onslaught is
active. Onslaught ends after 15 seconds, or when your Momentum runs out —
whichever comes first. Ready again after 60 seconds.

If you have less than 10 Momentum, you see "Not enough Momentum" in chat.

## Legionary — sword and shield

A Legionary starts in the **Scutum** stance. Scutum is the safe stance.

### Stances (switch with Rotate, Signature key)

Rotate switches your stance. Nothing else happens when you switch. Ready
again after 8 seconds.

- **Gladius** (fast stance): you deal more damage and swing faster, but
  you take more damage.
- **Scutum** (safe stance, the start stance): you get more armor, you
  move a little slower, and you deal less damage.

Only the current stance is active. When you change class, both stances
turn off.

### Rank (Tiro, Optio, Centurion)

Your stance numbers grow with your rank. You start as a **Tiro**. Deal
melee damage to earn rank points:

- 1 point for every 10 damage you deal. Bonus damage counts too.
- Damage to monsters and players pays. Damage to animals and other
  peaceful mobs pays 0.

At 60 total points you become an **Optio**. At 200 points you become a
**Centurion**, and points stop. Each rank makes both stances stronger.
Rank changes apply at once, even in your current stance. There is no
message or sound when your rank changes.

If you deal no damage for 2 minutes, you start losing 1 point every
10 seconds. This can drop your rank. Points do not go down while you
are logged out. The status display shows your rank and points, for
example `Tiro · 50.0`.

Your rank and points are saved when you log out. Dying or changing class
starts you back at Tiro with 0 points.

| Stance | Rank | You deal | Speed | You take |
|--------|------|----------|-------|----------|
| Gladius | Tiro | x1.05 | +0.1 attack speed | x1.30 |
| Gladius | Optio | x1.15 | +0.3 attack speed | x1.20 |
| Gladius | Centurion | x1.22 | +0.4 attack speed | x1.10 |
| Scutum | Tiro | x0.85 | +1 armor, no toughness bonus, slower | x1.10 |
| Scutum | Optio | x0.9 | +3 armor, +1 toughness, slower | x1.0 |
| Scutum | Centurion | x0.95 | +4 armor, +2 toughness, slower | x0.92 |

### Ability: Aequilibrium (Ultimate key)

For 6 seconds: you deal x1.15 damage and get +3 armor. This works in both
stances, and your current stance still works during these 6 seconds.
Ready again after 50 seconds.

## Gambler — your hits depend on luck

### Passive: Crooked Dice (always active)

On a hit:

- 15% chance: a critical hit for x1.5 damage.
- 5% chance: a weak hit for x0.5 damage.

### Passive: Hot Hand (always active)

A hit that is not a critical hit adds Hot Hand points equal to its swing
charge. Each point adds +15% critical chance, up to 95%. A weak hit
counts too. A critical hit resets Hot Hand to 0. After 5 seconds without
a hit, you lose 1.0 points per second. Hot Hand is not saved. It clears
when you log out, die, or change class.

### Ability: Roulette (Signature key)

Spin once. The result lasts 10 seconds. Ready again after 25 seconds. A
spin costs nothing. Your health does not change.

| Result | Chance | Effect for 10 seconds |
|--------|--------|-----------------------|
| Edge | 25% | Your hits deal x1.25 damage |
| Ward | 25% | +2 armor |
| Haste | 25% | +0.02 move speed |
| Jackpot | 10% | Edge, Ward, and Haste together |
| Bust | 10% | Your hits deal x0.75 damage |
| Zero | 5% | Nothing happens |

### Ability: All In (Ultimate key)

For 15 seconds, your critical hits deal x1.75 damage. Ready again after
75 seconds. Your other dice chances do not change: weak hits stay weak,
and a critical hit still resets Hot Hand.

## Rules for every class

- **Hits earn by their charge.** Every hit that lands gains Momentum,
  rolls a critical hit, and costs Momentum during Onslaught, by its
  swing charge. Quick hits earn less, not nothing. Being hit gains
  nothing.
- **Bonuses multiply.** When two bonuses apply to the same hit, their
  multipliers multiply together. For example, Gladius damage and the
  Aequilibrium bonus multiply.
- **Shields block everything.** A hit that a raised shield fully blocks
  gains nothing for either player: no Momentum, no critical hit roll.
  Bonuses you already have stay active.
- **Critical hits for everyone.** Any hit that lands has a 10% chance to
  be a critical hit for x1.25 damage, even with no class. The Gambler's
  Crooked Dice replaces these chances.
