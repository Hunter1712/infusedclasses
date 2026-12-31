# Changelog

Player-visible changes in each release, newest first. Writing rules are in
`CODING_STANDARDS.md`, section "Changelog entries are player notes".

## Next release (draft)

- Each class now has one skill, on the V key. Legionary keeps Rotate and
  Gambler keeps Roulette. Juggernaut's skill is new: Charge.
- Onslaught, Aequilibrium and All In are gone. Momentum now grows on every
  hit, and crits always pay normal crit damage. The R key does nothing now.
- Juggernaut changed: you start with +2 armor but walk and swing a little
  slower (Bulwark). The old Burden heavy hit is gone.
- Momentum has no checkpoints now. Every point makes your hits hit harder,
  gives armor, and stops knockback. At full Momentum your hits deal x1.33
  damage.
- Charge replaces Offload: spend 10 Momentum to run faster for 6 seconds.
  Ready again after 12 seconds.
- Legionary ranks are gone. Stance numbers are fixed now: Gladius deals
  x1.15 damage and swings faster, Scutum has +2 armor, takes x0.95
  damage and deals x0.85 damage. Saved rank points are dropped.
- Legionary has a new passive, Last Stand. A hit that would kill you
  leaves you at half a heart instead, once every 60 seconds, and it
  fires before a totem in your hand. Void and `/kill` still kill you.
- A melee killing blow now raises Morale for 5 seconds: x1.10 damage,
  +1 armor, faster walk and swings.
- Rotate is ready again after 3 seconds instead of 8.
- Roulette changed. Bust is gone, so no spin makes your hits weaker.
  Ready again after 20 seconds instead of 25.
- Gambler critical hits now deal x1.3 damage. All classes are closer
  in strength now.
- Hits on neutral monsters give no Morale.
- Last Stand's wait and Morale time now show on the status display.
- Rotate is now only a stance switch. The Impetus and Testudo bonuses when
  it lands are gone.
- Player text now uses simple English. The guide, the read-me, the store
  page and in-game text are rewritten for new players. Names and numbers
  are the same.
- Class card text is fixed: it no longer says "Press R/V" or "No downside",
  and hit conditions now say clearly what must happen.
- The class picker is simpler: no words under the class name, and no
  lines above or below the card.
- Class card text is now short lines with numbers only.
- Minecraft 26.4.1 is now the only supported version. Minecraft 1.21.1 and
  26.3 get no fixes. Old jars stay downloadable.
- Thorns armour no longer earns Momentum, Hot Hand or Morale, and deals
  no bonus damage.
- A falling hit no longer plays the vanilla crit sound when your hit was
  not a crit.
- Softened hits now give the saved damage back to your bonus shield first,
  then to health.
- Picking the class you already have now fully resets it, like picking a
  new one.
- Charge no longer says "Not enough Momentum" below the price. The
  Momentum bar shows the count.
- You can now close the class picker with Esc.

## 0.6.1 - 2026-12-29

- Gambler crits now grow slower and stop sooner: +10% crit chance per Hot
  Hand point (was +15%), locked at 60% (was 95%).
- Momentum, Onslaught cost and Hot Hand points now grow from damage dealt:
  Momentum gains 1 stack per 10 damage, Onslaught hits cost 1 stack per
  5 damage, and Hot Hand points grow the same way.
- Swing charge no longer changes how fast stacks grow, so bare hands no
  longer out-fill a sword. A killing blow earns from the health and
  absorption the target had left.
- Every landed hit counts now. A weak swing can crit, getting hit gives
  no stacks, and Streak is now Hot Hand: it falls after 5 seconds with
  no hit. Counts now show one decimal place.

## 0.6.0 - 2026-11-02

- Infused Classes now works on Minecraft 1.21.1 and 26.3. Each version has
  its own jar.
- Minecraft 1.21.11 is no longer supported.

## 0.5.0 - 2026-10-20

- You can only change class through the picker. A changed client can no
  longer switch class in a fight to reset cooldowns.
- The killing hit now still earns Momentum, pays the Onslaught price,
  spends Impetus, moves Streak and plays the crit sound. Bonus damage
  still lands on a kill.
- Legionary bonus damage no longer grows twice on harder difficulty.
  Gladius pays x1.2 of the base hit on every difficulty.
- Bonus damage now scales the health the hit took, after armor and
  effects. A x1.25 crit on an armored target pays x1.25 of the health
  lost, not more.
- Crits from this mod show crit particles again.
- `/class set` now tells you if it worked, or why not. The picker footer
  now names the Select button.
- Picker cards now use your class colours. Hover only brightens the
  border now.
- Abilities now play an evoker cast sound, loud enough to hear in a fight.
  Rotate still announces with no fanfare, and failed presses stay silent.
- The Momentum card now lists each checkpoint on its own row, starting
  with "Steady at 15".
- Jar names now include the game version, for example
  `infusedclasses-0.5.0+1.21.11.jar`.

## 0.4.0 - 2026-10-19

- The status HUD is back, as words on the left side of the screen. Each
  row shows a name and seconds left. A ready skill dims and drops its
  number. Rows show stance, skill timers, Momentum checkpoint and Streak.
- Infused Classes is now Beta, not Alpha.
- Damage bonuses now work as multipliers on the hit. Burden, Gladius,
  Aequilibrium and Onslaught pay x1.15 at iron sword damage.
- Movement bonuses and slows now show exact speed values, not percents.
- Balance changes: Burden swing penalty is now -0.4 (was -0.5). Gladius
  pays x1.2 (was x1.1). Crooked Dice crits at 15% (was 20%). All In pays
  x1.75 (was x2.0).
- All abilities now share one cast sound.
- Juggernaut Momentum is now one bar from 0 to 60. Hits dealt or taken
  add 1. The bar holds for 5 seconds, then drains. At 15, 30 and 45 you
  reach Steady, Braced and Rooted, with more armor, slower movement and
  more knockback resistance.
- Burden is now always on: x1.15 damage and -0.4 attack speed.
- Offload costs 5 stacks. For 5 seconds you attack and move faster. It
  has a 10 second cooldown.
- Onslaught needs 10 stacks. For 15 seconds your melee hits pay x1.15,
  each full swing spends 2 stacks, and Momentum does not grow while it
  runs.
- A hit fully blocked by a raised shield now earns nothing and spends
  nothing. A partly blocked hit still earns, and bonus damage scales
  what got through the shield.
- Spear thrusts and mace smashes now earn from the weapon you swing. A
  full-charge spear thrust earns like a sword. Fast pokes earn nothing.
- The Momentum timer no longer sticks at 0s while you keep hitting.
- `/class set` now accepts full class ids, for example
  `infusedclasses:juggernaut`.
- Rush and Rend are gone. Vigor is gone, and no class has a health-based
  passive now.

## 0.3.0 - 2026-10-17

- Status HUD added: skill timer chips in the bottom right corner. Press
  F1 or open a screen to hide it, and it hides when you have no class.
  Config can turn it off (`hud.enabled`) or move it (`hud.corner`).
- `/class` and `/class info` now work for everyone, and read for you.
  `/class pick` reopens your picker if you have cheats. `set` and
  `select` stay admin-only.
- Skills now have their own keys: Signature is R and Ultimate is V. Old
  key bindings reset once.
- Roulette now has six results: Edge 25% for x1.25 damage, Ward 25% for
  +2 armor, Haste 25% for +0.02 speed, Jackpot 10% for all three, Bust
  10% for x0.75 damage, and Zero 5% for nothing. There is no healing in
  the mod now.
- Chat cooldown counts now show one decimal place.

## 0.2.0 - 2026-10-16

- Mod Menu now shows the mod icon.
- New class: Gambler. Crooked Dice crits at 20% for x1.5 damage, with a
  fixed 5% betrayal hit at x0.5. Roulette is a free spin with a 25s
  cooldown. All In gives x2.0 crits for 15 seconds, with a 75s cooldown.
- Jump crits are off for everyone. A full-charge hit that lands rolls a
  10% crit for x1.25 damage, with or without a class.
- License is now All Rights Reserved. Modpacks may include the mod with
  credit. Sharing or edits need permission.
- Fixed: no swing counted as full charge, so crits and stacks never
  grew. Full swings count again now.
- Fixed: crit bonus damage now lands. Extra damage used to vanish on
  same-tick hits.

## 0.1.0 - 2026-10-12

- First release (Alpha). Juggernaut had Rush, Momentum armor, Rend and
  Vigor. Legionary had Rotate stances, Impetus and Testudo bonuses, and
  the Aequilibrium oath.
- The class picker shows one big card at a time, with the full kit on
  the card. Picks are checked by the server, and the picker reopens on
  the same page.
- Admins can set a class with `/class set`. `/class select` is for
  testing only.
- Alpha warning: classes and data could be wiped or reset at any time.
  Manual install only, on Minecraft 1.21.11, for server and client.
