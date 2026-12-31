package com.hunter1712.infusedclasses;


import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The stack's rows decision: given the last snapshot and the millis elapsed since it
 * arrived, returns the whole status stack as rows. Pure — no screen, player or clock
 * enters, so the roster, the countdowns and the show/hide rules are assertable in JUnit
 * and the HUD element only draws what this returns.
 *
 * <p>The stack speaks words: ability, stance and state names in Title Case, never badges
 * and never keys — a remapped key cannot make the stack lie, and a name reads without a
 * legend. The words are the owners' own: the {@link AbilityRoster} carries the ability
 * names, the stance its display name, the passive and the crit rule their own. Row order
 * is fixed: the anchored stance (Legionary), the one skill row, then the state rows
 * (Momentum, Hot Hand; counts show one decimal; Last Stand shows its re-arm count
 * and Morale rides after a dot). The skill
 * row is the class's fired row — {@link BindMorph#rowFor} — so the stack cannot draw one
 * skill while the key fires another. Each lane line is its roster row's: the word,
 * the countdown, and whatever riders the row's rules draw beside them — usually a dotted
 * bare window number, since one window per lane needs no word; the Roulette band rider is
 * the one rider that keeps its word, because which band spun is the information. A
 * classless or unknown class id renders no rows at all.
 *
 * <p>Countdowns are whole seconds, rounded up, so a live chip never reads zero; a ready
 * lane draws dim with no number and the missing number is what marks it ready.
 */
public final class StatusHud {
	/**
	 * One chip: its words (empty on a bare rider), its number text (empty for a ready lane
	 * and for the stance), lit versus dim, and whether it rides another chip's line.
	 */
	public record Chip(String label, String value, boolean lit, boolean rider) {
	}

	/** One row: the chips that draw together on one line, a lane chip followed by its riders. */
	public record Row(List<Chip> chips) {
	}

	private StatusHud() {
	}

	/** The whole stack at this snapshot plus elapsed: empty for classless and unknown classes. */
	public static List<Row> rows(PlayerStatusPayload status, long elapsedMs) {
		ClassDefinition def = status.classId() == null || status.classId().isEmpty()
				? null
				: ClassRegistry.byId(status.classId());
		if (def == null) {
			return List.of();
		}
		long elapsed = Math.max(0L, elapsedMs);
		List<Row> rows = new ArrayList<>();
		boolean legionary = def.hasAbility(ClassRegistry.ROTATE_ABILITY);
		if (legionary) {
			RotateAbility.Stance stance = status.state().stance() == null
					? RotateAbility.Stance.SCUTUM : status.state().stance();
			rows.add(new Row(List.of(
					new Chip(stance.displayName(), "", true, false))));
		}
		// The class's one skill row: the very row the key fires.
		rows.add(laneRow(status, BindMorph.rowFor(def), elapsed));
		ConditionalPassive momentum = def.passiveForTrigger(Trigger.ON_HIT_DEALT);
		if (momentum != null && status.bar().stacks() > 0) {
			rows.add(new Row(List.of(
					new Chip(momentum.name(), momentumValue(status, elapsed), true, false))));
		}
		if (def.critRule().hasDice() && status.state().hotHand() > 0) {
			rows.add(new Row(List.of(new Chip(CritRule.HOT_HAND, ConditionalPassive.oneDecimal(status.state().hotHand()), true, false))));
		}
		if (legionary && (status.lastStandRemainingMs() > elapsed || status.moraleRemainingMs() > elapsed)) {
			List<Chip> chips = new ArrayList<>();
			String value = status.lastStandRemainingMs() > elapsed
					? countdown(status.lastStandRemainingMs() - elapsed) : "";
			chips.add(new Chip(LastStand.NAME, value, status.lastStandRemainingMs() > elapsed, false));
			if (status.moraleRemainingMs() > elapsed) {
				chips.add(rider("Morale", status.moraleRemainingMs() - elapsed));
			}
			rows.add(new Row(List.copyOf(chips)));
		}
		// A definition whose abilities map to no lane draws no row rather than a blank one.
		rows.removeIf(row -> row.chips().isEmpty());
		return List.copyOf(rows);
	}

	/**
	 * One lane line, drawn from the row itself: the word and its countdown, then every
	 * rider the row's rules say draws — each with its own window countdown, bare unless
	 * the rule carries a word.
	 */
	private static Row laneRow(PlayerStatusPayload status, AbilityRoster.Row row, long elapsed) {
		if (row == null) {
			return new Row(List.of());
		}
		List<Chip> chips = new ArrayList<>();
		chips.add(lane(row.name(), row.laneRemaining(status), elapsed));
		for (AbilityRoster.Rider rider : row.riders()) {
			long remaining = rider.remaining().applyAsLong(status);
			if (rider.wanted().test(status) && remaining > elapsed) {
				chips.add(rider(rider.label().apply(status), remaining - elapsed));
			}
		}
		return new Row(List.copyOf(chips));
	}

	/**
	 * Momentum's words: stacks, then the countdown to the next stack the bleed owes while
	 * one is owed. A stale snapshot — stacks still reported, the clock already past — prints
	 * bare stacks rather than a `0s`, so the number only ever shows live time.
	 */
	private static String momentumValue(PlayerStatusPayload status, long elapsed) {
		long grace = status.bar().graceRemainingMs() - elapsed;
		return grace > 0
				? ConditionalPassive.oneDecimal(status.bar().stacks()) + " \u00b7 " + countdown(grace)
				: ConditionalPassive.oneDecimal(status.bar().stacks());
	}

	/** A lane chip: lit with its countdown while cooling, dim with no number the moment it is ready. */
	private static Chip lane(String label, long remainingMs, long elapsedMs) {
		return remainingMs > elapsedMs
				? new Chip(label, countdown(remainingMs - elapsedMs), true, false)
				: new Chip(label, "", false, false);
	}

	/** A rider chip: label usually empty — the lane's word tells the story — and its number is the ride. */
	private static Chip rider(String label, long remainingMs) {
		return new Chip(label, countdown(remainingMs), true, true);
	}

	/**
	 * Countdown text for the stack: whole seconds, rounded up, so the last second reads
	 * {@code 1s} until the moment the lane is ready and the number is gone.
	 */
	private static String countdown(long remainingMs) {
		return String.format(Locale.ROOT, "%ds", (Math.max(0L, remainingMs) + 999L) / 1000L);
	}
}
