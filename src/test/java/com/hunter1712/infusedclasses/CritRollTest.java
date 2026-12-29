package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Crit roll decisions: one landed hit's verdict, with boundary rolls and no random
 * source. The universal baseline and the Gambler's Crooked Dice are both pinned,
 * including the Hot Hand bands, the 60% lock and the All In lift.
 */
class CritRollTest {
	private static final CritRule UNIVERSAL = CritRule.universal();
	private static final CritRule DICE = CritRule.crookedDice();

	private static CritRoll.Result roll(CritRule rule, double hotHand, float roll) {
		return CritRoll.roll(rule, hotHand, roll, false);
	}

	@Test
	void universalBaselineCritsBelowTenPercent() {
		assertEquals(CritRoll.Verdict.CRIT, roll(UNIVERSAL, 0, 0.099F).verdict());
		assertEquals(CritRoll.Verdict.NORMAL, roll(UNIVERSAL, 0, 0.10F).verdict());
		assertEquals(CritRule.universal().critMult(), roll(UNIVERSAL, 0, 0.0F).mult(), 1e-9);
		assertEquals(1.25, roll(UNIVERSAL, 0, 0.0F).mult(), 1e-9);
	}

	@Test
	void universalBaselineHasNoBetrayalAndNoHotHandMovement() {
		CritRoll.Result crit = roll(UNIVERSAL, 3, 0.0F);
		CritRoll.Result normal = roll(UNIVERSAL, 3, 0.5F);

		assertEquals(CritRoll.Verdict.CRIT, crit.verdict());
		assertEquals(CritRoll.Movement.NONE, crit.movement());
		assertEquals(CritRoll.Verdict.NORMAL, normal.verdict());
		assertEquals(CritRoll.Movement.NONE, normal.movement());
		assertFalse(CritRule.universal().hasDice());
	}

	@Test
	void weakHitsRollAtTheRulesUnchangedChances() {
		// Part gain (ADR-0037): a half-charge hit still rolls betrayal, crit and normal
		// at the same bands; damage is already low at low charge.
		CritRoll.Result betrayal = CritRoll.roll(DICE, 4, 0.0F, false);
		assertEquals(CritRoll.Verdict.BETRAYAL, betrayal.verdict());
		assertEquals(0.5, betrayal.mult(), 1e-9);
		assertEquals(CritRoll.Movement.BUMP, betrayal.movement());

		CritRoll.Result crit = CritRoll.roll(UNIVERSAL, 0, 0.05F, false);
		assertEquals(CritRoll.Verdict.CRIT, crit.verdict());
		assertEquals(1.25, crit.mult(), 1e-9);
	}

	@Test
	void diceBandsAtZeroHotHand() {
		CritRoll.Result betrayal = roll(DICE, 0, 0.049F);
		CritRoll.Result crit = roll(DICE, 0, 0.05F);
		CritRoll.Result critHigh = roll(DICE, 0, 0.199F);
		CritRoll.Result normal = roll(DICE, 0, 0.21F);

		assertEquals(CritRoll.Verdict.BETRAYAL, betrayal.verdict());
		assertEquals(0.5, betrayal.mult(), 1e-9);
		assertEquals(CritRoll.Verdict.CRIT, crit.verdict());
		assertEquals(1.5, crit.mult(), 1e-9);
		assertEquals(CritRoll.Verdict.CRIT, critHigh.verdict());
		assertEquals(CritRoll.Verdict.NORMAL, normal.verdict());
	}

	@Test
	void hotHandBumpsOnNonCritsAndResetsOnCrits() {
		assertEquals(CritRoll.Movement.BUMP, roll(DICE, 0, 0.5F).movement());
		assertEquals(CritRoll.Movement.BUMP, roll(DICE, 0, 0.049F).movement());
		assertEquals(CritRoll.Movement.RESET, roll(DICE, 0, 0.05F).movement());
	}

	@Test
	void hotHandLoadsTheCritBandAndLocksAtTheCap() {
		// 3 points at +10pp each: the crit band tops out at 0.05 + 0.45 = 0.50.
		assertEquals(CritRoll.Verdict.CRIT, roll(DICE, 3.0, 0.49F).verdict());
		assertEquals(CritRoll.Verdict.NORMAL, roll(DICE, 3.0, 0.51F).verdict());

		// A part point loads part of the band: 0.65 points top the crit band at 0.265.
		assertEquals(CritRoll.Verdict.CRIT, roll(DICE, 0.65, 0.26F).verdict());
		assertEquals(CritRoll.Verdict.NORMAL, roll(DICE, 0.65, 0.27F).verdict());

		// 4.5 points lock the band at the 60% cap; the normal band above it stays.
		assertEquals(CritRoll.Verdict.NORMAL, roll(DICE, 4.0, 0.66F).verdict());
		assertEquals(CritRoll.Verdict.CRIT, roll(DICE, 5.0, 0.64F).verdict());
		assertEquals(CritRoll.Verdict.NORMAL, roll(DICE, 5.0, 0.66F).verdict());
		assertEquals(CritRoll.Verdict.CRIT, roll(DICE, DICE.hotHandCap(), 0.64F).verdict());
		assertEquals(CritRoll.Verdict.NORMAL, roll(DICE, DICE.hotHandCap(), 0.66F).verdict());
		assertEquals(4.5, DICE.hotHandCap(), 1e-9);
		// Betrayal keeps its fixed 5% forever: the lock never swallows it.
		assertEquals(CritRoll.Verdict.BETRAYAL, roll(DICE, 9.0, 0.049F).verdict());
	}

	@Test
	void allInLiftsTheCritMultAndBendsNothingElse() {
		CritRoll.Result crit = CritRoll.roll(DICE, 0, 0.10F, true);
		CritRoll.Result betrayal = CritRoll.roll(DICE, 0, 0.01F, true);
		CritRoll.Result normal = CritRoll.roll(DICE, 0, 0.5F, true);

		assertEquals(CritRoll.Verdict.CRIT, crit.verdict());
		assertEquals(AllInAbility.CRIT_MULT, crit.mult(), 1e-9);
		assertEquals(CritRoll.Movement.RESET, crit.movement());
		assertEquals(CritRoll.Verdict.BETRAYAL, betrayal.verdict());
		assertEquals(0.5, betrayal.mult(), 1e-9);
		assertEquals(CritRoll.Movement.BUMP, betrayal.movement());
		assertEquals(CritRoll.Verdict.NORMAL, normal.verdict());
		assertEquals(1.0, normal.mult(), 1e-9);
		assertEquals(CritRoll.Movement.BUMP, normal.movement());
	}

	@Test
	void generatedDiceCopyMatchesTheRuleNumbers() {
		assertEquals("On a hit: 15% chance of a critical hit for x1.5 damage. "
				+ "5% chance of a weak hit for x0.5 damage.", DICE.crookedDiceDesc());
		assertEquals("A non-critical hit adds 1 Hot Hand per 10 damage dealt "
				+ "(+10% crit per point, up to 60%). "
				+ "Weak hits count too. A crit resets it. "
				+ "After 5s without a hit, you lose 1.0 per second.",
				DICE.hotHandDesc());
		assertTrue(DICE.hasDice());
		assertTrue(DICE.hotHandDesc().length() <= 200, "the Hot Hand line stays short");
		assertEquals(0.60, DICE.critChance() + DICE.hotHandStep() * DICE.hotHandCap(), 1e-9,
				"the cap is where the band locks");
		assertEquals(0.60, CritRoll.CRIT_CAP, 1e-9);
	}
}
