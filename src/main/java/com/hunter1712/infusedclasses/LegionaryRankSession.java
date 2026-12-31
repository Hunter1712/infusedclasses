package com.hunter1712.infusedclasses;

import java.util.OptionalDouble;

/**
 * The session copy of Legionary rank: the persisted total mirrored into one
 * runtime lifetime, banked by dealt damage and bled while idle. Seeding,
 * banking, decay, reset and the write-back trigger live here, so the adapters
 * only supply player facts and drain what must persist; {@link PlayerClasses}
 * owns the saved truth. The idle clock is session state: seeded points start
 * their grace on the first tick, so login restarts it and no offline decay is
 * ever owed. Pure: time arrives as a parameter, assertable without a game.
 */
final class LegionaryRankSession {
	private double points = 0.0;
	private long nextDecayAt = 0L;
	private boolean seeded = false;
	private double persistedPoints = 0.0;

	/** The mirrored total: what the status read and the stance scaling answer from. */
	double points() {
		return points;
	}

	/** Mirrors the persisted total: the first seed per lifetime answers, later ones are no-ops. */
	void seed(double persisted) {
		if (seeded) {
			return;
		}
		points = LegionaryRank.clamp(persisted);
		persistedPoints = points;
		seeded = true;
	}

	/**
	 * Banks one hit's damage-dealt points, stopping at the top of the climb, and
	 * restarts the idle grace: dealing damage is what keeps decay away. A zero
	 * amount banks nothing and stamps nothing.
	 */
	void add(double amount, long now) {
		if (amount <= 0) {
			return;
		}
		points = LegionaryRank.clamp(points + amount);
		nextDecayAt = now + LegionaryRank.DECAY_GRACE_MS;
	}

	/** Restarts the idle grace without banking: any dealt damage holds decay off, paying or free. */
	void touch(long now) {
		nextDecayAt = now + LegionaryRank.DECAY_GRACE_MS;
	}

	/**
	 * The tick's rank bleed: past the grace, one point per 30 idle seconds, all
	 * owed time at once, floored at 0. The first tick after seeding arms the
	 * grace. Returns how much was lost.
	 */
	double decay(long now) {
		if (points <= 0) {
			return 0.0;
		}
		if (nextDecayAt <= 0) {
			nextDecayAt = now + LegionaryRank.DECAY_GRACE_MS;
			return 0.0;
		}
		if (now <= nextDecayAt) {
			return 0.0;
		}
		long steps = (now - nextDecayAt) / LegionaryRank.DECAY_INTERVAL_MS;
		if (steps <= 0) {
			return 0.0;
		}
		double lost = Math.min(points, (double) steps);
		points -= lost;
		nextDecayAt = points <= 0 ? 0L : nextDecayAt + steps * LegionaryRank.DECAY_INTERVAL_MS;
		return lost;
	}

	/** Rank points back to Tiro at 0, seed flag untouched: a class change starts the climb over. */
	void reset() {
		points = 0.0;
		nextDecayAt = 0L;
	}

	/** A fresh lifetime: total, seed flag and persisted baseline all back to a new climb. */
	void clear() {
		points = 0.0;
		nextDecayAt = 0L;
		seeded = false;
		persistedPoints = 0.0;
	}

	/**
	 * The write-back trigger: the total to persist when it moved since the seed
	 * or the last drain, empty when nothing changed. Draining answers once.
	 */
	OptionalDouble drainPersisted() {
		if (Double.compare(points, persistedPoints) == 0) {
			return OptionalDouble.empty();
		}
		persistedPoints = points;
		return OptionalDouble.of(points);
	}
}
