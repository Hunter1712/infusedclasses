package com.hunter1712.infusedclasses;


import java.util.ArrayList;
import java.util.List;

/**
 * Rotate decisions: the Legionary's stance toggle on {@code R}. Pure gate-and-arm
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
	/** Gladius aura: melee dealt x1.15, glass. */
	public static final double GLADIUS_DEAL_MULT = 1.15;
	/** Gladius aura: +0.3 attack speed, paying back part of the damage cut as rate. */
	public static final double GLADIUS_SPEED = 0.3;
	/** Scutum aura: +3 armor, plate. */
	public static final double SCUTUM_ARMOR = 3.0;
	/** Scutum aura: +1 armor toughness. */
	public static final double SCUTUM_TOUGHNESS = 1.0;
	/** Scutum aura: slower, flat -0.005 move speed like every movement row. */
	public static final double SCUTUM_WEIGHT = -0.005;

	/** Gladius downside: melee taken x1.2, glass reads as glass. */
	public static final double GLADIUS_TAKEN_MULT = 1.2;
	/** Scutum downside: melee dealt x0.9, plate reads as plate. */
	public static final double SCUTUM_DEAL_MULT = 0.9;

	// The rank table: every stance number scaled by Legionary rank, one row per part
	// indexed by rank ordinal. Optio is today's numbers (above); Tiro weaker with
	// bigger downsides, Centurion stronger with downsides shrunk. centre: GLADIUS
	// rows read deal/speed/taken, SCUTUM rows read armor/toughness/weight/deal/taken.
	private static final double[] GLADIUS_DEAL = {1.05, GLADIUS_DEAL_MULT, 1.22};
	private static final double[] GLADIUS_SPEED_ROW = {0.1, GLADIUS_SPEED, 0.4};
	private static final double[] GLADIUS_TAKEN = {1.30, GLADIUS_TAKEN_MULT, 1.10};
	private static final double[] SCUTUM_ARMOR_ROW = {1.0, SCUTUM_ARMOR, 4.0};
	private static final double[] SCUTUM_TOUGHNESS_ROW = {0.0, SCUTUM_TOUGHNESS, 2.0};
	private static final double[] SCUTUM_WEIGHT_ROW = {-0.012, SCUTUM_WEIGHT, -0.002};
	private static final double[] SCUTUM_DEAL = {0.85, SCUTUM_DEAL_MULT, 0.95};
	private static final double[] SCUTUM_TAKEN = {1.10, 1.0, 0.92};

	private RotateAbility() {
	}

	/**
	 * The stance aura as modifiers at the current rank: what sits on the player while
	 * in this stance. Single source for the applier's write and remove paths, so they
	 * cannot drift. Shared instances: the tick iterates them, never mutates.
	 */
	public static List<PassiveEffect.Modifier> auraFor(Stance stance, LegionaryRank rank) {
		return stance == Stance.GLADIUS ? gladiusAura(rank) : scutumAura(rank);
	}

	/** The Optio aura, kept for the callers that read today's numbers directly. */
	public static List<PassiveEffect.Modifier> auraFor(Stance stance) {
		return auraFor(stance, LegionaryRank.OPTIO);
	}

	private static List<PassiveEffect.Modifier> gladiusAura(LegionaryRank rank) {
		return List.of(new PassiveEffect.Modifier(ClassRegistry.ATTACK_SPEED, GLADIUS_ALACRITY_ID,
				GLADIUS_SPEED_ROW[rank.ordinal()]));
	}

	private static List<PassiveEffect.Modifier> scutumAura(LegionaryRank rank) {
		int i = rank.ordinal();
		return List.of(
				new PassiveEffect.Modifier(ClassRegistry.ARMOR, SCUTUM_PLATE_ID, SCUTUM_ARMOR_ROW[i]),
				new PassiveEffect.Modifier(ClassRegistry.ARMOR_TOUGHNESS, SCUTUM_TOUGHNESS_ID, SCUTUM_TOUGHNESS_ROW[i]),
				new PassiveEffect.Modifier(ClassRegistry.MOVEMENT_SPEED, SCUTUM_WEIGHT_ID, SCUTUM_WEIGHT_ROW[i]));
	}

	/**
	 * Both stances' auras at every rank: the family's sweep set, so the write and
	 * remove sides cannot drift. The zero toughness row is kept in the sweep set
	 * only: it is never wanted, so a rank-up that lowers toughness removes it.
	 */
	private static final List<PassiveEffect.Modifier> STANCE_AURAS = allStanceAuras();

	private static List<PassiveEffect.Modifier> allStanceAuras() {
		List<PassiveEffect.Modifier> all = new ArrayList<>();
		for (LegionaryRank rank : LegionaryRank.values()) {
			all.addAll(auraFor(Stance.GLADIUS, rank));
			all.addAll(auraFor(Stance.SCUTUM, rank));
		}
		return List.copyOf(all);
	}

	/** The wanted auras at a rank: the zero toughness row drops out, so it is swept, never written. */
	private static List<PassiveEffect.Modifier> wantedAura(Stance stance, LegionaryRank rank) {
		List<PassiveEffect.Modifier> wanted = new ArrayList<>(auraFor(stance, rank));
		wanted.removeIf(m -> m.modifierId().equals(SCUTUM_TOUGHNESS_ID) && m.amount() == 0.0);
		return List.copyOf(wanted);
	}

	/**
	 * The stance family row: every rank's auras in play, the current stance at the
	 * current rank wanted. The row lives here beside the auras it spells, so the
	 * applier never names a stance id.
	 */
	public static WindowFamily windowFamily() {
		return new WindowFamily(ClassRegistry.ROTATE_ABILITY, STANCE_AURAS,
				state -> wantedAura(state.stance(), LegionaryRank.forPoints(state.rankPoints())));
	}

	/**
	 * Outgoing melee multiplier for a stance at a rank.
	 * Optio reads today's numbers; Tiro and Centurion scale around them.
	 */
	public static double dealMult(Stance stance, LegionaryRank rank) {
		return stance == Stance.SCUTUM ? SCUTUM_DEAL[rank.ordinal()] : GLADIUS_DEAL[rank.ordinal()];
	}

	/** Optio's deal multiplier for a stance: the row tests and the sheet pin directly. */
	public static double dealMult(Stance stance) {
		return dealMult(stance, LegionaryRank.OPTIO);
	}

	/**
	 * Incoming melee multiplier for a stance at a rank.
	 * Gladius takes its glass tax, Scutum its plate tax, both scaled by rank.
	 */
	public static double takeMult(Stance stance, LegionaryRank rank) {
		return stance == Stance.GLADIUS ? GLADIUS_TAKEN[rank.ordinal()] : SCUTUM_TAKEN[rank.ordinal()];
	}

	/** Optio's take multiplier for a stance: the row tests and the sheet pin directly. */
	public static double takeMult(Stance stance) {
		return takeMult(stance, LegionaryRank.OPTIO);
	}

	/** The other stance: firing always lands here, whichever is current. */
	public static Stance flipped(Stance stance) {
		return stance == Stance.GLADIUS ? Stance.SCUTUM : Stance.GLADIUS;
	}

	/** Picker copy for the toggle, generated from the numbers so it cannot drift from behaviour. */
	public static String desc() {
		return "Switch stance. Every number grows with your rank. Gladius hits heavier, "
				+ "Scutum plates harder. Use your Signature key. Ready again after "
				+ (Lane.ROTATE.cooldownMs() / 1000) + "s.";
	}

	/**
	 * Picker copy naming the rank table: Tiro, Optio, Centurion each read one row.
	 * The Tiro Scutum toughness is +0.0, so the card never promises what reads as
	 * strength at the entry rank.
	 */
	public static String rankDesc() {
		return "Rank up by dealing melee damage (1 point per 10 damage). Idle points decay. Tiro: Gladius x"
				+ ConditionalPassive.amount(GLADIUS_DEAL[0]) + " damage, Scutum +"
				+ ConditionalPassive.amount(SCUTUM_ARMOR_ROW[0]) + " armor, +"
				+ ConditionalPassive.amount(SCUTUM_TOUGHNESS_ROW[0])
				+ " toughness. " + LegionaryRank.OPTIO.displayName() + " ("
				+ LegionaryRank.OPTIO_AT + " points) and "
				+ LegionaryRank.CENTURION.displayName() + " (" + LegionaryRank.CENTURION_AT
				+ "): each step stronger, downsides smaller.";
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
