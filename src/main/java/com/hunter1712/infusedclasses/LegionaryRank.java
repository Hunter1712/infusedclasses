package com.hunter1712.infusedclasses;

/**
 * The Legionary's three-step climb: Tiro to Optio to Centurion. Points come only
 * from direct melee killing blows, and every stance number reads the rank the
 * total points have opened. Pure table: the persisted choice and the melee hook
 * read it, the status stack speaks it.
 */
public enum LegionaryRank {
	/** The entry rank: a fresh Legionary, weaker with bigger downsides. Opens at 0. */
	TIRO("Tiro", 0),
	/** Today's stance numbers, earned at 20 total points. */
	OPTIO("Optio", 20),
	/** The top of the climb: stronger, downsides shrunk, at 50 total points. */
	CENTURION("Centurion", 50);

	/** Optio opens at 20 total points. */
	public static final int OPTIO_AT = OPTIO.opensAt;
	/** Centurion opens at 50 total points, where points stop. */
	public static final int CENTURION_AT = CENTURION.opensAt;
	/** A player kill pays this many rank points. */
	public static final int PLAYER_KILL_POINTS = 5;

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

	/** Total points that open the next rank, or the sentinel past the top. */
	public int nextGate() {
		return switch (this) {
			case TIRO -> OPTIO.opensAt;
			case OPTIO -> CENTURION.opensAt;
			case CENTURION -> Integer.MAX_VALUE;
		};
	}

	/** The rank a total point count has opened: gates at 20 and 50. */
	public static LegionaryRank forPoints(int points) {
		if (points >= CENTURION.opensAt) {
			return CENTURION;
		}
		if (points >= OPTIO.opensAt) {
			return OPTIO;
		}
		return TIRO;
	}

	/**
	 * Points from one monster killing blow: one per 20 max health, at least one,
	 * with no cap. Spawner monsters count: the hook reads the victim's own health
	 * as it stands, never how it was spawned.
	 */
	public static int pointsForMonsterKillingBlow(float maxHealth) {
		return Math.max(1, (int) Math.floor(maxHealth / 20.0F));
	}

	/** Total points toward the next gate, stopping at the top: {@code Centurion MAX} there. */
	public static String hudText(int points) {
		LegionaryRank rank = forPoints(points);
		if (rank == CENTURION) {
			return rank.displayName + " MAX";
		}
		return rank.displayName + " " + Math.max(0, points) + "/" + rank.nextGate();
	}
}
