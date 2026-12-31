package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The declared balance budget: one row per converted damage power, one row per movement
 * flat, plus the tuning round's four knobs. This pins what the spec's sheet
 * (.scratch/balance-pass/spec.md) records as the declared constants and the tuning
 * round's knobs — never a simulation. Since ADR-0042 the Juggernaut's damage is
 * Momentum's, earned point by point: at 30 points it pays x1.15, what the old
 * chassis used to pay always-on. Since ADR-0043 Gladius scales linearly in
 * equal quarter-steps (Miles x1.1125, Hastatus x1.175), so no rank pays the old
 * x1.15: the budget row pins the exact linear steps around it.
 */
class BalanceBudgetTest {
	@Test
	void momentumAtThirtyPaysX115() {
		assertEquals(1.15, Momentum.dealMult(30), 1e-9);
	}

	@Test
	void gladiusScalesLinearlyAroundTheOldReference() {
		// ADR-0043: each rank is exactly a quarter of the x1.05→x1.30 climb
		// (+0.0625 per rank); the old x1.15 reference falls between Miles and
		// Hastatus, and no rank pays it.
		assertEquals(1.1125, RotateAbility.dealMult(RotateAbility.Stance.GLADIUS, LegionaryRank.MILES), 1e-9);
		assertEquals(1.175, RotateAbility.dealMult(RotateAbility.Stance.GLADIUS, LegionaryRank.HASTATUS), 1e-9);
	}

	@Test
	void theJuggernautChassisPaysNoDamage() {
		double chassis = ClassRegistry.byId(ClassRegistry.JUGGERNAUT).chassisDealMult();

		assertEquals(1.0, chassis, 1e-9);
		assertEquals(1.15, Momentum.dealMult(30), 1e-9);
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
	}
}
