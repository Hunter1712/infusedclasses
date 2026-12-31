package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The sweep-set invariant every passive bar must keep: every count writes the same modifier
 * ids as the full bar, so the max-stack row can stand in for the whole bar in the switch
 * sweep. A count that drops an id would otherwise leave that modifier on the player forever.
 */
class PassiveSweepTest {
	private static Set<String> ids(List<PassiveEffect.Modifier> modifiers) {
		Set<String> ids = new HashSet<>();
		for (PassiveEffect.Modifier modifier : modifiers) {
			assertTrue(ids.add(modifier.modifierId()), "duplicate id " + modifier.modifierId());
		}
		return ids;
	}

	@Test
	void everyCountWritesTheSameIdsAsTheTop() {
		for (ClassDefinition def : ClassRegistry.all()) {
			for (ConditionalPassive passive : def.passives()) {
				Set<String> top = ids(passive.barRows().apply(passive.maxStacks()));
				for (double count : List.of(0.5, 1.0, passive.maxStacks() / 2, passive.maxStacks())) {
					assertEquals(top, ids(passive.barRows().apply(count)),
							def.displayName() + " " + passive.name() + " at " + count);
				}
			}
		}
	}

	private static ClassDefinition defWith(PassiveEffect.Modifier modifier) {
		return new ClassDefinition("test:def", "Test", List.of(),
				List.of(new ClassDefinition.AlwaysOn("row", "", List.of(modifier))),
				0xFF000000, "", List.of(), CritRule.universal());
	}

	@Test
	void sameIdOnAnotherAttributeDoesNotKeepTheOldModifier() {
		PassiveEffect.Modifier armor = new PassiveEffect.Modifier(ClassRegistry.ARMOR, "test:shared", 1.0);
		PassiveEffect.Modifier speed = new PassiveEffect.Modifier(ClassRegistry.MOVEMENT_SPEED, "test:shared", 1.0);

		// The new class writes the id on speed; the armor modifier under that id is still stale.
		assertEquals(List.of(armor), PassiveSweep.sweepFor(defWith(armor), defWith(speed)));
		// Same attribute and id is kept and rewritten next tick, not swept.
		assertEquals(List.of(), PassiveSweep.sweepFor(defWith(armor), defWith(armor)));
	}

	@Test
	void aClassSwitchSweepsEveryIdAnyCountCanWrite() {
		for (ClassDefinition def : ClassRegistry.all()) {
			Set<String> swept = ids(PassiveSweep.sweepFor(def, null));
			for (ConditionalPassive passive : def.passives()) {
				for (double count : List.of(0.5, 1.0, passive.maxStacks() / 2, passive.maxStacks())) {
					assertTrue(swept.containsAll(ids(passive.barRows().apply(count))),
							def.displayName() + " " + passive.name() + " at " + count);
				}
			}
		}
	}
}
