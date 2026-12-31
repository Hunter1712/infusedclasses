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
