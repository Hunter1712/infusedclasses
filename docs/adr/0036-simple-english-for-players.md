# Player-facing text uses simple English

All text a player reads — the guide, the store listing, the read-me, the changelog, and in-game strings (picker card, HUD, chat) — is written for a new player whose English may be a second language: short sentences, everyday words, no idioms, and each game term explained in plain words on first use, because players-first wording is what makes the mod usable without asking for help. Internal documents (`GLOSSARY.md`, ADRs, `AGENTS.md`, `.scratch/`) keep their precise developer vocabulary and are exempt, so the two audiences no longer share one dialect. Docs keep only the numbers a player needs to decide (key, cost, cooldown); exact card numbers stay in-game, generated from the same constants, so the guide pointing at the card cannot drift.

## Consequences

- Developer words (lane, transient, fizzle, settle, server-authoritative) no longer appear in player text; internal docs still use them.
- A future player-facing page or string that breaks this standard is a defect to fix, not a style choice.
