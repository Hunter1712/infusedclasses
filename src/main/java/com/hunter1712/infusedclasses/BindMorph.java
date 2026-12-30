package com.hunter1712.infusedclasses;

/**
 * Bind morph decisions: what the one reused bind means for a class. Every class reuses
 * the ultimate bind so the key survives the class (ADR-0041): Rotate for Legionaries,
 * Roulette for Gamblers, Offload for everyone else. One walk of the class's actives picks
 * the first roster row it names, so the same row answers what the key fires and what the
 * stack draws: a further ability adds a row, not a branch, and the stack can never draw
 * one skill while the key fires another.
 *
 * <p>A classless press is rejected silently before this walk (ADR-0005), and a class with
 * no active draws no row: there is no lane to draw and nothing to fire. The intent
 * receivers wire; {@link SlotPresses} fires the picked row and announces through the
 * shared path — this decides.
 */
public final class BindMorph {
	private BindMorph() {
	}

	/**
	 * The row the bind fires and the stack draws: the class's first active's row, null
	 * when it carries none. No fallback: a class without a skill fires nothing (ADR-0041).
	 */
	public static AbilityRoster.Row rowFor(ClassDefinition def) {
		if (def == null) {
			return null;
		}
		for (ClassDefinition.ActiveAbility active : def.actives()) {
			AbilityRoster.Row row = AbilityRoster.byAbility(active.id());
			if (row != null) {
				return row;
			}
		}
		return null;
	}
}
