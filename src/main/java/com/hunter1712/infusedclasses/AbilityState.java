package com.hunter1712.infusedclasses;

/**
 * Transient stance and Hot Hand state: one small read per status path.
 * The Legionary's stance, the live Roulette band and the Gambler's Hot Hand points
 * all die with the session. Stance and band hold no clock; Hot Hand carries its own
 * decay stamps, read and bled by {@link PlayerRuntime} the same way passive stacks
 * are. Rank points mirror the persisted total here so the status reads answer from
 * one shape; the choice module owns the saved truth. The last-dealt stamp and the
 * decay clock are session state, so the idle grace restarts on login.
 */
final class AbilityState {
	private RotateAbility.Stance stance = RotateAbility.Stance.SCUTUM;
	private RouletteAbility.Outcome rouletteOutcome = null;
	private double hotHand = 0.0;
	private long hotHandNextDecayAt = 0L;
	private double rankPoints = 0.0;
	private long rankNextDecayAt = 0L;
	private boolean rankPointsSeeded = false;

	RotateAbility.Stance stance() {
		return stance;
	}

	void stance(RotateAbility.Stance stance) {
		this.stance = stance;
	}

	RouletteAbility.Outcome rouletteOutcome() {
		return rouletteOutcome;
	}

	void rouletteOutcome(RouletteAbility.Outcome rouletteOutcome) {
		this.rouletteOutcome = rouletteOutcome;
	}

	double hotHand() {
		return hotHand;
	}

	double rankPoints() {
		return rankPoints;
	}

	boolean rankPointsSeeded() {
		return rankPointsSeeded;
	}

	/** Mirrors the persisted total into this session: the first seed per lifetime answers, later ones are a no-op. */
	void seedRankPoints(double points) {
		if (rankPointsSeeded) {
			return;
		}
		rankPoints = Math.min(LegionaryRank.CENTURION_AT, Math.max(0.0, points));
		rankPointsSeeded = true;
	}

	/**
	 * Banks one hit's damage-dealt points, stopping at the top of the climb, and
	 * restarts the idle grace: dealing damage is what keeps decay away. A zero
	 * amount banks nothing and stamps nothing.
	 */
	void addRankPoints(double points, long now) {
		if (points <= 0) {
			return;
		}
		rankPoints = Math.min(LegionaryRank.CENTURION_AT, rankPoints + points);
		rankNextDecayAt = now + LegionaryRank.DECAY_GRACE_MS;
	}

	/** Restarts the idle grace without banking: any dealt damage holds decay off, paying or free. */
	void touchRank(long now) {
		rankNextDecayAt = now + LegionaryRank.DECAY_GRACE_MS;
	}

	/**
	 * The tick's rank bleed: past the grace, one point per 10 idle seconds, all
	 * owed time at once, floored at 0. Returns how much was lost, so the caller
	 * can write the decayed total back to the persisted choice.
	 */
	double decayRank(long now) {
		if (rankPoints <= 0) {
			return 0.0;
		}
		if (rankNextDecayAt <= 0) {
			// Seeded points start their grace on the first tick of the session:
			// login restarts the clock, so no offline decay is ever owed.
			rankNextDecayAt = now + LegionaryRank.DECAY_GRACE_MS;
			return 0.0;
		}
		if (now <= rankNextDecayAt) {
			return 0.0;
		}
		long overdue = now - rankNextDecayAt;
		double owed = (overdue / 10_000L) * LegionaryRank.DECAY_PER_10S;
		if (owed <= 0) {
			return 0.0;
		}
		double lost = Math.min(rankPoints, owed);
		rankPoints -= lost;
		rankNextDecayAt = rankPoints <= 0 ? 0L : rankNextDecayAt + (long) (owed / LegionaryRank.DECAY_PER_10S) * 10_000L;
		return lost;
	}

	/** Rank points back to Tiro at 0: death and a class change both start over. */
	void resetRank() {
		rankPoints = 0.0;
		rankNextDecayAt = 0L;
	}

	/** Rank and seed flag together back to a fresh Legionary: the respawn half of the reset. */
	void clearRank() {
		rankPoints = 0.0;
		rankNextDecayAt = 0L;
		rankPointsSeeded = false;
	}

	/**
	 * One non-crit hit banks {@code amount} Hot Hand points (by damage dealt, ADR-0038),
	 * stopping at {@code cap} so no over-bank hides above it, and restarts the quiet
	 * clock. A zero amount banks nothing and stamps nothing.
	 */
	void bumpHotHand(double amount, long now, double cap) {
		if (amount <= 0) {
			return;
		}
		hotHand = Math.min(cap, hotHand + amount);
		hotHandNextDecayAt = now + CritRule.HOT_HAND_GRACE_MS;
	}

	/** A landed crit returns the points to zero and stops the clock. */
	void resetHotHand() {
		hotHand = 0.0;
		hotHandNextDecayAt = 0L;
	}

	/** The tick's Hot Hand bleed: the shared decay rule past the grace, all owed time at once. */
	void decayHotHand(long now) {
		PassiveStacks.Decay step = PassiveStacks.nextDecay(hotHand, hotHandNextDecayAt, now);
		if (step.lost() <= 0) {
			return;
		}
		hotHand = step.stacks();
		hotHandNextDecayAt = step.stacks() <= 0 ? 0L : step.nextDecayAt();
	}

	void resetAll() {
		stance = RotateAbility.Stance.SCUTUM;
		rouletteOutcome = null;
		hotHand = 0.0;
		hotHandNextDecayAt = 0L;
		clearRank();
	}
}
