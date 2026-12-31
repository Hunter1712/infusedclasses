package com.hunter1712.infusedclasses;


import java.util.List;
import java.util.Optional;

/**
 * The Juggernaut's one mechanic, as a decision: a 60-stack Momentum bar fed by damage
 * dealt (ADR-0038) that pays continuously — every point adds damage, armor and
 * knockback resistance, with no checkpoints to reach (ADR-0042). Pure: the bar's
 * numbers, its rows and the modifiers each row writes live here, so plain JUnit
 * asserts the mapping and the server entry only has to apply it. The damage a point
 * buys is a deal mult the melee plan reads ({@link #dealMult}); the armor and
 * knockback rows are written attributes ({@link #forStacks}).
 *
 * <p>The bar is read, never remembered: spending (Charge) or bleeding changes the
 * count and the next tick reconciles to what the count earns then, so a spend pays
 * for the points it took away until they are re-earned.
 */
public final class Momentum {
	public static final String NAME = "Momentum";
	/** The bar's ceiling: every point up to it pays, so the cap is the payoff's top. */
	public static final double MAX_STACKS = 60.0;
	/** Quiet seconds after a feed before the bar bleeds, then at the shared decay rate. */
	public static final int GRACE_SECONDS = 5;
	/** Damage dealt per Momentum stack: a hit feeds the damage it dealt divided by this. */
	public static final double DAMAGE_PER_STACK = 10.0;
	/** Deal mult one point buys: +0.55% damage per point, x1.33 at the cap. */
	public static final double DEAL_PER_STACK = 0.0055;
	/** Armor one point writes: +0.05 per point, +3 at the cap. */
	public static final double ARMOR_PER_STACK = 0.05;

	/** Armor modifier id, resolved by the applier. */
	public static final String ARMOR_ID =
			ModIds.MOD_ID + ":momentum_armor";
	/** Knockback resistance at the cap: the bar scales to this and no further. */
	public static final double KNOCKBACK_MAX = 1.0;
	/** Knockback-resistance modifier id, resolved by the applier. */
	public static final String KNOCKBACK_ID =
			ModIds.MOD_ID + ":momentum_knockback";

	/** The one passive: fed by hits dealt only, paying per point, quiet 5s then bleeding. Its rows are its own. */
	public static final ConditionalPassive PASSIVE = new ConditionalPassive(
			NAME,
			List.of(new ConditionalPassive.Earn(Trigger.ON_HIT_DEALT, 1.0 / DAMAGE_PER_STACK)),
			MAX_STACKS,
			GRACE_SECONDS,
			Momentum::forStacks,
			Optional.of(payoffDesc()));

	private Momentum() {
	}

	/** The deal mult a stack count buys: 1.0 at empty, x1.3 at the cap, read by the melee plan. Over-cap counts still pay only the cap. */
	public static double dealMult(double stacks) {
		return 1.0 + Math.min(Math.max(stacks, 0), MAX_STACKS) * DEAL_PER_STACK;
	}

	/**
	 * The modifiers the current bar calls for: armor and knockback resistance scaled
	 * by the count, empty at zero. One list for the whole count, so the applier's
	 * write and remove sides read the same answer.
	 */
	public static List<PassiveEffect.Modifier> forStacks(double stacks) {
		if (stacks <= 0) {
			return List.of();
		}
		double capped = Math.min(stacks, MAX_STACKS);
		return List.of(
				new PassiveEffect.Modifier(ClassRegistry.ARMOR, ARMOR_ID, capped * ARMOR_PER_STACK),
				new PassiveEffect.Modifier(ClassRegistry.KNOCKBACK_RESISTANCE, KNOCKBACK_ID,
						capped / MAX_STACKS));
	}

	/** Picker copy for the per-point payoff, generated from the numbers so it cannot drift from behaviour. */
	static String payoffDesc() {
		return "Each point adds a little damage, armor, and knockback resistance. At "
				+ ConditionalPassive.amount(MAX_STACKS) + " points: x"
				+ ConditionalPassive.amount(rounded(dealMult(MAX_STACKS))) + " damage, +"
				+ ConditionalPassive.amount(rounded(MAX_STACKS * ARMOR_PER_STACK)) + " armor, +"
				+ ConditionalPassive.amount(KNOCKBACK_MAX) + " knockback resistance.";
	}

	/** Copy numbers rounded to cents: 60 * 0.05 must read as 3, not 3.0000000000000004. */
	private static double rounded(double value) {
		return Math.round(value * 100.0) / 100.0;
	}
}
