# ADR-0035: One supported version at a time, in a single root module

Status: accepted

## Context

ADR-0033 built a multi-module project (`common` + `versions/shared` + one
Fabric module per Minecraft version) and ADR-0034 dropped 1.20.1, leaving
1.21.1 and 26.3. Every gameplay change then had to compile and test
against both versions, and every version-coupled change had to be ported
twice, while the decision core already lived once in `common`. Nothing of
the multi-version build has been published yet, so narrowing support
strands no published users. The player-facing cost of one-version support
is real but simple: when the project moves to a newer Minecraft version,
support moves wholly — the old version is superseded, and any jar already
published for it stays available as an artifact but receives no fixes.

## Decision

Support exactly one Minecraft version at a time, currently the exact
patch **26.4.1** (jar declares `~26.4.1`; a later patch is adopted
deliberately, not by drift). The project is one Fabric module at the
root: `common/`, `versions/shared`, the per-version modules, and
`gradle/version-module.gradle` are deleted; decisions, adapters, tests
and resources all live under root `src/`, with pins (Minecraft, Fabric
API, Java 25, identity mappings, Loom 1.19.7, Gradle wrapper 9.8.0) in
the root `gradle.properties`/`settings.gradle`. Loom 1.20.2 was passed
over because it requires Gradle 9.9.0+, which was not available here;
1.19.7 is the newest Loom this toolchain runs.

The decide-then-apply rule (ADR-0001) survives the flattening as a
convention: with no `common` module, nothing compiler-enforces that a
decision imports no `net.minecraft`; reviewers and the glossary carry
that line instead. The `deployClient` task is deleted; deploys are
manual copies of `build/libs/infusedclasses-<mod>+<mc>.jar` into the
live instance.

## Consequences

- A gameplay change is edited once and tested once; a version move is a
  retargeting of the root pins plus adapter fixes in place, after which
  the previous version is superseded (`docs/guide/version-policy.md`
  carries the Supported/Superseded vocabulary).
- The `common` boundary's compile-time purity check is gone; a decision
  that grows a `net.minecraft` import now fails only review, not the
  build.
- Players on a superseded version keep any published jar they already
  have; reports against it close as wontfix and they move to the
  supported version. Save data is unchanged (only the class choice is
  persisted), so a choice carries over.
- In-game validation is manual on the one supported version, as before.

## Superseded points

ADR-0033 points 1-5 (multi-module build, `common` as a module,
`versions/shared`, one jar per version, per-module tooling) and
ADR-0034's two-version support list. ADR-0033's underlying
decide-then-apply rationale stands via ADR-0001.

## Related

- [0033 — One Fabric module per supported Minecraft version](0033-multi-module-version-support.md)
- [0034 — Drop Minecraft 1.20.1 support](0034-drop-1.20.1.md)
- Spec: `.scratch/one-version-26.4.1/spec.md`
