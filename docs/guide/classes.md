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
- A **full-charge hit** is a hit with a fully charged attack. The attack
  bar above your hotbar shows the charge; it is full when the bar is
  complete. Quick repeated clicks are not full-charge hits.
- A **critical hit** is a stronger hit that deals extra damage.

## Juggernaut — fights close and hits hard

### Passive: Burden (always active)

You hit harder, but you swing slower. This is always active. You cannot
turn it off.

### Passive: Momentum (always active)

Momentum is a points bar. You gain 1 point when your full-charge hit lands,
and 1 point when you take a hit.

- Maximum: 60 points.
- If you do not gain a point for 5 seconds, you lose 1 point per second.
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
landed full-charge hit costs 2 Momentum. You gain no new Momentum while
Onslaught is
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

On a full-charge hit:

- 15% chance: a critical hit for x1.5 damage.
- 5% chance: a weak hit for x0.5 damage.

### Passive: Streak (always active)

A full-charge hit that is not a critical hit adds +15% critical chance. A
weak hit counts too. A critical hit resets it to 15%. It cannot go above
95%. You reach 95% after 6 full-charge hits in a row that are not
critical hits. Streak is not saved. It clears when you log out, die, or
change class.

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
and a critical hit still resets Streak.

## Rules for every class

- **Your hits must be full-charge.** Only your full-charge hits gain
  Momentum, roll a critical hit, and cost Momentum during Onslaught.
  Your quick hits gain nothing and cannot be critical hits. But when
  another player hits you, a Juggernaut gains Momentum from any damaging
  hit, at any speed.
- **Bonuses multiply.** When two bonuses apply to the same hit, their
  multipliers multiply together. For example, Gladius damage and Impetus
  extra damage multiply.
- **Shields block everything.** A hit that a raised shield fully blocks
  gains nothing for either player: no Momentum, no critical hit roll.
  Bonuses you already have stay active.
- **Critical hits for everyone.** A full-charge hit has a 10% chance to be
  a critical hit for x1.25 damage, even with no class. The Gambler's
  Crooked Dice replaces these chances.
