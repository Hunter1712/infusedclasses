package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The intent throttle: a client packet must not queue unbounded main-thread work, so
 * one player's picks and presses land at most once per interval, per player.
 */
class IntentThrottleTest {
	private static final UUID ONE = UUID.randomUUID();
	private static final UUID TWO = UUID.randomUUID();

	@Test
	void firstIntentPassesAndAFloodIsDropped() {
		IntentThrottle throttle = new IntentThrottle();
		assertTrue(throttle.allow(ONE, 1_000L));
		assertFalse(throttle.allow(ONE, 1_000L));
		assertFalse(throttle.allow(ONE, 1_000L + IntentThrottle.MIN_INTERVAL_MS - 1));
	}

	@Test
	void theIntervalBoundaryPassesAgain() {
		IntentThrottle throttle = new IntentThrottle();
		assertTrue(throttle.allow(ONE, 1_000L));
		assertTrue(throttle.allow(ONE, 1_000L + IntentThrottle.MIN_INTERVAL_MS));
	}

	@Test
	void playersThrottleIndependentlyAndClearForgets() {
		IntentThrottle throttle = new IntentThrottle();
		assertTrue(throttle.allow(ONE, 1_000L));
		assertTrue(throttle.allow(TWO, 1_000L));
		throttle.clear(ONE);
		assertTrue(throttle.allow(ONE, 1_000L));
		assertFalse(throttle.allow(TWO, 1_000L));
	}
}
