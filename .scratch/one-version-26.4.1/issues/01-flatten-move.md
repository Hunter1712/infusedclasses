# 01: Flatten to a single root module

**What to build:** Merge `common/src`, `versions/shared/src`, and
`versions/26.3/src` into root `src/` with `git mv` (no overlaps; resources
exist only in 26.3, including untracked `icon2.png`). Root `build.gradle`
inlines `gradle/version-module.gradle` minus shared/common wiring and
minus `deployClient`. Root `gradle.properties` gains the 26.3 pins
(`minecraft_version=26.3`, `fabric_version=0.165.0+26.3`, Java 25, identity
mappings). `settings.gradle` becomes root-only at Loom 1.18.2. Delete
`common/`, `versions/`, `gradle/version-module.gradle`. Still builds and
tests green on 26.3 pins.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

- [ ] Root `src/` holds common + shared + 26.3 sources and tests, no duplicates
- [ ] `icon2.png` preserved under root resources
- [ ] `common/`, `versions/`, `gradle/version-module.gradle` deleted
- [ ] No `deployClient` task remains
- [ ] `./gradlew test` passes on the flattened tree (26.3 pins)
