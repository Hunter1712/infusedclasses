package com.hunter1712.infusedclasses;


import java.util.List;

/**
 * Charge decisions: the Juggernaut's spender on {@code V}. Pure gate-and-arm shape:
 * the press spends 15 Momentum, arms its own 12s lane and stamps a 6s window of
 * faster steps — Bulwark's slow walk bought back with the points the fight earned
 * (ADR-0042). Below the price it fizzles with a {@code Not enough Momentum} line when
 * the lane is ready and arms nothing; a wrong-class press and one during the lane's
 * cooldown reject silently. Nothing is owed back when the window goes unspent: the
 * stacks are already gone, and spending them also spends the damage and armor they
 * were paying until re-earned.
 */
public final class ChargeAbility {
	public static final String NAME = "Charge";
	/** What the press spends: 15 points is a quarter of the bar, so the run costs real damage and armor. */
	public static final double COST_STACKS = 15.0;
	/** Window in ticks: 6 seconds of faster steps. */
	public static final int WINDOW_TICKS = 120;
	/** Move speed while the window is live: +0.02, twice Bulwark's tax back with change. */
	public static final double SPEED_BONUS = 0.02;
	/** Speed modifier id, resolved by the applier. */
	public static final String SPEED_ID =
			ModIds.MOD_ID + ":charge_speed";

	/**
	 * The window's row (shared, never mutated): single source for the applier's write
	 * and remove paths, so the two sides cannot drift.
	 */
	private static final List<PassiveEffect.Modifier> WINDOW = List.of(
			new PassiveEffect.Modifier(ClassRegistry.MOVEMENT_SPEED, SPEED_ID, SPEED_BONUS));

	private ChargeAbility() {
	}

	/** Picker copy, generated from the numbers so it cannot drift from behaviour. */
	public static String desc() {
		return "Spend " + ConditionalPassive.amount(COST_STACKS) + " Momentum. For " + (WINDOW_TICKS / 20)
				+ "s you get +" + ConditionalPassive.amount(SPEED_BONUS)
				+ " move speed. Press your skill key. Ready again after "
				+ (Lane.CHARGE.cooldownMs() / 1000) + "s.";
	}

	/**
	 * The window the lane stamps: the speed row in play, wanted only while
	 * the Charge window is live. The row lives here beside the row it spells.
	 */
	public static WindowFamily windowFamily() {
		return WindowFamily.whileLive(ClassRegistry.CHARGE_ABILITY, Lane.CHARGE, WINDOW);
	}

	/**
	 * Decides charging for Juggernauts holding the price off cooldown: a cooling lane
	 * rejects silently first, then fewer than {@link #COST_STACKS} fizzles. Pure and
	 * read-only: only {@link #fire} arms the lane and spends.
	 */
	static AbilityOutcome trigger(ClassDefinition def, long chargeRemaining, double stacks) {
		return AbilityOutcome.gated(def, ClassRegistry.CHARGE_ABILITY, chargeRemaining,
				stacks >= COST_STACKS, new ChatLine(NAME + "!", ChatStyle.YELLOW),
				new ChatLine("Not enough Momentum", null));
	}

	/**
	 * Arms the lane and stamps the window, then spends the price, on a fired press only;
	 * rejected and fizzled presses leave the bar untouched. The arm reads the same lane
	 * and now the trigger just checked, so it cannot fail.
	 */
	public static AbilityOutcome fire(ClassDefinition def, PlayerRuntime runtime, long now) {
		ConditionalPassive momentum = def == null ? null : def.passiveForTrigger(Trigger.ON_HIT_DEALT);
		double stacks = momentum == null ? 0.0 : runtime.stacks(momentum);
		AbilityOutcome result = trigger(def, runtime.state(now).laneRemaining(Lane.CHARGE), stacks);
		if (result.fired()) {
			runtime.arm(Lane.CHARGE, now, WINDOW_TICKS * 50L);
			runtime.spendStacks(momentum, COST_STACKS);
		}
		return result;
	}
}
