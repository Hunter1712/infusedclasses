package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Legionary decisions: stance toggle and the mult matrix.
 * Adapters own the attributes and sounds; this pins what they are told.
 */
class LegionaryTest {
	private static ClassDefinition legionary() {
		return ClassRegistry.byId(ClassRegistry.LEGIONARY);
	}

	@Test
	void registryCarriesLegionaryWithRotateOnly() {
		ClassDefinition def = legionary();

		assertEquals("Legionary", def.displayName());
		assertEquals(0xFFB87333, def.accentColor());
		assertEquals(List.of(ClassRegistry.ROTATE_ABILITY),
				def.actives().stream().map(ClassDefinition.ActiveAbility::id).toList());
		assertEquals(List.of("Rotate"),
				def.actives().stream().map(ClassDefinition.ActiveAbility::name).toList());
	}

	@Test
	void copyReflectsLiveNumbers() {
		List<String> lines = ClassPresentation.cardLinesFor(legionary()).stream()
				.map(ClassPresentation.CardLine::text).toList();
		String copy = String.join("\n", lines);

		assertTrue(copy.contains("Press your skill key. Ready again after " + (Lane.ROTATE.cooldownMs() / 1000) + "s"));
		assertFalse(copy.contains("switch to Gladius"));
		assertFalse(copy.contains("switch to Scutum"));
		assertFalse(copy.contains("next hit"));
		// The rank table rides the same numbers the behaviour reads.
		assertTrue(copy.contains("Tiro: Gladius x1.05"));
		assertTrue(copy.contains("Miles 50, Hastatus 100, Princeps 150, Centurion 200 points"));
		assertTrue(copy.contains("downsides stay"));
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
		// Stance-only mults (RotateAbility) at the top rank: no flip factor rides
		// the landing, and the downsides are still the fixed ones (ADR-0043).
		assertEquals(1.30, RotateAbility.takeMult(RotateAbility.Stance.GLADIUS, LegionaryRank.CENTURION));
		assertEquals(0.90, RotateAbility.takeMult(RotateAbility.Stance.SCUTUM, LegionaryRank.CENTURION));
		assertEquals(0.85, RotateAbility.dealMult(RotateAbility.Stance.SCUTUM, LegionaryRank.CENTURION));
		assertEquals(1.22, RotateAbility.dealMult(RotateAbility.Stance.GLADIUS, LegionaryRank.CENTURION));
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
	void resetClearsWindowsLanesAndStance() {
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.rotate(0, RotateAbility.Stance.GLADIUS);
		RotateAbility.fire(legionary(), runtime, 10_000);
		runtime.resetAll();

		assertEquals(0, runtime.state(0).laneRemaining(Lane.ROTATE));
		assertEquals(RotateAbility.Stance.SCUTUM, runtime.state(0).stance());
	}

	@Test
	void stanceAurasAreSingleSourced() {
		var gladius = RotateAbility.auraFor(RotateAbility.Stance.GLADIUS, LegionaryRank.HASTATUS);
		var scutum = RotateAbility.auraFor(RotateAbility.Stance.SCUTUM, LegionaryRank.HASTATUS);

		// What the applier writes is what it removes: the two stance auras.
		assertEquals(
				java.util.List.of(RotateAbility.GLADIUS_ALACRITY_ID),
				gladius.stream().map(PassiveEffect.Modifier::modifierId).toList());
		assertEquals(
				java.util.List.of(RotateAbility.SCUTUM_PLATE_ID, RotateAbility.SCUTUM_TOUGHNESS_ID,
						RotateAbility.SCUTUM_WEIGHT_ID),
				scutum.stream().map(PassiveEffect.Modifier::modifierId).toList());
		assertEquals(0.275, gladius.get(0).amount());
		assertEquals(2.0, scutum.get(0).amount());
		assertEquals(-0.015, scutum.get(2).amount());
	}
}
