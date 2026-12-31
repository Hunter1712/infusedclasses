package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Melee plan decisions: what one melee hit earns and settles, without players.
 * The entry maps, adapters apply; this owns every ability-id check the hook needs.
 */
class MeleePlanTest {
	private static ClassDefinition juggernaut() {
		return ClassRegistry.byId(ClassRegistry.JUGGERNAUT);
	}

	private static ClassDefinition legionary() {
		return ClassRegistry.byId(ClassRegistry.LEGIONARY);
	}

	private static ClassDefinition gambler() {
		return ClassRegistry.byId(ClassRegistry.GAMBLER);
	}

	private static ConditionalPassive momentum() {
		return juggernaut().passiveForTrigger(Trigger.ON_HIT_DEALT);
	}

	/** A Juggernaut with the given stacks already fed, at the given clock. */
	private static PlayerRuntime loaded(int stacks) {
		PlayerRuntime runtime = new PlayerRuntime();
		for (int i = 0; i < stacks; i++) {
			runtime.feedStacks(momentum(), 1.0, 0);
		}
		return runtime;
	}

	/** A Legionary at the given rank total, flipped to the stance at the given clock. */
	private static PlayerRuntime inStanceAt(RotateAbility.Stance stance, int rankPoints) {
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.seedRankPoints(rankPoints);
		runtime.rotate(0, stance);
		return runtime;
	}

	/** The plan's deal mult on a landed hit with a normal roll: the read production actually uses. */
	private static double dealOf(ClassDefinition def, PlayerRuntime runtime, long now) {
		return MeleePlan.planHit(def, runtime, null, null, 1.0, false, now, 0.5F).deal();
	}

	@Test
	void dealMultIsChassisTimesStanceForEveryoneElseOne() {
		// Hastatus is the middle rank: the fresh runtime enters at Tiro, so seed it.
		PlayerRuntime scutum = inStanceAt(RotateAbility.Stance.SCUTUM, LegionaryRank.HASTATUS.opensAt());
		PlayerRuntime gladius = inStanceAt(RotateAbility.Stance.GLADIUS, LegionaryRank.HASTATUS.opensAt());

		assertEquals(0.85, dealOf(legionary(), scutum, 0));
		assertEquals(1.135, dealOf(legionary(), gladius, 10_000));
		assertEquals(1.0, dealOf(juggernaut(), scutum, 0));
		assertEquals(1.0, dealOf(null, scutum, 0));
	}

	@Test
	void momentumDealsMoreAsTheBarFills() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.HitPlan empty = MeleePlan.planHit(juggernaut(), runtime, null, null, 1.0, false, 0, 0.5F);

		assertEquals(1.0, empty.deal(), 1e-9);
		assertEquals(1.0, empty.combined(), 1e-9);

		runtime.feedStacks(momentum(), 30.0, 0);
		MeleePlan.HitPlan half = MeleePlan.planHit(juggernaut(), runtime, null, null, 1.0, false, 0, 0.5F);

		// 30 points buy x1.165 damage at the tuned +0.55% per point.
		assertEquals(1.165, half.deal(), 1e-9);
		assertEquals(1.165, half.combined(), 1e-9);
	}

	@Test
	void onlyMomentumItselfBuysTheDamageMult() {
		// A different bar on the same trigger is not Momentum: its stacks pay no damage.
		ConditionalPassive swift = new ConditionalPassive("Swift",
				List.of(new ConditionalPassive.Earn(Trigger.ON_HIT_DEALT, 1.0)), 60.0, 5);
		ClassDefinition def = new ClassDefinition("infusedclasses:test", "Test",
				List.of(swift), List.of(), 0, "", List.of(), CritRule.universal());
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.feedStacks(swift, 30.0, 0);

		assertEquals(1.0, dealOf(def, runtime, 0), 1e-9);
	}

	@Test
	void stanceDealIsPureNoFlipFactorOnEitherLanding() {
		PlayerRuntime gladius = inStanceAt(RotateAbility.Stance.GLADIUS, LegionaryRank.HASTATUS.opensAt());

		// Right after the flip the deal is the stance alone: nothing is armed.
		assertEquals(1.135, dealOf(legionary(), gladius, 0), 1e-9);
		assertEquals(1.135, dealOf(legionary(), gladius, 1_000), 1e-9);

		PlayerRuntime scutum = inStanceAt(RotateAbility.Stance.SCUTUM, LegionaryRank.HASTATUS.opensAt());
		assertEquals(RotateAbility.SCUTUM_DEAL_MULT, dealOf(legionary(), scutum, 0), 1e-9);
	}

	@Test
	void scutumTakeIsPureStanceNoCatch() {
		PlayerRuntime scutum = inStanceAt(RotateAbility.Stance.SCUTUM, LegionaryRank.HASTATUS.opensAt());

		// Right after flipping to Scutum the take is the stance alone: no catch opens.
		assertEquals(0.975, MeleePlan.takeFor(legionary(), () -> scutum, 0), 1e-9);
		assertEquals(0.975, MeleePlan.takeFor(legionary(), () -> scutum, 1_000), 1e-9);
	}

	@Test
	void everyStancePartScalesWithRank() {
		// ADR-0043's matrix, literal: the good parts scale in exact linear steps
		// from Tiro to Centurion; the downsides (Gladius taken, Scutum deal and
		// weight) never move at any rank.
		double[] gladiusDeal = {1.05, 1.0925, 1.135, 1.1775, 1.22};
		double[] gladiusSpeed = {0.1, 0.1875, 0.275, 0.3625, 0.45};
		double[] scutumArmor = {1.0, 1.5, 2.0, 2.5, 3.0};
		double[] scutumToughness = {0.0, 0.5, 1.0, 1.5, 2.0};
		double[] scutumTaken = {1.05, 1.0125, 0.975, 0.9375, 0.90};
		for (LegionaryRank rank : LegionaryRank.values()) {
			int i = rank.ordinal();
			assertEquals(gladiusDeal[i],
					RotateAbility.dealMult(RotateAbility.Stance.GLADIUS, rank), 1e-9);
			assertEquals(gladiusSpeed[i],
					RotateAbility.auraFor(RotateAbility.Stance.GLADIUS, rank).get(0).amount(), 1e-9);
			assertEquals(1.30, RotateAbility.takeMult(RotateAbility.Stance.GLADIUS, rank), 1e-9);
			assertEquals(0.85, RotateAbility.dealMult(RotateAbility.Stance.SCUTUM, rank), 1e-9);
			assertEquals(scutumTaken[i],
					RotateAbility.takeMult(RotateAbility.Stance.SCUTUM, rank), 1e-9);

			var scutum = RotateAbility.auraFor(RotateAbility.Stance.SCUTUM, rank);
			assertEquals(scutumArmor[i], scutum.get(0).amount(), 1e-9);
			assertEquals(scutumToughness[i], scutum.get(1).amount(), 1e-9);
			assertEquals(-0.015, scutum.get(2).amount(), 1e-9);
		}
	}

	@Test
	void rankGatesScaleThePlanAtTheBoundaries() {
		// Just below Miles the plan reads Tiro; at the gate it reads Miles.
		PlayerRuntime tiro = inStanceAt(RotateAbility.Stance.GLADIUS, LegionaryRank.MILES.opensAt() - 1);
		assertEquals(1.05, dealOf(legionary(), tiro, 0), 1e-9);
		assertEquals(1.30, MeleePlan.takeFor(legionary(), () -> tiro, 0), 1e-9);

		PlayerRuntime miles = inStanceAt(RotateAbility.Stance.GLADIUS, LegionaryRank.MILES.opensAt());
		assertEquals(1.0925, dealOf(legionary(), miles, 0), 1e-9);

		// Just below Centurion the plan reads Princeps; at the gate it reads Centurion.
		PlayerRuntime almost = inStanceAt(RotateAbility.Stance.GLADIUS, LegionaryRank.CENTURION_AT - 1);
		assertEquals(1.1775, dealOf(legionary(), almost, 0), 1e-9);

		PlayerRuntime centurion = inStanceAt(RotateAbility.Stance.GLADIUS, LegionaryRank.CENTURION_AT);
		assertEquals(1.22, dealOf(legionary(), centurion, 0), 1e-9);
		assertEquals(1.30, MeleePlan.takeFor(legionary(), () -> centurion, 0), 1e-9);
	}

	@Test
	void rankUpSwapsNumbersMidStanceWithoutAFlip() {
		PlayerRuntime runtime = inStanceAt(RotateAbility.Stance.SCUTUM, LegionaryRank.MILES.opensAt() - 1);
		assertEquals(1.05, MeleePlan.takeFor(legionary(), () -> runtime, 0), 1e-9);

		// The hit that crosses the gate: the next read is Miles, same stance.
		// Scutum's dealt cut is fixed, so only its taken discount moves.
		runtime.addRankPoints(1.0, 0);
		assertEquals(RotateAbility.Stance.SCUTUM, runtime.state(0).stance());
		assertEquals(0.85, dealOf(legionary(), runtime, 0), 1e-9);
		assertEquals(1.0125, MeleePlan.takeFor(legionary(), () -> runtime, 0), 1e-9);
	}

	@Test
	void tiroScutumWantExcludesTheZeroToughnessRow() {
		// Tiro Scutum toughness is +0.0: the family never wants it, so it is swept,
		// never written as a modifier.
		PlayerRuntime runtime = new PlayerRuntime();
		WindowFamily family = RotateAbility.windowFamily();

		var wanted = family.wanted().apply(runtime.state(0));
		assertEquals(2, wanted.size());
		assertTrue(wanted.stream().noneMatch(m -> m.modifierId().equals(RotateAbility.SCUTUM_TOUGHNESS_ID)));
		// The sweep set still names it, so a rank-down that re-zeros toughness sweeps.
		assertTrue(family.all().stream().anyMatch(
				m -> m.modifierId().equals(RotateAbility.SCUTUM_TOUGHNESS_ID) && m.amount() == 0.0));
	}

	@Test
	void takeMultIsStanceForLegionariesOneForEveryoneElse() {
		PlayerRuntime gladius = inStanceAt(RotateAbility.Stance.GLADIUS, LegionaryRank.HASTATUS.opensAt());

		assertEquals(1.30, MeleePlan.takeFor(legionary(), () -> gladius, 10_000));
		assertEquals(1.0, MeleePlan.takeFor(juggernaut(), () -> gladius, 0));
		assertEquals(1.0, MeleePlan.takeFor(null, () -> gladius, 0));
	}

	@Test
	void planHitNamesTheCombinedMults() {
		PlayerRuntime attacker = inStanceAt(RotateAbility.Stance.GLADIUS, LegionaryRank.HASTATUS.opensAt());
		PlayerRuntime victim = inStanceAt(RotateAbility.Stance.SCUTUM, LegionaryRank.HASTATUS.opensAt());

		MeleePlan.HitPlan peak = MeleePlan.planHit(legionary(), attacker, legionary(), () -> victim, 1.0, false, 0, 0.5F);

		double deal = 1.135;
		assertEquals(deal, peak.deal(), 1e-9);
		assertEquals(0.975, peak.take(), 1e-9);
		assertEquals(CritRoll.Verdict.NORMAL, peak.dice().verdict());
		assertEquals(deal * 0.975, peak.combined(), 1e-9);
	}

	@Test
	void planHitFeedsByDamageDealtOnEveryHit() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.HitPlan heavy = MeleePlan.planHit(juggernaut(), runtime, null, null, 4.0, false, 0, 0.5F);
		MeleePlan.HitPlan light = MeleePlan.planHit(juggernaut(), runtime, null, null, 1.0, false, 0, 0.5F);

		// The gain follows damage dealt, so the heavier hit feeds more and a
		// fist-rate hit feeds about a tenth of a stack (Momentum is x1.0 at empty).
		assertEquals(0.4, heavy.gain(), 1e-9);
		assertEquals(0.1, light.gain(), 1e-9);
	}

	@Test
	void planNamesTheDiceVerdictAndFoldsItIntoTheCombinedMult() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.HitPlan crit = MeleePlan.planHit(juggernaut(), runtime, null, null, 1.0, false, 0, 0.05F);
		MeleePlan.HitPlan normal = MeleePlan.planHit(juggernaut(), runtime, null, null, 1.0, false, 0, 0.5F);

		// The universal rule: a crit at x1.25 folds into the swing's mult.
		assertEquals(CritRoll.Verdict.CRIT, crit.dice().verdict());
		assertEquals(1.25, crit.dice().mult(), 1e-9);
		assertEquals(1.25, crit.combined(), 1e-9);
		assertEquals(CritRoll.Verdict.NORMAL, normal.dice().verdict());
		assertEquals(1.0, normal.combined(), 1e-9);
	}

	@Test
	void diceFoldsMultiplicativelyWithStance() {
		PlayerRuntime scutum = inStanceAt(RotateAbility.Stance.SCUTUM, LegionaryRank.HASTATUS.opensAt());

		MeleePlan.HitPlan plan = MeleePlan.planHit(legionary(), scutum, null, null, 1.0, false, 0, 0.05F);

		// Scutum x0.85 combined with the x1.25 crit: the mults multiply, none replaces another.
		assertEquals(0.85, plan.deal(), 1e-9);
		assertEquals(0.85 * 1.25, plan.combined(), 1e-9);
	}

	@Test
	void wheelOutcomeMultRidesThePlanWhileLive() {
		PlayerRuntime runtime = new PlayerRuntime();
		RouletteAbility.fire(gambler(), runtime, 0, 0.0F); // High Roller: dealt x1.3

		MeleePlan.HitPlan plan = MeleePlan.planHit(gambler(), runtime, null, null, 1.0, false, 0, 0.5F);

		assertEquals(RouletteAbility.HIGH_ROLLER_MULT, plan.deal(), 1e-9);
		assertEquals(RouletteAbility.HIGH_ROLLER_MULT, plan.combined(), 1e-9);
	}

	@Test
	void doubleDownDoublesHotHandGainWhileLive() {
		PlayerRuntime runtime = new PlayerRuntime();
		RouletteAbility.fire(gambler(), runtime, 0, 0.8F); // Double Down
		assertEquals(RouletteAbility.Outcome.DOUBLE_DOWN, runtime.state(0).rouletteOutcome());

		// A 4-damage non-crit normally banks 0.4 Hot Hand; Double Down banks it twice.
		MeleePlan.resolve(gambler(), runtime, null, null, 4.0, false, 0, 0.5F);
		assertEquals(0.8, runtime.state(0).hotHand(), 1e-9);

		// A crit still resets Hot Hand to zero, Double Down or not.
		MeleePlan.resolve(gambler(), runtime, null, null, 4.0, false, 0, 0.1F);
		assertEquals(0.0, runtime.state(0).hotHand(), 1e-9);
	}

	@Test
	void betrayalUnderDoubleDownBanksByItsDealtDamageDoubled() {
		PlayerRuntime runtime = new PlayerRuntime();
		RouletteAbility.fire(gambler(), runtime, 0, 0.8F); // Double Down

		// Betrayal counts as a non-crit: a 4-damage betrayal deals 2, banking 0.2 doubled to 0.4.
		MeleePlan.Landed betrayal = MeleePlan.resolve(gambler(), runtime, null, null, 4.0, false, 0, 0.01F);
		assertEquals(CritRoll.Verdict.BETRAYAL, betrayal.verdict());
		assertEquals(0.4, runtime.state(0).hotHand(), 1e-9);
	}

	@Test
	void doubleDownBankingStillStopsAtTheCap() {
		PlayerRuntime runtime = new PlayerRuntime();
		RouletteAbility.fire(gambler(), runtime, 0, 0.8F); // Double Down

		// Seven 4-damage non-crits bank 0.8 each under Double Down; the cap holds at 5.0.
		for (int hit = 0; hit < 7; hit++) {
			MeleePlan.resolve(gambler(), runtime, null, null, 4.0, false, 0, 0.9F);
		}
		assertEquals(5.0, runtime.state(0).hotHand(), 1e-9);
	}

	@Test
	void doubleDownGainExpiresWithTheWindow() {
		PlayerRuntime runtime = new PlayerRuntime();
		RouletteAbility.fire(gambler(), runtime, 0, 0.8F); // Double Down

		// At 10s the window is dead: the same hit banks the normal 0.4.
		MeleePlan.resolve(gambler(), runtime, null, null, 4.0, false, 10_000, 0.5F);
		assertEquals(0.4, runtime.state(10_000).hotHand(), 1e-9);
	}

	@Test
	void aWeakHitRollsAtUnchangedChances() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.HitPlan spam = MeleePlan.planHit(gambler(), runtime, null, null, 1.0, false, 0, 0.0F);

		assertEquals(CritRoll.Verdict.BETRAYAL, spam.dice().verdict());
		assertEquals(0.5, spam.dice().mult(), 1e-9);
		assertEquals(CritRoll.Movement.BUMP, spam.dice().movement());
	}

	@Test
	void classlessHitSettlesTheUniversalCritOnly() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.HitPlan crit = MeleePlan.planHit(null, runtime, null, null, 1.0, false, 0, 0.05F);

		assertEquals(CritRoll.Verdict.CRIT, crit.dice().verdict());
		assertEquals(1.25, crit.combined(), 1e-9);
		assertEquals(CritRoll.Movement.NONE, crit.dice().movement());
		// Settling a classless hit touches no stacks, no lanes, no Hot Hand.
		MeleePlan.Landed landed = MeleePlan.resolve(null, runtime, null, null, 1.0, false, 0, 0.05F);
		assertEquals(CritRoll.Verdict.CRIT, landed.verdict());
		assertEquals(0.0, runtime.state(0).hotHand(), 1e-9);
	}

	@Test
	void aNullAttackerRuntimeSettlesLikeAClasslessOne() {
		// The C5 shape: classless hits never materialise a runtime, so the plan and the
		// settle both read null as "no abilities to move" and still roll the universal dice.
		MeleePlan.Landed landed = MeleePlan.resolve(null, null, null, null, 1.0, false, 0, 0.05F);

		assertEquals(CritRoll.Verdict.CRIT, landed.verdict());
		assertEquals(1.25, landed.combined(), 1e-9);
	}

	@Test
	void settleAppliesTheDiceMovement() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.resolve(gambler(), runtime, null, null, 1.0, false, 0, 0.5F);
		MeleePlan.resolve(gambler(), runtime, null, null, 1.0, false, 0, 0.5F);
		// One damage banks a tenth of a Hot Hand point: fists build far slower than a sword.
		assertEquals(0.2, runtime.state(0).hotHand(), 1e-9);

		MeleePlan.resolve(gambler(), runtime, null, null, 1.0, false, 0, 0.1F);
		assertEquals(0.0, runtime.state(0).hotHand(), 1e-9);

		// Betrayal counts as a non-crit: the bad roll still loads the pocket, by the damage it dealt (x0.5).
		MeleePlan.Landed betrayal = MeleePlan.resolve(gambler(), runtime, null, null, 1.0, false, 0, 0.01F);
		assertEquals(CritRoll.Verdict.BETRAYAL, betrayal.verdict());
		assertEquals(0.5, betrayal.combined(), 1e-9);
		assertEquals(0.05, runtime.state(0).hotHand(), 1e-9);

		// Banking follows damage dealt, not swing charge: 4 damage banks 0.4 points.
		PlayerRuntime heavy = new PlayerRuntime();
		MeleePlan.resolve(gambler(), heavy, null, null, 4.0, false, 0, 0.5F);
		assertEquals(0.4, heavy.state(0).hotHand(), 1e-9);
	}

	@Test
	void aLowDamageHitEarnsByItsDamage() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.Landed landed = MeleePlan.resolve(juggernaut(), runtime, null, null, 2.0, false, 0, 0.5F);

		// Any hit pays its damage through: 2 damage feeds 0.2, not nothing.
		assertEquals(CritRoll.Verdict.NORMAL, landed.verdict());
		assertEquals(1.0, landed.combined(), 1e-9);
		assertEquals(0.2, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void aFlipReadAtTheHitSeesTheStanceAlone() {
		PlayerRuntime runtime = inStanceAt(RotateAbility.Stance.SCUTUM, LegionaryRank.HASTATUS.opensAt());
		MeleePlan.HitPlan before = MeleePlan.planHit(legionary(), runtime, null, null, 1.0, false, 0, 0.5F);
		runtime.rotate(10_000, RotateAbility.Stance.GLADIUS);
		MeleePlan.HitPlan after = MeleePlan.planHit(legionary(), runtime, null, null, 1.0, false, 10_000, 0.5F);

		// The plan read the stance at its own now: before the flip Scutum, after it
		// Gladius — and neither carries a flip factor.
		assertEquals(RotateAbility.SCUTUM_DEAL_MULT, before.deal(), 1e-9);
		assertEquals(1.135, after.deal(), 1e-9);
	}

	@Test
	void resolveBumpsByDamage() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.resolve(juggernaut(), runtime, null, null, 4.0, false, 0, 0.5F);
		assertEquals(0.4, runtime.stacks(momentum()), 1e-9);

		// The second hit pays Momentum's own x1.0022 from the first hit's 0.4 points.
		MeleePlan.resolve(juggernaut(), runtime, null, null, 4.0, false, 0, 0.5F);
		assertEquals(0.80088, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void aHitThatLandedNothingEarnsNothing() {
		PlayerRuntime runtime = loaded(10);

		// A shielded full swing took no damage: it earns nothing even with a crit roll handed in.
		MeleePlan.HitPlan plan = MeleePlan.planHit(juggernaut(), runtime, null, null, 0.0, false, 0, 0.05F);

		assertEquals(CritRoll.Verdict.NONE, plan.dice().verdict());
		assertEquals(CritRoll.Movement.NONE, plan.dice().movement());
		assertEquals(1.0, plan.combined(), 1e-9);
	}

	@Test
	void aHitThatLandedNothingSpendsNothing() {
		PlayerRuntime runtime = loaded(10);

		MeleePlan.Landed landed = MeleePlan.resolve(juggernaut(), runtime, null, null, 0.0, false, 0, 0.5F);

		// Nothing earned, nothing spent: the bar waits for a hit that lands.
		assertEquals(CritRoll.Verdict.NONE, landed.verdict());
		assertEquals(1.0, landed.combined(), 1e-9);
		assertEquals(10.0, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void aBlockedHitChangesNothingOnTheRotateLane() {
		PlayerRuntime gladius = inStanceAt(RotateAbility.Stance.GLADIUS, LegionaryRank.HASTATUS.opensAt());

		MeleePlan.resolve(legionary(), gladius, null, null, 0.0, false, 0, 0.5F);
		assertEquals(RotateAbility.Stance.GLADIUS, gladius.state(0).stance());
		assertEquals(0, gladius.state(0).lane(Lane.ROTATE).windowRemainingMs());
	}

	@Test
	void aBlockedHitMaterialisesNoVictimRuntime() {
		PlayerRuntime runtime = new PlayerRuntime();
		Supplier<PlayerRuntime> victim = () -> {
			throw new AssertionError("victim runtime materialised");
		};

		MeleePlan.HitPlan plan = MeleePlan.planHit(juggernaut(), runtime, legionary(), victim, 0.0, false, 0, 0.5F);

		assertEquals(1.0, plan.take(), 1e-9);
	}

	@Test
	void beingHitLeavesTheVictimsBarAlone() {
		// No taken feed (ADR-0037): a landed attacker hit moves only the attacker's bar.
		// The victim's take reads 1.0 for a Juggernaut without touching its runtime.
		PlayerRuntime attacker = new PlayerRuntime();
		PlayerRuntime victim = new PlayerRuntime();

		MeleePlan.resolve(juggernaut(), attacker, juggernaut(), () -> victim, 3.0, false, 0, 0.5F);

		assertEquals(0.3, attacker.stacks(momentum()), 1e-9);
		assertEquals(0.0, victim.stacks(momentum()), 1e-9);
	}

	@Test
	void aBlockedHitMaterialisesNoVictimRuntimeViaTake() {
		// The lazy-runtime shape survives the taken feed's deletion: takeFor still takes
		// a supplier, and a blocked hit returns before any victim read.
		PlayerRuntime runtime = new PlayerRuntime();
		boolean[] materialised = {false};
		Supplier<PlayerRuntime> victim = () -> {
			materialised[0] = true;
			return new PlayerRuntime();
		};

		MeleePlan.resolve(juggernaut(), runtime, legionary(), victim, 0.0, false, 0, 0.5F);

		assertFalse(materialised[0]);
	}

	@Test
	void aHugeHitEarnsByItsDamageWithNoPerHitCap() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.resolve(juggernaut(), runtime, null, null, 100.0, false, 0, 0.5F);

		// 100 damage at 1 stack per 10 damage: 10 stacks in one hit.
		assertEquals(10.0, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void nearZeroDamageEarnsNearZeroWithNoMinimum() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.resolve(juggernaut(), runtime, null, null, 0.01, false, 0, 0.5F);

		assertEquals(0.001, runtime.stacks(momentum()), 1e-6);
	}

	@Test
	void critBonusDamageCountsTowardTheGain() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.resolve(juggernaut(), runtime, null, null, 4.0, false, 0, 0.05F);

		// 4 damage at the x1.25 crit deals 5: 0.5 stacks.
		assertEquals(0.5, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void killingBlowGainsByPoolLost() {
		PlayerRuntime runtime = new PlayerRuntime();

		// Basis is the saved pool (1 health + 10 absorption), not the full hit.
		MeleePlan.resolve(juggernaut(), runtime, null, null, 11.0, true, 0, 0.5F);

		assertEquals(1.1, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void killingBlowGainsByPoolLostOnTopOfTheBar() {
		PlayerRuntime runtime = loaded(10);

		MeleePlan.resolve(juggernaut(), runtime, null, null, 11.0, true, 0, 0.5F);

		// 11 pool at 1 stack per 10 damage adds 1.1 on top of the loaded bar.
		assertEquals(11.1, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void killingBlowBanksHotHandByPoolLostAndCritKillResets() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.resolve(gambler(), runtime, null, null, 11.0, true, 0, 0.5F);
		assertEquals(1.1, runtime.state(0).hotHand(), 1e-9);

		MeleePlan.resolve(gambler(), runtime, null, null, 5.0, true, 0, 0.1F);
		assertEquals(0.0, runtime.state(0).hotHand(), 1e-9);
	}

	@Test
	void aKillWithNoSavedPoolGainsAndBanksNothing() {
		PlayerRuntime juggernaut = new PlayerRuntime();
		MeleePlan.Landed kill = MeleePlan.resolve(juggernaut(), juggernaut, null, null, 0.0, true, 0, 0.05F);
		assertEquals(CritRoll.Verdict.NONE, kill.verdict());
		assertEquals(0.0, juggernaut.stacks(momentum()), 1e-9);

		PlayerRuntime gambler = new PlayerRuntime();
		MeleePlan.Landed banked = MeleePlan.resolve(gambler(), gambler, null, null, 0.0, true, 0, 0.5F);
		assertEquals(CritRoll.Verdict.NONE, banked.verdict());
		assertEquals(0.0, gambler.state(0).hotHand(), 1e-9);
	}

	@Test
	void classlessAndBarlessHitsFeedNoBar() {
		// The routing the deleted generic feed pinned: no class, and a class with no
		// on-hit-dealt bar, both feed nothing.
		PlayerRuntime classless = new PlayerRuntime();
		MeleePlan.HitPlan plan = MeleePlan.planHit(null, classless, null, null, 4.0, false, 0, 0.5F);
		assertEquals(0.0, plan.gain(), 1e-9);

		PlayerRuntime legionaryRuntime = new PlayerRuntime();
		// The Legionary carries no on-hit-dealt bar: the hit feeds no bar anywhere.
		MeleePlan.resolve(legionary(), legionaryRuntime, null, null, 4.0, false, 0, 0.5F);
		assertEquals(0.0, legionaryRuntime.stacks(momentum()), 1e-9);
	}

	@Test
	void literalRatesWithNoMultsInTheWay() {
		// The Gambler carries no chassis mult, so dealt damage is the basis itself:
		// basis 4 banks 0.4 Hot Hand points, and a 1-health pool banks 0.1.
		PlayerRuntime gambler = new PlayerRuntime();
		MeleePlan.resolve(gambler(), gambler, null, null, 4.0, false, 0, 0.5F);
		assertEquals(0.4, gambler.state(0).hotHand(), 1e-9);

		PlayerRuntime poolOne = new PlayerRuntime();
		MeleePlan.resolve(gambler(), poolOne, null, null, 1.0, true, 0, 0.5F);
		assertEquals(0.1, poolOne.state(0).hotHand(), 1e-9);
	}
}
