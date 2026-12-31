package com.hunter1712.infusedclasses;

/**
 * One ability lane: the shared key every cooldown, window and lane read is addressed by,
 * and the home of the lane's own cooldown length. A lane is one row, so a seventh window
 * adds a value here — its cooldown beside it, its window constant at the arm site it fires
 * from — never a field, a verb, a snapshot component or a reset line.
 *
 * <p>Plain data, no Minecraft types: tests address lanes directly, and the runtime's map
 * stays behind the lane-keyed verbs.
 */
public enum Lane {
	/** Juggernaut Charge lane: one Momentum spend per 12s. */
	CHARGE(12_000L),
	/** Deleted with Onslaught (ADR-0041): kept only so the wire keeps its lane fields. */
	ONSLAUGHT(0L),
	/** Rotate lock in millis: 3s between stance flips. Owned by the lane that enforces it. */
	ROTATE(3_000L),
	/** Deleted with Aequilibrium (ADR-0041): kept only so the wire keeps its lane fields. */
	OATH(0L),
	/** Gambler Roulette lane: one free spin per 20s (ADR-0044). */
	ROULETTE(20_000L),
	/** Deleted with All In (ADR-0041): kept only so the wire keeps its lane fields. */
	ALL_IN(0L);

	private final long cooldownMs;

	Lane(long cooldownMs) {
		this.cooldownMs = cooldownMs;
	}

	/** The wait this lane enforces after a fire: the lane's own fact, read by the cooldowns and the copy. */
	public long cooldownMs() {
		return cooldownMs;
	}
}
