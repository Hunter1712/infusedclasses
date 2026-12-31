package com.hunter1712.infusedclasses;

import java.util.List;

/**
 * Morale decisions: the Legionary passive a melee killing blow raises. A short
 * small-all buff — melee dealt up, a little armor, pace on foot and swing —
 * refreshed by the next kill, never stacked stronger. Pure numbers and copy:
 * the melee plan stamps it on the killing blow and the window family writes
 * its rows. Storage (Morale expiry) lives in {@link AbilityState}.
 */
public final class Morale {
	public static final String NAME = "Morale";

	/** How long Morale lasts after a killing blow, in millis: 5 seconds, refreshed by the next kill. */
	public static final long WINDOW_MS = 5_000L;

	/** Morale's melee dealt mult while live. */
	public static final double DEAL_MULT = 1.10;
	/** Morale's armor row while live. */
	public static final double ARMOR = 1.0;
	/** Morale's move-speed row while live. */
	public static final double MOVE = 0.01;
	/** Morale's swing-speed row while live. */
	public static final double SWING = 0.1;

	public static final String PLATE_ID = ModIds.MOD_ID + ":morale_plate";
	public static final String SPEED_ID = ModIds.MOD_ID + ":morale_speed";
	public static final String SWING_ID = ModIds.MOD_ID + ":morale_swing";

	private Morale() {
	}

	/** Morale's written rows while live, built once: a little armor, pace on foot and swing. */
	private static final List<PassiveEffect.Modifier> ROWS = List.of(
			new PassiveEffect.Modifier(ClassRegistry.ARMOR, PLATE_ID, ARMOR),
			new PassiveEffect.Modifier(ClassRegistry.MOVEMENT_SPEED, SPEED_ID, MOVE),
			new PassiveEffect.Modifier(ClassRegistry.ATTACK_SPEED, SWING_ID, SWING));

	/** Morale's written rows while live. Shared instance: the tick iterates it, never mutates. */
	public static List<PassiveEffect.Modifier> rows() {
		return ROWS;
	}

	/**
	 * Morale's family row, marked by Rotate (the Legionary gate the card and the
	 * melee plan already read): the rows sit exactly while Morale lives.
	 */
	public static WindowFamily windowFamily() {
		return new WindowFamily(ClassRegistry.ROTATE_ABILITY, rows(),
				state -> state.moraleRemainingMs() > 0 ? rows() : List.of());
	}

	/** Melee dealt mult while Morale lives, 1.0 otherwise. Read by the melee plan. */
	public static double dealMult(PlayerRuntime.State state) {
		return state == null || state.moraleRemainingMs() <= 0 ? 1.0 : DEAL_MULT;
	}

	/** Picker copy, generated from the numbers so it cannot drift from behaviour. */
	public static String desc() {
		return "melee kill: x" + ConditionalPassive.amount(DEAL_MULT)
				+ " damage, +" + ConditionalPassive.amount(ARMOR) + " armor, "
				+ ConditionalPassive.signedPercent(MOVE, ConditionalPassive.MOVE_BASE) + " speed, "
				+ ConditionalPassive.signedPercent(SWING, ConditionalPassive.ATTACK_BASE)
				+ " attack speed for " + (WINDOW_MS / 1000) + "s";
	}
}
