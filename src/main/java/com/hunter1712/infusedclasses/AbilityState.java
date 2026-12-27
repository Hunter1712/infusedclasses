package com.hunter1712.infusedclasses;

/**
 * Transient stance, flip-record and Hot Hand state: one small read per status path.
 * The Legionary's stance, the last Rotate flip's landing, the live Roulette band and the
 * Gambler's Hot Hand points all die with the session. Stance, flip and band hold no clock;
 * Hot Hand carries its own decay stamps, read and bled by {@link PlayerRuntime} the same
 * way passive stacks are.
 */
final class AbilityState {
	private RotateAbility.Stance stance = RotateAbility.Stance.SCUTUM;
	private RotateAbility.Stance flippedTo = null;
	private RouletteAbility.Outcome rouletteOutcome = null;
	private double hotHand = 0.0;
	private long hotHandNextDecayAt = 0L;

	RotateAbility.Stance stance() {
		return stance;
	}

	void stance(RotateAbility.Stance stance) {
		this.stance = stance;
	}

	RotateAbility.Stance flippedTo() {
		return flippedTo;
	}

	void flippedTo(RotateAbility.Stance flippedTo) {
		this.flippedTo = flippedTo;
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

	/**
	 * One non-crit hit banks {@code amount} Hot Hand points (the hit's swing charge, part
	 * gain), stopping at {@code cap} so no over-bank hides above it, and restarts the quiet
	 * clock. A zero amount banks nothing and stamps nothing.
	 */
	void bumpHotHand(double amount, long now, double cap) {
		if (amount <= 0) {
			return;
		}
		hotHand = Math.min(cap, hotHand + amount);
		hotHandNextDecayAt = now + CritRule.HOT_HAND_GRACE_MS;
	}

	/** A landed crit spends the pocket: the points return to zero and the clock stops. */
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
		flippedTo = null;
		rouletteOutcome = null;
		hotHand = 0.0;
		hotHandNextDecayAt = 0L;
	}
}
