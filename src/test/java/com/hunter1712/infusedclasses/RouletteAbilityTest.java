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
		assertEquals(RouletteAbility.Outcome.HIGH_ROLLER, RouletteAbility.outcomeFor(0.189F));
		assertEquals(RouletteAbility.Outcome.BODYGUARD, RouletteAbility.outcomeFor(0.19F));
		assertEquals(RouletteAbility.Outcome.BODYGUARD, RouletteAbility.outcomeFor(0.379F));
		assertEquals(RouletteAbility.Outcome.CASH_OUT, RouletteAbility.outcomeFor(0.38F));
		assertEquals(RouletteAbility.Outcome.CASH_OUT, RouletteAbility.outcomeFor(0.569F));
		assertEquals(RouletteAbility.Outcome.IRON_CHIPS, RouletteAbility.outcomeFor(0.57F));
		assertEquals(RouletteAbility.Outcome.IRON_CHIPS, RouletteAbility.outcomeFor(0.759F));
		assertEquals(RouletteAbility.Outcome.DOUBLE_DOWN, RouletteAbility.outcomeFor(0.76F));
		assertEquals(RouletteAbility.Outcome.DOUBLE_DOWN, RouletteAbility.outcomeFor(0.949F));
		assertEquals(RouletteAbility.Outcome.JACKPOT, RouletteAbility.outcomeFor(0.95F));
		assertEquals(RouletteAbility.Outcome.JACKPOT, RouletteAbility.outcomeFor(0.959F));
		assertEquals(RouletteAbility.Outcome.ZERO, RouletteAbility.outcomeFor(0.96F));
		assertEquals(RouletteAbility.Outcome.ZERO, RouletteAbility.outcomeFor(1.0F));
	}

	@Test
	void bandOddsReadOffTheTopsAndFillTheWheel() {
		int total = 0;
		for (RouletteAbility.Outcome outcome : RouletteAbility.Outcome.values()) {
			total += outcome.percent();
		}

		assertEquals(100, total);
		assertEquals(19, RouletteAbility.Outcome.HIGH_ROLLER.percent());
		assertEquals(19, RouletteAbility.Outcome.BODYGUARD.percent());
		assertEquals(19, RouletteAbility.Outcome.CASH_OUT.percent());
		assertEquals(19, RouletteAbility.Outcome.IRON_CHIPS.percent());
		assertEquals(19, RouletteAbility.Outcome.DOUBLE_DOWN.percent());
		assertEquals(1, RouletteAbility.Outcome.JACKPOT.percent());
		assertEquals(4, RouletteAbility.Outcome.ZERO.percent());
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
		assertEquals(3, RouletteAbility.statAuraFor(RouletteAbility.Outcome.JACKPOT).size());
		// Jackpot carries every stat band's row: exactly the wheel's whole modifier set.
		assertEquals(all, RouletteAbility.statAuraFor(RouletteAbility.Outcome.JACKPOT));
		for (RouletteAbility.Outcome quiet : List.of(RouletteAbility.Outcome.HIGH_ROLLER,
				RouletteAbility.Outcome.ZERO)) {
			assertTrue(RouletteAbility.statAuraFor(quiet).isEmpty(), quiet + " grants no stat");
		}
		// The apply and remove paths iterate the same set, so an aura can never be written but never taken off.
		assertTrue(all.containsAll(RouletteAbility.statAuraFor(RouletteAbility.Outcome.JACKPOT)));
		assertTrue(all.containsAll(RouletteAbility.statAuraFor(RouletteAbility.Outcome.IRON_CHIPS)));
	}

	@Test
	void doubleDownAndJackpotDoubleTheHotHandGain() {
		assertEquals(RouletteAbility.HOT_HAND_GAIN_MULT,
				RouletteAbility.Outcome.DOUBLE_DOWN.hotHandGainMult(), 1e-9);
		assertEquals(RouletteAbility.HOT_HAND_GAIN_MULT,
				RouletteAbility.Outcome.JACKPOT.hotHandGainMult(), 1e-9);
		for (RouletteAbility.Outcome outcome : RouletteAbility.Outcome.values()) {
			if (outcome != RouletteAbility.Outcome.DOUBLE_DOWN && outcome != RouletteAbility.Outcome.JACKPOT) {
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
		assertEquals("random effect for 10s; cooldown 20s", RouletteAbility.desc());
		assertEquals(List.of("High Roller|19%: x1.3 damage", "Bodyguard|19%: +3 armor",
						"Cash Out|19%: +30% speed", "Iron Chips|19%: +50% knockback resistance",
						"Double Down|19%: x2 Hot Hand gain",
						"Jackpot|1%: x1.3 damage, +3 armor, +30% speed, +50% knockback resistance, x2 Hot Hand gain",
						"Zero|4%: nothing"),
				RouletteAbility.outcomeRows().stream().map(r -> r[0] + "|" + r[1]).toList());
	}
}
