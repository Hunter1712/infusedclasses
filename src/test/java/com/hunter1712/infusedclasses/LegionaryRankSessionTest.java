package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The session copy of Legionary rank: seeding once from the persisted total,
 * banking damage-dealt points, the idle bleed, and the one write-back trigger
 * the adapters drain. Numbers are ADR-0043's: 30s grace, 1 point per 30s,
 * Centurion at 200 where points stop.
 */
class LegionaryRankSessionTest {
	@Test
	void seedAnswersOncePerLifetimeAndClampsInsideTheClimb() {
		LegionaryRankSession session = new LegionaryRankSession();
		session.seed(65);
		session.seed(10);
		assertEquals(65, session.points(), 1e-9);

		LegionaryRankSession stale = new LegionaryRankSession();
		stale.seed(999.0);
		assertEquals(200.0, stale.points(), 1e-9);

		LegionaryRankSession negative = new LegionaryRankSession();
		negative.seed(-5.0);
		assertEquals(0.0, negative.points(), 1e-9);
	}

	@Test
	void decayLosesOnePointPerIdleThirtySecondsPastTheGrace() {
		LegionaryRankSession session = new LegionaryRankSession();
		session.seed(65);

		// First tick arms the grace: login restarts the clock, no offline decay owed.
		assertEquals(0.0, session.decay(0), 1e-9);
		assertEquals(0.0, session.decay(59_999), 1e-9);
		assertEquals(1.0, session.decay(60_000), 1e-9);
		assertEquals(64, session.points(), 1e-9);
		assertEquals(1.0, session.decay(90_000), 1e-9);
		assertEquals(63, session.points(), 1e-9);
	}

	@Test
	void touchRestartsTheGraceWithoutBankingOrPersisting() {
		LegionaryRankSession session = new LegionaryRankSession();
		session.seed(65);
		session.decay(0);
		// Free damage at 40s holds decay off and moves no persisted total.
		session.touch(40_000);
		assertEquals(0.0, session.decay(99_999), 1e-9);
		assertEquals(65, session.points(), 1e-9);
		assertTrue(session.drainPersisted().isEmpty());
		assertEquals(1.0, session.decay(100_000), 1e-9);
	}

	@Test
	void drainReportsBankedDecayedAndResetTotalsOnce() {
		LegionaryRankSession session = new LegionaryRankSession();
		session.seed(65);
		assertTrue(session.drainPersisted().isEmpty(), "the seeded total is already persisted");

		session.add(5.0, 0);
		assertEquals(OptionalDouble.of(70.0), session.drainPersisted());
		assertTrue(session.drainPersisted().isEmpty(), "a drained total persists once");

		session.decay(0);
		session.decay(60_000);
		assertEquals(OptionalDouble.of(69.0), session.drainPersisted());

		session.reset();
		assertEquals(0.0, session.points(), 1e-9);
		assertEquals(OptionalDouble.of(0.0), session.drainPersisted());
		assertTrue(session.drainPersisted().isEmpty());
	}

	@Test
	void bankingAtTheTopMovesTheGraceButNoPersistedTotal() {
		LegionaryRankSession session = new LegionaryRankSession();
		session.seed(200);
		session.add(10.0, 0);
		assertEquals(200.0, session.points(), 1e-9);
		assertTrue(session.drainPersisted().isEmpty());
		assertEquals(0.0, session.decay(59_999), 1e-9);
		assertEquals(OptionalDouble.of(199.0), drainAfter(session.decay(60_000), session));
	}

	private static OptionalDouble drainAfter(double lost, LegionaryRankSession session) {
		assertEquals(1.0, lost, 1e-9);
		return session.drainPersisted();
	}
}
