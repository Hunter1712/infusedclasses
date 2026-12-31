package com.hunter1712.infusedclasses;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Per-player floor under client intents: picks and skill presses queue main-thread
 * work, so a flooding client must not enqueue it unbounded. One stamp per player;
 * a dropped intent does not move the stamp, so a flood still lands at most one
 * intent per interval. Dropped on disconnect like every other session stamp.
 */
final class IntentThrottle {
	/** The least gap between two accepted intents from one player, in millis. */
	static final long MIN_INTERVAL_MS = 250L;

	private final Map<UUID, Long> lastAccepted = new ConcurrentHashMap<>();

	/** Whether an intent from this player may run at {@code now}. */
	boolean allow(UUID id, long now) {
		Long previous = lastAccepted.get(id);
		if (previous != null && now - previous < MIN_INTERVAL_MS) {
			return false;
		}
		lastAccepted.put(id, now);
		return true;
	}

	/** Forgets the stamp: disconnect ends the session the throttle guards. */
	void clear(UUID id) {
		lastAccepted.remove(id);
	}
}
