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

Rotate switches your stance. Ready again after 8 seconds.

- **Gladius** (fast stance): you deal x1.15 damage and swing faster, but
  you also take x1.2 damage.
- **Scutum** (safe stance, the start stance): you get +3 armor and +1
  armor toughness (stronger armor), you move a little slower, and you
  deal x0.9 damage.

Only the current stance is active. When you change class, both stances
turn off.

### Bonus when you switch stance

- **Impetus** — when you switch to Gladius, your next hit deals x1.1
  extra damage. It works at any swing speed. It lasts 5 seconds. It is used
  once, then it is gone. If you switch stance again, you lose it.
- **Testudo** — when you switch to Scutum, you take x0.85 damage for
  1.5 seconds. Every hit in this time is weaker. It is not used up by one
  hit.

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
  multipliers multiply together. For example, Gladius damage and Impetus
  extra damage multiply.
- **Shields block everything.** A hit that a raised shield fully blocks
  gains nothing for either player: no Momentum, no critical hit roll.
  Bonuses you already have stay active.
- **Critical hits for everyone.** Any hit that lands has a 10% chance to
  be a critical hit for x1.25 damage, even with no class. The Gambler's
  Crooked Dice replaces these chances.
