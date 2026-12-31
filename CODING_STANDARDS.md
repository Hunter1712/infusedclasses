# Coding standards

Judgement calls the reviewer enforces. Mechanical checks live in CI
(`.github/workflows/build.yml` runs `gradle build`, which includes `test`).

## Reviewing a round

Rounds are reviewed uncommitted: the target is the whole working tree — `git diff
HEAD` plus untracked files — against the round's spec, `.scratch/<slug>/spec.md`
with its tickets. The standards set is this file, `AGENTS.md` (build, pre-flight,
triggers), `GLOSSARY.md`, and the ADRs the change touches; the `/code-review`
skill runs the two axes.

## Docs move with behavior

A change that alters player-visible behavior, module responsibilities, or domain
vocabulary updates `GLOSSARY.md` and the originating spec under `.scratch/` in
the same change. Code that contradicts the glossary is a defect, whichever side
is wrong — fix the stale side, don't leave both standing. Comments that state
behavior are docs too: a comment whose rationale the change overturns is
updated in the same change.

## Scaled tables grow by one consistent curve

A table that scales a number across ranks, levels, or checkpoints derives
every step from one curve between its endpoints: linear (equal steps) or
exponential (equal ratios). Hand-picked uneven steps are a defect unless the
spec or ADR states the reason. A downside that stays fixed is a constant row,
not a curve.

## Shared paths stay single

When a helper owns a state change plus its side effects, every caller routes
through it — never re-inline the inner call. A second call site that repeats
the inner half silently drops the outer half.

## Entries map, adapters apply

The server entry never writes player state: no effects, attributes, health, or
particles. It decides through pure modules, applies through adapters, and sends
signals. One result maps to one apply call; an entry that reaches past the
adapter re-derives what the adapter owns.

## Passives are addressed by trigger, never by position

Production code finds a passive by its trigger id, never by list index: a
`get(0)` on a passive list is a defect in `src/main`. Reordering must be a
no-op. Tests pinning a known registry shape may index; the game may not.

## Changelog entries are player notes, written at release

`CHANGELOG.md` is player text in simple English (ADR-0036 lists it): one
file, newest first, player-visible changes only — internal work (build,
refactors, packets, tooling) stays in git history and ADRs, not in entries.
Entries are written at release time, taken from what shipped since the last
version; per-round edits under `[Unreleased]` do not happen. The standing
`## Next release (draft)` section is the one exception: rename it to
`## X.Y.Z - YYYY-MM-DD` at release, then delete it. Format per version:
plain bullet list, no `Added`/`Changed` groups and no brackets around the
version. One change per bullet, plain words, no ADR numbers or code/channel
names; keep numbers a player feels (damage, chance, cost, time) and aim at
about a minute of reading per version. The same text is copied by hand into
the GitHub release body.
