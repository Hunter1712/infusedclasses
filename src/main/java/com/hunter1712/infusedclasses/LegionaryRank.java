package com.hunter1712.infusedclasses;

/**
 * The Legionary's three-step climb: Tiro to Optio to Centurion. Points come only
 * from direct melee killing blows, and every stance number reads the rank the
 * total points have opened. Pure table: the persisted choice and the melee hook
 * read it, the status stack speaks it.
 */
public enum LegionaryRank {
	/** The entry rank: a fresh Legionary, weaker with bigger downsides. */
	TIRO("Tiro", 20),
	/** Today's stance numbers, earned at 20 total points. */
	OPTIO("Optio", 50),
	/** The top of the climb: stronger, downsides shrunk, at 50 total points. */
	CENTURION("Centurion", Integer.MAX_VALUE);

	/** Optio opens at 20 total points. */
	public static final int OPTIO_AT = 20;
	/** Centurion opens at 50 total points, where points stop. */
	public static final int CENTURION_AT = 50;
	/** A player kill pays this many rank points. */
	public static final int PLAYER_KILL_POINTS = 5;

	private final String displayName;
	private final int nextGate;

	LegionaryRank(String displayName, int nextGate) {
		this.displayName = displayName;
		this.nextGate = nextGate;
	}

	/** Display copy: the HUD line and the card share it. */
	public String displayName() {
		return displayName;
	}

	/** Total points that open the next rank, or the sentinel past the top. */
	public int nextGate() {
		return nextGate;
	}

	/** The rank a total point count has opened: gates at 20 and 50. */
	public static LegionaryRank forPoints(int points) {
		if (points >= CENTURION_AT) {
			return CENTURION;
		}
		if (points >= OPTIO_AT) {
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
		return rank.displayName + " " + Math.max(0, points) + "/" + rank.nextGate;
	}
}
