package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CooldownsTest {
	@Test
	void firstUseFires() {
		assertTrue(new Cooldowns().use(Lane.CHARGE, 0));
	}

	@Test
	void secondUseInsideCooldownRejected() {
		Cooldowns cooldowns = new Cooldowns();
		cooldowns.use(Lane.ROULETTE, 0);

		assertFalse(cooldowns.use(Lane.ROULETTE, Lane.ROULETTE.cooldownMs() - 1));
		assertTrue(cooldowns.use(Lane.ROULETTE, Lane.ROULETTE.cooldownMs()));
	}

	@Test
	void remainingCountsDownAndClampsAtZero() {
		Cooldowns cooldowns = new Cooldowns();
		cooldowns.use(Lane.ROULETTE, 1_000);

		assertEquals(25_000, cooldowns.remaining(Lane.ROULETTE, 1_000));
		assertEquals(10_000, cooldowns.remaining(Lane.ROULETTE, 16_000));
		assertEquals(0, cooldowns.remaining(Lane.ROULETTE, 99_000));
	}

	@Test
	void lanesAdvanceIndependentlyAndResetTogether() {
		Cooldowns cooldowns = new Cooldowns();
		cooldowns.use(Lane.CHARGE, 0);

		assertEquals(Lane.CHARGE.cooldownMs(), cooldowns.remaining(Lane.CHARGE, 0));
		assertEquals(0, cooldowns.remaining(Lane.ROTATE, 0));
		assertTrue(cooldowns.use(Lane.ROTATE, 0));

		cooldowns.reset();

		assertEquals(0, cooldowns.remaining(Lane.CHARGE, 0));
		assertEquals(0, cooldowns.remaining(Lane.ROTATE, 0));
	}

	@Test
	void gamblerLaneAdvancesOnItsOwn() {
		Cooldowns cooldowns = new Cooldowns();
		cooldowns.use(Lane.ROULETTE, 0);

		assertEquals(Lane.ROULETTE.cooldownMs(), cooldowns.remaining(Lane.ROULETTE, 0));
		assertEquals(0, cooldowns.remaining(Lane.CHARGE, 0));
		assertFalse(cooldowns.use(Lane.ROULETTE, 1));
		assertTrue(cooldowns.use(Lane.ROULETTE, Lane.ROULETTE.cooldownMs()));
	}

	/** The lane owns its own length: a seventh window is its own value here, never a copy elsewhere. */
	@Test
	void everyLaneOwnsItsOwnLength() {
		assertEquals(12_000, Lane.CHARGE.cooldownMs());
		assertEquals(3_000, Lane.ROTATE.cooldownMs());
		assertEquals(25_000, Lane.ROULETTE.cooldownMs());
		// Deleted lanes (ADR-0041) carry no wait: nothing arms them again.
		assertEquals(0, Lane.ONSLAUGHT.cooldownMs());
		assertEquals(0, Lane.OATH.cooldownMs());
		assertEquals(0, Lane.ALL_IN.cooldownMs());
	}
}
