package com.hunter1712.infusedclasses;

/**
 * The shared ability outcome: whether a press fired and what it says. Every ability
 * decision returns one (bare, or wrapped with its own payload), so the fired line and
 * the silent rejection (a wrong class or a lane not yet ready — the same silence, per
 * ADR-0017, whose silence carried at ADR-0019) have one home; a fizzle says its line
 * without a cast.
 */
public record AbilityOutcome(boolean fired, ChatLine announcement) {
	/** Fired: announces its line, plays the cast fanfare. */
	public static AbilityOutcome fired(ChatLine line) {
		return new AbilityOutcome(true, line);
	}

	/** Silent reject: a wrong class or a lane still cooling down says nothing, grants nothing, plays nothing. */
	public static AbilityOutcome rejected() {
		return new AbilityOutcome(false, null);
	}

	/** Fizzle: says its line, no cast, no cooldown. */
	public static AbilityOutcome fizzled(ChatLine line) {
		return new AbilityOutcome(false, line);
	}

	/** The priceless press gate: wrong class or a cooling lane rejects silently, else fired. */
	public static AbilityOutcome gated(ClassDefinition def, String ability, long remainingMs,
			ChatLine firedLine) {
		return gated(def, ability, remainingMs, true, firedLine, null);
	}

	/**
	 * The priced press gate every priced ability shares: wrong class or a cooling lane
	 * rejects silently first; then an unaffordable press fizzles with its line; else fired.
	 */
	public static AbilityOutcome gated(ClassDefinition def, String ability, long remainingMs,
			boolean affordable, ChatLine firedLine, ChatLine fizzleLine) {
		if (def == null || !def.hasAbility(ability) || remainingMs > 0) {
			return rejected();
		}
		return affordable ? fired(firedLine) : fizzled(fizzleLine);
	}
}
