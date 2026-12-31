package com.hunter1712.infusedclasses;


import java.util.ArrayList;
import java.util.List;

/**
 * Roulette decisions: the Gambler's free wheel on {@code V}. Pure gate-and-arm shape
 * on its own 20s lane: one roll over seven casino bands (ADR-0044), no HP cost anywhere
 * and no band that weakens the spinner. Fired spins announce their outcome, arm the lane
 * and stamp the 10s outcome window; rejects arm and spend nothing. Bodyguard, Cash Out
 * and Iron Chips stat the player through the passive applier's window path while live;
 * High Roller and Jackpot deal mults and Double Down's Hot Hand gain are read by the
 * melee plan. Zero is a dead band: fired, announced, and worth nothing.
 */
public final class RouletteAbility {
	public static final String NAME = "Roulette";
	/** Outcome window in ticks: 10 seconds, tracked as a press timestamp on the runtime. */
	public static final int WINDOW_TICKS = 200;
	/** High Roller: melee dealt x1.3 while its window is live. */
	public static final double HIGH_ROLLER_MULT = 1.3;
	/** Bodyguard: +3 armor while its window is live. */
	public static final double BODYGUARD_ARMOR = 3.0;
	/** Cash Out: +0.03 movement speed while its window is live. */
	public static final double CASH_OUT_SPEED = 0.03;
	/** Iron Chips: +0.5 knockback resistance while its window is live. */
	public static final double IRON_KNOCKBACK = 0.5;
	/** Double Down: Hot Hand points build at this multiple while its window is live. */
	public static final double HOT_HAND_GAIN_MULT = 2.0;
	/** Bodyguard modifier id, resolved by the applier. */
	public static final String BODYGUARD_ID = ModIds.MOD_ID + ":roulette_bodyguard";
	/** Cash Out modifier id, resolved by the applier. */
	public static final String CASH_OUT_ID = ModIds.MOD_ID + ":roulette_cash_out";
	/** Iron Chips modifier id, resolved by the applier. */
	public static final String IRON_ID = ModIds.MOD_ID + ":roulette_iron_chips";

	/**
	 * The seven bands, in wheel order: the roll cuts land under {@link #outcomeFor}.
	 * Band tops are floats like the rolls they cut: a roll of {@code 0.899F} lands Double Down,
	 * not Jackpot, because the cut compares at the same precision the wheel is spun at.
	 */
	public enum Outcome {
		HIGH_ROLLER("High Roller", 0.19F, HIGH_ROLLER_MULT, 1.0),
		BODYGUARD("Bodyguard", 0.38F, 1.0, 1.0),
		CASH_OUT("Cash Out", 0.57F, 1.0, 1.0),
		IRON_CHIPS("Iron Chips", 0.76F, 1.0, 1.0),
		DOUBLE_DOWN("Double Down", 0.95F, 1.0, HOT_HAND_GAIN_MULT),
		JACKPOT("Jackpot", 0.96F, HIGH_ROLLER_MULT, HOT_HAND_GAIN_MULT),
		ZERO("Zero", 1.00F, 1.0, 1.0);

		private final String label;
		private final float bandTop;
		private final double dealMult;
		private final double hotHandGain;

		Outcome(String label, float bandTop, double dealMult, double hotHandGain) {
			this.label = label;
			this.bandTop = bandTop;
			this.dealMult = dealMult;
			this.hotHandGain = hotHandGain;
		}

		/** The outcome's own name, as announced. */
		public String label() {
			return label;
		}

		/**
		 * The band's odds in whole percent, read off its own top and the one below, so
		 * the copy cannot drift from the cuts. Whole numbers by construction: the tops
		 * are whole percents.
		 */
		public int percent() {
			float lower = ordinal() == 0 ? 0.0F : values()[ordinal() - 1].bandTop;
			return Math.round((bandTop - lower) * 100F);
		}

		/** Melee dealt mult while this outcome's window is live: High Roller and Jackpot, the rest 1.0. */
		public double dealMult() {
			return dealMult;
		}

		/** Hot Hand gain multiple while this outcome's window is live: Double Down and Jackpot double it. */
		public double hotHandGainMult() {
			return hotHandGain;
		}
	}

	private static final PassiveEffect.Modifier BODYGUARD_PLATE =
			new PassiveEffect.Modifier(ClassRegistry.ARMOR, BODYGUARD_ID, BODYGUARD_ARMOR);
	private static final PassiveEffect.Modifier CASH_OUT_ALACRITY =
			new PassiveEffect.Modifier(ClassRegistry.MOVEMENT_SPEED, CASH_OUT_ID, CASH_OUT_SPEED);
	private static final PassiveEffect.Modifier IRON_GRIP =
			new PassiveEffect.Modifier(ClassRegistry.KNOCKBACK_RESISTANCE, IRON_ID, IRON_KNOCKBACK);

	private RouletteAbility() {
	}

	/** Picker copy, generated from the numbers so it cannot drift from behaviour. */
	public static String desc() {
		return "random effect for " + (WINDOW_TICKS / 20) + "s; cooldown "
				+ (Lane.ROULETTE.cooldownMs() / 1000) + "s";
	}

	/** One picker row per result: name, then its chance and effect, generated from the band. */
	public static List<String[]> outcomeRows() {
		List<String[]> rows = new ArrayList<>();
		for (Outcome outcome : Outcome.values()) {
			String effect = switch (outcome) {
				case HIGH_ROLLER -> "x" + ConditionalPassive.amount(HIGH_ROLLER_MULT) + " damage";
				case BODYGUARD -> "+" + ConditionalPassive.amount(BODYGUARD_ARMOR) + " armor";
				case CASH_OUT -> ConditionalPassive.signedPercent(CASH_OUT_SPEED, ConditionalPassive.MOVE_BASE) + " speed";
				case IRON_CHIPS -> ConditionalPassive.signedPercent(IRON_KNOCKBACK, 1.0) + " knockback resistance";
				case DOUBLE_DOWN -> "x" + ConditionalPassive.amount(HOT_HAND_GAIN_MULT) + " Hot Hand gain";
				case JACKPOT -> "x" + ConditionalPassive.amount(HIGH_ROLLER_MULT) + " damage, +"
						+ ConditionalPassive.amount(BODYGUARD_ARMOR) + " armor, "
						+ ConditionalPassive.signedPercent(CASH_OUT_SPEED, ConditionalPassive.MOVE_BASE) + " speed, "
						+ ConditionalPassive.signedPercent(IRON_KNOCKBACK, 1.0) + " knockback resistance, x"
						+ ConditionalPassive.amount(HOT_HAND_GAIN_MULT) + " Hot Hand gain";
				case ZERO -> "nothing";
			};
			rows.add(new String[]{outcome.label(), outcome.percent() + "%: " + effect});
		}
		return rows;
	}

	/** Every stat modifier the wheel can write: both the apply and the removal paths iterate this. */
	public static List<PassiveEffect.Modifier> allStatModifiers() {
		return List.of(BODYGUARD_PLATE, CASH_OUT_ALACRITY, IRON_GRIP);
	}

	/**
	 * The wheel's window family row: every stat aura in play, the live spin's one wanted.
	 * The row lives here beside the auras it spells, so the applier never names a band.
	 */
	public static WindowFamily windowFamily() {
		return new WindowFamily(ClassRegistry.ROULETTE_ABILITY, allStatModifiers(),
				state -> state.rouletteOutcome() == null
						? List.of() : statAuraFor(state.rouletteOutcome()));
	}

	/** The stats the given outcome grants while its window is live. Timed, never consumed: expiry is silent. */
	public static List<PassiveEffect.Modifier> statAuraFor(Outcome outcome) {
		return switch (outcome) {
			case BODYGUARD -> List.of(BODYGUARD_PLATE);
			case CASH_OUT -> List.of(CASH_OUT_ALACRITY);
			case IRON_CHIPS -> List.of(IRON_GRIP);
			case JACKPOT -> List.of(BODYGUARD_PLATE, CASH_OUT_ALACRITY, IRON_GRIP);
			default -> List.of();
		};
	}

	/** The band one roll cuts into: walk the tops in wheel order, remainder Zero. */
	public static Outcome outcomeFor(float roll) {
		for (Outcome outcome : Outcome.values()) {
			if (roll < outcome.bandTop) {
				return outcome;
			}
		}
		return Outcome.ZERO;
	}

	/**
	 * Spins for Gamblers off cooldown: the gate decides on the caller's roll, and a
	 * fired press arms the lane and stamps the outcome window together. Rejected
	 * presses leave both untouched. Free: no HP is spent, checked or touched anywhere.
	 * The landed band is cut once, here.
	 */
	public static AbilityOutcome fire(ClassDefinition def, PlayerRuntime runtime, long now, float roll) {
		Outcome band = outcomeFor(roll);
		AbilityOutcome result = AbilityOutcome.gated(def, ClassRegistry.ROULETTE_ABILITY,
				runtime.state(now).laneRemaining(Lane.ROULETTE), new ChatLine(band.label() + "!", null));
		if (result.fired()) {
			runtime.roulette(now, band);
		}
		return result;
	}

	/** Melee dealt mult of the live spin, 1.0 when no outcome window is live. Read by the melee plan. */
	public static double dealMult(PlayerRuntime.State state) {
		if (state == null) {
			return 1.0;
		}
		Outcome outcome = state.rouletteOutcome();
		return outcome == null ? 1.0 : outcome.dealMult();
	}

	/** Hot Hand gain multiple of the live spin, 1.0 when no Double Down window is live. Read by the melee plan. */
	public static double hotHandGainMult(PlayerRuntime.State state) {
		if (state == null) {
			return 1.0;
		}
		Outcome outcome = state.rouletteOutcome();
		return outcome == null ? 1.0 : outcome.hotHandGainMult();
	}
}
