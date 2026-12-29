# 02: Remove flip buffs — Rotate becomes a pure toggle

**What to build:** Impetus and Testudo no longer exist anywhere a player can see or feel. Rotate flips Gladius/Scutum off its 8s lock, announces the new stance, and arms nothing; melee outcomes read stance alone with no flip-window deal or take factor.

**Blocked by:** None (can start immediately).

**Status:** ready-for-agent

- [ ] Flipping to Gladius arms no next-hit buff; flipping to Scutum opens no timed catch
- [ ] Class card carries no flip-buff rows and no Passives grouping for Legionary
- [ ] HUD/status carries no Impetus/Testudo riders; roster and picker copy promise no landing bonus
- [ ] Melee dealt/taken reads stance only: no one-shot spend, no flip take factor, in code and tests
- [ ] Rotate rejects still arm nothing; fired Rotate still announces `Gladius!`/`Scutum!` with no cast sound
- [ ] Flip-window tests are deleted or rewritten; spear-thrust and shield-eaten-hit behaviour otherwise unchanged
