package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Legionary rank decisions: the climb's points, gates, idle decay and HUD words,
 * decided pure so the persisted choice, the melee plan and the status stack all
 * read one table.
 */
class LegionaryRankTest {
	@Test
	void rankReadsFromTotalPointsAtTheGates() {
		assertEquals(LegionaryRank.TIRO, LegionaryRank.forPoints(0));
		assertEquals(LegionaryRank.TIRO, LegionaryRank.forPoints(49.4));
		assertEquals(LegionaryRank.MILES, LegionaryRank.forPoints(50));
		assertEquals(LegionaryRank.MILES, LegionaryRank.forPoints(99.9));
		assertEquals(LegionaryRank.HASTATUS, LegionaryRank.forPoints(100));
		assertEquals(LegionaryRank.HASTATUS, LegionaryRank.forPoints(149.9));
		assertEquals(LegionaryRank.PRINCEPS, LegionaryRank.forPoints(150));
		assertEquals(LegionaryRank.PRINCEPS, LegionaryRank.forPoints(199.9));
		assertEquals(LegionaryRank.CENTURION, LegionaryRank.forPoints(200));
		assertEquals(LegionaryRank.CENTURION, LegionaryRank.forPoints(999));
		// A stale or corrupt total below zero still reads as the entry rank.
		assertEquals(LegionaryRank.TIRO, LegionaryRank.forPoints(-5));
	}

	@Test
	void pointsFollowDamageDealtOnePerTen() {
		assertEquals(1.0, LegionaryRank.pointsForDamage(10.0), 1e-9);
		assertEquals(0.4, LegionaryRank.pointsForDamage(4.0), 1e-9);
		assertEquals(0.0, LegionaryRank.pointsForDamage(0.0), 1e-9);
		assertEquals(0.0, LegionaryRank.pointsForDamage(-3.0), 1e-9);
	}

	@Test
	void hudWordsShowRankDotAndWholePointsHeld() {
		assertEquals("Tiro · 7.0", LegionaryRank.hudText(7));
		assertEquals("Tiro · 7.6", LegionaryRank.hudText(7.6));
		assertEquals("Hastatus · 137.0", LegionaryRank.hudText(137));
		assertEquals("Centurion · 200.0", LegionaryRank.hudText(200));
		assertTrue(LegionaryRank.hudText(19).startsWith("Tiro"));
	}

	@Test
	void damageBanksFractionsOnlyForTheLegionary() {
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.seedRankPoints(0);

		// A normal 4-base-damage hit at Tiro Scutum deals 4 x 0.85 and banks
		// 0.34 points; the fraction is kept inside (bonus damage counts).
		MeleePlan.resolve(legionary(), runtime, null, null, 4.0, false, 0, 0.5F, LegionaryRank.PAYING);
		assertEquals(0.34, runtime.state(0).rankPoints(), 1e-9);

		// A killing-blow basis banks the same way: pool lost / 10.
		MeleePlan.resolve(legionary(), runtime, null, null, 6.0, true, 1_000, 0.5F, LegionaryRank.PAYING);
		assertEquals(0.94, runtime.state(0).rankPoints(), 1e-9);
	}

	@Test
	void nonPayingTargetsAndOtherClassesBankNothing() {
		PlayerRuntime legionary = new PlayerRuntime();
		// A shield-eaten hit deals no damage and banks nothing.
		MeleePlan.resolve(legionary(), legionary, null, null, 0.0, false, 0, 0.5F, LegionaryRank.PAYING);
		assertEquals(0.0, legionary.state(0).rankPoints(), 1e-9);
		// Damage to a non-paying target (animal, neutral) banks nothing.
		MeleePlan.resolve(legionary(), legionary, null, null, 4.0, false, 0, 0.5F, LegionaryRank.FREE);
		assertEquals(0.0, legionary.state(0).rankPoints(), 1e-9);

		PlayerRuntime juggernaut = new PlayerRuntime();
		MeleePlan.resolve(juggernaut(), juggernaut, null, null, 10.0, false, 0, 0.5F, LegionaryRank.PAYING);
		assertEquals(0.0, juggernaut.state(0).rankPoints(), 1e-9);

		PlayerRuntime classless = new PlayerRuntime();
		MeleePlan.resolve(null, classless, null, null, 10.0, false, 0, 0.5F, LegionaryRank.PAYING);
		assertEquals(0.0, classless.state(0).rankPoints(), 1e-9);
	}

	@Test
	void idleDecayStartsAfterTheGraceAndCanDropRanks() {
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.seedRankPoints(65);

		// The first tick arms the grace (login restarts it, so no offline decay
		// is ever owed); inside the grace nothing is lost.
		runtime.decayRank(0);
		runtime.decayRank(29_999);
		assertEquals(65, runtime.state(0).rankPoints(), 1e-9);

		// The grace moment itself loses nothing; the first point lands a full
		// 30 seconds past it, one per 30 seconds after that.
		runtime.decayRank(30_000);
		assertEquals(65, runtime.state(0).rankPoints(), 1e-9);
		runtime.decayRank(59_999);
		assertEquals(65, runtime.state(0).rankPoints(), 1e-9);
		runtime.decayRank(60_000);
		assertEquals(64, runtime.state(0).rankPoints(), 1e-9);
		runtime.decayRank(90_000);
		assertEquals(63, runtime.state(0).rankPoints(), 1e-9);
		// 450 seconds more: fifteen whole points, dropping below the Miles gate to Tiro.
		runtime.decayRank(540_000);
		assertEquals(48, runtime.state(0).rankPoints(), 1e-9);
		assertEquals(LegionaryRank.TIRO, LegionaryRank.forPoints(runtime.state(0).rankPoints()));

		// Dealing damage restarts the grace: the bleed clock starts again.
		runtime.addRankPoints(12.0, 550_000);
		assertEquals(60, runtime.state(0).rankPoints(), 1e-9);
		runtime.decayRank(609_999);
		assertEquals(60, runtime.state(0).rankPoints(), 1e-9);
		runtime.decayRank(610_000);
		assertEquals(59, runtime.state(0).rankPoints(), 1e-9);
	}

	@Test
	void freeDamageRestartsTheGraceWithoutBanking() {
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.seedRankPoints(65);
		runtime.decayRank(0);

		// Damage to a free victim banks nothing but holds decay off: beating on
		// cows at 40s does not bleed the points the grace protected.
		MeleePlan.resolve(legionary(), runtime, null, null, 10.0, false, 40_000, 0.5F, LegionaryRank.FREE);
		assertEquals(65, runtime.state(40_000).rankPoints(), 1e-9);
		runtime.decayRank(99_999);
		assertEquals(65, runtime.state(0).rankPoints(), 1e-9);
		runtime.decayRank(100_000);
		assertEquals(64, runtime.state(0).rankPoints(), 1e-9);
	}

	@Test
	void staleTotalsClampAtTheTop() {
		// A corrupt or legacy total over the top gate reads as the top, never past it.
		assertEquals("Centurion · 200.0", LegionaryRank.hudText(999.0));
		PlayerClasses classes = new PlayerClasses();
		classes.setRankPoints(999.0);
		assertEquals(200.0, classes.rankPoints(), 1e-9);
	}

	@Test
	void aNaNTotalReadsAsTiroZero() {
		// A corrupt or hand-edited save can carry a NaN double; it must read as a fresh climb, never as NaN.
		assertEquals("Tiro · 0.0", LegionaryRank.hudText(Double.NaN));
		PlayerClasses classes = new PlayerClasses();
		classes.setRankPoints(Double.NaN);
		assertEquals(0.0, classes.rankPoints(), 1e-9);
	}

	@Test
	void decayFloorsAtZeroAndBankingStopsAtTheTop() {
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.seedRankPoints(3);
		runtime.decayRank(0);
		runtime.decayRank(10_000_000);
		assertEquals(0.0, runtime.state(0).rankPoints(), 1e-9);

		runtime.addRankPoints(1_000.0, 0);
		assertEquals(LegionaryRank.CENTURION_AT, runtime.state(0).rankPoints(), 1e-9);
		assertEquals("Centurion · 200.0", LegionaryRank.hudText(runtime.state(0).rankPoints()));
	}

	@Test
	void seededPointsSurviveToTheNextLifetimeAndResetClearsThem() {
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.seedRankPoints(137.5);
		// The first seed per lifetime answers; a later one never re-banks.
		runtime.seedRankPoints(137.5);
		assertEquals(137.5, runtime.state(0).rankPoints(), 1e-9);
		assertEquals("Hastatus · 137.5", LegionaryRank.hudText(runtime.state(0).rankPoints()));

		runtime.resetAll();
		assertEquals(0.0, runtime.state(0).rankPoints(), 1e-9);
	}

	@Test
	void hudRidesTheRankBesideTheStance() {
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.seedRankPoints(7);
		PlayerStatusPayload status = PlayerStatusPayload.of(legionary(), runtime, runtime.state(0), 0);

		java.util.List<StatusHud.Row> rows = StatusHud.rows(status, 0);
		assertEquals("Tiro · 7.0", rows.get(0).chips().get(1).label());
	}

	private static ClassDefinition legionary() {
		return ClassRegistry.byId(ClassRegistry.LEGIONARY);
	}

	private static ClassDefinition juggernaut() {
		return ClassRegistry.byId(ClassRegistry.JUGGERNAUT);
	}
}
