package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PlayerClassStateTest {
	@Test
	void acceptsJuggernautThroughPurePath() {
		PlayerClasses classes = new PlayerClasses();

		ClassDefinition def = classes.trySetClass(ClassRegistry.JUGGERNAUT);

		assertEquals(ClassRegistry.JUGGERNAUT, def.id());
		assertEquals(ClassRegistry.JUGGERNAUT, classes.classId());
		assertEquals(ClassRegistry.JUGGERNAUT, classes.currentDefinition().id());
	}

	@Test
	void rejectsUnknownAndMissing() {
		PlayerClasses classes = new PlayerClasses();

		assertNull(classes.trySetClass("infusedclasses:ranger"));
		assertNull(classes.trySetClass("infusedclasses:bard"));
		assertNull(classes.trySetClass(null));
		assertNull(classes.classId());
		assertNull(classes.currentDefinition());
	}

	@Test
	void rejectedPickKeepsPreviousClass() {
		PlayerClasses classes = new PlayerClasses();
		classes.trySetClass(ClassRegistry.JUGGERNAUT);

		assertNull(classes.trySetClass("infusedclasses:mage"));

		assertEquals(ClassRegistry.JUGGERNAUT, classes.classId());
	}

	@Test
	void respawnCopyPreservesClassOnFreshInstance() {
		PlayerClasses oldClasses = new PlayerClasses();
		oldClasses.trySetClass(ClassRegistry.JUGGERNAUT);
		PlayerClasses newClasses = new PlayerClasses();

		newClasses.copyFrom(oldClasses);

		assertEquals(ClassRegistry.JUGGERNAUT, newClasses.classId());
	}

	@Test
	void rankPointsSurviveRoundTripAndFloorAtZero() {
		PlayerClasses classes = new PlayerClasses();

		classes.trySetClass(ClassRegistry.LEGIONARY);
		classes.setRankPoints(137.5);

		// Fractions survive exactly: a relog never loses the inside points.
		assertEquals(137.5, classes.rankPoints(), 1e-9);
		assertEquals(LegionaryRank.HASTATUS, LegionaryRank.forPoints(classes.rankPoints()));

		classes.setRankPoints(-5.0);
		assertEquals(0.0, classes.rankPoints(), 1e-9);
	}

	@Test
	void saveKeysAreTheLiteralsExistingSavesCarry() {
		// Renaming either key orphans every existing player's class and rank; pin the strings saves were written with.
		assertEquals("InfusedClass", PlayerClasses.NBT_KEY);
		assertEquals("LegionaryRankPoints", PlayerClasses.RANK_POINTS_KEY);
	}

	@Test
	void deathResetsRankAndClassChangeStartsAtTiro() {
		PlayerClasses oldClasses = new PlayerClasses();
		oldClasses.trySetClass(ClassRegistry.LEGIONARY);
		oldClasses.setRankPoints(137.5);
		PlayerClasses newClasses = new PlayerClasses();

		newClasses.copyFrom(oldClasses);
		assertEquals(0.0, newClasses.rankPoints(), 1e-9);

		newClasses.setRankPoints(137.5);
		newClasses.trySetClass(ClassRegistry.JUGGERNAUT);
		assertEquals(0.0, newClasses.rankPoints(), 1e-9);

		newClasses.trySetClass(ClassRegistry.LEGIONARY);
		assertEquals(0.0, newClasses.rankPoints(), 1e-9);
	}
}
