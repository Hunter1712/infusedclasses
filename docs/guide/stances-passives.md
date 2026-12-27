# Stances and passives

This page explains how passives and stances work: how you gain bonuses, how
you spend them, and what is saved when you log out.

- A **passive** is always active while you have the class. You do not press
  a key for it.
- A **stance** is a form you switch between. Only the current stance is
  active.
- The class card in the picker shows the exact numbers. You gain and spend
  points from the same numbers, so the card and the game always agree.

## Momentum (Juggernaut passive)

Momentum is a points bar, from 0 to 60.

- **Gain points by swing charge** when your hit lands on another player:
  up to 1 point at full charge, less on weaker hits (a hit at 65% charge
  gains 0.65 points).
- Being hit gains nothing.
- A hit that a raised shield fully blocks gives no points.
- If you gain no point for 5 seconds, you lose 1.0 points per second.
- At 15, 30, and 45 points you reach a level: **Steady**, **Braced**, and
  **Rooted**. A higher level gives more armor and more knockback
  resistance, but less move speed. The card shows the exact amounts.
  Points above 45 keep the Rooted level. You can spend those points with
  your abilities.
- When your points go below a level, you lose that level's bonus at once.
- Offload spends 5 points and keeps any left over. Onslaught needs 10
  points to start, and each hit costs by its charge (up to 2 points at
  full charge) while it is active. While Onslaught is active, you gain
  no new points.

Momentum is **not saved**. It clears when you log out, when you die, and
when you change class.

## Burden (Juggernaut passive)

Burden is always active while you are a Juggernaut. Your hits deal x1.15
damage, and you swing slower. It is not earned and it costs nothing. It
turns off when you change class.

## Stances (Legionary)

A Legionary starts in the **Scutum** stance. Press your Signature key
(Rotate) to switch
stances. Ready again after 8 seconds.

| Stance | Good points | Bad points |
|--------|-------------|------------|
| Gladius | x1.15 damage you deal, faster swings | You take x1.2 damage |
| Scutum (start stance) | +3 armor, +1 toughness | You move a little slower, you deal x0.9 damage |

Only the current stance works. When you change class, all stances turn
off.

### Bonus when you switch stance

- Switch to **Gladius** → **Impetus**: your next hit deals x1.1 damage, at
  any swing speed. It lasts 5 seconds and is used once. A new switch
  removes it.
- Switch to **Scutum** → **Testudo**: you take x0.85 damage for
  1.5 seconds. Every hit in this time is weaker.

## Ready-again times (cooldowns)

After you use an ability, you wait before you can use it again.

| Ability | Key | Wait |
|---------|-----|------|
| Offload | Signature | 10 seconds |
| Onslaught | Ultimate | 60 seconds |
| Rotate | Signature | 8 seconds |
| Aequilibrium | Ultimate | 50 seconds |
| Roulette | Signature | 25 seconds |
| All In | Ultimate | 75 seconds |

If you press a key too early, nothing happens. If you press Offload or
Onslaught with too few Momentum points, you see "Not enough Momentum" in
chat, and nothing is spent. Changing class or dying resets all waits.

## What is saved

Only your class choice is saved. Points, stances, bonuses, and waits are
not saved. They clear when you log out, die, or change class. See
[classes.md](classes.md) for what each ability does.
