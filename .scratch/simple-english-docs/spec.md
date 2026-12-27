# Spec: Simple English for players

Status: done

## Goal

Rewrite every player-facing text surface in simple English for a new
player, following ADR-0036: short sentences, everyday words, no idioms,
game terms explained on first use, task headings and numbered steps.

Settled by a grilling session (2026-12-27):

- **Scope in:** `README.md`, `PROJECT_DESCRIPTION.md`,
  `src/main/resources/fabric.mod.json` description, `docs/guide/*.md`,
  player lines in `CHANGELOG.md` `[Unreleased]`, and all player-visible
  Java strings (picker card, HUD, chat), updated with their pinning tests.
- **Scope out:** `GLOSSARY.md`, existing ADRs, `AGENTS.md`,
  `CODING_STANDARDS.md`, `.scratch/` history, and `LICENSE` (legal text
  stays unmodified; the guide summary carries a "LICENSE is the final
  word" note).
- **Terms:** class mechanic names stay proper names (Momentum, Burden,
  Offload, ...) with a plain explanation on first use. Developer words
  (lane, transient, fizzle, settle, server-authoritative) leave player
  text entirely.
- **Numbers:** docs keep decision numbers only (key, cost, cooldown,
  headline odds such as the Gambler's 95%). In-game card copy keeps the
  numbers needed to decide, generated from the same constants.
- **Structure:** same files and URLs; restructure inside each page to one
  job per page. No new guide index, no player glossary page.
- **Mixed pages:** developer detail is stripped from player pages and
  lives in ADRs/`AGENTS.md`. `docs/guide/testing.md` stays at its URL as
  an internal QA checklist, marked internal and unlinked from the
  read-me. Admin content gets labelled sections.
- **Strings:** stay hardcoded Java literals (no language-file migration).

## Order

1. ADR-0036 + this spec.
2. In-game strings + pinning tests.
3. Read-me, store listing, `fabric.mod.json`.
4. Guide pages.
5. Changelog `[Unreleased]` player lines.
6. Full verification: tests, built jar copied to the live instance,
   picker reopened in-game, instance log read.

## Verification outcome

- `./gradlew test` green (269 tests); `./gradlew build` green. New
  strings confirmed inside the built jar.
- Built jar copied into the live instance `mods/` over the existing
  `infusedclasses-0.6.0+26.4.1.jar.disabled` file; the mod stays
  disabled in that instance, as found.
- `tools/doc-flags.sh` reports only the intentional glossary notices
  (changed classes are named in `GLOSSARY.md`, which stays untouched per
  ADR-0036). `tools/arch-flags.sh`: no file newly crosses its line count
  (`ClassSelectScreen` was already 221 lines).
- The user tested in-game (2026-12-27). Follow-up wording fixes from
  that test, in the same commit: "No downside" removed from the
  Aequilibrium card line, and fixed "Press R/V" replaced by
  Signature/Ultimate key names in card copy and guide (`R`/`V` remain
  only as the stated defaults, since binds can change).
- Code review (Standards + Spec/confusion axes) fixes on top: corrected
  the quick-hit rule (a Juggernaut gains Momentum from any damaging hit
  taken), added full-charge qualifiers to Streak and Momentum-loss card
  copy, "landed" qualifier to Onslaught cost, Impetus as extra damage,
  HUD grace/Streak-count clarifications, first-use definitions
  (critical hit, knockback resistance, toughness, HUD), "Unknown class"
  replaces "Unknown or locked class", idioms removed, stale quoted
  literals in `GLOSSARY.md` updated (examples only).
