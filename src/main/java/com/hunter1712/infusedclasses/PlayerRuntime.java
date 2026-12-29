package com.hunter1712.infusedclasses;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Transient per-player state: conditional-passive stacks and ability cooldowns. Nothing here is
 * persisted or copied, so all of it dies with the session. The server entry holds one per player
 * and owns that lifetime: created on first use, empty again after a respawn, dropped on logout.
 *
 * <p>Time arrives as a parameter and the class whose passives these are is passed in too, so this
 * module holds no clock and no reference to anyone's choice. Stack storage lives in
 * {@link PassiveStacks}, ability windows in {@link AbilityWindows}, stance/Hot Hand in
 * {@link AbilityState}, and cooldowns in {@link Cooldowns}. This module coordinates them and
 * exposes one transient read: {@link #state}.
 *
 * <p>Reads cross one seam: {@link #state} answers the whole transient read at a {@code now},
 * so the status paths take one shape and one clock. Everything below it mutates.
 */
public final class PlayerRuntime {
	private final Cooldowns cooldowns = new Cooldowns();
	private final AbilityWindows windows = new AbilityWindows();
	private final PassiveStacks passiveStacks = new PassiveStacks();
	private final AbilityState abilityState = new AbilityState();

	/**
	 * The whole transient read at {@code now}: the one shape every status path crosses
	 * this seam with, so lane and window reads cannot re-state their semantics per
	 * caller. One {@link LaneRead} per lane; {@code stance} is Scutum until the first
	 * Rotate. The bar is not lane state and is read off the runtime by the callers that
	 * need it (the snapshot, the applier, the melee plan).
	 */
	public record State(
			Map<Lane, LaneRead> lanes,
			RouletteAbility.Outcome rouletteOutcome,
			RotateAbility.Stance stance,
			double hotHand,
			double rankPoints) {
		/** Milliseconds left on a lane, 0 when ready. */
		public long laneRemaining(Lane lane) {
			return lanes.get(lane).remainingMs();
		}

		/** A lane's whole read: its cooldown, its window remainder and its live flag. */
		public LaneRead lane(Lane lane) {
			return lanes.get(lane);
		}

		/**
		 * Whether anything a client cannot derive moved since the given read: the discrete
		 * facts plus each lane's armed flags, never raw remainders, which decay on every
		 * rebuild. A null previous read is always a move (nothing was sent).
		 */
		public boolean movedSince(State prev) {
			if (prev == null) {
				return true;
			}
			if (!Objects.equals(rouletteOutcome, prev.rouletteOutcome())
					|| !Objects.equals(stance, prev.stance())
					|| Double.compare(hotHand, prev.hotHand()) != 0
					|| Double.compare(rankPoints, prev.rankPoints()) != 0) {
				return true;
			}
			for (Lane lane : Lane.values()) {
				LaneRead self = lanes.get(lane);
				LaneRead before = prev.lane(lane);
				if (armed(self.remainingMs()) != armed(before.remainingMs())
						|| armed(self.windowRemainingMs()) != armed(before.windowRemainingMs())
						|| self.windowPending() != before.windowPending()) {
					return true;
				}
			}
			return false;
		}

		private static boolean armed(long remainingMs) {
			return remainingMs > 0;
		}
	}

	/** One clock, one shape: every fact the status paths read, taken at the same {@code now}. */
	public State state(long now) {
		EnumMap<Lane, LaneRead> lanes = new EnumMap<>(Lane.class);
		for (Lane lane : Lane.values()) {
			lanes.put(lane, new LaneRead(
					cooldowns.remaining(lane, now),
					windows.remainingMs(lane, now),
					oneShot(lane, now)));
		}
		return new State(
				lanes,
				windows.isLive(Lane.ROULETTE, now) ? abilityState.rouletteOutcome() : null,
				abilityState.stance(),
				abilityState.hotHand(),
				abilityState.rankPoints());
	}

	/** The lane's live read at {@code now}: its window's flag while the window runs. */
	private boolean oneShot(Lane lane, long now) {
		return windows.hasPending(lane, now);
	}

	// Joint arms: lane plus window stamped together, so a fired press can never arm one
	// without the other. The duration is the firing ability's own constant, passed in at
	// its arm site (or, for the two landings that carry one, named by the landing); the
	// trigger read the same lane at the same now, so the use here cannot fail for a fired press.
	/** Arms the lane and stamps its window together: every fired press. */
	public boolean arm(Lane lane, long now, long windowMs) {
		if (!cooldowns.use(lane, now)) {
			return false;
		}
		windows.arm(lane, now, windowMs);
		return true;
	}

	/** Arms the rotate lock and flips to the landing together: fired Rotate presses only. */
	public boolean rotate(long now, RotateAbility.Stance landing) {
		if (!arm(Lane.ROTATE, now, 0L)) {
			return false;
		}
		abilityState.stance(landing);
		return true;
	}

	/** Arms the Roulette lane and records the landed band together: fired spins only. */
	public boolean roulette(long now, RouletteAbility.Outcome outcome) {
		if (!arm(Lane.ROULETTE, now, RouletteAbility.WINDOW_TICKS * 50L)) {
			return false;
		}
		abilityState.rouletteOutcome(outcome);
		return true;
	}

	/**
	 * Ends a lane's window early, its cooldown untouched: the owner of a window whose
	 * duration is not purely the clock (Onslaught lasts its bar too) says when it is over.
	 * Nothing owed is spilled — a timed window's rate is read while it lives and nowhere else.
	 */
	public void endWindow(Lane lane) {
		windows.clear(lane);
	}

	/** One non-crit hit banks the given Hot Hand points, stopping at the rule's cap. */
	public void bumpHotHand(double amount, long now, double cap) {
		abilityState.bumpHotHand(amount, now, cap);
	}

	/** A landed crit returns the points to zero: called by the hit settle with the plan's movement. */
	public void resetHotHand() {
		abilityState.resetHotHand();
	}

	/** Whether the persisted rank total has been mirrored into this runtime's lifetime yet. */
	public boolean rankSeeded() {
		return abilityState.rankPointsSeeded();
	}

	/**
	 * Mirrors the persisted rank total into this runtime: the first seed per runtime
	 * lifetime answers, later ones are no-ops, so earnings bank on top of the saved
	 * total exactly once per session.
	 */
	public void seedRankPoints(double points) {
		abilityState.seedRankPoints(points);
	}

	/** Banks one hit's damage-dealt points and restarts the idle grace, stopping at the top of the climb. */
	public void addRankPoints(double points, long now) {
		abilityState.addRankPoints(points, now);
	}

	/** Restarts the idle grace without banking: any dealt damage holds decay off, paying or free. */
	public void touchRank(long now) {
		abilityState.touchRank(now);
	}

	/**
	 * The tick's rank bleed: past the grace, one point per 10 idle seconds, can
	 * drop ranks. Returns how much was lost so the caller persists the decayed total.
	 */
	public double decayRank(long now) {
		return abilityState.decayRank(now);
	}

	/** The mirrored rank total, for the persisted write-back. */
	public double rankPointsTotal() {
		return abilityState.rankPoints();
	}

	/** Rank points back to Tiro at 0, seeded flag untouched: a class change starts the climb over. */
	public void resetRank() {
		abilityState.resetRank();
	}

	/**
	 * Reset for class switch and respawn: every lane, window, landing, the stance, the
	 * Hot Hand and the rank mirror start empty. The adapter calls this, not ability
	 * callers.
	 */
	public void resetAll() {
		cooldowns.reset();
		windows.clearAll();
		abilityState.resetAll();
	}

	/** Current stacks for a passive, 0 when never triggered. */
	public double stacks(ConditionalPassive passive) {
		return passiveStacks.stacks(passive);
	}

	/**
	 * One bar's whole read at {@code now}: its count, the grace millis left and the feed
	 * stamp. The snapshot takes this one value instead of three forwards, so the three
	 * facts that travel together are assembled once.
	 */
	public BarRead bar(ConditionalPassive passive, long now) {
		return new BarRead(passiveStacks.stacks(passive),
				passiveStacks.graceRemaining(passive, now),
				passiveStacks.graceStamp(passive));
	}

	/** One bar's whole wire read: the count, the grace remainder and the feed stamp. */
	public record BarRead(double stacks, long graceRemainingMs, long graceStampMs) {
		/** No bar at all, for a classless player. */
		public static final BarRead NONE = new BarRead(0.0, 0L, 0L);
	}

	/** Feeds one bar by an exact amount (ADR-0038): capped, and a positive feed re-stamps the bleed. */
	public void feedStacks(ConditionalPassive passive, double amount, long now) {
		passiveStacks.feed(passive, amount, now);
	}

	/** Spends up to {@code n} stacks through the passive applier's price: the amount actually spent, 0 when the bar is empty. */
	public double spendStacks(ConditionalPassive passive, double n) {
		return passiveStacks.spend(passive, n);
	}

	/**
	 * The tick's bleed: the shared decay rate per whole second past the grace, for every
	 * passive on the class and for the Hot Hand points. The applier runs this before
	 * reconciling, so a drained bar reconciles to the row it names now and the Onslaught
	 * end reads the same count.
	 */
	public void decay(ClassDefinition def, long now) {
		passiveStacks.decay(def, now);
		// Hot Hand bleeds under the same rule, on the classed tick the applier runs.
		abilityState.decayHotHand(now);
	}

	/** Drops stacks for one class's passives: class switch leaves no stale counts behind. */
	public void clear(ClassDefinition def) {
		passiveStacks.clear(def);
	}
}
