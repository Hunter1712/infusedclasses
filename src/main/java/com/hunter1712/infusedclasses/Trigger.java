package com.hunter1712.infusedclasses;

/**
 * A conditional passive's earning event, as a value: the event a definition and the
 * runtime agree on, plus the picker copy that describes it. The copy rides the
 * trigger, so a new trigger adds one value with its own words and cannot be
 * described by prose it does not carry. Plain data, no game bootstrap needed.
 *
 * <p>Decay copy is the passive's own, not a trigger's: a bar with two earners has no
 * single earning word, so its loss line speaks of "without a hit" and its rate is its own.
 */
public enum Trigger {
	/** Fed by landing a full-swing melee hit: Momentum's dealt earner. */
	ON_HIT_DEALT("Land a hit"),
	/** Fed by taking a melee hit that dealt damage: Momentum's taken earner, the same amount as one dealt. */
	ON_HIT_TAKEN("Take a hit");

	private final String earn;

	Trigger(String earn) {
		this.earn = earn;
	}

	/** What the copy says earns a stack ("Land a hit"). */
	public String earn() {
		return earn;
	}
}
