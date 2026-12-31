package com.hunter1712.infusedclasses;

/**
 * Last Stand decisions: the Legionary's save passive. A lethal hit leaves the
 * holder at half a heart instead of dying, once per re-arm wait. Pure numbers
 * and copy: the death-protection adapter applies the save. Storage (ready
 * stamp, save stamp) lives in {@link AbilityState}. The kill buff is its own
 * passive: {@link Morale}.
 */
public final class LastStand {
	public static final String NAME = "Last Stand";

	/** Health a fired save leaves: half a heart. */
	public static final float SAVE_HEALTH = 1.0F;
	/** Wait before the save comes back, in millis: 60 seconds from the save. */
	public static final long REARM_MS = 60_000L;
	/**
	 * After a save, a settle bonus hurt landing in the same chain (the melee
	 * plan's own extra damage) re-saves instead of finishing the holder: the
	 * bonus is part of the hit the save already answered. Only inside a settle.
	 */
	public static final long SETTLE_GRACE_MS = 1_000L;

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

	/** Picker copy, generated from the numbers so it cannot drift from behaviour. */
	public static String desc() {
		return "lethal hit: survive at half a heart; ready again in " + (REARM_MS / 1000) + "s";
	}
}
