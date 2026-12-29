package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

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
		// Optio is today's matrix: the fresh runtime enters at Tiro, so seed it.
		PlayerRuntime scutum = inStanceAt(RotateAbility.Stance.SCUTUM, LegionaryRank.OPTIO_AT);
		PlayerRuntime gladius = inStanceAt(RotateAbility.Stance.GLADIUS, LegionaryRank.OPTIO_AT);

		assertEquals(0.9, dealOf(legionary(), scutum, 0));
		assertEquals(RotateAbility.GLADIUS_DEAL_MULT, dealOf(legionary(), gladius, 10_000));
		assertEquals(Burden.DEAL_MULT, dealOf(juggernaut(), scutum, 0));
		assertEquals(1.0, dealOf(null, scutum, 0));
	}

	@Test
	void burdenDealsItsMultOnAnyHit() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.HitPlan spam = MeleePlan.planHit(juggernaut(), runtime, null, null, 1.0, false, 0, 0.5F);

		assertEquals(Burden.DEAL_MULT, spam.deal(), 1e-9);
		assertEquals(Burden.DEAL_MULT, spam.combined(), 1e-9);
	}

	@Test
	void stanceDealIsPureNoFlipFactorOnEitherLanding() {
		PlayerRuntime gladius = inStanceAt(RotateAbility.Stance.GLADIUS, LegionaryRank.OPTIO_AT);

		// Right after the flip the deal is the stance alone: nothing is armed.
		assertEquals(RotateAbility.GLADIUS_DEAL_MULT, dealOf(legionary(), gladius, 0), 1e-9);
		assertEquals(RotateAbility.GLADIUS_DEAL_MULT, dealOf(legionary(), gladius, 1_000), 1e-9);

		PlayerRuntime scutum = inStanceAt(RotateAbility.Stance.SCUTUM, LegionaryRank.OPTIO_AT);
		assertEquals(RotateAbility.SCUTUM_DEAL_MULT, dealOf(legionary(), scutum, 0), 1e-9);
	}

	@Test
	void scutumTakeIsPureStanceNoCatch() {
		PlayerRuntime scutum = inStanceAt(RotateAbility.Stance.SCUTUM, LegionaryRank.OPTIO_AT);

		// Right after flipping to Scutum the take is the stance alone: no catch opens.
		assertEquals(1.0, MeleePlan.takeFor(legionary(), () -> scutum, 0), 1e-9);
		assertEquals(1.0, MeleePlan.takeFor(legionary(), () -> scutum, 1_000), 1e-9);
	}

	@Test
	void everyStancePartScalesWithRank() {
		// The spec's matrix, literal: Gladius deal/speed/taken and Scutum
		// armor/toughness/weight/deal/taken, one column per rank.
		assertEquals(1.05, RotateAbility.dealMult(RotateAbility.Stance.GLADIUS, LegionaryRank.TIRO), 1e-9);
		assertEquals(RotateAbility.GLADIUS_DEAL_MULT,
				RotateAbility.dealMult(RotateAbility.Stance.GLADIUS, LegionaryRank.OPTIO), 1e-9);
		assertEquals(1.22, RotateAbility.dealMult(RotateAbility.Stance.GLADIUS, LegionaryRank.CENTURION), 1e-9);
		assertEquals(0.1, RotateAbility.auraFor(RotateAbility.Stance.GLADIUS, LegionaryRank.TIRO).get(0).amount(), 1e-9);
		assertEquals(RotateAbility.GLADIUS_SPEED,
				RotateAbility.auraFor(RotateAbility.Stance.GLADIUS, LegionaryRank.OPTIO).get(0).amount(), 1e-9);
		assertEquals(0.4, RotateAbility.auraFor(RotateAbility.Stance.GLADIUS, LegionaryRank.CENTURION).get(0).amount(), 1e-9);
		assertEquals(1.30, RotateAbility.takeMult(RotateAbility.Stance.GLADIUS, LegionaryRank.TIRO), 1e-9);
		assertEquals(RotateAbility.GLADIUS_TAKEN_MULT,
				RotateAbility.takeMult(RotateAbility.Stance.GLADIUS, LegionaryRank.OPTIO), 1e-9);
		assertEquals(1.10, RotateAbility.takeMult(RotateAbility.Stance.GLADIUS, LegionaryRank.CENTURION), 1e-9);

		assertEquals(0.85, RotateAbility.dealMult(RotateAbility.Stance.SCUTUM, LegionaryRank.TIRO), 1e-9);
		assertEquals(RotateAbility.SCUTUM_DEAL_MULT,
				RotateAbility.dealMult(RotateAbility.Stance.SCUTUM, LegionaryRank.OPTIO), 1e-9);
		assertEquals(0.95, RotateAbility.dealMult(RotateAbility.Stance.SCUTUM, LegionaryRank.CENTURION), 1e-9);
		assertEquals(1.10, RotateAbility.takeMult(RotateAbility.Stance.SCUTUM, LegionaryRank.TIRO), 1e-9);
		assertEquals(1.0, RotateAbility.takeMult(RotateAbility.Stance.SCUTUM, LegionaryRank.OPTIO), 1e-9);
		assertEquals(0.92, RotateAbility.takeMult(RotateAbility.Stance.SCUTUM, LegionaryRank.CENTURION), 1e-9);

		var tiroScutum = RotateAbility.auraFor(RotateAbility.Stance.SCUTUM, LegionaryRank.TIRO);
		assertEquals(1.0, tiroScutum.get(0).amount(), 1e-9);
		assertEquals(0.0, tiroScutum.get(1).amount(), 1e-9);
		assertEquals(-0.012, tiroScutum.get(2).amount(), 1e-9);
		var optioScutum = RotateAbility.auraFor(RotateAbility.Stance.SCUTUM, LegionaryRank.OPTIO);
		assertEquals(RotateAbility.SCUTUM_ARMOR, optioScutum.get(0).amount(), 1e-9);
		assertEquals(RotateAbility.SCUTUM_TOUGHNESS, optioScutum.get(1).amount(), 1e-9);
		assertEquals(RotateAbility.SCUTUM_WEIGHT, optioScutum.get(2).amount(), 1e-9);
		var centurionScutum = RotateAbility.auraFor(RotateAbility.Stance.SCUTUM, LegionaryRank.CENTURION);
		assertEquals(4.0, centurionScutum.get(0).amount(), 1e-9);
		assertEquals(2.0, centurionScutum.get(1).amount(), 1e-9);
		assertEquals(-0.002, centurionScutum.get(2).amount(), 1e-9);
	}

	@Test
	void rankGatesScaleThePlanAtTheBoundaries() {
		// Just below Optio the plan reads Tiro; at the gate it reads Optio.
		PlayerRuntime tiro = inStanceAt(RotateAbility.Stance.GLADIUS, LegionaryRank.OPTIO_AT - 1);
		assertEquals(1.05, dealOf(legionary(), tiro, 0), 1e-9);
		assertEquals(1.30, MeleePlan.takeFor(legionary(), () -> tiro, 0), 1e-9);

		PlayerRuntime optio = inStanceAt(RotateAbility.Stance.GLADIUS, LegionaryRank.OPTIO_AT);
		assertEquals(RotateAbility.GLADIUS_DEAL_MULT, dealOf(legionary(), optio, 0), 1e-9);

		// Just below Centurion the plan reads Optio; at the gate it reads Centurion.
		PlayerRuntime almost = inStanceAt(RotateAbility.Stance.SCUTUM, LegionaryRank.CENTURION_AT - 1);
		assertEquals(RotateAbility.SCUTUM_DEAL_MULT, dealOf(legionary(), almost, 0), 1e-9);

		PlayerRuntime centurion = inStanceAt(RotateAbility.Stance.SCUTUM, LegionaryRank.CENTURION_AT);
		assertEquals(0.95, dealOf(legionary(), centurion, 0), 1e-9);
		assertEquals(0.92, MeleePlan.takeFor(legionary(), () -> centurion, 0), 1e-9);
	}

	@Test
	void rankUpSwapsNumbersMidStanceWithoutAFlip() {
		PlayerRuntime runtime = inStanceAt(RotateAbility.Stance.SCUTUM, LegionaryRank.OPTIO_AT - 1);
		assertEquals(0.85, dealOf(legionary(), runtime, 0), 1e-9);

		// The killing blow that crosses the gate: the next read is Optio, same stance.
		runtime.addRankPoints(1);
		assertEquals(RotateAbility.Stance.SCUTUM, runtime.state(0).stance());
		assertEquals(RotateAbility.SCUTUM_DEAL_MULT, dealOf(legionary(), runtime, 0), 1e-9);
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
		PlayerRuntime gladius = inStanceAt(RotateAbility.Stance.GLADIUS, LegionaryRank.OPTIO_AT);

		assertEquals(1.2, MeleePlan.takeFor(legionary(), () -> gladius, 10_000));
		assertEquals(1.0, MeleePlan.takeFor(juggernaut(), () -> gladius, 0));
		assertEquals(1.0, MeleePlan.takeFor(null, () -> gladius, 0));
	}

	@Test
	void aequilibriumWindowStacksItsMultOnTheStance() {
		PlayerRuntime scutum = inStanceAt(RotateAbility.Stance.SCUTUM, LegionaryRank.OPTIO_AT);
		AequilibriumAbility.fire(legionary(), scutum, 0);

		// The oath adds a deal mult on top: the stance tradeoff stays underneath.
		assertEquals(0.9 * AequilibriumAbility.DEAL_MULT, dealOf(legionary(), scutum, 0), 1e-9);
		assertEquals(1.0, MeleePlan.takeFor(legionary(), () -> scutum, 0), 1e-9);
		// Expiry drops it back to the stance alone.
		assertEquals(0.9, dealOf(legionary(), scutum, AequilibriumAbility.WINDOW_TICKS * 50L), 1e-9);
	}

	@Test
	void planHitNamesTheCombinedMults() {
		PlayerRuntime attacker = inStanceAt(RotateAbility.Stance.GLADIUS, LegionaryRank.OPTIO_AT);
		PlayerRuntime victim = inStanceAt(RotateAbility.Stance.SCUTUM, LegionaryRank.OPTIO_AT);

		MeleePlan.HitPlan peak = MeleePlan.planHit(legionary(), attacker, legionary(), () -> victim, 1.0, false, 0, 0.5F);

		double deal = RotateAbility.GLADIUS_DEAL_MULT;
		assertEquals(deal, peak.deal(), 1e-9);
		assertEquals(1.0, peak.take(), 1e-9);
		assertEquals(CritRoll.Verdict.NORMAL, peak.dice().verdict());
		assertEquals(deal * 1.0, peak.combined(), 1e-9);
	}

	@Test
	void planHitBumpsOutsideTheWindowByDamageAndPricesNothingThere() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.HitPlan heavy = MeleePlan.planHit(juggernaut(), runtime, null, null, 4.0, false, 0, 0.5F);
		MeleePlan.HitPlan light = MeleePlan.planHit(juggernaut(), runtime, null, null, 1.0, false, 0, 0.5F);

		// Both bump outside the window; the gain follows damage dealt (Burden x1.15 included),
		// so the heavier hit feeds more and a fist-rate hit feeds about a tenth of a stack.
		assertTrue(heavy.bump());
		assertTrue(light.bump());
		assertEquals(0.46, heavy.gain(), 1e-9);
		assertEquals(0.115, light.gain(), 1e-9);
		assertEquals(0.0, heavy.priceOnslaught(), 1e-9);
		assertEquals(0.0, light.priceOnslaught(), 1e-9);
	}

	@Test
	void planNamesTheDiceVerdictAndFoldsItIntoTheCombinedMult() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.HitPlan crit = MeleePlan.planHit(juggernaut(), runtime, null, null, 1.0, false, 0, 0.05F);
		MeleePlan.HitPlan normal = MeleePlan.planHit(juggernaut(), runtime, null, null, 1.0, false, 0, 0.5F);

		// The universal rule: a crit at x1.25 folds into the swing's chassis mult.
		assertEquals(CritRoll.Verdict.CRIT, crit.dice().verdict());
		assertEquals(1.25, crit.dice().mult(), 1e-9);
		assertEquals(Burden.DEAL_MULT * 1.25, crit.combined(), 1e-9);
		assertEquals(CritRoll.Verdict.NORMAL, normal.dice().verdict());
		assertEquals(Burden.DEAL_MULT, normal.combined(), 1e-9);
	}

	@Test
	void diceFoldsMultiplicativelyWithStance() {
		PlayerRuntime scutum = inStanceAt(RotateAbility.Stance.SCUTUM, LegionaryRank.OPTIO_AT);

		MeleePlan.HitPlan plan = MeleePlan.planHit(legionary(), scutum, null, null, 1.0, false, 0, 0.05F);

		// Scutum x0.9 combined with the x1.25 crit: the mults multiply, none replaces another.
		assertEquals(0.9, plan.deal(), 1e-9);
		assertEquals(0.9 * 1.25, plan.combined(), 1e-9);
	}

	@Test
	void wheelOutcomeMultRidesThePlanWhileLive() {
		PlayerRuntime runtime = new PlayerRuntime();
		RouletteAbility.fire(gambler(), runtime, 0, 0.0F); // Edge: dealt x1.25

		MeleePlan.HitPlan plan = MeleePlan.planHit(gambler(), runtime, null, null, 1.0, false, 0, 0.5F);

		assertEquals(RouletteAbility.EDGE_MULT, plan.deal(), 1e-9);
		assertEquals(RouletteAbility.EDGE_MULT, plan.combined(), 1e-9);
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
	void onslaughtPricesByDamageDealt() {
		PlayerRuntime runtime = loaded(10);
		assertTrue(OnslaughtAbility.fire(juggernaut(), runtime, 0).fired());

		MeleePlan.HitPlan plan = MeleePlan.planHit(juggernaut(), runtime, null, null, 4.0, false, 0, 0.5F);

		assertFalse(plan.bump(), "no bar feeds while the window is live");
		// 4 damage at Burden x1.15 and Onslaught x1.15 deals 5.29: at 1 stack per 5 damage, 1.058 paid.
		assertEquals(1.058, plan.priceOnslaught(), 1e-6);
		assertEquals(Burden.DEAL_MULT * OnslaughtAbility.DEAL_MULT, plan.deal(), 1e-9);
		MeleePlan.resolve(juggernaut(), runtime, null, null, 4.0, false, 0, 0.5F);
		assertEquals(8.942, runtime.stacks(momentum()), 1e-6);
		assertTrue(runtime.state(0).lane(Lane.ONSLAUGHT).windowRemainingMs() > 0);
	}

	@Test
	void onslaughtMultFoldsIntoTheCombinedWithTheDice() {
		PlayerRuntime runtime = loaded(10);
		OnslaughtAbility.fire(juggernaut(), runtime, 0);

		MeleePlan.HitPlan plan = MeleePlan.planHit(juggernaut(), runtime, null, null, 4.0, false, 0, 0.05F);

		// Window mult and dice both fold into the settled mult; the bar still pays by damage dealt.
		assertEquals(CritRoll.Verdict.CRIT, plan.dice().verdict());
		assertEquals(1.25, plan.dice().mult(), 1e-9);
		assertEquals(Burden.DEAL_MULT * OnslaughtAbility.DEAL_MULT, plan.deal(), 1e-9);
		MeleePlan.Landed landed = MeleePlan.resolve(juggernaut(), runtime, null, null, 4.0, false, 0, 0.05F);
		assertEquals(Burden.DEAL_MULT * OnslaughtAbility.DEAL_MULT * 1.25, landed.combined(), 1e-9);
		assertEquals(8.6775, runtime.stacks(momentum()), 1e-6);
	}

	@Test
	void aLightHitInsideTheWindowPaysTheMultAndPricesByDamage() {
		PlayerRuntime runtime = loaded(10);
		OnslaughtAbility.fire(juggernaut(), runtime, 0);

		MeleePlan.HitPlan plan = MeleePlan.planHit(juggernaut(), runtime, null, null, 2.0, false, 0, 0.5F);
		assertEquals(Burden.DEAL_MULT * OnslaughtAbility.DEAL_MULT, plan.deal(), 1e-9);
		// 2 damage through Burden and Onslaught deals 2.645: at 1 stack per 5 damage, 0.529 paid.
		assertEquals(0.529, plan.priceOnslaught(), 1e-6);

		MeleePlan.resolve(juggernaut(), runtime, null, null, 2.0, false, 0, 0.5F);
		assertEquals(9.471, runtime.stacks(momentum()), 1e-6);
	}

	@Test
	void theEmptyBarEndsTheWindowAndTheNextHitFeedsAgain() {
		PlayerRuntime runtime = loaded(10);
		OnslaughtAbility.fire(juggernaut(), runtime, 0);

		// Two 20-damage hits price 5.29 each and drain the bar inside the window.
		MeleePlan.resolve(juggernaut(), runtime, null, null, 20.0, false, 0, 0.5F);
		MeleePlan.resolve(juggernaut(), runtime, null, null, 20.0, false, 0, 0.5F);
		assertEquals(0.0, runtime.stacks(momentum()), 1e-9);
		assertEquals(0, runtime.state(0).lane(Lane.ONSLAUGHT).windowRemainingMs());
		assertEquals(Lane.ONSLAUGHT.cooldownMs(), runtime.state(0).laneRemaining(Lane.ONSLAUGHT));

		// The window is over: the next hit earns by its damage again, with no window mult.
		MeleePlan.Landed after = MeleePlan.resolve(juggernaut(), runtime, null, null, 4.0, false, 0, 0.5F);
		assertEquals(Burden.DEAL_MULT, after.combined(), 1e-9);
		assertEquals(0.46, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void aLowDamageHitEarnsByItsDamage() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.Landed landed = MeleePlan.resolve(juggernaut(), runtime, null, null, 2.0, false, 0, 0.5F);

		// The Burden chassis pays on any hit; 2 damage through it feeds 0.23, not nothing.
		assertEquals(CritRoll.Verdict.NORMAL, landed.verdict());
		assertEquals(Burden.DEAL_MULT, landed.combined(), 1e-9);
		assertEquals(0.23, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void aFlipReadAtTheHitSeesTheStanceAlone() {
		PlayerRuntime runtime = inStanceAt(RotateAbility.Stance.SCUTUM, LegionaryRank.OPTIO_AT);
		MeleePlan.HitPlan before = MeleePlan.planHit(legionary(), runtime, null, null, 1.0, false, 0, 0.5F);
		runtime.rotate(10_000, RotateAbility.Stance.GLADIUS);
		MeleePlan.HitPlan after = MeleePlan.planHit(legionary(), runtime, null, null, 1.0, false, 10_000, 0.5F);

		// The plan read the stance at its own now: before the flip Scutum, after it
		// Gladius — and neither carries a flip factor.
		assertEquals(RotateAbility.SCUTUM_DEAL_MULT, before.deal(), 1e-9);
		assertEquals(RotateAbility.GLADIUS_DEAL_MULT, after.deal(), 1e-9);
	}

	@Test
	void resolveBumpsByDamage() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.resolve(juggernaut(), runtime, null, null, 4.0, false, 0, 0.5F);
		assertEquals(0.46, runtime.stacks(momentum()), 1e-9);

		MeleePlan.resolve(juggernaut(), runtime, null, null, 4.0, false, 0, 0.5F);
		assertEquals(0.92, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void aHitThatLandedNothingEarnsNothing() {
		PlayerRuntime runtime = loaded(10);
		OnslaughtAbility.fire(juggernaut(), runtime, 0);

		// A shielded full swing took no damage: it earns nothing even with a crit roll handed in.
		MeleePlan.HitPlan plan = MeleePlan.planHit(juggernaut(), runtime, null, null, 0.0, false, 0, 0.05F);

		assertFalse(plan.bump());
		assertEquals(0.0, plan.priceOnslaught(), 1e-9);
		assertEquals(CritRoll.Verdict.NONE, plan.dice().verdict());
		assertEquals(CritRoll.Movement.NONE, plan.dice().movement());
		assertEquals(1.0, plan.combined(), 1e-9);
	}

	@Test
	void aHitThatLandedNothingSpendsNothing() {
		PlayerRuntime runtime = loaded(10);
		OnslaughtAbility.fire(juggernaut(), runtime, 0);

		MeleePlan.Landed landed = MeleePlan.resolve(juggernaut(), runtime, null, null, 0.0, false, 0, 0.5F);

		// Nothing earned, nothing spent: the bar and the window both wait for a hit that lands.
		assertEquals(CritRoll.Verdict.NONE, landed.verdict());
		assertEquals(1.0, landed.combined(), 1e-9);
		assertEquals(10.0, runtime.stacks(momentum()), 1e-9);
		assertEquals(OnslaughtAbility.WINDOW_TICKS * 50L,
				runtime.state(0).lane(Lane.ONSLAUGHT).windowRemainingMs());
	}

	@Test
	void aBlockedHitChangesNothingOnTheRotateLane() {
		PlayerRuntime gladius = inStanceAt(RotateAbility.Stance.GLADIUS, LegionaryRank.OPTIO_AT);

		MeleePlan.resolve(legionary(), gladius, null, null, 0.0, false, 0, 0.5F);
		assertEquals(RotateAbility.Stance.GLADIUS, gladius.state(0).stance());
		assertEquals(0, gladius.state(0).lane(Lane.ROTATE).windowRemainingMs());
	}

	@Test
	void aShieldedHitLeavesTheOnslaughtPriceForTheNextLandedHit() {
		PlayerRuntime runtime = loaded(10);
		OnslaughtAbility.fire(juggernaut(), runtime, 0);

		MeleePlan.resolve(juggernaut(), runtime, null, null, 0.0, false, 0, 0.5F);
		assertEquals(10.0, runtime.stacks(momentum()), 1e-9);

		// The next hit that lands pays by its damage: 4 damage costs 1.058 through both mults.
		MeleePlan.HitPlan plan = MeleePlan.planHit(juggernaut(), runtime, null, null, 4.0, false, 0, 0.5F);
		assertEquals(1.058, plan.priceOnslaught(), 1e-6);
		MeleePlan.resolve(juggernaut(), runtime, null, null, 4.0, false, 0, 0.5F);
		assertEquals(8.942, runtime.stacks(momentum()), 1e-6);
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

		assertEquals(0.345, attacker.stacks(momentum()), 1e-9);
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

		// 100 damage through Burden deals 115: at 1 stack per 10 damage, 11.5 stacks in one hit.
		assertEquals(11.5, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void nearZeroDamageEarnsNearZeroWithNoMinimum() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.resolve(juggernaut(), runtime, null, null, 0.01, false, 0, 0.5F);

		assertEquals(0.00115, runtime.stacks(momentum()), 1e-6);
	}

	@Test
	void critBonusDamageCountsTowardTheGain() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.resolve(juggernaut(), runtime, null, null, 4.0, false, 0, 0.05F);

		// 4 damage at Burden x1.15 and the x1.25 crit deals 5.75: 0.575 stacks.
		assertEquals(0.575, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void killingBlowGainsByPoolLost() {
		PlayerRuntime runtime = new PlayerRuntime();

		// Basis is the saved pool (1 health + 10 absorption), not the full hit.
		MeleePlan.resolve(juggernaut(), runtime, null, null, 11.0, true, 0, 0.5F);

		assertEquals(1.1, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void killingBlowInsideOnslaughtPaysByPoolLost() {
		PlayerRuntime runtime = loaded(10);
		OnslaughtAbility.fire(juggernaut(), runtime, 0);

		MeleePlan.resolve(juggernaut(), runtime, null, null, 11.0, true, 0, 0.5F);

		// 11 pool at 1 stack per 5 damage pays 2.2; the window lives on the rest.
		assertEquals(7.8, runtime.stacks(momentum()), 1e-9);
		assertTrue(runtime.state(0).lane(Lane.ONSLAUGHT).windowRemainingMs() > 0);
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
	void aKillWithNoSavedPoolGainsPaysAndBanksNothing() {
		PlayerRuntime juggernaut = new PlayerRuntime();
		MeleePlan.Landed kill = MeleePlan.resolve(juggernaut(), juggernaut, null, null, 0.0, true, 0, 0.05F);
		assertEquals(CritRoll.Verdict.NONE, kill.verdict());
		assertEquals(0.0, juggernaut.stacks(momentum()), 1e-9);

		// Inside a live Onslaught window the no-pool kill still pays nothing and the window waits.
		PlayerRuntime windowed = loaded(10);
		OnslaughtAbility.fire(juggernaut(), windowed, 0);
		MeleePlan.Landed priced = MeleePlan.resolve(juggernaut(), windowed, null, null, 0.0, true, 0, 0.5F);
		assertEquals(CritRoll.Verdict.NONE, priced.verdict());
		assertEquals(10.0, windowed.stacks(momentum()), 1e-9);
		assertTrue(windowed.state(0).lane(Lane.ONSLAUGHT).windowRemainingMs() > 0);

		PlayerRuntime gambler = new PlayerRuntime();
		MeleePlan.Landed banked = MeleePlan.resolve(gambler(), gambler, null, null, 0.0, true, 0, 0.5F);
		assertEquals(CritRoll.Verdict.NONE, banked.verdict());
		assertEquals(0.0, gambler.state(0).hotHand(), 1e-9);
	}

	@Test
	void classlessAndBarlessHitsFeedNoBar() {
		// The routing the deleted generic feed pinned: no class, and a class with no
		// on-hit-dealt bar, both feed nothing and price nothing.
		PlayerRuntime classless = new PlayerRuntime();
		MeleePlan.HitPlan plan = MeleePlan.planHit(null, classless, null, null, 4.0, false, 0, 0.5F);
		assertEquals(0.0, plan.gain(), 1e-9);
		assertEquals(0.0, plan.priceOnslaught(), 1e-9);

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
