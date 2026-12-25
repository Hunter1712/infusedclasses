# 04: In-game validation on 26.4.1 (manual deploy)

**What to build:** Copy `build/libs/infusedclasses-0.6.0+26.4.1.jar` by
hand into the ElyPrismLauncher `26.4.1 Fabric` instance `mods/` folder.
Launch, reopen the picker with `/class select <player>`, and hand-check:
full-charge spear thrust earns like a sword (Momentum bump, crit roll,
lane moving); a hit fully eaten by a raised shield earns nothing while
Offload/Onslaught, Rotate and Aequilibrium stay pending and Impetus stays
armed; a `DamageSettle` bonus smaller than the hit lands on top of it
with one sound, hurt flash and knockback. Grep that instance's
`logs/latest.log` for `infusedclasses`/exceptions.

**Blocked by:** 02, 03

**Status:** ready-for-human

- [x] Jar copied into the 26.4.1 instance; game launches with the mod
- [ ] Picker reopens on the current class page
- [ ] Spear / shield / DamageSettle hand checks seen in game
- [x] `logs/latest.log` clean of mod exceptions

## Comments

- 2026-12-25 first launch: mod loads, world load crashed on
  `ClassCommands` permission predicate (raw lambda rejected in 26.4.1).
  Fixed with vanilla `PermissionProviderCheck(LEVEL_GAMEMASTERS)`.
  Headless `runServer` loop then found two more: raw suggestion lambda
  (now `SuggestLiteralString`) and stale loader pin 0.19.5 (now 0.20.1,
  Fabric API 0.170.1 requires `>=0.20.0`). Server loop now boots clean
  (`Done` in `run/logs/latest.log`). Spear/shield/DamageSettle play
  checks still pending a human launch.
- 2026-12-25 relaunch: user reports "works". Log shows mod loaded, world
  saved, clean stop at 22:19, no mod exceptions. Picker reopen and
  spear/shield/DamageSettle checks not explicitly confirmed yet.
- 2026-12-25: pending checks moved to `docs/guide/testing.md`
  (pre-release testing checklist); user will run them before releasing.
  This issue stays `ready-for-human` until that pass.
