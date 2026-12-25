# 03: ADR-0035, docs, and tooling paths

**What to build:** Write ADR-0035 superseding ADR-0033 points 1-5 and
ADR-0034's two-version support (ADR-0001 survives as convention). Update
the ADR index markers, `docs/guide/version-policy.md` (Supported /
Superseded version terms; 26.4.1 only; published artifacts stay,
unsupported), `compatibility.md`, `installation.md`, `modpack-authors.md`,
`faq.md`, `README.md`, `PROJECT_DESCRIPTION.md`, `AGENTS.md` (single-module
build, manual deploy procedure, src paths), `GLOSSARY.md` (intro anchors +
Decisions entry), and `CHANGELOG.md` (Unreleased). Point tooling at the
root layout: `mc-jar.sh`/`mixin-targets.sh` read root `gradle.properties`
and `build/libs`, `arch-flags.sh`/`doc-flags.sh` scan `src/main/java`.

**Blocked by:** 02

**Status:** ready-for-agent

- [ ] ADR-0035 written; ADR index and 0033/0034 markers updated
- [ ] No live doc says 1.21.1/26.3 supported, `common`, `versions/*` modules, or `:mc1211`/`:mc263`/`deployClient`
- [ ] Tools default to root `gradle.properties` and `build/libs`
- [ ] `tools/doc-flags.sh` and `tools/arch-flags.sh` run clean (or only pre-existing flags)
