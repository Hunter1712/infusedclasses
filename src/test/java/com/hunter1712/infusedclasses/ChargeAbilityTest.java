package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Charge as a decision: the 15-Momentum price gates the press, a fired press arms its own lane
 * and window and pays, and the family's speed row follows the window. No player is constructed.
 */
class ChargeAbilityTest {
	private static ClassDefinition juggernaut() {
		return ClassRegistry.byId(ClassRegistry.JUGGERNAUT);
	}

	private static ClassDefinition legionary() {
		return ClassRegistry.byId(ClassRegistry.LEGIONARY);
	}

	private static ConditionalPassive momentum() {
		return juggernaut().passiveForTrigger(Trigger.ON_HIT_DEALT);
	}

	private static PlayerRuntime loaded(int stacks) {
		PlayerRuntime runtime = new PlayerRuntime();
		for (int i = 0; i < stacks; i++) {
			runtime.feedStacks(juggernaut().passiveForTrigger(Trigger.ON_HIT_DEALT), 1.0, 0);
		}
		return runtime;
	}

	@Test
	void fourteenStacksFizzleAndArmNothing() {
		PlayerRuntime runtime = loaded(14);

		AbilityOutcome result = ChargeAbility.fire(juggernaut(), runtime, 0);

		assertFalse(result.fired());
		// Silent: the HUD bar already shows the count, and a line per press is spam a macro can flood.
		assertNull(result.announcement());
		assertEquals(14.0, runtime.stacks(momentum()), 1e-9);
		assertEquals(0, runtime.state(0).laneRemaining(Lane.CHARGE));
		assertEquals(0, runtime.state(0).lane(Lane.CHARGE).windowRemainingMs());
	}

	@Test
	void fifteenStacksFireSpendFifteenAndArmBothClocks() {
		PlayerRuntime runtime = loaded(15);

		AbilityOutcome result = ChargeAbility.fire(juggernaut(), runtime, 0);

		assertTrue(result.fired());
		assertEquals("Charge!", result.announcement().text());
		assertEquals(0.0, runtime.stacks(momentum()), 1e-9);
		assertEquals(Lane.CHARGE.cooldownMs(), runtime.state(0).laneRemaining(Lane.CHARGE));
		assertEquals(ChargeAbility.WINDOW_TICKS * 50L,
				runtime.state(0).lane(Lane.CHARGE).windowRemainingMs());
	}

	@Test
	void aCoolingPressBelowThePriceIsSilentRatherThanSayingNoMomentum() {
		PlayerRuntime runtime = loaded(15);
		assertTrue(ChargeAbility.fire(juggernaut(), runtime, 0).fired());

		AbilityOutcome second = ChargeAbility.fire(juggernaut(), runtime, 1_000);

		assertFalse(second.fired());
		assertNull(second.announcement());
		assertEquals(0.0, runtime.stacks(momentum()), 1e-9);
		assertEquals(Lane.CHARGE.cooldownMs() - 1_000,
				runtime.state(1_000).laneRemaining(Lane.CHARGE));
	}

	@Test
	void aSecondPressWhileCoolingIsRejectedSilentlyAndSpendsNothing() {
		PlayerRuntime runtime = loaded(20);
		assertTrue(ChargeAbility.fire(juggernaut(), runtime, 0).fired());

		AbilityOutcome second = ChargeAbility.fire(juggernaut(), runtime, 1_000);

		assertFalse(second.fired());
		assertNull(second.announcement());
		assertEquals(5.0, runtime.stacks(momentum()), 1e-9);
		assertEquals(Lane.CHARGE.cooldownMs() - 1_000,
				runtime.state(1_000).laneRemaining(Lane.CHARGE));
	}

	@Test
	void aWrongClassIsRejectedEvenWithAPrice() {
		PlayerRuntime runtime = loaded(20);

		AbilityOutcome result = ChargeAbility.fire(legionary(), runtime, 0);

		assertFalse(result.fired());
		assertNull(result.announcement());
		assertEquals(20.0, runtime.stacks(momentum()), 1e-9);
		assertEquals(0, runtime.state(0).laneRemaining(Lane.CHARGE));
	}

	@Test
	void theFamilyWantsItsRowOnlyWhileTheWindowIsLive() {
		PlayerRuntime runtime = loaded(15);
		assertEquals(List.of(), ChargeAbility.windowFamily().wanted().apply(runtime.state(0)));

		ChargeAbility.fire(juggernaut(), runtime, 0);

		assertEquals(ChargeAbility.windowFamily().all(), ChargeAbility.windowFamily().wanted().apply(runtime.state(0)));
		assertEquals(ChargeAbility.windowFamily().all(), ChargeAbility.windowFamily().wanted().apply(runtime.state(5_999)));
		assertEquals(List.of(), ChargeAbility.windowFamily().wanted().apply(runtime.state(6_000)));
	}

	@Test
	void theWindowWritesSpeedUnderItsOwnId() {
		List<PassiveEffect.Modifier> row = ChargeAbility.windowFamily().all();

		assertEquals(List.of("infusedclasses:charge_speed"),
				row.stream().map(PassiveEffect.Modifier::modifierId).toList());
		assertEquals(List.of(ClassRegistry.MOVEMENT_SPEED),
				row.stream().map(PassiveEffect.Modifier::attribute).toList());
		assertEquals(List.of(0.02), row.stream().map(PassiveEffect.Modifier::amount).toList());
	}

	@Test
	void copySpellsThePriceTheSpeedAndTheLane() {
		String copy = ChargeAbility.desc();

		assertTrue(copy.contains("Spend 15 Momentum"));
		assertTrue(copy.contains("+0.02 move speed"));
		assertTrue(copy.contains("Press your skill key. Ready again after 12s"));
	}
}
