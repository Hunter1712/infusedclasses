package com.hunter1712.infusedclasses;

/**
 * The mod's own shared values, so neither side spells them twice: the namespace every
 * id builds on, the one rejection line a class choice says, and the one clock every
 * cooldown, window and grace read shares.
 */
public final class ModIds {
	/** Mod namespace, owned here: the one field every id, payload type and modifier id builds on. */
	public static final String MOD_ID = "infusedclasses";

	/** Unknown or locked class rejection. */
	public static final String UNKNOWN_OR_LOCKED = "Unknown or locked class";

	/**
	 * The one clock for every cooldown, window and grace read: monotonic millis, so a
	 * wall-clock step — a VM snapshot restore, an NTP correction — can neither expire a
	 * cooldown early nor freeze one. Callers inject it down the chain as {@code now}.
	 */
	public static long now() {
		return System.nanoTime() / 1_000_000L;
	}

	private ModIds() {
	}
}
