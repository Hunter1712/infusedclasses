package com.hunter1712.infusedclasses;

/**
 * The Legionary's three-step climb: Tiro to Optio to Centurion. Points follow
 * melee damage dealt (1 point per 10 damage, fractions kept inside), every
 * stance number reads the rank the total points have opened, and idle points
 * decay after a grace. Pure table: the persisted choice, the melee plan, the
 * tick and the status stack all read it.
 */
public enum LegionaryRank {
	/** The entry rank: a fresh Legionary, weaker with bigger downsides. Opens at 0. */
	TIRO("Tiro", 0),
	/** Today's stance numbers, earned at 60 total points of damage dealt. */
	OPTIO("Optio", 60),
	/** The top of the climb: stronger, downsides shrunk, at 200 total points, where points stop. */
	CENTURION("Centurion", 200);

	/** Optio opens at 60 total points. */
	public static final int OPTIO_AT = OPTIO.opensAt;
	/** Centurion opens at 200 total points, where points stop. */
	public static final int CENTURION_AT = CENTURION.opensAt;
	/** Damage dealt per rank point: 1 point per 10 damage. */
	public static final double DAMAGE_PER_POINT = 10.0;
	/** Idle grace before decay starts, in millis: 2 minutes without dealing damage. */
	public static final long DECAY_GRACE_MS = 120_000L;
	/** Decay rate in points per 10 seconds idle. */
	public static final double DECAY_PER_10S = 1.0;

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

	/** The rank a total point count has opened: gates at 60 and 200. */
	public static LegionaryRank forPoints(double points) {
		if (points >= CENTURION.opensAt) {
			return CENTURION;
		}
		if (points >= OPTIO.opensAt) {
			return OPTIO;
		}
		return TIRO;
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

	/** The total inside the climb: floored at 0, capped at the top gate, so a stale save can never read past it. */
	public static double clamp(double points) {
		return Math.min(CENTURION_AT, Math.max(0.0, points));
	}
}
