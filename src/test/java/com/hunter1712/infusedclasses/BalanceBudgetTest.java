package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The declared balance budget: one row per converted damage power, one row per movement
 * flat, plus the tuning round's four knobs. This pins what the spec's sheet
 * (.scratch/balance-pass/spec.md) records as the declared constants and the tuning
 * round's knobs — never a simulation. Since ADR-0042 the Juggernaut's damage is
 * Momentum's, earned point by point: at 30 points it pays x1.165 (+0.55% per
 * point, tuned 2026-12-31). Legionary stances are fixed numbers (no ranks);
 * the budget row pins them.
 */
class BalanceBudgetTest {
	@Test
	void momentumAtThirtyPaysX1165() {
		assertEquals(1.165, Momentum.dealMult(30), 1e-9);
	}

	@Test
	void legionaryStancesAreFixed() {
		assertEquals(1.15, RotateAbility.dealMult(RotateAbility.Stance.GLADIUS), 1e-9);
		assertEquals(0.95, RotateAbility.takeMult(RotateAbility.Stance.SCUTUM), 1e-9);
		assertEquals(0.90, RotateAbility.dealMult(RotateAbility.Stance.SCUTUM), 1e-9);
	}

	@Test
	void theJuggernautChassisPaysNoDamage() {
		double chassis = ClassRegistry.byId(ClassRegistry.JUGGERNAUT).chassisDealMult();

		assertEquals(1.0, chassis, 1e-9);
		assertEquals(1.165, Momentum.dealMult(30), 1e-9);
	}

	@Test
	void movementRowsSitOnTheFlatGrid() {
		assertEquals(-0.01, Bulwark.MOVE_PENALTY, 1e-9);
		assertEquals(-0.015, RotateAbility.SCUTUM_WEIGHT, 1e-9);
		assertEquals(0.02, ChargeAbility.SPEED_BONUS, 1e-9);
		assertEquals(0.03, RouletteAbility.CASH_OUT_SPEED, 1e-9);
	}

	@Test
	void theTuningRoundHoldsItsDeclaredRows() {
		// The sheet's candidate set: Juggernaut -0.2 swing, Gladius take x1.30, Gambler
		// 15% crit base. The model must stay in step with these declared rows.
		assertEquals(-0.2, Bulwark.SWING_PENALTY, 1e-9);
		assertEquals(1.30, RotateAbility.GLADIUS_TAKEN_MULT, 1e-9);
		assertEquals(0.15, CritRule.crookedDice().critChance(), 1e-9);
		// The v4 tune (model.py, ranks gone): crit mult x1.3 centers the Gambler
		// inside the reinstated +/-10% band; Scutum dealt x0.90 is pinned above.
		assertEquals(1.3, CritRule.crookedDice().critMult(), 1e-9);
	}
}
