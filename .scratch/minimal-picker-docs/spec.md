# Spec: Minimal picker and player docs

Status: implemented; in-game picker hand-check owed (jar copied to the
live 26.4.1 Fabric instance mods folder; picker not visually verified)

Decided by grill-with-docs (2026-12-31); ADR-0046.

- Picker: tagline deleted as data, subtitle and footer lines removed.
  Title, class name, card body lines, arrows, dots, Select stay.
- Player docs: stale numbers fixed to current code (ADR-0045 rank
  endpoints, dice x1.4 / Hot Hand +8pp to 55%, Momentum x1.33);
  saved-data claims corrected (Legionary rank points persist across
  logout); repeated topics keep one home and link from elsewhere;
  exact rank/Roulette tables removed (card shows Roulette bands,
  rank gates and Tiro stance numbers; guide keeps full per-rank
  stance numbers). Card copy after player feedback: fragments with
  numbers only, no explaining sentences.
  Changelog history kept, draft slimmed. README and store listing
  kept, store text complete alone.
- Internal docs: facts only — stale `.scratch` statuses, generic
  template in `docs/agents/domain.md`, glossary picker entries.
  ADR history and done specs untouched.
- Other in-game text (chat, HUD, announcements) unchanged.
