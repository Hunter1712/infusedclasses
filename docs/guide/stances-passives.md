# Stances and passives

This page explains how passives and stances work: how you gain bonuses, how
you spend them, and what is saved when you log out.

- A **passive** is always active while you have the class. You do not press
  a key for it.
- A **stance** is a form you switch between. Only the current stance is
  active.
- The class card in the picker shows the exact numbers for passives and
  abilities. For Legionary it shows the stance numbers and Last Stand.

## Momentum (Juggernaut passive)

Momentum is a points bar, from 0 to 60.

- **Gain 1 point per 10 damage** your hit deals when it lands.
- Being hit gains nothing.
- A hit that a raised shield fully blocks gives no points.
- If you gain no point for 5 seconds, you lose 1.0 points per second.
- Every point makes your hits hit harder, gives you armor, and stops
  knockback. At 60 points your hits deal x1.33 damage. Spending points
  loses that bonus until you earn it back.

Momentum is **not saved**. It clears when you log out, when you die, and
when you change class.

## Bulwark (Juggernaut passive)

Always active for Juggernaut, never earned. See
[Classes](classes.md) for what it does.

## Last Stand (Legionary passive)

A hit that would kill you leaves you at half a heart instead, in both
stances, and it fires before a held totem. Falling into the void and the
`/kill` command still kill you. The save comes back after 60 seconds, and
the status display shows the time left. Dying, logging out, or changing
class makes it ready again at once.

## Morale (Legionary passive)

Your melee killing blows on players and hostile monsters raise Morale
for 5 seconds: x1.10 melee damage, a little faster on foot and faster
swings, +1 armor. Animals and neutral monsters do not count. A new kill
refreshes the timer, and the status display shows its own row.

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

Stance numbers never change. Gladius deals x1.15 damage with +0.2 swing
speed, and takes x1.30 damage. Scutum gives +2 armor and +1 toughness,
takes x0.95 damage, deals x0.85 damage, and walks a little slower.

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

Your class choice is saved. Stances, bonuses, waits, and all other
points are not saved. They clear when you log out, die, or change class. See
[Classes](classes.md) for what each ability does.
