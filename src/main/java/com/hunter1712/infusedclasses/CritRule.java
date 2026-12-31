package com.hunter1712.infusedclasses;

/**
 * A class's dice data: crit chance and mult, betrayal chance and mult, Hot Hand step.
 * One record per class that has dice; the generated Crooked Dice and Hot Hand card lines
 * read their numbers from it, so the copy cannot drift from the roll. The universal rule
 * is the baseline every class without dice reads.
 */
public record CritRule(double critChance, double critMult, double betrayalChance, double betrayalMult,
		double hotHandStep) {
	/** Card line name for the rule's bands. */
	public static final String CROOKED_DICE = "Crooked Dice";
	/** Card line name for the rule's Hot Hand step. */
	public static final String HOT_HAND = "Hot Hand";
	/** Quiet millis after a hit before Hot Hand points start decaying (the shared grace, ADR-0037). */
	public static final long HOT_HAND_GRACE_MS = 5_000L;
	/** Damage dealt per Hot Hand point banked by a non-crit hit (ADR-0038). */
	public static final double DAMAGE_PER_POINT = 10.0;

	private static final CritRule UNIVERSAL = new CritRule(0.10, 1.25, 0.0, 1.0, 0.0);
	private static final CritRule CROOKED_DICE_RULE = new CritRule(0.15, 1.3, 0.05, 0.5, 0.08);

	/** The universal baseline: 10% crit at x1.25, no betrayal, no Hot Hand movement. Classless reads as this. */
	public static CritRule universal() {
		return UNIVERSAL;
	}

	/** The Gambler's Crooked Dice: 15% crit at x1.3, 5% betrayal at x0.5, +8pp of crit per Hot Hand point, locked at the 55% band cap. */
	public static CritRule crookedDice() {
		return CROOKED_DICE_RULE;
	}

	/** Whether the class carries dice: the universal baseline carries none. */
	public boolean hasDice() {
		return betrayalChance > 0 || hotHandStep > 0;
	}

	/**
	 * The Hot Hand points at which the crit band locks at the cap: points stop there, so
	 * decay lowers crit at once instead of burning hidden over-bank. 0 for a rule without a step.
	 */
	public double hotHandCap() {
		return hotHandStep > 0 ? (CritRoll.CRIT_CAP - critChance) / hotHandStep : 0.0;
	}

	/** Crooked Dice card line, generated from the bands so copy cannot drift from the roll. */
	public String crookedDiceDesc() {
		return percent(critChance) + " crit chance, " + ConditionalPassive.amount(critMult)
				+ "x damage. " + percent(betrayalChance) + " weak-hit chance, "
				+ ConditionalPassive.amount(betrayalMult) + "x damage.";
	}

	/** Hot Hand card line, generated from the step, the cap and the shared decay rate. */
	public String hotHandDesc() {
		return "+1 per " + ConditionalPassive.amount(DAMAGE_PER_POINT)
				+ " damage on non-crit hits. +" + percent(hotHandStep) + " crit chance per point, max "
				+ percent(CritRoll.CRIT_CAP) + ". Crit: reset to 0. Decay "
				+ ConditionalPassive.oneDecimal(ConditionalPassive.DECAY_PER_SECOND)
				+ "/s after " + (HOT_HAND_GRACE_MS / 1000) + "s.";
	}

	/** Whole percentages read as the picker says them: 0.15 reads "15%". */
	private static String percent(double chance) {
		return ConditionalPassive.amount(chance * 100) + "%";
	}
}
