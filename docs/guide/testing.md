# Testing checklist

> Internal document. This checklist is for the mod team before a release.
> It is not player documentation, and it is not linked from the player
> guide.

Run through this list before each release of the supported version
(26.4.1). These are in-game checks a human has to do: a green build is
not enough, because broken melee or mixin behavior can still pass
compilation silently.

## In game

- [ ] Picker reopens on the player's current class page with
      `/class select <player>` (no fresh world needed)
- [ ] Picking a class in the picker works and closes the picker;
      a rejected pick keeps it open
- [ ] Status HUD rows show in game (classless, F1, and open screen hide it)

## Melee contracts (hand checks)

- [ ] Full-charge spear thrust earns like a sword: Momentum bump, crit
      roll, and its slot's lane moving
- [ ] A hit fully eaten by a raised shield earns nothing and spends
      nothing (Charge keeps its Momentum), while Rotate stays put
- [ ] `DamageSettle` bonus lands on top of a hit smaller than the bonus
      itself (e.g. a ×1.25 crit on a wood sword): health drops by hit
      plus bonus, with one sound, hurt flash and knockback, and later
      hits still compare against the combined total
- [ ] Legionary rank: melee damage moves the HUD climb on the next tick
      with no message or sound; animals and neutrals pay nothing; idle
      30 seconds then points fall 1 per 30 seconds; dying, relogging,
      and changing class reset or restore rank as saved
- [ ] A decayed rank-up to Miles/Hastatus/Princeps/Centurion swaps stance
      numbers on the next tick with no message or sound

## After playing

- [ ] `logs/latest.log` in the instance grepped for `infusedclasses`
      and exceptions — clean (ignore auth/network noise)
- [ ] Note the date, mod version, and any failure above in the release
      notes or the round's issue file before tagging
