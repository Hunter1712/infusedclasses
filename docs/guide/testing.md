# Testing checklist

Pre-release checks for the supported version (26.4.1). The build checks
run by themselves; the in-game checks need a human at the keyboard —
the build stays green even when a mixin contract silently breaks, so
these are not optional before a release.

## Before you play

- [ ] `./gradlew test` passes
- [ ] `./gradlew build` passes; jar is `build/libs/infusedclasses-<mod>+26.4.1.jar`
- [ ] Headless server boots clean: `./gradlew runServer` reaches `Done`
      with no `infusedclasses` exception in `run/logs/latest.log`
      (this catches command-registration and mixin-load breaks)
- [ ] Jar copied by hand into the live instance `mods/` folder
      (`~/.local/share/ElyPrismLauncher/instances/26.4.1 Fabric/minecraft/mods/`)
- [ ] Game launches with the mod listed, no crash on world load

## In game

- [ ] Picker reopens on the player's current class page with
      `/class select <player>` (no fresh world needed)
- [ ] Picking a class in the picker works and closes the picker;
      a rejected pick keeps it open
- [ ] Status HUD rows show in game (classless, F1, and open screen hide it)

## Melee contracts (hand checks)

- [ ] Full-charge spear thrust earns like a sword: Momentum bump, crit
      roll, and its slot's lane moving
- [ ] A hit fully eaten by a raised shield earns nothing, while
      Offload/Onslaught, Rotate and Aequilibrium stay pending and
      Impetus stays armed
- [ ] `DamageSettle` bonus lands on top of a hit smaller than the bonus
      itself (e.g. a ×1.25 crit on a wood sword): health drops by hit
      plus bonus, with one sound, hurt flash and knockback, and later
      hits still compare against the combined total

## After playing

- [ ] `logs/latest.log` in the instance grepped for `infusedclasses`
      and exceptions — clean (ignore Ely auth/network noise)
- [ ] Note the date, mod version, and any failure above in the release
      notes or the round's issue file before tagging
