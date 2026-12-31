package com.hunter1712.infusedclasses;

import java.util.List;

/**
 * Last Stand decisions: the Legionary's passive. A lethal hit leaves the holder at
 * half a heart instead of dying, once per re-arm wait; a melee killing blow on a
 * player or hostile monster raises Morale, a short small-all buff. Pure numbers
 * and copy: the death-protection adapter applies the save, the melee plan stamps
 * Morale on the killing blow, and the window family writes its rows. Storage
 * (ready stamp, save stamp, Morale expiry) lives in {@link AbilityState}.
 */
public final class LastStand {
	public static final String NAME = "Last Stand";

	/** Health a fired save leaves: half a heart. */
	public static final float SAVE_HEALTH = 1.0F;
	/** Wait before the save comes back, in millis: 60 seconds from the save. */
	public static final long REARM_MS = 60_000L;
	/** How long Morale lasts after a killing blow, in millis: 5 seconds, refreshed by the next kill. */
	public static final long MORALE_MS = 5_000L;
	/**
	 * After a save, a settle bonus hurt landing in the same chain (the melee
	 * plan's own extra damage) re-saves instead of finishing the holder: the
	 * bonus is part of the hit the save already answered. Only inside a settle.
	 */
	public static final long SETTLE_GRACE_MS = 1_000L;

	/** Morale's melee dealt mult while live. */
	public static final double MORALE_DEAL_MULT = 1.10;
	/** Morale's armor row while live. */
	public static final double MORALE_ARMOR = 1.0;
	/** Morale's move-speed row while live. */
	public static final double MORALE_MOVE = 0.01;
	/** Morale's swing-speed row while live. */
	public static final double MORALE_SWING = 0.1;

	public static final String MORALE_PLATE_ID = ModIds.MOD_ID + ":morale_plate";
	public static final String MORALE_SPEED_ID = ModIds.MOD_ID + ":morale_speed";
	public static final String MORALE_SWING_ID = ModIds.MOD_ID + ":morale_swing";

	private LastStand() {
	}

	/**
	 * Whether a lethal hit is saved: the holder is Legionary (the caller gated),
	 * the save is ready, and the source is not excluded (void, {@code /kill}).
	 * A settle bonus hurt in the same chain as a just-fired save re-saves
	 * without consuming: the bonus belongs to the hit already answered.
	 */
	public static boolean saves(boolean ready, boolean excluded, boolean settling, boolean justSaved) {
		return !excluded && (ready || (settling && justSaved));
	}

	/** The save announcement: the passive's own name, gold. */
	public static ChatLine saveLine() {
		return new ChatLine(NAME + "!", ChatStyle.GOLD);
	}

	/** Morale's written rows while live: a little armor, pace on foot and swing. */
	public static List<PassiveEffect.Modifier> moraleRows() {
		return List.of(
				new PassiveEffect.Modifier(ClassRegistry.ARMOR, MORALE_PLATE_ID, MORALE_ARMOR),
				new PassiveEffect.Modifier(ClassRegistry.MOVEMENT_SPEED, MORALE_SPEED_ID, MORALE_MOVE),
				new PassiveEffect.Modifier(ClassRegistry.ATTACK_SPEED, MORALE_SWING_ID, MORALE_SWING));
	}

	/**
	 * Morale's family row, marked by Rotate (the Legionary gate the card and the
	 * melee plan already read): the rows sit exactly while Morale lives.
	 */
	public static WindowFamily windowFamily() {
		return new WindowFamily(ClassRegistry.ROTATE_ABILITY, moraleRows(),
				state -> state.moraleRemainingMs() > 0 ? moraleRows() : List.of());
	}

	/** Melee dealt mult while Morale lives, 1.0 otherwise. Read by the melee plan. */
	public static double dealMult(PlayerRuntime.State state) {
		return state == null || state.moraleRemainingMs() <= 0 ? 1.0 : MORALE_DEAL_MULT;
	}

	/** Picker copy, generated from the numbers so it cannot drift from behaviour. */
	public static String desc() {
		return "Lethal hit leaves half a heart. Back in " + (REARM_MS / 1000) + "s. Melee kill: "
				+ (MORALE_MS / 1000) + "s x" + ConditionalPassive.amount(MORALE_DEAL_MULT)
				+ " damage, +" + ConditionalPassive.amount(MORALE_ARMOR) + " armor, faster.";
	}
}
