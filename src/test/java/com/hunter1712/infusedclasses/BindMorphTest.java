package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Bind morph decisions: what the one reused bind means, without players or packets.
 * The walk picks the class's own roster row; a class carrying no active fires nothing
 * (ADR-0041).
 */
class BindMorphTest {
	private static ClassDefinition defWith(ClassDefinition.ActiveAbility... actives) {
		return new ClassDefinition("infusedclasses:test", "Test",
				List.of(), List.of(), 0, "", List.of(actives), CritRule.universal());
	}

	private static ClassDefinition.ActiveAbility active(String ability, String name) {
		return new ClassDefinition.ActiveAbility(ability, name, "test copy");
	}

	@Test
	void theBindIsWheelForGamblersRotateForLegionariesOffloadForEveryoneElse() {
		assertEquals(AbilityRoster.ROULETTE, BindMorph.rowFor(ClassRegistry.byId(ClassRegistry.GAMBLER)));
		assertEquals(AbilityRoster.ROTATE, BindMorph.rowFor(ClassRegistry.byId(ClassRegistry.LEGIONARY)));
		assertEquals(AbilityRoster.OFFLOAD, BindMorph.rowFor(ClassRegistry.byId(ClassRegistry.JUGGERNAUT)));
	}

	@Test
	void aClasslessPressFiresNothing() {
		assertNull(BindMorph.rowFor(null));
	}

	@Test
	void morphKeysOnTheRowsTheClassCarries() {
		ClassDefinition rotateOnly = defWith(active(ClassRegistry.ROTATE_ABILITY, "Rotate"));
		ClassDefinition noActive = defWith();

		assertEquals(AbilityRoster.ROTATE, BindMorph.rowFor(rotateOnly));
		assertNull(BindMorph.rowFor(noActive));
	}

	/** The class's own active order decides, the same answer the bind fires. */
	@Test
	void theFirstActiveWins() {
		ClassDefinition offloadThenRotate = defWith(
				active(ClassRegistry.OFFLOAD_ABILITY, "Offload"),
				active(ClassRegistry.ROTATE_ABILITY, "Rotate"));
		ClassDefinition rotateThenOffload = defWith(
				active(ClassRegistry.ROTATE_ABILITY, "Rotate"),
				active(ClassRegistry.OFFLOAD_ABILITY, "Offload"));

		assertEquals(AbilityRoster.OFFLOAD, BindMorph.rowFor(offloadThenRotate));
		// Order is the class's own actives, not the roster's.
		assertEquals(AbilityRoster.ROTATE, BindMorph.rowFor(rotateThenOffload));
	}
}
