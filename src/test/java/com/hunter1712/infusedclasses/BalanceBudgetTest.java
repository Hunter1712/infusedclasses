package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The declared balance budget: one row per converted damage power, one row per movement
 * flat, plus the tuning round's four knobs. This pins what the spec's sheet
 * (.scratch/balance-pass/spec.md) records as the declared constants — the iron-sword
 * reference match (x1.15 at 6 damage), the 0.005 movement grid and the tuned knobs —
 * never a simulation. Since ADR-0042 the Juggernaut's damage is Momentum's, earned
 * point by point: at 30 points it matches the iron-sword reference the old chassis
 * used to pay always-on.
 */
class BalanceBudgetTest {
	/** The reference kit: an iron sword's 6 damage. */
	private static final double IRON_SWORD_DAMAGE = 6.0;

	@Test
	void momentumAtThirtyMatchesTheIronSwordReference() {
		List<Double> converted = List.of(
				Momentum.dealMult(30),
				RotateAbility.dealMult(RotateAbility.Stance.GLADIUS, LegionaryRank.HASTATUS));

		for (double mult : converted) {
			assertEquals(1.0 + 1.0 / IRON_SWORD_DAMAGE, mult, 0.02,
					"a converted row must stay near the iron-sword match");
		}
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
		assertEquals(0.02, RouletteAbility.HASTE_SPEED, 1e-9);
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
