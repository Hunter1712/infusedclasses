package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Legionary rank decisions: the climb's points, gates and HUD words, decided pure so
 * the persisted choice, the melee hook and the status stack all read one table.
 */
class LegionaryRankTest {
	@Test
	void rankReadsFromTotalPointsAtTheGates() {
		assertEquals(LegionaryRank.TIRO, LegionaryRank.forPoints(0));
		assertEquals(LegionaryRank.TIRO, LegionaryRank.forPoints(19));
		assertEquals(LegionaryRank.OPTIO, LegionaryRank.forPoints(20));
		assertEquals(LegionaryRank.OPTIO, LegionaryRank.forPoints(49));
		assertEquals(LegionaryRank.CENTURION, LegionaryRank.forPoints(50));
		assertEquals(LegionaryRank.CENTURION, LegionaryRank.forPoints(999));
		// A stale or corrupt total below zero still reads as the entry rank.
		assertEquals(LegionaryRank.TIRO, LegionaryRank.forPoints(-5));
	}

	@Test
	void monsterPointsFollowMaxHealthWithNoCap() {
		assertEquals(1, LegionaryRank.pointsForMonsterKillingBlow(20.0F));
		assertEquals(1, LegionaryRank.pointsForMonsterKillingBlow(39.9F));
		assertEquals(2, LegionaryRank.pointsForMonsterKillingBlow(40.0F));
		assertEquals(1, LegionaryRank.pointsForMonsterKillingBlow(0.5F));
		assertEquals(1, LegionaryRank.pointsForMonsterKillingBlow(-5.0F));
		// No per-kill cap: a 200-health boss pays the full ten.
		assertEquals(10, LegionaryRank.pointsForMonsterKillingBlow(200.0F));
	}

	@Test
	void playerKillIsWorthFive() {
		assertEquals(5, LegionaryRank.PLAYER_KILL_POINTS);
	}

	@Test
	void hudWordsNameTheRankAndTheClimb() {
		assertEquals("Tiro 7/20", LegionaryRank.hudText(7));
		assertEquals("Optio 35/50", LegionaryRank.hudText(35));
		assertEquals("Centurion MAX", LegionaryRank.hudText(50));
		assertTrue(LegionaryRank.hudText(19).startsWith("Tiro"));
	}

	@Test
	void killingBlowBanksRankPointsOnlyForTheLegionary() {
		PlayerRuntime runtime = new PlayerRuntime();

		// A monster killing blow: 40 max health pays two points through the plan.
		MeleePlan.resolve(legionary(), runtime, null, null, 5.0, true, 0, 0.5F, 2);
		assertEquals(2, runtime.state(0).rankPoints());

		// A player kill pays five more; banking stops at the top of the climb.
		MeleePlan.resolve(legionary(), runtime, null, null, 5.0, true, 0, 0.5F,
				LegionaryRank.PLAYER_KILL_POINTS);
		assertEquals(7, runtime.state(0).rankPoints());

		runtime.addRankPoints(1_000);
		assertEquals(LegionaryRank.CENTURION_AT, runtime.state(0).rankPoints());
		assertEquals("Centurion MAX", LegionaryRank.hudText(runtime.state(0).rankPoints()));
	}

	@Test
	void nonLethalAndOtherClassKillsBankNothing() {
		PlayerRuntime legionary = new PlayerRuntime();
		// A kill that took no damage (a raised shield ate the hit) banks nothing:
		// AFTER_DEATH never fires for it, and the plan's rank leg stays shut.
		MeleePlan.resolve(legionary(), legionary, null, null, 0.0, false, 0, 0.5F, 2);
		assertEquals(0, legionary.state(0).rankPoints());
		// A non-lethal hit banks nothing either, whatever the victim was worth.
		MeleePlan.resolve(legionary(), legionary, null, null, 4.0, false, 0, 0.5F, 2);
		assertEquals(0, legionary.state(0).rankPoints());

		PlayerRuntime juggernaut = new PlayerRuntime();
		MeleePlan.resolve(juggernaut(), juggernaut, null, null, 5.0, true, 0, 0.5F, 2);
		assertEquals(0, juggernaut.state(0).rankPoints());

		PlayerRuntime classless = new PlayerRuntime();
		MeleePlan.resolve(null, classless, null, null, 5.0, true, 0, 0.5F, 2);
		assertEquals(0, classless.state(0).rankPoints());
	}

	@Test
	void seededPointsSurviveToTheNextLifetimeAndResetClearsThem() {
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.seedRankPoints(35);
		// The first seed per lifetime answers; a later one never re-banks.
		runtime.seedRankPoints(35);
		assertEquals(35, runtime.state(0).rankPoints());
		assertEquals("Optio 35/50", LegionaryRank.hudText(runtime.state(0).rankPoints()));

		runtime.resetAll();
		assertEquals(0, runtime.state(0).rankPoints());
	}

	@Test
	void hudRidesTheRankBesideTheStance() {
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.seedRankPoints(7);
		PlayerStatusPayload status = PlayerStatusPayload.of(legionary(), runtime, runtime.state(0), 0);

		java.util.List<StatusHud.Row> rows = StatusHud.rows(status, 0);
		assertEquals("Tiro 7/20", rows.get(0).chips().get(1).label());
	}

	private static ClassDefinition legionary() {
		return ClassRegistry.byId(ClassRegistry.LEGIONARY);
	}

	private static ClassDefinition juggernaut() {
		return ClassRegistry.byId(ClassRegistry.JUGGERNAUT);
	}
}
