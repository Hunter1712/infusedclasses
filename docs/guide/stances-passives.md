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
stances. Nothing else happens when you switch. Ready again
after 8 seconds.

| Stance | Good points | Bad points |
|--------|-------------|------------|
| Gladius | More damage you deal, faster swings | You take more damage |
| Scutum (start stance) | More armor, more toughness | You move a little slower, you deal less damage |

Only the current stance works. When you change class, all stances turn
off.

Every stance number grows with your **rank**. You start as a Tiro.
Dealing melee damage earns rank points: 1 point per 10 damage, bonus
damage counting. Damage to animals and other peaceful mobs pays
nothing. At 60 points you become an Optio, at 200 a Centurion.
Rank changes apply at once, silently. After 2 minutes without dealing
damage you lose 1 point every 10 seconds, and you can drop a rank.
The status display shows your rank and points. Dying or changing class
starts you back at Tiro with 0 points.

| Rank | Gladius: deal / speed / take | Scutum: armor / toughness / speed / deal / take |
|------|------------------------------|--------------------------------------------------|
| Tiro | x1.05 / +0.1 / x1.30 | +1 / no bonus / -0.012 / x0.85 / x1.10 |
| Optio | x1.15 / +0.3 / x1.20 | +3 / +1 / -0.005 / x0.9 / x1.0 |
| Centurion | x1.22 / +0.4 / x1.10 | +4 / +2 / -0.002 / x0.95 / x0.92 |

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

Your class choice is saved. A Legionary's rank points are saved too.
Stances, bonuses, waits, and all other points are not saved. They clear
when you log out, die, or change class. See
[classes.md](classes.md) for what each ability does.
