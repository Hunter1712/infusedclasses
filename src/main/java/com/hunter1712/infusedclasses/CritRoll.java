package com.hunter1712.infusedclasses;

/**
 * Crit decisions: the verdict of one landed hit, decided purely from the class's crit
 * rule, the current Hot Hand, the All In window and a roll the caller drew. Every landed
 * hit rolls at the rule's unchanged chances (ADR-0037); a hit that took no damage never
 * reaches here. No decision module touches a random source, so boundaries are assertable
 * in plain JUnit. Vanilla crits are retired at the mixin; this replaces them for every
 * player: the universal baseline (10% at x1.25, no betrayal, no Hot Hand movement) for
 * classless and classed alike, a class rule where one exists. The verdict's multiplier
 * folds into the swing's deal mult and its movement is applied by the hit settle; the
 * entry draws the roll.
 */
public final class CritRoll {
	/** The band cap: the crit chance never loads past 95%, so the normal band can disappear but betrayal never does. */
	public static final double CRIT_CAP = 0.95;

	/** Verdict of one landed hit. NONE is a hit that could not roll: a blocked hit never touches the dice. */
	public enum Verdict {
		NONE,
		NORMAL,
		CRIT,
		BETRAYAL
	}

	/** What the verdict does to the attacker's Hot Hand. NONE is a rule without a step: the points stay put. */
	public enum Movement {
		NONE,
		BUMP,
		RESET
	}

	/** One roll's outcome: the verdict, the multiplier it folds into the swing, the Hot Hand movement it asks for. */
	public record Result(Verdict verdict, double mult, Movement movement) {
		/** Nothing rolled: a hit that took no damage stays off the dice entirely. */
		public static final Result NONE = new Result(Verdict.NONE, 1.0, Movement.NONE);
	}

	private CritRoll() {
	}

	/**
	 * Rolls one landed hit: betrayal band first, then the crit band (chance loaded by
	 * the Hot Hand points, locked at the cap), remainder normal. Every landed hit rolls;
	 * a hit that took no damage never reaches here. A live All In window lifts the crit
	 * multiplier and bends nothing else: betrayal keeps its band and its mult, a crit
	 * still resets the Hot Hand.
	 */
	public static Result roll(CritRule rule, double hotHand, float charge, float roll, boolean allIn) {
		if (roll < rule.betrayalChance()) {
			return new Result(Verdict.BETRAYAL, rule.betrayalMult(), movement(rule, Movement.BUMP));
		}
		double critUpTo = rule.betrayalChance()
				+ Math.min(CRIT_CAP, rule.critChance() + rule.hotHandStep() * hotHand);
		if (roll < critUpTo) {
			return new Result(Verdict.CRIT, allIn ? AllInAbility.CRIT_MULT : rule.critMult(),
					movement(rule, Movement.RESET));
		}
		return new Result(Verdict.NORMAL, 1.0, movement(rule, Movement.BUMP));
	}

	/** Hot Hand moves only for rules carrying a step: the universal baseline leaves the points alone. */
	private static Movement movement(CritRule rule, Movement wanted) {
		return rule.hotHandStep() > 0 ? wanted : Movement.NONE;
	}
}
