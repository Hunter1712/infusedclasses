package com.hunter1712.infusedclasses;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.DoubleFunction;

/**
 * Conditional passive, the one live shape: a bar fed by earning events and their amounts,
 * a cap, and a grace before the bar bleeds at the shared decay rate. Counts are fractional:
 * a dealt hit feeds by the damage it dealt (ADR-0038). Plain data, no game bootstrap needed,
 * so tests assert on it directly. The picker copy is generated from these numbers, so it
 * can say what the passive does but never an earning event its earns do not carry. The bar
 * also names the attribute rows it writes at a stack count, so the applier reconciles every
 * bar through one shape instead of a per-bar dispatch.
 *
 * @param name the passive's word, as the stack and the card draw it
 * @param earns the events that feed the bar, each with its own amount and its own copy
 * @param maxStacks the bar's ceiling
 * @param graceSeconds quiet seconds after a feed before the bar starts bleeding
 * @param barRows the modifier rows the bar writes at a stack count; empty when it writes none
 * @param payoff the rules-line sentence naming what each point pays; empty when the bar pays through rows alone
 */
public record ConditionalPassive(
		String name,
		List<Earn> earns,
		double maxStacks,
		int graceSeconds,
		DoubleFunction<List<PassiveEffect.Modifier>> barRows,
		Optional<String> payoff
) {
	/** The one decay rate every decaying count bleeds at past its grace (ADR-0037). */
	public static final double DECAY_PER_SECOND = 1.0;
	/** Vanilla player bases for % card copy (Player.createAttributes, 26.4.1): flat modifiers are ADD_VALUE, so an amount is that share of the base. */
	static final double MOVE_BASE = 0.1;
	static final double ATTACK_BASE = 4.0;

	/** A bar that writes no attribute rows, for passives that only carry semantics. */
	public ConditionalPassive(String name, List<Earn> earns, double maxStacks, int graceSeconds) {
		this(name, earns, maxStacks, graceSeconds, stacks -> List.of(), Optional.empty());
	}
	/** One earning event: the trigger plus the stacks it pays per point of damage dealt. */
	public record Earn(Trigger trigger, double stacks) {
	}

	/** Whether any earning event names this trigger. */
	public boolean earnsOn(Trigger trigger) {
		return amountFor(trigger) > 0;
	}

	/** Every modifier this bar can write: the full reconcile set, at max stacks. */
	public List<PassiveEffect.Modifier> allRows() {
		return barRows().apply(maxStacks());
	}

	/** What one point of damage dealt pays on this trigger, 0 when nothing earns on it. */
	public double amountFor(Trigger trigger) {
		for (Earn earn : earns) {
			if (earn.trigger().equals(trigger)) {
				return earn.stacks();
			}
		}
		return 0;
	}

	/** The rules copy: earns, the payoff fragment, cap and bleed rate, as `;`-separated fragments. Generated from the numbers so it cannot drift from behaviour. */
	public String rulesDesc() {
		StringBuilder copy = new StringBuilder();
		for (Earn earn : earns) {
			copy.append(earnCopy(earn)).append("; ");
		}
		if (payoff.isPresent()) {
			// The payoff names the cap ("at 60: ..."), so a separate max fragment would repeat it.
			copy.append(payoff.get());
		} else {
			copy.append("max ").append(amount(maxStacks));
		}
		copy.append("; ").append(decayTail(graceSeconds));
		return copy.toString();
	}

	/** Earn fragment: a whole-number reciprocal reads "+1 per 10 damage dealt", else the rate itself. */
	private static String earnCopy(Earn earn) {
		if (earn.stacks() > 0 && earn.stacks() < 1) {
			double per = 1.0 / earn.stacks();
			if (Math.abs(per - Math.rint(per)) < 1e-9) {
				return "+1 per " + amount(per) + " damage dealt";
			}
		}
		return "+" + amount(earn.stacks()) + " per damage dealt";
	}

	/** A flat attribute amount as a signed share of its base: +0.02 speed reads "+20%". */
	static String signedPercent(double value, double base) {
		double pct = Math.round(value / base * 1000.0) / 10.0;
		return (pct > 0 ? "+" : "") + amount(pct) + "%";
	}

	/** The one decay tail every decaying bar spells the same way. */
	static String decayTail(int graceSeconds) {
		return "-" + amount(DECAY_PER_SECOND) + "/s after " + graceSeconds + "s idle";
	}

	/** Whole numbers read as "1", not "1.0", so the copy matches the game. */
	static String amount(double value) {
		double snapped = Math.rint(value);
		// 0.55 * 100 is 55.00000000000001 in binary: near-integers read whole.
		return Math.abs(value - snapped) < 1e-9 ? Long.toString((long) snapped) : Double.toString(value);
	}

	/** A fractional count as copy and HUD draw it: one decimal, so part stacks are visible (ADR-0037). */
	static String oneDecimal(double value) {
		return String.format(Locale.ROOT, "%.1f", value);
	}
}
