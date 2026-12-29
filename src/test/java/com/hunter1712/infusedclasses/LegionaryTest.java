package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Legionary decisions: stance toggle, the oath ultimate, and the mult matrix.
 * Adapters own the attributes and sounds; this pins what they are told.
 */
class LegionaryTest {
	private static ClassDefinition legionary() {
		return ClassRegistry.byId(ClassRegistry.LEGIONARY);
	}

	@Test
	void registryCarriesLegionaryWithTwoActives() {
		ClassDefinition def = legionary();

		assertEquals("Legionary", def.displayName());
		assertEquals(0xFFB87333, def.accentColor());
		assertEquals(List.of(ClassRegistry.ROTATE_ABILITY, ClassRegistry.AEQUILIBRIUM_ABILITY),
				def.actives().stream().map(ClassDefinition.ActiveAbility::id).toList());
		assertEquals(List.of("Rotate", "Aequilibrium"),
				def.actives().stream().map(ClassDefinition.ActiveAbility::name).toList());
	}

	@Test
	void copyReflectsLiveNumbers() {
		List<String> lines = ClassPresentation.cardLinesFor(legionary()).stream()
				.map(ClassPresentation.CardLine::text).toList();
		String copy = String.join("\n", lines);

		assertTrue(copy.contains("Use your Signature key. Ready again after " + (Lane.ROTATE.cooldownMs() / 1000) + "s"));
		assertFalse(copy.contains("switch to Gladius"));
		assertFalse(copy.contains("switch to Scutum"));
		assertFalse(copy.contains("next hit"));
		// The rank table rides the same numbers the behaviour reads.
		assertTrue(copy.contains("Tiro: Gladius x1.05 damage"));
		assertTrue(copy.contains("Optio (60 points)"));
		assertTrue(copy.contains("Centurion (200)"));
		assertTrue(copy.contains("x" + ConditionalPassive.amount(AequilibriumAbility.DEAL_MULT)
				+ " damage"));
		assertTrue(copy.contains("+" + ConditionalPassive.amount(AequilibriumAbility.PLATE_BONUS) + " armor"));
		assertTrue(copy.contains("Use your Ultimate key. Ready again after " + (Lane.OATH.cooldownMs() / 1000) + "s"));
		assertTrue(copy.contains("In any stance"));
		assertFalse(copy.contains("knockback"));
		assertFalse(copy.contains("Announces"));
		assertFalse(copy.contains("Whoosh"));
		assertFalse(copy.contains("Smash"));
	}

	@Test
	void rotateFiresInAnyStanceAndFlips() {
		PlayerRuntime runtime = new PlayerRuntime();
		assertEquals(RotateAbility.Stance.SCUTUM, runtime.state(0).stance());

		AbilityOutcome first = RotateAbility.fire(legionary(), runtime, 0);

		assertTrue(first.fired());
		assertEquals(RotateAbility.Stance.GLADIUS, runtime.state(0).stance());
		assertEquals("Gladius!", first.announcement().text());
		assertEquals(Lane.ROTATE.cooldownMs(), runtime.state(0).laneRemaining(Lane.ROTATE));
		// A pure toggle: flipping arms nothing on the lane window.
		assertEquals(0, runtime.state(0).lane(Lane.ROTATE).windowRemainingMs());
		// The rotate lane is its own: oath stays ready.
		assertEquals(0, runtime.state(0).laneRemaining(Lane.OATH));
	}

	@Test
	void rotateRejectsArmNothing() {
		PlayerRuntime runtime = new PlayerRuntime();
		RotateAbility.fire(legionary(), runtime, 0);
		AbilityOutcome second = RotateAbility.fire(legionary(), runtime, 1_000);

		assertFalse(second.fired());
		assertNull(second.announcement());
		assertEquals(RotateAbility.Stance.GLADIUS, runtime.state(1_000).stance());
		// The reject armed nothing and flipped nothing: stance and window untouched.
		assertEquals(0, runtime.state(1_000).lane(Lane.ROTATE).windowRemainingMs());

		PlayerRuntime wrong = new PlayerRuntime();
		AbilityOutcome rejected = RotateAbility.fire(null, wrong, 0);

		assertFalse(rejected.fired());
		assertNull(rejected.announcement());
		assertEquals(0, wrong.state(0).laneRemaining(Lane.ROTATE));
		assertEquals(RotateAbility.Stance.SCUTUM, wrong.state(0).stance());
	}

	@Test
	void stanceMatrix() {
		// Stance-only mults (RotateAbility): no flip factor rides the landing.
		assertEquals(1.2, RotateAbility.takeMult(RotateAbility.Stance.GLADIUS));
		assertEquals(1.0, RotateAbility.takeMult(RotateAbility.Stance.SCUTUM));
		assertEquals(0.9, RotateAbility.dealMult(RotateAbility.Stance.SCUTUM));
		assertEquals(RotateAbility.GLADIUS_DEAL_MULT, RotateAbility.dealMult(RotateAbility.Stance.GLADIUS));
	}

	@Test
	void flippingArmsNothingOnEitherLanding() {
		PlayerRuntime runtime = new PlayerRuntime();
		RotateAbility.fire(legionary(), runtime, 0);

		assertEquals(RotateAbility.Stance.GLADIUS, runtime.state(0).stance());
		assertEquals(0, runtime.state(0).lane(Lane.ROTATE).windowRemainingMs());
		assertFalse(runtime.state(0).lane(Lane.ROTATE).windowPending());

		RotateAbility.fire(legionary(), runtime, Lane.ROTATE.cooldownMs());
		assertEquals(RotateAbility.Stance.SCUTUM, runtime.state(Lane.ROTATE.cooldownMs()).stance());
		assertEquals(0, runtime.state(Lane.ROTATE.cooldownMs()).lane(Lane.ROTATE).windowRemainingMs());
	}

	@Test
	void aequilibriumFiresInEitherStanceAndLocksOath() {
		PlayerRuntime scutum = new PlayerRuntime();
		AbilityOutcome first = AequilibriumAbility.fire(legionary(), scutum, 0);

		assertTrue(first.fired());
		assertEquals("Aequilibrium!", first.announcement().text());
		assertEquals(Lane.OATH.cooldownMs(), scutum.state(0).laneRemaining(Lane.OATH));
		assertTrue(scutum.state(0).lane(Lane.OATH).windowRemainingMs() > 0);

		PlayerRuntime gladius = new PlayerRuntime();
		gladius.rotate(0, RotateAbility.Stance.GLADIUS);
		assertTrue(AequilibriumAbility.fire(legionary(), gladius, 0).fired());

		AbilityOutcome rejected = AequilibriumAbility.fire(legionary(), scutum, 1_000);
		assertFalse(rejected.fired());
		assertNull(rejected.announcement());
		assertEquals(Lane.OATH.cooldownMs() - 1_000, scutum.state(1_000).laneRemaining(Lane.OATH));
	}

	@Test
	void aequilibriumWindowLivesSixSeconds() {
		PlayerRuntime runtime = new PlayerRuntime();
		AequilibriumAbility.fire(legionary(), runtime, 0);

		assertTrue(runtime.state(0).lane(Lane.OATH).windowRemainingMs() > 0);
		assertTrue(runtime.state(5_999).lane(Lane.OATH).windowRemainingMs() > 0);
		assertFalse(runtime.state(6_000).lane(Lane.OATH).windowRemainingMs() > 0);
	}

	@Test
	void wrongClassArmsNothing() {
		PlayerRuntime runtime = new PlayerRuntime();

		assertFalse(AequilibriumAbility.fire(ClassRegistry.byId(ClassRegistry.JUGGERNAUT), runtime, 0).fired());
		assertFalse(AequilibriumAbility.fire(null, runtime, 0).fired());
		assertEquals(0, runtime.state(0).laneRemaining(Lane.OATH));
		assertFalse(runtime.state(0).lane(Lane.OATH).windowRemainingMs() > 0);
	}

	@Test
	void resetClearsWindowsLanesAndStance() {
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.rotate(0, RotateAbility.Stance.GLADIUS);
		AequilibriumAbility.fire(legionary(), runtime, 0);
		RotateAbility.fire(legionary(), runtime, 10_000);
		runtime.resetAll();

		assertEquals(0, runtime.state(0).laneRemaining(Lane.OATH));
		assertEquals(0, runtime.state(0).laneRemaining(Lane.ROTATE));
		assertFalse(runtime.state(0).lane(Lane.OATH).windowRemainingMs() > 0);
		assertEquals(RotateAbility.Stance.SCUTUM, runtime.state(0).stance());
	}

	@Test
	void stanceAurasAreSingleSourced() {
		var gladius = RotateAbility.auraFor(RotateAbility.Stance.GLADIUS);
		var scutum = RotateAbility.auraFor(RotateAbility.Stance.SCUTUM);
		var window = AequilibriumAbility.windowFamily().all();

		// What the applier writes is what it removes: two auras plus the window plate.
		assertEquals(
				java.util.List.of(RotateAbility.GLADIUS_ALACRITY_ID),
				gladius.stream().map(PassiveEffect.Modifier::modifierId).toList());
		assertEquals(
				java.util.List.of(RotateAbility.SCUTUM_PLATE_ID, RotateAbility.SCUTUM_TOUGHNESS_ID,
						RotateAbility.SCUTUM_WEIGHT_ID),
				scutum.stream().map(PassiveEffect.Modifier::modifierId).toList());
		assertEquals(
				java.util.List.of(AequilibriumAbility.PLATE_ID),
				window.stream().map(PassiveEffect.Modifier::modifierId).toList());
		assertEquals(0.3, gladius.get(0).amount());
		assertEquals(3.0, scutum.get(0).amount());
		assertEquals(-0.005, scutum.get(2).amount());
		assertEquals(AequilibriumAbility.PLATE_BONUS, window.get(0).amount());
	}
}
