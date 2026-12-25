# AGENTS.md

## Agent skills

### Issue tracker

Issues live as markdown files under `.scratch/`. See `docs/agents/issue-tracker.md`.

### Triage labels

Five-role vocabulary: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`.

### Domain docs

`GLOSSARY.md` at the repo root, and decisions in `docs/adr/` (index: `docs/adr/README.md`). Use their vocabulary in issues, proposals, hypotheses and test names. More are created lazily via `/domain-modeling` when terms or decisions actually get resolved.

### Review standards

`CODING_STANDARDS.md` holds the judgement calls a reviewer enforces, plus the round-review convention. Reviewers read it with `GLOSSARY.md` and the ADRs a change touches.

## Pre-flight

Before touching source: `git status` for uncommitted work, read `.scratch/` for active specs, `grep` for callers before changing a public method.
After any edit in `src/main/java`, expect `./gradlew compileJava` or `./gradlew test` before calling it done. `tools/doc-flags.sh` before calling a round done flags docs drift: a changed class named in `GLOSSARY.md` with the glossary untouched, no `CHANGELOG.md` touch at all, or an ADR missing from the `docs/adr/README.md` index.

## Architecture review trigger

Flag for `/improve-codebase-architecture` when any main-source file under `src/main/java` grows past ~150 lines or gains >2 public methods with the same noun; run `tools/arch-flags.sh` before calling a round done to see each changed file's before -> after count against that line; also when a decision and the code that applies it end up in the same place — a name literal compared to find a passive in the server entry, or the screen reading what a card line says in order to draw it. Decisions stay pure and adapters apply them; a decision that needs a game object has the seam in the wrong place. See ADR-0001 (since ADR-0035 flattened `common` away, purity is convention-only — nothing compiler-enforces it).

## Build

Use `./gradlew` (wrapper, Gradle 9.8.0; first run downloads the distribution). Commands run over bash. The build is a single Fabric module at the root targeting the one supported Minecraft version, 26.4.1 (ADR-0035): decisions, adapters, tests and resources all live under `src/`, and the root `gradle.properties` carries the Minecraft, Fabric API, Java release and mappings pins (26.x is unobfuscated and uses the identity mapping). `./gradlew build` and `./gradlew test` work the whole project.

Client-visible changes ship by hand (ADR-0035 deleted the `deployClient` task): `./gradlew build`, then copy `build/libs/infusedclasses-<mod>+<mc>.jar` into the live instance `mods/` folder (`~/.local/share/ElyPrismLauncher/instances/26.4.1 Fabric/minecraft/mods/`). Never declare a client change done on `compileJava` alone — it never refreshes the jar. Reopen the picker in-game with `/class select <player>` instead of fresh worlds, then read that instance's `logs/latest.log` — grep it for `infusedclasses` or exceptions before trusting a client-visible change.

Two vanilla contracts the mixins bend break silently — the build stays green either way — so a round that touches melee is not done until both are seen in game: a full-charge spear thrust earns like a sword (Momentum bump, crit roll, its slot's lane moving), and a hit fully eaten by a raised shield earns nothing while Offload/Onslaught, Rotate and Aequilibrium stay pending and Impetus stays armed. When in doubt about the vanilla shape, `javap` the merged jar before trusting the capture.

The `DamageSettle` guarded hurt needs the same hand check: a bonus smaller than the hit itself (a x1.25 crit on a wood sword, an Onslaught walk's pay) lands only when the `lastHurt` memory is cleared around it, so a round that touches the settle must see the target's health drop by hit plus bonus, with one sound, hurt flash and knockback, and later hits still comparing against the combined total.

## Shell notes (Linux)

Bash — plain `head`, `tail`, `grep` for output; inspect jars with `unzip -l` or `jar tf`.
Edit files with the edit tool; never rewrite file contents through the shell (redirection, `tee`, `sed -i`).
Resolve Fabric/vanilla signatures with `javap` against `tools/mc-jar.sh [<version>]` — the Loom-cached merged jar; the hash in its path rots, so never hand-roll the lookup — and `tools/mc-method.sh <class> <method>` prints one method body out of it. `tools/mc-jar.sh --client` prints the client jar, and `tools/mc-jar.sh 26.4.1` picks one version explicitly.
Vanilla assets (sounds.json, oggs, textures, lang) live in `~/.local/share/ElyPrismLauncher/assets` (`indexes/` maps names to content-addressed `objects/`); `tools/mc-sound.sh <event-id>` resolves a sound event to its ogg files. `python3` and `ffmpeg` are available for inspecting them.
After a build that adds or edits a mixin, run `tools/mixin-targets.sh [<version>]`: it resolves the built jar's annotation targets from intermediary ids (`method_75123`) to named members via `~/.gradle/caches/fabric-loom/<mc>/loom.mappings.*/mappings.tiny`. 26.x ships deobfuscated, so its jar has no intermediary ids to resolve and the tool rightly reports no mappings. In this checkout the JDK is the untracked `jdk-25.0.5.1/` at the repo root — `export JAVA_HOME=$PWD/jdk-25.0.5.1` (and put `$JAVA_HOME/bin` on PATH) before running Gradle or `javap`; the old `~/.local/share/jdks/` path no longer exists here.
One Minecraft version is supported: 26.4.1 (ADR-0035). `javap` the merged jar for the version you are porting before trusting a capture: the jump crit is inline in `attack` (cancel `crit`/`magicCrit`, zero the `1.5F`), and the 26.4.1 `Screen`/`HudElement` extract methods take only the graphics extractor (mouse position reads `graphics.mouseX()/mouseY()`). Prefer `Button` widgets over `Screen` input/tooltip overrides — the input and tooltip signatures drift between versions and Buttons compile first try.
