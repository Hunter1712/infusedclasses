package com.hunter1712.infusedclasses;

/**
 * The Legionary's five-step climb: Tiro, Miles, Hastatus, Princeps, Centurion,
 * each opening 50 points past the last. Points follow melee damage dealt
 * (1 point per 10 damage, fractions kept inside), every stance number reads the
 * rank the total points have opened, and idle points decay after a grace. Pure
 * table: the persisted choice, the melee plan, the tick and the status stack
 * all read it.
 */
public enum LegionaryRank {
	/** The entry rank: a fresh Legionary. Opens at 0. */
	TIRO("Tiro", 0),
	/** The second step, at 50 total points of damage dealt. */
	MILES("Miles", 50),
	/** The middle step, at 100 total points. */
	HASTATUS("Hastatus", 100),
	/** The fourth step, at 150 total points. */
	PRINCEPS("Princeps", 150),
	/** The top of the climb, at 200 total points, where points stop. */
	CENTURION("Centurion", 200);

	/** Centurion opens at 200 total points, where points stop. */
	public static final int CENTURION_AT = CENTURION.opensAt;
	/** Damage dealt per rank point: 1 point per 10 damage. */
	public static final double DAMAGE_PER_POINT = 10.0;
	/** Idle grace before decay starts, in millis: 30 seconds without dealing damage. */
	public static final long DECAY_GRACE_MS = 30_000L;
	/** Decay interval in millis past the grace: 1 point lost per interval. */
	public static final long DECAY_INTERVAL_MS = 30_000L;

	/** Whether a victim pays rank points: players and hostile monsters do; animals and neutrals do not. */
	public static final boolean PAYING = true;
	/** Whether a victim pays no rank points: animals, neutrals and ambient mobs. */
	public static final boolean FREE = false;

	private final String displayName;
	private final int opensAt;

	LegionaryRank(String displayName, int opensAt) {
		this.displayName = displayName;
		this.opensAt = opensAt;
	}

	/** Display copy: the HUD line and the card share it. */
	public String displayName() {
		return displayName;
	}

	/** Total points that open this rank. */
	public int opensAt() {
		return opensAt;
	}

	/** The rank a total point count has opened: the highest gate the total reaches. */
	public static LegionaryRank forPoints(double points) {
		LegionaryRank rank = TIRO;
		for (LegionaryRank candidate : values()) {
			if (points >= candidate.opensAt) {
				rank = candidate;
			}
		}
		return rank;
	}

	/** Points one hit's damage dealt banks: damage / 10, floored at 0. */
	public static double pointsForDamage(double damageDealt) {
		return Math.max(0.0, damageDealt) / DAMAGE_PER_POINT;
	}

	/**
	 * HUD words: rank, middle dot, points held to one decimal — the same shape at
	 * every rank, `Centurion · 200.0` at the top. The middle dot matches the chip
	 * joiner, so the rank never reads as a sentence end.
	 */
	public static String hudText(double points) {
		return forPoints(points).displayName + " \u00b7 " + ConditionalPassive.oneDecimal(clamp(points));
	}

	/** The total inside the climb: floored at 0, capped at the top gate, so a stale save can never read past it. NaN reads as 0. */
	public static double clamp(double points) {
		if (Double.isNaN(points)) {
			return 0.0;
		}
		return Math.min(CENTURION_AT, Math.max(0.0, points));
	}
}
