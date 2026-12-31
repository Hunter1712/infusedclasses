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
	void saveKeysAreTheLiteralsExistingSavesCarry() {
		// Renaming the key orphans every existing player's class; pin the string saves were written with.
		assertEquals("InfusedClass", PlayerClasses.NBT_KEY);
	}
}
