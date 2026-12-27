package com.hunter1712.infusedclasses;

import java.util.HashMap;
import java.util.Map;

/**
 * Conditional-passive stack storage: the bar, its feed stamp and the clock its bleed runs
 * on, keyed by the passive definition, never by its name. Pure: no player, clock or choice
 * in here — time and the class arrive as parameters, so feeding, spending and the
 * per-second bleed are assertable without a game.
 *
 * <p>Counts are fractional (ADR-0037): a dealt hit feeds its trigger amount scaled by swing
 * charge (part gain). Past the grace the bar bleeds at the shared decay rate; the step is a
 * pure function of the count, the next-loss stamp and {@code now}, so a catch-up tick loses
 * exactly what the seconds owed it. Spending moves the count only and never re-stamps the
 * clock. Stacks are transient: they do not survive relog or respawn. {@link PlayerRuntime}
 * owns the only instance per player and coordinates this with cooldowns and ability windows.
 */
final class PassiveStacks {
	/** One held bar: the count, the last feed stamp and the next moment a loss is owed. */
	private record Held(double stacks, long lastFeedAt, long nextDecayAt) {
		static final Held EMPTY = new Held(0.0, 0L, 0L);
	}

	/** One decay step's answer: the count after it, the next-loss stamp, and how much was lost. */
	record Decay(double stacks, long nextDecayAt, double lost) {
	}

	private final Map<ConditionalPassive, Held> held = new HashMap<>();

	/** Current stacks for a passive, 0 when never triggered. */
	double stacks(ConditionalPassive passive) {
		return held.getOrDefault(passive, Held.EMPTY).stacks();
	}

	/**
	 * Feeds every passive on the given class whose earns name the trigger, each by its own
	 * amount scaled by {@code charge} (part gain: a 65% hit feeds 65% of the amount), capped,
	 * and re-stamps the bleed: a feed at any stack count restarts the quiet clock. A zero-charge
	 * hit feeds nothing and stamps nothing. Unknown triggers, a missing class and trigger-less
	 * classes are inert, as is a charge of zero or less.
	 */
	void onTrigger(ClassDefinition def, Trigger trigger, long now, float charge) {
		if (def == null || charge <= 0.0F) {
			return;
		}
		for (ConditionalPassive passive : def.passives()) {
			double gained = passive.amountFor(trigger) * charge;
			if (gained > 0) {
				feed(passive, gained, now);
			}
		}
	}

	/** One feed: bump by the amount, capped, and re-stamp the quiet clock. */
	private void feed(ConditionalPassive passive, double amount, long now) {
		Held current = held.getOrDefault(passive, Held.EMPTY);
		double capped = Math.min(passive.maxStacks(), current.stacks() + amount);
		held.put(passive, new Held(capped, now, now + passive.graceSeconds() * 1000L));
	}

	/**
	 * Spends up to {@code n} stacks: the amount actually spent, 0 when the bar is empty.
	 * A spend moves the count only; the bleed clock keeps running from the last feed.
	 */
	double spend(ConditionalPassive passive, double n) {
		Held current = held.getOrDefault(passive, Held.EMPTY);
		double spent = Math.min(Math.max(0.0, n), current.stacks());
		if (spent <= 0) {
			return 0.0;
		}
		double left = current.stacks() - spent;
		if (left <= 0) {
			held.remove(passive);
		} else {
			held.put(passive, new Held(left, current.lastFeedAt(), current.nextDecayAt()));
		}
		return spent;
	}

	/**
	 * The tick's bleed for every passive on the class: the shared decay rate per whole second
	 * past the grace, folded through the pure step so a catch-up tick covers every owed second.
	 */
	void decay(ClassDefinition def, long now) {
		if (def == null) {
			return;
		}
		for (ConditionalPassive passive : def.passives()) {
			Held current = held.get(passive);
			if (current == null) {
				continue;
			}
			Decay step = nextDecay(current.stacks(), current.nextDecayAt(), now);
			if (step.lost() <= 0) {
				continue;
			}
			if (step.stacks() <= 0) {
				held.remove(passive);
			} else {
				held.put(passive, new Held(step.stacks(), current.lastFeedAt(), step.nextDecayAt()));
			}
		}
	}

	/**
	 * One decay step, pure: the count after the seconds owed at {@code now}, the next
	 * loss's stamp, and how much was lost. At the grace's own moment nothing is lost
	 * ({@code >}, never {@code >=}); a millisecond past it one whole second's worth goes,
	 * and every further whole second the same, so a long-quiet bar catches up in one step.
	 * A bar holding less than the owed seconds loses only what it holds.
	 */
	static Decay nextDecay(double stacks, long nextDecayAt, long now) {
		if (stacks <= 0) {
			return new Decay(0.0, 0L, 0.0);
		}
		long overdue = now - nextDecayAt;
		if (overdue <= 0) {
			return new Decay(stacks, nextDecayAt, 0.0);
		}
		long seconds = (overdue + 999L) / 1000L;
		double lost = Math.min(stacks, seconds * ConditionalPassive.DECAY_PER_SECOND);
		double left = stacks - lost;
		return new Decay(left, left <= 0 ? 0L : nextDecayAt + seconds * 1000L, lost);
	}

	/** Drops stacks for one class's passives: class switch leaves no stale counts behind. */
	void clear(ClassDefinition def) {
		if (def == null) {
			return;
		}
		for (ConditionalPassive passive : def.passives()) {
			held.remove(passive);
		}
	}

	/** Millis until the quiet grace ends, 0 once the bar is bleeding. The bleed's own clock
	 *  (nextDecayAt) is advanced by decay and is not grace — once grace has expired there is
	 *  no countdown left to show, just the falling count. */
	long graceRemaining(ConditionalPassive passive, long now) {
		Held current = held.get(passive);
		if (current == null || current.stacks() <= 0) {
			return 0L;
		}
		long graceEndsAt = current.lastFeedAt() + passive.graceSeconds() * 1000L;
		long remaining = graceEndsAt - now;
		return remaining > 0 ? remaining : 0L;
	}

	/**
	 * The feed clock's last stamp for this passive, 0 when it holds none. Not remaining
	 * time: the same value across a quiet second, and a new value every feed — a hit at
	 * the stack cap re-stamps without moving the count, and this is how that reads.
	 */
	long graceStamp(ConditionalPassive passive) {
		Held current = held.get(passive);
		return current == null ? 0L : current.lastFeedAt();
	}
}
