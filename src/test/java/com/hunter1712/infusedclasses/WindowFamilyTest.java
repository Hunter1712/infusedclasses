package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Each window ability's family row: its marker, its full sweep set and what the live state
 * wants. The pure half of the reconcile — the write/remove pass needs a player and stays
 * with the applier.
 */
class WindowFamilyTest {
	@Test
	void rotateWantsTheCurrentStanceOnly() {
		PlayerRuntime runtime = new PlayerRuntime();
		WindowFamily family = RotateAbility.windowFamily();

		assertEquals(ClassRegistry.ROTATE_ABILITY, family.marker());
		// A fresh Legionary is in Scutum: the family wants that stance's aura.
		assertEquals(RotateAbility.auraFor(RotateAbility.Stance.SCUTUM), family.wanted().apply(runtime.state(0)));

		runtime.rotate(0, RotateAbility.Stance.GLADIUS);
		assertEquals(RotateAbility.auraFor(RotateAbility.Stance.GLADIUS),
				family.wanted().apply(runtime.state(0)));

		// The full set holds both stances, so the reconcile can take the other off.
		assertTrue(family.all().containsAll(RotateAbility.auraFor(RotateAbility.Stance.SCUTUM)));
		assertTrue(family.all().containsAll(RotateAbility.auraFor(RotateAbility.Stance.GLADIUS)));
	}

	@Test
	void moraleWantsItsRowsOnlyWhileLive() {
		PlayerRuntime runtime = new PlayerRuntime();
		WindowFamily family = LastStand.windowFamily();

		assertEquals(ClassRegistry.ROTATE_ABILITY, family.marker());
		assertEquals(List.of(), family.wanted().apply(runtime.state(0)));

		runtime.stampMorale(0);
		assertEquals(LastStand.moraleRows(), family.wanted().apply(runtime.state(0)));
		assertEquals(LastStand.moraleRows(), family.wanted().apply(runtime.state(LastStand.MORALE_MS - 1)));
		assertEquals(List.of(), family.wanted().apply(runtime.state(LastStand.MORALE_MS)));
	}

	@Test
	void wheelWantsOnlyItsLiveSpin() {
		PlayerRuntime runtime = new PlayerRuntime();
		WindowFamily family = RouletteAbility.windowFamily();

		assertEquals(ClassRegistry.ROULETTE_ABILITY, family.marker());
		assertEquals(List.of(), family.wanted().apply(runtime.state(0)));

		runtime.roulette(0, RouletteAbility.Outcome.HIGH_ROLLER);
		assertEquals(RouletteAbility.statAuraFor(RouletteAbility.Outcome.HIGH_ROLLER), family.wanted().apply(runtime.state(0)));
		assertEquals(List.of(), family.wanted().apply(runtime.state(10_000)));
	}

	@Test
	void chargeWantsItsRowOnlyWhileTheWindowIsLive() {
		PlayerRuntime runtime = new PlayerRuntime();
		WindowFamily family = ChargeAbility.windowFamily();

		assertEquals(ClassRegistry.CHARGE_ABILITY, family.marker());
		assertEquals(List.of(), family.wanted().apply(runtime.state(0)));

		runtime.arm(Lane.CHARGE, 0, ChargeAbility.WINDOW_TICKS * 50L);
		assertEquals(family.all(), family.wanted().apply(runtime.state(0)));
		assertEquals(family.all(), family.wanted().apply(runtime.state(5_999)));
		assertEquals(List.of(), family.wanted().apply(runtime.state(6_000)));
	}
}
