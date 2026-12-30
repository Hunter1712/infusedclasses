package com.hunter1712.infusedclasses;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToLongFunction;

/**
 * The ability roster: one row per ability the mod fires, and the one place its lane, its
 * slot, its gating id, its word, its fire and the stack's view of it live. Consumers walk
 * the rows — {@code /class info}, the HUD's rows decision, {@link BindMorph} and
 * {@link SlotPresses} — so an ability's facts cannot drift between them. Both lane reads
 * derive from the row's {@link Lane}, so a row cannot draw one lane and count down another.
 *
 * <p>One active per class (ADR-0041): the bind walk picks a row rather than an id a
 * second table would map back. The lane read stays split in two (ADR-0023); riders are
 * spelled over their own row's lane's window.
 */
public final class AbilityRoster {
	/** One ability's fire as the row carries it; the float is the press's one roll, read by the wheel only. */
	@FunctionalInterface
	public interface Fire {
		AbilityOutcome fire(ClassDefinition def, PlayerRuntime runtime, long now, float roll);
	}

	/**
	 * One ability's shared facts: the lane it runs on, the id that gates it, its Title
	 * Case word, the rider rules that draw beside its lane line, whether a fired press
	 * plays the cast fanfare, and its fire.
	 */
	public record Row(Lane lane, String ability, String name, List<Rider> riders,
			boolean fans, Fire fire) {
		/** The lane read over the runtime state: the server-side half of the stack's view. */
		public long laneRemaining(PlayerRuntime.State state) {
			return state.laneRemaining(lane);
		}

		/** The lane read over the wire snapshot: the client's half of the stack's view. */
		public long laneRemaining(PlayerStatusPayload status) {
			return status.lane(lane).remainingMs();
		}
	}

	/**
	 * One rider rule: whether it draws beside the lane ({@code wanted}), the window it
	 * reads, and what it says — usually nothing, since the lane's word tells the story.
	 */
	public record Rider(
			Predicate<PlayerStatusPayload> wanted,
			ToLongFunction<PlayerStatusPayload> remaining,
			Function<PlayerStatusPayload, String> label) {
	}

	/** A rider's window remainder: the lane's own window, so a rider cannot read another lane's. */
	private static ToLongFunction<PlayerStatusPayload> windowRemaining(Lane lane) {
		return status -> status.lane(lane).windowRemainingMs();
	}

	/** A window rider that draws while its lane's window lives, saying nothing of its own. */
	private static Rider window(Lane lane) {
		return new Rider(status -> true, windowRemaining(lane), status -> "");
	}

	/** Offload: the loosened window draws its countdown while it lives, spent or not; the price is already paid. */
	public static final Row OFFLOAD = new Row(Lane.OFFLOAD, ClassRegistry.OFFLOAD_ABILITY,
			OffloadAbility.NAME, List.of(window(Lane.OFFLOAD)), true,
			(def, runtime, now, roll) -> OffloadAbility.fire(def, runtime, now));

	/**
	 * Rotate: a pure stance toggle with no rider — flipping arms nothing, so the row
	 * draws its word and countdown alone. Its fire is the one that announces without
	 * fanfare: the toggle carries no cast sound.
	 */
	public static final Row ROTATE = new Row(Lane.ROTATE, ClassRegistry.ROTATE_ABILITY,
			RotateAbility.NAME, List.of(),
			false, (def, runtime, now, roll) -> RotateAbility.fire(def, runtime, now));

	/** The wheel's rider: Zero is the dead band and draws nothing, every other band draws its name. */
	public static final Row ROULETTE = new Row(Lane.ROULETTE, ClassRegistry.ROULETTE_ABILITY,
			RouletteAbility.NAME,
			List.of(new Rider(
					status -> status.rouletteOutcome() != null
							&& status.rouletteOutcome() != RouletteAbility.Outcome.ZERO,
					windowRemaining(Lane.ROULETTE),
					status -> status.rouletteOutcome() == null ? "" : status.rouletteOutcome().label())),
			true, RouletteAbility::fire);

	/** Rows in lane order: the order {@code /class info} prints and the classes carry their actives in. */
	private static final List<Row> ALL = List.of(OFFLOAD, ROTATE, ROULETTE);

	private AbilityRoster() {
	}

	public static List<Row> all() {
		return ALL;
	}

	/** The row for an ability id, null when the id is not an ability this mod fires. */
	public static Row byAbility(String ability) {
		for (Row row : ALL) {
			if (row.ability().equals(ability)) {
				return row;
			}
		}
		return null;
	}
}
