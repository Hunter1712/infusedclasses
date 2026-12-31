package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Roulette decisions: one roll's band cuts, the free gate-and-arm fire with its window,
 * and the reject paths that arm nothing. No HP cost exists anywhere in the wheel.
 */
class RouletteAbilityTest {
	private static ClassDefinition gambler() {
		return ClassRegistry.byId(ClassRegistry.GAMBLER);
	}

	@Test
	void bandsCutOnThePublishedTops() {
		assertEquals(RouletteAbility.Outcome.HIGH_ROLLER, RouletteAbility.outcomeFor(0.179F));
		assertEquals(RouletteAbility.Outcome.BODYGUARD, RouletteAbility.outcomeFor(0.18F));
		assertEquals(RouletteAbility.Outcome.BODYGUARD, RouletteAbility.outcomeFor(0.359F));
		assertEquals(RouletteAbility.Outcome.CASH_OUT, RouletteAbility.outcomeFor(0.36F));
		assertEquals(RouletteAbility.Outcome.CASH_OUT, RouletteAbility.outcomeFor(0.539F));
		assertEquals(RouletteAbility.Outcome.IRON_CHIPS, RouletteAbility.outcomeFor(0.54F));
		assertEquals(RouletteAbility.Outcome.IRON_CHIPS, RouletteAbility.outcomeFor(0.719F));
		assertEquals(RouletteAbility.Outcome.DOUBLE_DOWN, RouletteAbility.outcomeFor(0.72F));
		assertEquals(RouletteAbility.Outcome.DOUBLE_DOWN, RouletteAbility.outcomeFor(0.899F));
		assertEquals(RouletteAbility.Outcome.JACKPOT, RouletteAbility.outcomeFor(0.90F));
		assertEquals(RouletteAbility.Outcome.JACKPOT, RouletteAbility.outcomeFor(0.949F));
		assertEquals(RouletteAbility.Outcome.ZERO, RouletteAbility.outcomeFor(0.95F));
		assertEquals(RouletteAbility.Outcome.ZERO, RouletteAbility.outcomeFor(1.0F));
	}

	@Test
	void bandOddsReadOffTheTopsAndFillTheWheel() {
		int total = 0;
		for (RouletteAbility.Outcome outcome : RouletteAbility.Outcome.values()) {
			total += outcome.percent();
		}

		assertEquals(100, total);
		assertEquals(18, RouletteAbility.Outcome.HIGH_ROLLER.percent());
		assertEquals(18, RouletteAbility.Outcome.BODYGUARD.percent());
		assertEquals(18, RouletteAbility.Outcome.CASH_OUT.percent());
		assertEquals(18, RouletteAbility.Outcome.IRON_CHIPS.percent());
		assertEquals(18, RouletteAbility.Outcome.DOUBLE_DOWN.percent());
		assertEquals(5, RouletteAbility.Outcome.JACKPOT.percent());
		assertEquals(5, RouletteAbility.Outcome.ZERO.percent());
	}

	@Test
	void onlyDamageBandsCarryADealMult() {
		assertEquals(RouletteAbility.HIGH_ROLLER_MULT, RouletteAbility.Outcome.HIGH_ROLLER.dealMult(), 1e-9);
		assertEquals(RouletteAbility.HIGH_ROLLER_MULT, RouletteAbility.Outcome.JACKPOT.dealMult(), 1e-9);
		assertEquals(1.0, RouletteAbility.Outcome.BODYGUARD.dealMult(), 1e-9);
		assertEquals(1.0, RouletteAbility.Outcome.IRON_CHIPS.dealMult(), 1e-9);
		assertEquals(1.0, RouletteAbility.Outcome.DOUBLE_DOWN.dealMult(), 1e-9);
		assertEquals(1.0, RouletteAbility.Outcome.ZERO.dealMult(), 1e-9);
	}

	@Test
	void onlyStatBandsStatTheWindow() {
		List<PassiveEffect.Modifier> all = RouletteAbility.allStatModifiers();

		assertEquals(1, RouletteAbility.statAuraFor(RouletteAbility.Outcome.BODYGUARD).size());
		assertEquals(1, RouletteAbility.statAuraFor(RouletteAbility.Outcome.CASH_OUT).size());
		assertEquals(1, RouletteAbility.statAuraFor(RouletteAbility.Outcome.IRON_CHIPS).size());
		assertEquals(2, RouletteAbility.statAuraFor(RouletteAbility.Outcome.JACKPOT).size());
		for (RouletteAbility.Outcome quiet : List.of(RouletteAbility.Outcome.HIGH_ROLLER,
				RouletteAbility.Outcome.DOUBLE_DOWN, RouletteAbility.Outcome.ZERO)) {
			assertTrue(RouletteAbility.statAuraFor(quiet).isEmpty(), quiet + " grants no stat");
		}
		// The apply and remove paths iterate the same set, so an aura can never be written but never taken off.
		assertTrue(all.containsAll(RouletteAbility.statAuraFor(RouletteAbility.Outcome.JACKPOT)));
		assertTrue(all.containsAll(RouletteAbility.statAuraFor(RouletteAbility.Outcome.IRON_CHIPS)));
	}

	@Test
	void doubleDownAloneDoublesTheHotHandGain() {
		assertEquals(RouletteAbility.HOT_HAND_GAIN_MULT,
				RouletteAbility.Outcome.DOUBLE_DOWN.hotHandGainMult(), 1e-9);
		for (RouletteAbility.Outcome outcome : RouletteAbility.Outcome.values()) {
			if (outcome != RouletteAbility.Outcome.DOUBLE_DOWN) {
				assertEquals(1.0, outcome.hotHandGainMult(), 1e-9, outcome + " gains Hot Hand normally");
			}
		}
	}

	@Test
	void freeFireArmsLaneAndStampsTheOutcomeWindow() {
		PlayerRuntime runtime = new PlayerRuntime();

		AbilityOutcome result = RouletteAbility.fire(gambler(), runtime, 0, 0.5F);

		assertTrue(result.fired());
		assertNotNull(result.announcement());
		assertTrue(result.announcement().text().startsWith("Cash Out"));
		assertEquals(Lane.ROULETTE.cooldownMs(), runtime.state(0).laneRemaining(Lane.ROULETTE));
		assertEquals(RouletteAbility.Outcome.CASH_OUT, runtime.state(0).rouletteOutcome());
		assertEquals(10, RouletteAbility.WINDOW_TICKS / 20);
	}

	@Test
	void theOutcomeWindowExpiresTenSecondsAfterTheSpin() {
		PlayerRuntime runtime = new PlayerRuntime();
		RouletteAbility.fire(gambler(), runtime, 0, 0.1F); // High Roller

		assertEquals(RouletteAbility.Outcome.HIGH_ROLLER, runtime.state(9_999).rouletteOutcome());
		assertNull(runtime.state(10_000).rouletteOutcome());
		// The lane is the wheel's own clock: still counting down when the window dies.
		assertEquals(Lane.ROULETTE.cooldownMs() - 10_000, runtime.state(10_000).laneRemaining(Lane.ROULETTE));
	}

	@Test
	void wrongClassSilentAndUntouched() {
		PlayerRuntime runtime = new PlayerRuntime();

		AbilityOutcome result = RouletteAbility.fire(
				ClassRegistry.byId(ClassRegistry.JUGGERNAUT), runtime, 0, 0.1F);

		assertFalse(result.fired());
		assertNull(result.announcement());
		assertEquals(0, runtime.state(0).laneRemaining(Lane.ROULETTE));
		assertNull(runtime.state(0).rouletteOutcome());
	}

	@Test
	void cooldownRejectSpinsNothing() {
		PlayerRuntime runtime = new PlayerRuntime();
		RouletteAbility.fire(gambler(), runtime, 1_000, 0.0F); // High Roller

		AbilityOutcome second = RouletteAbility.fire(gambler(), runtime, 1_001, 0.5F);

		assertFalse(second.fired());
		assertNull(second.announcement());
		// Nothing was re-stamped: the first spin's outcome still stands.
		assertEquals(RouletteAbility.Outcome.HIGH_ROLLER, runtime.state(1_001).rouletteOutcome());
		// And the wheel fires again exactly when its 20s lane runs out.
		assertTrue(RouletteAbility.fire(gambler(), runtime, 21_000, 1.0F).fired());
	}

	@Test
	void spinningSpendsNoHotHand() {
		PlayerRuntime runtime = new PlayerRuntime();
		RouletteAbility.fire(gambler(), runtime, 0, 0.1F);
		RouletteAbility.fire(gambler(), runtime, 0, 0.5F);
		RouletteAbility.fire(null, runtime, 0, 0.5F);

		assertEquals(0.0, runtime.state(0).hotHand(), 1e-9);
	}

	@Test
	void descIsGeneratedFromTheNumbers() {
		assertEquals("10s. Cooldown 20s.", RouletteAbility.desc());
		assertEquals(List.of("High Roller|18% chance, 1.3x damage", "Bodyguard|18% chance, +3 armor",
						"Cash Out|18% chance, +0.03 speed", "Iron Chips|18% chance, +0.5 knockback",
						"Double Down|18% chance, 2x Hot Hand gain", "Jackpot|5% chance, damage+armor+speed",
						"Zero|5% chance, nothing"),
				RouletteAbility.outcomeRows().stream().map(r -> r[0] + "|" + r[1]).toList());
	}
}
