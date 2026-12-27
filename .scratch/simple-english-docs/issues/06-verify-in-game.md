# 06 — Verify: tests, jar, in-game picker, log

Status: done

- `./gradlew test` green; `./gradlew build` jar copied to the live
  instance `mods/` folder by hand (over the existing `.jar.disabled`
  file; the mod stays disabled in that instance, as found).
- The user tested in-game (2026-12-27) and asked for two wording fixes,
  applied in the same commit: removed "No downside" from the
  Aequilibrium card line, and replaced fixed "Press R/V" in card copy
  and guide with Signature/Ultimate key names (binds are remappable;
  `R`/`V` now appear only as the stated defaults). Pinning tests cover
  the new wording.
- Melee hand checks in `docs/guide/testing.md` (spear thrust, shield
  block, DamageSettle) were not touched by this copy-only round; run
  them as usual before the next release.
