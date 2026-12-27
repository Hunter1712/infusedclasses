package com.hunter1712.infusedclasses;

/**
 * A conditional passive's earning event, as a value: the event a definition and the
 * runtime agree on, plus the picker copy that describes it. The copy rides the
 * trigger, so a new trigger adds one value with its own words and cannot be
 * described by prose it does not carry. Plain data, no game bootstrap needed.
 *
 * <p>Decay copy is the passive's own, not a trigger's: its loss line speaks of
 * "without gaining a point" and its rate is its own numbers.
 */
public enum Trigger {
	/** Fed by landing a melee hit, by the hit's trigger amount scaled by swing charge (part gain, ADR-0037). */
	ON_HIT_DEALT("Land a hit");

	private final String earn;

	Trigger(String earn) {
		this.earn = earn;
	}

	/** What the copy says earns a stack ("Land a hit"). */
	public String earn() {
		return earn;
	}
}
