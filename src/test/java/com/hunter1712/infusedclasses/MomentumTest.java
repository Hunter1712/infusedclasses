package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The Momentum bar as a decision: no checkpoints any more (ADR-0042) — every point pays
 * damage, armor and knockback resistance continuously up to the 60 cap. Plain JUnit:
 * no player, level or attribute instance is constructed.
 */
class MomentumTest {
	private static List<String> ids(List<PassiveEffect.Modifier> modifiers) {
		return modifiers.stream()
				.map(PassiveEffect.Modifier::modifierId)
				.map(String::toString)
				.toList();
	}

	@Test
	void theBarIsSixtyWithTheSameFeedAndBleed() {
		assertEquals(60.0, Momentum.MAX_STACKS, 1e-9);
		assertEquals(5, Momentum.GRACE_SECONDS);
	}

	@Test
	void emptyWritesNothingAndDealsNoBonus() {
		assertEquals(List.of(), Momentum.forStacks(0));
		assertEquals(1.0, Momentum.dealMult(0), 1e-9);
	}

	@Test
	void everyPointBuysDamage() {
		assertEquals(1.0825, Momentum.dealMult(15), 1e-9);
		assertEquals(1.165, Momentum.dealMult(30), 1e-9);
		assertEquals(1.2475, Momentum.dealMult(45), 1e-9);
		assertEquals(1.33, Momentum.dealMult(60), 1e-9);
	}

	@Test
	void eachCountWritesArmorAndKnockbackAtItsOwnRate() {
		List<PassiveEffect.Modifier> mid = Momentum.forStacks(30);

		assertEquals(List.of("infusedclasses:momentum_armor", "infusedclasses:momentum_knockback"), ids(mid));
		assertEquals(List.of(ClassRegistry.ARMOR, ClassRegistry.KNOCKBACK_RESISTANCE),
				mid.stream().map(PassiveEffect.Modifier::attribute).toList());
		assertEquals(1.5, mid.get(0).amount(), 1e-9);
		assertEquals(0.5, mid.get(1).amount(), 1e-9);

		List<PassiveEffect.Modifier> cap = Momentum.forStacks(60);

		assertEquals(3.0, cap.get(0).amount(), 1e-9);
		assertEquals(1.0, cap.get(1).amount(), 1e-9);
	}

	@Test
	void overCapCountsStillPayOnlyTheCap() {
		assertEquals(1.33, Momentum.dealMult(90), 1e-9);
		assertEquals(3.0, Momentum.forStacks(90).get(0).amount(), 1e-9);
		assertEquals(1.0, Momentum.forStacks(90).get(1).amount(), 1e-9);
	}

	@Test
	void theOnePassiveIsFedByDealtHitsOnly() {
		ConditionalPassive momentum = Momentum.PASSIVE;

		assertEquals("Momentum", momentum.name());
		assertEquals(10.0, Momentum.DAMAGE_PER_STACK, 1e-9);
		assertEquals(1, momentum.earns().size());
		assertEquals(Trigger.ON_HIT_DEALT, momentum.earns().get(0).trigger());
		assertEquals(0.1, momentum.earns().get(0).stacks(), 1e-9);
		assertEquals(60.0, momentum.maxStacks(), 1e-9);
		assertEquals(5, momentum.graceSeconds());
	}

	@Test
	void copySpellsTheEarnsThePayoffAndTheRate() {
		assertEquals("Land a hit: +0.1 per damage dealt. "
				+ "Each point adds a little damage, armor, and knockback resistance. "
				+ "At 60 points: x1.33 damage, +3 armor, +1 knockback resistance. Max 60. "
				+ "After 5s without gaining a point, you lose 1.0 per second.",
				Momentum.PASSIVE.rulesDesc());
	}
}
