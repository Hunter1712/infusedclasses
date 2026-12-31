# Spec: One supported version (26.4.1), single root module

Status: done (flattening shipped per ADR-0035)

## Problem

The mod builds for Minecraft 1.21.1 and 26.3 (`common` + `versions/shared` +
one module per version, ADR-0033/0034). Every change pays twice. Nothing of
the multi-version build has been published yet, so dropping versions costs
no published users.

## Solution

Support exactly one Minecraft version at a time: 26.4.1 now. Delete the
1.21.1 and 26.3 modules, flatten `common` + `versions/shared` + the 26.3
module into one root Fabric module, and port it to 26.4.1 (Loom 1.20.2,
Fabric API 0.170.1+26.4.1, Java 25). Game rules do not change; only
Minecraft-facing code is fixed if the port breaks. When support later
moves to a newer version, the project moves wholly and the old version
becomes superseded: published jars may stay online as artifacts, but get
no fixes.

## Decisions (from grilling, 2026-12-25)

- Drop 1.21.1 and 26.3 now; one supported version at a time, exact patch
  (26.4.1; `~26.4.1`), adopted deliberately.
- Port first; no new gameplay until 26.4.1 builds, tests, and is
  hand-checked in game.
- Flatten: root is the only Fabric module; `common/`, `versions/`, and
  `gradle/version-module.gradle` are deleted; root `build.gradle` inlines
  the template. No `:mc2641` subproject; 26.4.1 lives in
  `gradle.properties`, the jar name, and `fabric.mod.json`.
- Decide-then-apply (ADR-0001) survives as convention only: with `common`
  gone, nothing compiler-enforces "decisions import no `net.minecraft`".
- Delete the `deployClient` task; deploy manually (`./gradlew build`, copy
  the jar into the live instance `mods/`). AGENTS.md is rewritten to say so.
- Keep `mod_version=0.6.0`; bump decided at publish time.
- Preserve untracked `icon2.png` into the root resources; settle the
  mode-only `tools/*.sh` changes; leave untracked `jdk-25.0.5.1/` and
  `.scratch/ponytail-audit-02/` untouched.
- Record as ADR-0035 (broad supersession of ADR-0033 points 1-5 and
  ADR-0034's two-version support), with version-policy/compatibility/
  AGENTS/GLOSSARY/ADR-index updates in the same change.
- Terms in `docs/guide/version-policy.md`: **Supported version** = the one
  exact Minecraft patch the code targets, builds/tests on, and is
  hand-checked in game. **Superseded version** = formerly supported; the
  project has moved wholly; published artifacts may remain, no fixes.
  A published artifact does not imply supported.

## Issues

- 01 flatten move (root module, still on 26.3 pins, buildable)
- 02 port to 26.4.1 (Loom 1.20.2, Fabric pin, adapter fixes only)
- 03 docs, ADR-0035, tooling paths
- 04 in-game validation (manual jar copy; play test is human work)

## Validation

`./gradlew test` and `./gradlew build`; docs/arch flag tools clean;
in-game: picker reopen via `/class select`, full-charge spear thrust
earns like a sword, shield-eaten hit earns nothing, `DamageSettle` bonus
lands (hit + bonus, one sound/flash/knockback), `logs/latest.log` grepped
for `infusedclasses`/exceptions.
