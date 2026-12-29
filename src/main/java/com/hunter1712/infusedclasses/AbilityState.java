package com.hunter1712.infusedclasses;

/**
 * Transient stance and Hot Hand state: one small read per status path.
 * The Legionary's stance, the live Roulette band and the Gambler's Hot Hand points
 * all die with the session. Stance and band hold no clock; Hot Hand carries its own
 * decay stamps, read and bled by {@link PlayerRuntime} the same way passive stacks
 * are. Rank points mirror the persisted total here so the status reads answer from
 * one shape; the choice module owns the saved truth.
 */
final class AbilityState {
	private RotateAbility.Stance stance = RotateAbility.Stance.SCUTUM;
	private RouletteAbility.Outcome rouletteOutcome = null;
	private double hotHand = 0.0;
	private long hotHandNextDecayAt = 0L;
	private int rankPoints = 0;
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

	int rankPoints() {
		return rankPoints;
	}

	boolean rankPointsSeeded() {
		return rankPointsSeeded;
	}

	/** Mirrors the persisted total into this session: the first seed per lifetime answers, later ones are a no-op. */
	void seedRankPoints(int points) {
		if (rankPointsSeeded) {
			return;
		}
		rankPoints = Math.max(0, points);
		rankPointsSeeded = true;
	}

	/** Banks killing-blow points, stopping at the top of the climb where points stop. */
	void addRankPoints(int points) {
		if (points <= 0) {
			return;
		}
		rankPoints = Math.min(LegionaryRank.CENTURION_AT, rankPoints + points);
	}

	/** Rank points back to Tiro at 0: death and a class change both start over. */
	void resetRank() {
		rankPoints = 0;
	}

	/** Rank and seed flag together back to a fresh Legionary: the respawn half of the reset. */
	void clearRank() {
		rankPoints = 0;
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
