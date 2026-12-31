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
		assertEquals(0.1, momentum.amountFor(Trigger.ON_HIT_DEALT), 1e-9);
		assertEquals(Momentum.MAX_STACKS, momentum.maxStacks(), 1e-9);
		assertEquals(Momentum.GRACE_SECONDS, momentum.graceSeconds());
		assertFalse(momentum.rulesDesc().isBlank());
	}

	@Test
	void juggernautCarriesTheBulwarkAlwaysOnChassis() {
		ClassDefinition juggernaut = ClassRegistry.byId(ClassRegistry.JUGGERNAUT);

		assertEquals(1, juggernaut.alwaysOn().size());
		assertEquals("Bulwark", juggernaut.alwaysOn().get(0).name());
		assertEquals(List.of("infusedclasses:bulwark_plate", "infusedclasses:bulwark_toughness",
						"infusedclasses:bulwark_weight", "infusedclasses:bulwark_swing"),
				juggernaut.alwaysOn().get(0).modifiers().stream()
						.map(PassiveEffect.Modifier::modifierId)
						.map(Object::toString)
						.toList());
		assertEquals(List.of(2.0, 1.0, -0.01, -0.2),
				juggernaut.alwaysOn().get(0).modifiers().stream()
						.map(PassiveEffect.Modifier::amount)
						.toList());
		// Bulwark pays no damage: Momentum's mult is the damage, earned point by point.
		assertEquals(1.0, juggernaut.alwaysOn().get(0).dealMult(), 1e-9);
	}

	@Test
	void juggernautPassiveCopySaysWhatItDoesToday() {
		ConditionalPassive momentum = ClassRegistry.byId(ClassRegistry.JUGGERNAUT).passives().get(0);

		assertEquals("Land a hit: +0.1 per damage dealt. "
				+ "Each point adds a little damage, armor, and knockback resistance. "
				+ "At 60 points: x1.33 damage, +3 armor, +1 knockback resistance. Max 60. "
				+ "After 5s without gaining a point, you lose 1.0 per second.",
				momentum.rulesDesc());
	}

	@Test
	void passiveCopyIsGeneratedFromItsOwnNumbersAndItsTriggersOwnWords() {
		ConditionalPassive swift = new ConditionalPassive("Swift",
				List.of(new ConditionalPassive.Earn(Trigger.ON_HIT_DEALT, 2.0)), 4.0, 3);

		// The words ride the earns and the numbers: amount 2 reads as +2 per damage dealt.
		assertEquals("Land a hit: +2 per damage dealt. Max 4. After 3s without gaining a point, you lose 1.0 per second.", swift.rulesDesc());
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
			// Rotate's description carries the per-rank stance table (ticket 03).
		}
	}

	@Test
	void hasAbilityReadsTheRowsAndIsNullSafeOnTheId() {
		ClassDefinition juggernaut = ClassRegistry.byId(ClassRegistry.JUGGERNAUT);

		assertTrue(juggernaut.hasAbility(ClassRegistry.CHARGE_ABILITY));
		assertFalse(juggernaut.hasAbility(ClassRegistry.ROTATE_ABILITY));
		assertFalse(juggernaut.hasAbility(null));
	}
}
