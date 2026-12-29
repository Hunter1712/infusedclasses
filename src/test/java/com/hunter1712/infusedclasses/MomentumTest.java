package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The Momentum bar as a decision: the three checkpoints at 15/30/45, the reserve above
 * them, the knockback resistance on every row and the modifiers each row writes. Plain
 * JUnit: no player, level or attribute instance is constructed.
 */
class MomentumTest {
	private static List<String> ids(List<PassiveEffect.Modifier> modifiers) {
		return modifiers.stream()
				.map(PassiveEffect.Modifier::modifierId)
				.map(String::toString)
				.toList();
	}

	private static List<Double> amounts(List<PassiveEffect.Modifier> modifiers) {
		return modifiers.stream().map(PassiveEffect.Modifier::amount).toList();
	}

	@Test
	void theBarIsTheThreeCheckpointsAndA60Ceiling() {
		assertEquals(60.0, Momentum.MAX_STACKS, 1e-9);
		assertEquals(5, Momentum.GRACE_SECONDS);
		assertEquals(List.of(15.0, 30.0, 45.0),
				Momentum.TIERS.stream().map(ConditionalPassive.Tier::threshold).toList());
		assertEquals(List.of("Steady", "Braced", "Rooted"),
				Momentum.TIERS.stream().map(ConditionalPassive.Tier::name).toList());
	}

	@Test
	void theBarReadsTheLastRowItHasReached() {
		ConditionalPassive momentum = Momentum.PASSIVE;

		assertEquals("", momentum.tierNameFor(0.0));
		assertEquals("", momentum.tierNameFor(14.0));
		assertEquals("", momentum.tierNameFor(14.9));
		assertEquals("Steady", momentum.tierNameFor(15.0));
		assertEquals("Steady", momentum.tierNameFor(29.0));
		assertEquals("Braced", momentum.tierNameFor(30.0));
		assertEquals("Braced", momentum.tierNameFor(44.9));
		assertEquals("Rooted", momentum.tierNameFor(45.0));
		assertEquals("Rooted", momentum.tierNameFor(60.0));
	}

	@Test
	void belowTheFirstRowWantsNothing() {
		assertEquals(List.of(), Momentum.forStacks(0.0));
		assertEquals(List.of(), Momentum.forStacks(14.9));
	}

	@Test
	void eachRowWritesArmorWeightAndKnockback() {
		List<PassiveEffect.Modifier> steady = Momentum.forStacks(15.0);
		assertEquals(List.of("infusedclasses:momentum_armor", "infusedclasses:momentum_weight",
				"infusedclasses:momentum_knockback"), ids(steady));
		assertEquals(List.of(ClassRegistry.ARMOR, ClassRegistry.MOVEMENT_SPEED,
				ClassRegistry.KNOCKBACK_RESISTANCE),
				steady.stream().map(PassiveEffect.Modifier::attribute).toList());
		assertEquals(List.of(1.0, -0.005, 0.25), amounts(steady));

		assertEquals(List.of(3.0, -0.01, 0.5), amounts(Momentum.forStacks(30.0)));
		assertEquals(List.of(5.0, -0.015, 1.0), amounts(Momentum.forStacks(45.0)));
	}

	@Test
	void theHeadroomAboveTheTopRowStaysRooted() {
		assertEquals(Momentum.forStacks(45.0), Momentum.forStacks(60.0));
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
	void copySpellsTheEarnsTheRowsAndTheRate() {
		ConditionalPassive momentum = Momentum.PASSIVE;

		assertEquals("Land a hit: +0.1 per damage dealt. Max 60. "
				+ "After 5s without gaining a point, you lose 1.0 per second.",
				momentum.rulesDesc());
		assertEquals("+1 armor, -0.005 move speed, +0.25 knockback resistance.",
				momentum.tierDesc(momentum.tiers().get(0)));
		assertEquals("+3 armor, -0.01 move speed, +0.5 knockback resistance.",
				momentum.tierDesc(momentum.tiers().get(1)));
		assertEquals("+5 armor, -0.015 move speed, +1 knockback resistance.",
				momentum.tierDesc(momentum.tiers().get(2)));
	}
}
