package com.hunter1712.infusedclasses;


import java.util.List;

/**
 * Rotate decisions: the Legionary's stance toggle on {@code V}. Pure gate-and-arm
 * shape with no build-up and no fizzle on stance: any stance fires off cooldown,
 * firing flips the transient runtime stance and arms only the rotate lane.
 * The stance auras themselves are applied by the passive applier; the deal/take
 * multipliers below are applied by the melee hook.
 */
public final class RotateAbility {
	public static final String NAME = "Rotate";

	/** Legionary form. Scutum is the default: every Legionary enters in plate. */
	public enum Stance {
		GLADIUS("Gladius"),
		SCUTUM("Scutum");

		private final String displayName;

		Stance(String displayName) {
			this.displayName = displayName;
		}

		/** Display copy: the fire announcement and the info line share it. */
		public String displayName() {
			return displayName;
		}
	}

	// Stance auras. Downsides ride in the damage hooks as multipliers, never as
	// negative attributes (armor reads back 0 under negatives).
	public static final String GLADIUS_ALACRITY_ID =
			ModIds.MOD_ID + ":gladius_alacrity";
	public static final String SCUTUM_PLATE_ID =
			ModIds.MOD_ID + ":scutum_plate";
	public static final String SCUTUM_TOUGHNESS_ID =
			ModIds.MOD_ID + ":scutum_toughness";
	public static final String SCUTUM_WEIGHT_ID =
			ModIds.MOD_ID + ":scutum_weight";

	// Fixed stance numbers (no ranks): constants named once, picker copy reads
	// them, so copy cannot drift from behaviour.
	/** Gladius upside: melee dealt x1.15. */
	public static final double GLADIUS_DEAL = 1.15;
	/** Gladius upside: +0.2 attack speed. */
	public static final double GLADIUS_SPEED = 0.2;
	/** Gladius downside: melee taken x1.30, glass reads as glass. */
	public static final double GLADIUS_TAKEN_MULT = 1.30;
	/** Scutum upside: +2 armor. */
	public static final double SCUTUM_ARMOR = 2.0;
	/** Scutum upside: +1 toughness. */
	public static final double SCUTUM_TOUGHNESS = 1.0;
	/** Scutum upside: melee taken x0.95. */
	public static final double SCUTUM_TAKEN_MULT = 0.95;
	/** Scutum downside: melee dealt x0.85, plate reads as plate. */
	public static final double SCUTUM_DEAL_MULT = 0.85;
	/** Scutum downside: slower, flat -0.015 move speed. */
	public static final double SCUTUM_WEIGHT = -0.015;

	private RotateAbility() {
	}

	/** Gladius aura, built once: the tick only iterates it, never mutates. */
	private static final List<PassiveEffect.Modifier> GLADIUS_AURA = List.of(
			new PassiveEffect.Modifier(ClassRegistry.ATTACK_SPEED, GLADIUS_ALACRITY_ID, GLADIUS_SPEED));

	/** Scutum aura, built once on the same terms. */
	private static final List<PassiveEffect.Modifier> SCUTUM_AURA = List.of(
			new PassiveEffect.Modifier(ClassRegistry.ARMOR, SCUTUM_PLATE_ID, SCUTUM_ARMOR),
			new PassiveEffect.Modifier(ClassRegistry.ARMOR_TOUGHNESS, SCUTUM_TOUGHNESS_ID, SCUTUM_TOUGHNESS),
			new PassiveEffect.Modifier(ClassRegistry.MOVEMENT_SPEED, SCUTUM_WEIGHT_ID, SCUTUM_WEIGHT));

	/** Both stances' auras: the family's sweep set, so write and remove cannot drift. */
	private static final List<PassiveEffect.Modifier> STANCE_AURAS = java.util.stream.Stream
			.concat(GLADIUS_AURA.stream(), SCUTUM_AURA.stream()).toList();

	/**
	 * The stance aura as modifiers: what sits on the player while in this stance.
	 * Single source for the applier's write and remove paths, so they cannot
	 * drift. Shared instances: the tick iterates them, never mutates.
	 */
	public static List<PassiveEffect.Modifier> auraFor(Stance stance) {
		// A null stance reads as the default Scutum.
		return stance == Stance.GLADIUS ? GLADIUS_AURA : SCUTUM_AURA;
	}

	/**
	 * The stance family row: both stances' auras in play, the current stance wanted.
	 * The row lives here beside the auras it spells, so the applier never names a stance id.
	 */
	public static WindowFamily windowFamily() {
		return new WindowFamily(ClassRegistry.ROTATE_ABILITY, STANCE_AURAS,
				state -> auraFor(state.stance()));
	}

	/** Outgoing melee multiplier for a stance. */
	public static double dealMult(Stance stance) {
		return stance == Stance.SCUTUM ? SCUTUM_DEAL_MULT : GLADIUS_DEAL;
	}

	/** Incoming melee multiplier for a stance. */
	public static double takeMult(Stance stance) {
		return stance == Stance.GLADIUS ? GLADIUS_TAKEN_MULT : SCUTUM_TAKEN_MULT;
	}

	/** The other stance: firing always lands here, whichever is current. */
	public static Stance flipped(Stance stance) {
		return stance == Stance.GLADIUS ? Stance.SCUTUM : Stance.GLADIUS;
	}

	/** Picker copy for the toggle, generated from the numbers so it cannot drift from behaviour. */
	public static String desc() {
		return "switch stance; cooldown " + (Lane.ROTATE.cooldownMs() / 1000) + "s";
	}

	/** One picker row per stance, generated from the fixed numbers, in the cards' one stat order. */
	public static List<String[]> stanceRows() {
		return List.of(
				new String[]{"Gladius", "x" + ConditionalPassive.amount(GLADIUS_DEAL) + " damage, x"
						+ ConditionalPassive.amount(GLADIUS_TAKEN_MULT) + " damage taken, "
						+ ConditionalPassive.signedPercent(GLADIUS_SPEED, ConditionalPassive.ATTACK_BASE)
						+ " attack speed"},
				new String[]{"Scutum", "x" + ConditionalPassive.amount(SCUTUM_DEAL_MULT) + " damage, x"
						+ ConditionalPassive.amount(SCUTUM_TAKEN_MULT) + " damage taken, +"
						+ ConditionalPassive.amount(SCUTUM_ARMOR) + " armor, +"
						+ ConditionalPassive.amount(SCUTUM_TOUGHNESS) + " toughness, "
						+ ConditionalPassive.signedPercent(SCUTUM_WEIGHT, ConditionalPassive.MOVE_BASE) + " speed"});
	}

	/**
	 * Flips for Legionaries off the rotate lock, never fizzling on stance: the gate
	 * decides and, on a fired press, arms the lane and flips the stance together.
	 * Rejected presses leave both untouched. The landing is derived once, here.
	 */
	public static AbilityOutcome fire(ClassDefinition def, PlayerRuntime runtime, long now) {
		PlayerRuntime.State state = runtime.state(now);
		Stance landing = flipped(state.stance());
		ChatStyle style = landing == Stance.GLADIUS ? ChatStyle.RED : ChatStyle.GRAY;
		AbilityOutcome result = AbilityOutcome.gated(def, ClassRegistry.ROTATE_ABILITY,
				state.laneRemaining(Lane.ROTATE), new ChatLine(landing.displayName() + "!", style));
		if (result.fired()) {
			runtime.rotate(now, landing);
		}
		return result;
	}
}
