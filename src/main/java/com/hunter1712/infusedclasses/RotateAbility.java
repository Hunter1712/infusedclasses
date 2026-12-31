package com.hunter1712.infusedclasses;


import java.util.ArrayList;
import java.util.EnumMap;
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
	// Downsides are fixed at every rank (ADR-0043): ranks grow only the good
	// parts, so the stance tradeoff deepens instead of washing out at the top.
	/** Gladius downside: melee taken x1.30 at every rank, glass reads as glass. */
	public static final double GLADIUS_TAKEN_MULT = 1.30;
	/** Scutum downside: melee dealt x0.85 at every rank, plate reads as plate. */
	public static final double SCUTUM_DEAL_MULT = 0.85;
	/** Scutum downside: slower, flat -0.015 move speed at every rank. */
	public static final double SCUTUM_WEIGHT = -0.015;

	// The rank table: the good parts scaled by Legionary rank, one row per part
	// indexed by rank ordinal. Each row is one consistent linear scaling from
	// its Tiro value to its Centurion value: every step is exactly a quarter of
	// the whole climb (see the scaling rule in CODING_STANDARDS.md).
	private static final double[] GLADIUS_DEAL = {1.05, 1.1125, 1.175, 1.2375, 1.30};
	private static final double[] GLADIUS_SPEED_ROW = {0.1, 0.2, 0.3, 0.4, 0.5};
	private static final double[] SCUTUM_ARMOR_ROW = {1.0, 2.0, 3.0, 4.0, 5.0};
	private static final double[] SCUTUM_TOUGHNESS_ROW = {0.0, 0.5, 1.0, 1.5, 2.0};
	private static final double[] SCUTUM_TAKEN = {1.10, 1.0375, 0.975, 0.9125, 0.85};

	private RotateAbility() {
	}

	/**
	 * The stance aura as modifiers at the current rank: what sits on the player while
	 * in this stance. Single source for the applier's write and remove paths, so they
	 * cannot drift. Shared instances: the tick iterates them, never mutates.
	 */
	public static List<PassiveEffect.Modifier> auraFor(Stance stance, LegionaryRank rank) {
		return AURA_BY_RANK.get(stance).get(rank.ordinal());
	}

	/** Every stance's aura row per rank, built once: the tick reads these, never rebuilds them. */
	private static final EnumMap<Stance, List<List<PassiveEffect.Modifier>>> AURA_BY_RANK = buildAuraByRank();

	/** The wanted rows per stance and rank: the aura rows minus the never-written zero toughness row. */
	private static final EnumMap<Stance, List<List<PassiveEffect.Modifier>>> WANTED_BY_RANK = buildWantedByRank();

	private static EnumMap<Stance, List<List<PassiveEffect.Modifier>>> buildAuraByRank() {
		EnumMap<Stance, List<List<PassiveEffect.Modifier>>> byStance = new EnumMap<>(Stance.class);
		for (Stance stance : Stance.values()) {
			List<List<PassiveEffect.Modifier>> rows = new ArrayList<>();
			for (LegionaryRank rank : LegionaryRank.values()) {
				rows.add(stance == Stance.GLADIUS ? gladiusAura(rank) : scutumAura(rank));
			}
			byStance.put(stance, List.copyOf(rows));
		}
		return byStance;
	}

	private static EnumMap<Stance, List<List<PassiveEffect.Modifier>>> buildWantedByRank() {
		EnumMap<Stance, List<List<PassiveEffect.Modifier>>> byStance = new EnumMap<>(Stance.class);
		for (Stance stance : Stance.values()) {
			List<List<PassiveEffect.Modifier>> rows = new ArrayList<>();
			for (List<PassiveEffect.Modifier> aura : AURA_BY_RANK.get(stance)) {
				List<PassiveEffect.Modifier> wanted = new ArrayList<>(aura);
				wanted.removeIf(m -> m.modifierId().equals(SCUTUM_TOUGHNESS_ID) && m.amount() == 0.0);
				rows.add(List.copyOf(wanted));
			}
			byStance.put(stance, List.copyOf(rows));
		}
		return byStance;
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
				new PassiveEffect.Modifier(ClassRegistry.MOVEMENT_SPEED, SCUTUM_WEIGHT_ID, SCUTUM_WEIGHT));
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
		return WANTED_BY_RANK.get(stance).get(rank.ordinal());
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
	 * Outgoing melee multiplier for a stance at a rank. Gladius scales with
	 * rank; Scutum's cut is a fixed downside at every rank.
	 */
	public static double dealMult(Stance stance, LegionaryRank rank) {
		return stance == Stance.SCUTUM ? SCUTUM_DEAL_MULT : GLADIUS_DEAL[rank.ordinal()];
	}

	/**
	 * Incoming melee multiplier for a stance at a rank. Gladius's glass tax is
	 * fixed at every rank; Scutum's plate discount grows with rank.
	 */
	public static double takeMult(Stance stance, LegionaryRank rank) {
		return stance == Stance.GLADIUS ? GLADIUS_TAKEN_MULT : SCUTUM_TAKEN[rank.ordinal()];
	}

	/** The other stance: firing always lands here, whichever is current. */
	public static Stance flipped(Stance stance) {
		return stance == Stance.GLADIUS ? Stance.SCUTUM : Stance.GLADIUS;
	}

	/** Picker copy for the toggle, generated from the numbers so it cannot drift from behaviour. */
	public static String desc() {
		return "Switch stance. Your good numbers grow with your rank; the bad ones stay. "
				+ "Gladius hits heavier, Scutum plates harder. Press your skill key. Ready again after "
				+ (Lane.ROTATE.cooldownMs() / 1000) + "s.";
	}

	/**
	 * Picker copy naming the rank table: the Tiro row reads literal, every later
	 * gate reads from the rank table itself, so names and points cannot drift.
	 */
	public static String rankDesc() {
		StringBuilder gates = new StringBuilder();
		LegionaryRank[] ranks = LegionaryRank.values();
		for (int i = 1; i < ranks.length; i++) {
			if (i > 1) {
				gates.append(", ");
			}
			gates.append(ranks[i].displayName()).append(' ').append(ranks[i].opensAt());
		}
		return "Rank up by damage dealt (1 per 10; idle decays). Tiro: Gladius x"
				+ ConditionalPassive.amount(GLADIUS_DEAL[0]) + ", Scutum +"
				+ ConditionalPassive.amount(SCUTUM_ARMOR_ROW[0]) + " armor. " + gates
				+ " points: good parts grow, downsides stay.";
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
