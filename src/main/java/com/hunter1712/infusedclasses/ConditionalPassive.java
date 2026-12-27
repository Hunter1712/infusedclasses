package com.hunter1712.infusedclasses;

import java.util.List;
import java.util.Locale;
import java.util.function.DoubleFunction;

/**
 * Conditional passive, the one live shape: a bar fed by earning events and their amounts,
 * a cap, three-checkpoint tiers of attributes, and a grace before the bar bleeds at the
 * shared decay rate. Counts are fractional (ADR-0037): a dealt hit feeds its trigger amount
 * scaled by swing charge. Plain data, no game bootstrap needed, so tests assert on it
 * directly. The picker copy is generated from these numbers, so it can say what the passive
 * does but never an earning event its earns do not carry. The bar also names the attribute
 * rows it writes at a stack count, so the applier reconciles every bar through one shape
 * instead of a per-bar dispatch.
 *
 * @param name the passive's word, as the stack and the card draw it
 * @param earns the events that feed the bar, each with its own amount and its own copy
 * @param maxStacks the bar's ceiling: headroom above the top tier is spend reserve
 * @param tiers the checkpoints, ascending: the bar reads the last one it has reached
 * @param graceSeconds quiet seconds after a feed before the bar starts bleeding
 * @param barRows the modifier rows the bar writes at a stack count; empty when it writes none
 */
public record ConditionalPassive(
		String name,
		List<Earn> earns,
		double maxStacks,
		List<Tier> tiers,
		int graceSeconds,
		DoubleFunction<List<PassiveEffect.Modifier>> barRows
) {
	/** The one decay rate every decaying count bleeds at past its grace (ADR-0037). */
	public static final double DECAY_PER_SECOND = 1.0;

	/** A bar that writes no attribute rows, for passives that only carry semantics. */
	public ConditionalPassive(String name, List<Earn> earns, double maxStacks, List<Tier> tiers, int graceSeconds) {
		this(name, earns, maxStacks, tiers, graceSeconds, stacks -> List.of());
	}
	/** One earning event: the trigger plus what it pays at full charge, scaled by charge on a real hit. */
	public record Earn(Trigger trigger, double stacks) {
	}

	/**
	 * One checkpoint: the bar's floor for this row, its word, and what the row is worth
	 * in armor, move-speed weight (an absolute delta; negative is slower) and knockback
	 * resistance.
	 */
	public record Tier(double threshold, String name, double armor, double weight, double knockback) {
	}

	/** Whether any earning event names this trigger. */
	public boolean earnsOn(Trigger trigger) {
		return amountFor(trigger) > 0;
	}

	/** Every modifier this bar can write: the full reconcile set, at max stacks. */
	public List<PassiveEffect.Modifier> allRows() {
		return barRows().apply(maxStacks());
	}

	/** What one feed of this trigger pays at full charge, 0 when nothing earns on it. */
	public double amountFor(Trigger trigger) {
		for (Earn earn : earns) {
			if (earn.trigger().equals(trigger)) {
				return earn.stacks();
			}
		}
		return 0;
	}

	/** The row the bar has reached, null below the first checkpoint. The last row holds above its floor. */
	public Tier tierFor(double stacks) {
		Tier reached = null;
		for (Tier tier : tiers) {
			if (stacks >= tier.threshold()) {
				reached = tier;
			}
		}
		return reached;
	}

	/** The reached row's word, empty below the first checkpoint. */
	public String tierNameFor(double stacks) {
		Tier tier = tierFor(stacks);
		return tier == null ? "" : tier.name();
	}

	/** The rules copy: earns, cap and bleed rate. Generated from the numbers so it cannot drift from behaviour. */
	public String rulesDesc() {
		StringBuilder copy = new StringBuilder();
		for (Earn earn : earns) {
			// Part gain (ADR-0037): the feed is the amount scaled by swing charge.
			copy.append(earn.trigger().earn()).append(": +power (up to +")
					.append(amount(earn.stacks())).append("). ");
		}
		copy.append("Max ").append(amount(maxStacks)).append(". ");
		copy.append("After ").append(graceSeconds)
				.append("s without gaining a point, you lose ")
				.append(oneDecimal(DECAY_PER_SECOND)).append(" per second.");
		return copy.toString();
	}

	/** One checkpoint's copy: its own numbers in the unit the game writes them. Generated like the rules line. */
	public String tierDesc(Tier tier) {
		return "+" + amount(tier.armor()) + " armor, " + amount(tier.weight()) + " move speed, +"
				+ amount(tier.knockback()) + " knockback resistance.";
	}

	/** Whole numbers read as "1", not "1.0", so the copy matches the game. */
	static String amount(double value) {
		return value == Math.rint(value) ? Long.toString((long) value) : Double.toString(value);
	}

	/** A fractional count as copy and HUD draw it: one decimal, so part stacks are visible (ADR-0037). */
	static String oneDecimal(double value) {
		return String.format(Locale.ROOT, "%.1f", value);
	}
}
