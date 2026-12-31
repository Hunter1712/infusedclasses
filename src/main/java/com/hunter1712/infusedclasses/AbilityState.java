package com.hunter1712.infusedclasses;

/**
 * Transient stance and Hot Hand state: one small read per status path.
 * The Legionary's stance, the live Roulette band and the Gambler's Hot Hand points
 * all die with the session. Stance and band hold no clock; Hot Hand carries its own
 * decay stamps, read and bled by {@link PlayerRuntime} the same way passive stacks
 * are. Last Stand's ready stamp, save stamp and Morale expiry live beside them,
 * answered against the caller's clock.
 */
final class AbilityState {
	private RotateAbility.Stance stance = RotateAbility.Stance.SCUTUM;
	private RouletteAbility.Outcome rouletteOutcome = null;
	private double hotHand = 0.0;
	private long hotHandNextDecayAt = 0L;
	private long lastStandReadyAt = 0L;
	private long lastStandSavedAt = 0L;
	private long moraleUntil = 0L;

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

	/** Whether the Last Stand save is ready at {@code now}. */
	boolean lastStandReady(long now) {
		return now >= lastStandReadyAt;
	}

	/** Millis left until the save is ready again, 0 when ready. */
	long lastStandRemaining(long now) {
		return Math.max(0L, lastStandReadyAt - now);
	}

	/** Whether a save fired within the settle grace: a same-chain settle bonus re-saves. */
	boolean lastStandJustSaved(long now) {
		return lastStandSavedAt > 0 && now - lastStandSavedAt <= LastStand.SETTLE_GRACE_MS;
	}

	/** Consumes the save: ready again after the re-arm wait, and stamped for the settle grace. */
	void consumeLastStand(long now) {
		lastStandReadyAt = now + LastStand.REARM_MS;
		lastStandSavedAt = now;
	}

	/** Raises Morale: live for its window from {@code now}; a fresh kill refreshes it. */
	void stampMorale(long now) {
		moraleUntil = now + LastStand.MORALE_MS;
	}

	/** Millis of Morale left at {@code now}, 0 when it has run out. */
	long moraleRemaining(long now) {
		return Math.max(0L, moraleUntil - now);
	}

	void resetAll() {
		stance = RotateAbility.Stance.SCUTUM;
		rouletteOutcome = null;
		hotHand = 0.0;
		hotHandNextDecayAt = 0L;
		lastStandReadyAt = 0L;
		lastStandSavedAt = 0L;
		moraleUntil = 0L;
	}
}
