package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClassRegistryTest {
	@Test
	void juggernautIsKnownAndPlayable() {
		ClassDefinition juggernaut = ClassRegistry.byId(ClassRegistry.JUGGERNAUT);

		assertNotNull(juggernaut);
		assertEquals("Juggernaut", juggernaut.displayName());
	}

	@Test
	void onlyPlayableClassesAreRegistered() {
		assertEquals(3, ClassRegistry.all().size());
		assertNull(ClassRegistry.byId("infusedclasses:ranger"));
		assertNull(ClassRegistry.byId("infusedclasses:mage"));
		assertNull(ClassRegistry.byId("infusedclasses:bard"));
	}

	@Test
	void gamblerIsKnownAndCarriesItsDice() {
		ClassDefinition gambler = ClassRegistry.byId(ClassRegistry.GAMBLER);

		assertNotNull(gambler);
		assertEquals("Gambler", gambler.displayName());
		assertEquals("Your hits depend on luck", gambler.tagline());
		assertEquals(0xFFD4AF37, gambler.accentColor());
		assertTrue(gambler.hasAbility(ClassRegistry.ROULETTE_ABILITY));
		assertTrue(gambler.hasAbility(ClassRegistry.ALL_IN_ABILITY));
		assertTrue(gambler.critRule().hasDice());
	}

	@Test
	void wholeRosterCarriesACritRule() {
		for (ClassDefinition def : ClassRegistry.all()) {
			assertNotNull(def.critRule(), def.id() + " must carry a crit rule");
		}
	}

	@Test
	void juggernautCarriesMomentumConditionalPassive() {
		List<ConditionalPassive> passives = ClassRegistry.byId(ClassRegistry.JUGGERNAUT).passives();

		assertEquals(1, passives.size());
		ConditionalPassive momentum = passives.get(0);
		assertEquals("Momentum", momentum.name());
		assertTrue(momentum.earnsOn(Trigger.ON_HIT_DEALT));
		assertTrue(momentum.earnsOn(Trigger.ON_HIT_TAKEN));
		assertEquals(1, momentum.amountFor(Trigger.ON_HIT_DEALT));
		assertEquals(1, momentum.amountFor(Trigger.ON_HIT_TAKEN));
		assertEquals(Momentum.MAX_STACKS, momentum.maxStacks());
		assertEquals(Momentum.GRACE_SECONDS, momentum.graceSeconds());
		assertFalse(momentum.rulesDesc().isBlank());
	}

	@Test
	void juggernautCarriesTheBurdenAlwaysOnChassis() {
		ClassDefinition juggernaut = ClassRegistry.byId(ClassRegistry.JUGGERNAUT);

		assertEquals(1, juggernaut.alwaysOn().size());
		assertEquals("Burden", juggernaut.alwaysOn().get(0).name());
		assertEquals(List.of("infusedclasses:burden_swing"),
				juggernaut.alwaysOn().get(0).modifiers().stream()
						.map(PassiveEffect.Modifier::modifierId)
						.map(Object::toString)
						.toList());
		// The heavier hit is a deal mult the plan reads, never a written attribute.
		assertEquals(Burden.DEAL_MULT, juggernaut.alwaysOn().get(0).dealMult());
	}

	@Test
	void juggernautPassiveCopySaysWhatItDoesToday() {
		ConditionalPassive momentum = ClassRegistry.byId(ClassRegistry.JUGGERNAUT).passives().get(0);

		assertEquals("Land a hit: +1. Take a hit: +1. Max 60. After 5s without gaining a point, you lose 1 per second.",
				momentum.rulesDesc());
		assertEquals("+1 armor, -0.005 move speed, +0.25 knockback resistance.",
				momentum.tierDesc(momentum.tiers().get(0)));
		assertEquals(3, momentum.tiers().size());
	}

	@Test
	void passiveCopyIsGeneratedFromItsOwnNumbersAndItsTriggersOwnWords() {
		ConditionalPassive swift = new ConditionalPassive("Swift",
				List.of(new ConditionalPassive.Earn(Trigger.ON_HIT_TAKEN, 1)), 4,
				List.of(new ConditionalPassive.Tier(2, "Quick", 0.5, -0.001, 0.25)), 3);

		// The words ride the earns: a taken-hit passive is described by its own, never as dealt.
		assertEquals("Take a hit: +1. Max 4. After 3s without gaining a point, you lose 1 per second.", swift.rulesDesc());
		assertEquals("+0.5 armor, -0.001 move speed, +0.25 knockback resistance.",
				swift.tierDesc(swift.tiers().get(0)));
		assertFalse(swift.rulesDesc().contains("Land a hit"));
	}

	@Test
	void playerClassIdRoundTripsThroughString() {
		PlayerClasses classes = new PlayerClasses();

		assertNull(classes.classId());
		classes.readId("infusedclasses:juggernaut");
		assertEquals(ClassRegistry.JUGGERNAUT, classes.classId());

		classes.readId("infusedclasses:bard");
		assertNull(classes.classId());
		classes.readId("not an id");
		assertNull(classes.classId());
		classes.readId(null);
		assertNull(classes.classId());
	}

	@Test
	void everyActiveDescStaysShort() {
		for (ClassDefinition def : ClassRegistry.all()) {
			for (ClassDefinition.ActiveAbility a : def.actives()) {
				assertTrue(a.desc().length() <= 200,
						def.id() + " active \"" + a.name() + "\" must stay short (" + a.desc().length() + " chars)");
			}
			for (ClassDefinition.FlipBuff f : def.flipBuffs()) {
				assertTrue(f.desc().length() <= 200,
						def.id() + " flip \"" + f.name() + "\" must stay short (" + f.desc().length() + " chars)");
			}
		}
	}

	@Test
	void hasAbilityReadsTheRowsAndIsNullSafeOnTheId() {
		ClassDefinition juggernaut = ClassRegistry.byId(ClassRegistry.JUGGERNAUT);

		assertTrue(juggernaut.hasAbility(ClassRegistry.OFFLOAD_ABILITY));
		assertTrue(juggernaut.hasAbility(ClassRegistry.ONSLAUGHT_ABILITY));
		assertFalse(juggernaut.hasAbility(ClassRegistry.ROTATE_ABILITY));
		assertFalse(juggernaut.hasAbility(null));
	}
}
