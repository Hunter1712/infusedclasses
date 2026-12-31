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

- **Gain 1 point per 10 damage** your hit deals when it lands.
- Being hit gains nothing.
- A hit that a raised shield fully blocks gives no points.
- If you gain no point for 5 seconds, you lose 1.0 points per second.
- Every point makes your hits hit harder, gives you armor, and stops
  knockback. Spending points loses that bonus until you earn it back.
- Charge spends 15 points to make you run faster for 6 seconds.

Momentum is **not saved**. It clears when you log out, when you die, and
when you change class.

## Bulwark (Juggernaut passive)

Bulwark is always active while you are a Juggernaut. You start with
+2 armor and +1 toughness, but you walk and swing a little slower. It is
not earned and it costs nothing. It turns off when you change class.

## Stances (Legionary)

A Legionary starts in the **Scutum** stance. Press your skill key
(Rotate) to switch
stances. Nothing else happens when you switch. Ready again
after 3 seconds.

| Stance | Good points | Bad points |
|--------|-------------|------------|
| Gladius | More damage you deal, faster swings | You take more damage |
| Scutum (start stance) | More armor, more toughness | You move a little slower, you deal less damage |

Only the current stance works. When you change class, all stances turn
off.

Every good stance number grows with your **rank**. You start as a Tiro.
Dealing melee damage earns rank points: 1 point per 10 damage, bonus
damage counting. Damage to animals and other peaceful mobs pays
nothing. You become a Miles at 50 points, a Hastatus at 100, a Princeps
at 150, and a Centurion at 200. The bad points never get smaller:
Gladius always takes x1.30 damage, and Scutum always deals x0.85 damage
and walks slower. Rank changes apply at once, silently. After
30 seconds without dealing damage you lose 1 point every 30 seconds,
and you can drop a rank.
The status display shows your rank and points. Dying or changing class
starts you back at Tiro with 0 points.

| Rank | Gladius: deal / speed / take | Scutum: armor / toughness / speed / deal / take |
|------|------------------------------|--------------------------------------------------|
| Tiro | x1.05 / +0.1 / x1.30 | +1 / no bonus / -0.015 / x0.85 / x1.10 |
| Miles | x1.1125 / +0.2 / x1.30 | +2 / +0.5 / -0.015 / x0.85 / x1.0375 |
| Hastatus | x1.175 / +0.3 / x1.30 | +3 / +1 / -0.015 / x0.85 / x0.975 |
| Princeps | x1.2375 / +0.4 / x1.30 | +4 / +1.5 / -0.015 / x0.85 / x0.9125 |
| Centurion | x1.30 / +0.5 / x1.30 | +5 / +2 / -0.015 / x0.85 / x0.85 |

## Ready-again times (cooldowns)

After you use an ability, you wait before you can use it again.

| Ability | Key | Wait |
|---------|-----|------|
| Charge | Skill | 12 seconds |
| Rotate | Skill | 3 seconds |
| Roulette | Skill | 20 seconds |

If you press a key too early, nothing happens. If you press Charge with
too few Momentum points, nothing happens, the bar on screen shows your
count, and nothing is spent. Changing class or dying resets all waits.

## What is saved

Your class choice is saved. A Legionary's rank points are saved too.
Stances, bonuses, waits, and all other points are not saved. They clear
when you log out, die, or change class. See
[classes.md](classes.md) for what each ability does.
