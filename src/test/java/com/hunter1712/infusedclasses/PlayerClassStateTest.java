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
		classes.readRankPoints(35);

		assertEquals(35, classes.rankPoints());
		assertEquals(LegionaryRank.OPTIO, LegionaryRank.forPoints(classes.rankPoints()));

		classes.readRankPoints(-5);
		assertEquals(0, classes.rankPoints());
	}

	@Test
	void deathResetsRankAndClassChangeStartsAtTiro() {
		PlayerClasses oldClasses = new PlayerClasses();
		oldClasses.trySetClass(ClassRegistry.LEGIONARY);
		oldClasses.setRankPoints(35);
		PlayerClasses newClasses = new PlayerClasses();

		newClasses.copyFrom(oldClasses);
		assertEquals(0, newClasses.rankPoints());

		newClasses.setRankPoints(35);
		newClasses.trySetClass(ClassRegistry.JUGGERNAUT);
		assertEquals(0, newClasses.rankPoints());

		newClasses.trySetClass(ClassRegistry.LEGIONARY);
		assertEquals(0, newClasses.rankPoints());
	}
}
