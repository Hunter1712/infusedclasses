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

	/** A Juggernaut with the given full-swing hits already fed, at the given clock. */
	private static PlayerRuntime loaded(int stacks) {
		PlayerRuntime runtime = new PlayerRuntime();
		for (int i = 0; i < stacks; i++) {
			runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, 0, 1.0F);
		}
		return runtime;
	}

	private static PlayerRuntime inStance(RotateAbility.Stance stance) {
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.rotate(0, stance);
		return runtime;
	}

	/** The plan's deal mult at full charge with a normal roll: the read production actually uses. */
	private static double dealOf(ClassDefinition def, PlayerRuntime runtime, long now) {
		return MeleePlan.planHit(def, runtime, null, null, 1.0F, 1.0F, now, 0.5F).deal();
	}

	@Test
	void dealMultIsChassisTimesStanceForEveryoneElseOne() {
		PlayerRuntime scutum = inStance(RotateAbility.Stance.SCUTUM);
		PlayerRuntime gladius = inStance(RotateAbility.Stance.GLADIUS);

		assertEquals(0.9, dealOf(legionary(), scutum, 0));
		assertEquals(RotateAbility.GLADIUS_DEAL_MULT, dealOf(legionary(), gladius, 10_000));
		assertEquals(Burden.DEAL_MULT, dealOf(juggernaut(), scutum, 0));
		assertEquals(1.0, dealOf(null, scutum, 0));
	}

	@Test
	void burdenDealsItsMultOnAnyCharge() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.HitPlan spam = MeleePlan.planHit(juggernaut(), runtime, null, null, 0.5F, 1.0F, 0, 0.5F);

		assertEquals(Burden.DEAL_MULT, spam.deal(), 1e-9);
		assertEquals(Burden.DEAL_MULT, spam.combined(), 1e-9);
	}

	@Test
	void impetusFlipMultipliesDealAtAnyChargeAndSpendsOnce() {
		PlayerRuntime gladius = inStance(RotateAbility.Stance.GLADIUS);

		assertEquals(RotateAbility.GLADIUS_DEAL_MULT * RotateAbility.SWITCH_DEAL_MULT,
				dealOf(legionary(), gladius, 0), 1e-9);

		MeleePlan.HitPlan plan = MeleePlan.planHit(legionary(), gladius, null, null, 0.5F, 1.0F, 0, 0.5F);

		// Any charge: spam still sees the flip buff. The Legionary carries no bar, so
		// the bump settles nothing; the flip spend is what lands.
		assertTrue(plan.impetusPending());
		assertTrue(plan.bump());
		MeleePlan.resolve(legionary(), gladius, null, null, 0.5F, 1.0F, 0, 0.5F);
		assertFalse(gladius.state(0).impetusPending());
		assertEquals(RotateAbility.GLADIUS_DEAL_MULT, dealOf(legionary(), gladius, 0), 1e-9);
	}

	@Test
	void impetusBuffExpiresUnspent() {
		PlayerRuntime gladius = inStance(RotateAbility.Stance.GLADIUS);

		assertEquals(RotateAbility.GLADIUS_DEAL_MULT * RotateAbility.SWITCH_DEAL_MULT,
				dealOf(legionary(), gladius, RotateAbility.SWITCH_DEAL_MS - 1), 1e-9);
		assertEquals(RotateAbility.GLADIUS_DEAL_MULT,
				dealOf(legionary(), gladius, RotateAbility.SWITCH_DEAL_MS), 1e-9);
	}

	@Test
	void testudoCatchDiscountsTakeThenExpires() {
		PlayerRuntime scutum = inStance(RotateAbility.Stance.SCUTUM);

		assertEquals(0.85, MeleePlan.takeFor(legionary(), () -> scutum, 0), 1e-9);
		assertEquals(0.85, MeleePlan.takeFor(legionary(), () -> scutum, RotateAbility.SWITCH_TAKE_MS - 1), 1e-9);
		assertEquals(1.0, MeleePlan.takeFor(legionary(), () -> scutum, RotateAbility.SWITCH_TAKE_MS), 1e-9);
	}

	@Test
	void takeMultIsStanceForLegionariesOneForEveryoneElse() {
		PlayerRuntime gladius = inStance(RotateAbility.Stance.GLADIUS);

		assertEquals(1.2, MeleePlan.takeFor(legionary(), () -> gladius, 10_000));
		assertEquals(1.0, MeleePlan.takeFor(juggernaut(), () -> gladius, 0));
		assertEquals(1.0, MeleePlan.takeFor(null, () -> gladius, 0));
	}

	@Test
	void aequilibriumWindowStacksItsMultOnTheStance() {
		PlayerRuntime scutum = new PlayerRuntime();
		AequilibriumAbility.fire(legionary(), scutum, 0);

		// The oath adds a deal mult on top: the stance tradeoff stays underneath.
		assertEquals(0.9 * AequilibriumAbility.DEAL_MULT, dealOf(legionary(), scutum, 0), 1e-9);
		assertEquals(1.0, MeleePlan.takeFor(legionary(), () -> scutum, 0), 1e-9);
		// Expiry drops it back to the stance alone.
		assertEquals(0.9, dealOf(legionary(), scutum, AequilibriumAbility.WINDOW_TICKS * 50L), 1e-9);
	}

	@Test
	void planHitNamesTheCombinedMults() {
		PlayerRuntime attacker = inStance(RotateAbility.Stance.GLADIUS);
		PlayerRuntime victim = inStance(RotateAbility.Stance.SCUTUM);

		MeleePlan.HitPlan peak = MeleePlan.planHit(legionary(), attacker, legionary(), () -> victim, 1.0F, 1.0F, 0, 0.5F);

		double deal = RotateAbility.GLADIUS_DEAL_MULT * RotateAbility.SWITCH_DEAL_MULT;
		assertEquals(deal, peak.deal(), 1e-9);
		assertEquals(0.85, peak.take(), 1e-9);
		assertEquals(CritRoll.Verdict.NORMAL, peak.dice().verdict());
		assertEquals(deal * 0.85, peak.combined(), 1e-9);
	}

	@Test
	void planHitBumpsOutsideTheWindowAtAnyChargeAndPricesNothingThere() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.HitPlan full = MeleePlan.planHit(juggernaut(), runtime, null, null, 1.0F, 1.0F, 0, 0.5F);
		MeleePlan.HitPlan spam = MeleePlan.planHit(juggernaut(), runtime, null, null, 0.5F, 1.0F, 0, 0.5F);

		// Part gain: both bump; the feed amount is the settle's charge scaling, not the plan's.
		assertTrue(full.bump());
		assertTrue(spam.bump());
		assertEquals(0.0, full.priceOnslaught(), 1e-9);
		assertEquals(0.0, spam.priceOnslaught(), 1e-9);
	}

	@Test
	void planNamesTheDiceVerdictAndFoldsItIntoTheCombinedMult() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.HitPlan crit = MeleePlan.planHit(juggernaut(), runtime, null, null, 1.0F, 1.0F, 0, 0.05F);
		MeleePlan.HitPlan normal = MeleePlan.planHit(juggernaut(), runtime, null, null, 1.0F, 1.0F, 0, 0.5F);

		// The universal rule: a crit at x1.25 folds into the swing's chassis mult.
		assertEquals(CritRoll.Verdict.CRIT, crit.dice().verdict());
		assertEquals(1.25, crit.dice().mult(), 1e-9);
		assertEquals(Burden.DEAL_MULT * 1.25, crit.combined(), 1e-9);
		assertEquals(CritRoll.Verdict.NORMAL, normal.dice().verdict());
		assertEquals(Burden.DEAL_MULT, normal.combined(), 1e-9);
	}

	@Test
	void diceFoldsMultiplicativelyWithStance() {
		PlayerRuntime scutum = inStance(RotateAbility.Stance.SCUTUM);

		MeleePlan.HitPlan plan = MeleePlan.planHit(legionary(), scutum, null, null, 1.0F, 1.0F, 0, 0.05F);

		// Scutum x0.9 combined with the x1.25 crit: the mults multiply, none replaces another.
		assertEquals(0.9, plan.deal(), 1e-9);
		assertEquals(0.9 * 1.25, plan.combined(), 1e-9);
	}

	@Test
	void wheelOutcomeMultRidesThePlanWhileLive() {
		PlayerRuntime runtime = new PlayerRuntime();
		RouletteAbility.fire(gambler(), runtime, 0, 0.0F); // Edge: dealt x1.25

		MeleePlan.HitPlan plan = MeleePlan.planHit(gambler(), runtime, null, null, 1.0F, 1.0F, 0, 0.5F);

		assertEquals(RouletteAbility.EDGE_MULT, plan.deal(), 1e-9);
		assertEquals(RouletteAbility.EDGE_MULT, plan.combined(), 1e-9);
	}

	@Test
	void aWeakHitRollsAtUnchangedChances() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.HitPlan spam = MeleePlan.planHit(gambler(), runtime, null, null, 0.5F, 1.0F, 0, 0.0F);

		assertEquals(CritRoll.Verdict.BETRAYAL, spam.dice().verdict());
		assertEquals(0.5, spam.dice().mult(), 1e-9);
		assertEquals(CritRoll.Movement.BUMP, spam.dice().movement());
	}

	@Test
	void classlessHitSettlesTheUniversalCritOnly() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.HitPlan crit = MeleePlan.planHit(null, runtime, null, null, 1.0F, 1.0F, 0, 0.05F);

		assertEquals(CritRoll.Verdict.CRIT, crit.dice().verdict());
		assertEquals(1.25, crit.combined(), 1e-9);
		assertEquals(CritRoll.Movement.NONE, crit.dice().movement());
		// Settling a classless hit touches no stacks, no lanes, no Hot Hand.
		MeleePlan.Landed landed = MeleePlan.resolve(null, runtime, null, null, 1.0F, 1.0F, 0, 0.05F);
		assertEquals(CritRoll.Verdict.CRIT, landed.verdict());
		assertEquals(0.0, runtime.state(0).hotHand(), 1e-9);
	}

	@Test
	void aNullAttackerRuntimeSettlesLikeAClasslessOne() {
		// The C5 shape: classless hits never materialise a runtime, so the plan and the
		// settle both read null as "no abilities to move" and still roll the universal dice.
		MeleePlan.Landed landed = MeleePlan.resolve(null, null, null, null, 1.0F, 1.0F, 0, 0.05F);

		assertEquals(CritRoll.Verdict.CRIT, landed.verdict());
		assertEquals(1.25, landed.combined(), 1e-9);
	}

	@Test
	void settleAppliesTheDiceMovement() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.resolve(gambler(), runtime, null, null, 1.0F, 1.0F, 0, 0.5F);
		MeleePlan.resolve(gambler(), runtime, null, null, 1.0F, 1.0F, 0, 0.5F);
		assertEquals(2.0, runtime.state(0).hotHand(), 1e-9);

		MeleePlan.resolve(gambler(), runtime, null, null, 1.0F, 1.0F, 0, 0.1F);
		assertEquals(0.0, runtime.state(0).hotHand(), 1e-9);

		// Betrayal counts as a non-crit: the bad roll still loads the pocket.
		MeleePlan.Landed betrayal = MeleePlan.resolve(gambler(), runtime, null, null, 1.0F, 1.0F, 0, 0.01F);
		assertEquals(CritRoll.Verdict.BETRAYAL, betrayal.verdict());
		assertEquals(0.5, betrayal.combined(), 1e-9);
		assertEquals(1.0, runtime.state(0).hotHand(), 1e-9);

		// Part gain: a weak non-crit banks points equal to its charge, not a whole point.
		PlayerRuntime weak = new PlayerRuntime();
		MeleePlan.resolve(gambler(), weak, null, null, 0.65F, 1.0F, 0, 0.5F);
		assertEquals(0.65, weak.state(0).hotHand(), 1e-6);
	}

	@Test
	void onslaughtPricesTheChargeAndSpendsTwo() {
		PlayerRuntime runtime = loaded(10);
		assertTrue(OnslaughtAbility.fire(juggernaut(), runtime, 0).fired());

		MeleePlan.HitPlan plan = MeleePlan.planHit(juggernaut(), runtime, null, null, 1.0F, 1.0F, 0, 0.5F);

		assertFalse(plan.bump(), "no bar feeds while the window is live");
		assertEquals(2.0, plan.priceOnslaught(), 1e-9);
		assertEquals(Burden.DEAL_MULT * OnslaughtAbility.DEAL_MULT, plan.deal(), 1e-9);
		MeleePlan.resolve(juggernaut(), runtime, null, null, 1.0F, 1.0F, 0, 0.5F);
		assertEquals(8.0, runtime.stacks(momentum()), 1e-9);
		assertTrue(runtime.state(0).lane(Lane.ONSLAUGHT).windowRemainingMs() > 0);
	}

	@Test
	void onslaughtMultFoldsIntoTheCombinedWithTheDice() {
		PlayerRuntime runtime = loaded(10);
		OnslaughtAbility.fire(juggernaut(), runtime, 0);

		MeleePlan.HitPlan plan = MeleePlan.planHit(juggernaut(), runtime, null, null, 1.0F, 1.0F, 0, 0.05F);

		// Window mult and dice both fold into the settled mult; the bar still pays two.
		assertEquals(CritRoll.Verdict.CRIT, plan.dice().verdict());
		assertEquals(1.25, plan.dice().mult(), 1e-9);
		assertEquals(Burden.DEAL_MULT * OnslaughtAbility.DEAL_MULT, plan.deal(), 1e-9);
		MeleePlan.Landed landed = MeleePlan.resolve(juggernaut(), runtime, null, null, 1.0F, 1.0F, 0, 0.05F);
		assertEquals(Burden.DEAL_MULT * OnslaughtAbility.DEAL_MULT * 1.25, landed.combined(), 1e-9);
		assertEquals(8.0, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void aWeakHitInsideTheWindowPaysTheMultAndPricesByCharge() {
		PlayerRuntime runtime = loaded(10);
		OnslaughtAbility.fire(juggernaut(), runtime, 0);

		MeleePlan.HitPlan plan = MeleePlan.planHit(juggernaut(), runtime, null, null, 0.5F, 1.0F, 0, 0.5F);
		assertEquals(Burden.DEAL_MULT * OnslaughtAbility.DEAL_MULT, plan.deal(), 1e-9);
		// Part gain: a half-charge hit prices half of the full 2.
		assertEquals(1.0, plan.priceOnslaught(), 1e-9);

		MeleePlan.resolve(juggernaut(), runtime, null, null, 0.5F, 1.0F, 0, 0.5F);
		assertEquals(9.0, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void theEmptyBarEndsTheWindowAndTheNextHitFeedsAgain() {
		PlayerRuntime runtime = loaded(10);
		OnslaughtAbility.fire(juggernaut(), runtime, 0);

		for (int i = 0; i < 5; i++) {
			MeleePlan.resolve(juggernaut(), runtime, null, null, 1.0F, 1.0F, 0, 0.5F);
		}
		assertEquals(0.0, runtime.stacks(momentum()), 1e-9);
		assertEquals(0, runtime.state(0).lane(Lane.ONSLAUGHT).windowRemainingMs());
		assertEquals(Lane.ONSLAUGHT.cooldownMs(), runtime.state(0).laneRemaining(Lane.ONSLAUGHT));

		// The window is over: the next full swing earns again, with no window mult.
		MeleePlan.Landed after = MeleePlan.resolve(juggernaut(), runtime, null, null, 1.0F, 1.0F, 0, 0.5F);
		assertEquals(Burden.DEAL_MULT, after.combined(), 1e-9);
		assertEquals(1.0, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void aWeakLandedHitRollsAndFeedsByCharge() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.Landed landed = MeleePlan.resolve(juggernaut(), runtime, null, null, 0.5F, 1.0F, 0, 0.5F);

		// The Burden chassis pays on any charge; the feed is half, not nothing.
		assertEquals(CritRoll.Verdict.NORMAL, landed.verdict());
		assertEquals(Burden.DEAL_MULT, landed.combined(), 1e-9);
		assertEquals(0.5, runtime.stacks(momentum()), 1e-6);
	}

	@Test
	void flipLandedAfterTheHitStaysPending() {
		PlayerRuntime runtime = new PlayerRuntime();
		MeleePlan.HitPlan plan = MeleePlan.planHit(legionary(), runtime, null, null, 1.0F, 1.0F, 0, 0.5F);
		// The hit resolves before the flip lands: it saw nothing, so it spends nothing.
		MeleePlan.resolve(legionary(), runtime, null, null, 1.0F, 1.0F, 0, 0.5F);
		runtime.rotate(0, RotateAbility.Stance.GLADIUS);

		assertFalse(plan.impetusPending());
		assertTrue(runtime.state(0).impetusPending());
	}

	@Test
	void resolveBumpsByCharge() {
		PlayerRuntime runtime = new PlayerRuntime();

		MeleePlan.resolve(juggernaut(), runtime, null, null, 0.5F, 1.0F, 0, 0.5F);
		assertEquals(0.5, runtime.stacks(momentum()), 1e-6);

		MeleePlan.resolve(juggernaut(), runtime, null, null, 1.0F, 1.0F, 0, 0.5F);
		assertEquals(1.5, runtime.stacks(momentum()), 1e-6);
	}

	@Test
	void aHitThatLandedNothingEarnsNothing() {
		PlayerRuntime runtime = loaded(10);
		OnslaughtAbility.fire(juggernaut(), runtime, 0);

		// A shielded full swing took no damage: it earns nothing even with a crit roll handed in.
		MeleePlan.HitPlan plan = MeleePlan.planHit(juggernaut(), runtime, null, null, 1.0F, 0.0F, 0, 0.05F);

		assertFalse(plan.bump());
		assertFalse(plan.impetusPending());
		assertEquals(0.0, plan.priceOnslaught(), 1e-9);
		assertEquals(CritRoll.Verdict.NONE, plan.dice().verdict());
		assertEquals(CritRoll.Movement.NONE, plan.dice().movement());
		assertEquals(1.0, plan.combined(), 1e-9);
	}

	@Test
	void aHitThatLandedNothingSpendsNothing() {
		PlayerRuntime runtime = loaded(10);
		OnslaughtAbility.fire(juggernaut(), runtime, 0);

		MeleePlan.Landed landed = MeleePlan.resolve(juggernaut(), runtime, null, null, 1.0F, 0.0F, 0, 0.5F);

		// Nothing earned, nothing spent: the bar and the window both wait for a hit that lands.
		assertEquals(CritRoll.Verdict.NONE, landed.verdict());
		assertEquals(1.0, landed.combined(), 1e-9);
		assertEquals(10.0, runtime.stacks(momentum()), 1e-9);
		assertEquals(OnslaughtAbility.WINDOW_TICKS * 50L,
				runtime.state(0).lane(Lane.ONSLAUGHT).windowRemainingMs());
	}

	@Test
	void aBlockedHitLeavesTheImpetusPending() {
		PlayerRuntime gladius = inStance(RotateAbility.Stance.GLADIUS);

		MeleePlan.resolve(legionary(), gladius, null, null, 1.0F, 0.0F, 0, 0.5F);
		assertTrue(gladius.state(0).impetusPending());

		// The flip is a one-shot: the next hit that lands spends it.
		MeleePlan.resolve(legionary(), gladius, null, null, 1.0F, 4.0F, 0, 0.5F);
		assertFalse(gladius.state(0).impetusPending());
	}

	@Test
	void aShieldedHitLeavesTheOnslaughtPriceForTheNextLandedHit() {
		PlayerRuntime runtime = loaded(10);
		OnslaughtAbility.fire(juggernaut(), runtime, 0);

		MeleePlan.resolve(juggernaut(), runtime, null, null, 1.0F, 0.0F, 0, 0.5F);
		assertEquals(10.0, runtime.stacks(momentum()), 1e-9);

		// The next swing that lands pays normally: the price still takes two.
		MeleePlan.HitPlan plan = MeleePlan.planHit(juggernaut(), runtime, null, null, 1.0F, 2.0F, 0, 0.5F);
		assertEquals(2.0, plan.priceOnslaught(), 1e-9);
		MeleePlan.resolve(juggernaut(), runtime, null, null, 1.0F, 2.0F, 0, 0.5F);
		assertEquals(8.0, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void aBlockedHitMaterialisesNoVictimRuntime() {
		PlayerRuntime runtime = new PlayerRuntime();
		Supplier<PlayerRuntime> victim = () -> {
			throw new AssertionError("victim runtime materialised");
		};

		MeleePlan.HitPlan plan = MeleePlan.planHit(juggernaut(), runtime, legionary(), victim, 1.0F, 0.0F, 0, 0.5F);

		assertEquals(1.0, plan.take(), 1e-9);
	}

	@Test
	void beingHitLeavesTheVictimsBarAlone() {
		// No taken feed (ADR-0037): a landed attacker hit moves only the attacker's bar.
		// The victim's take reads 1.0 for a Juggernaut without touching its runtime.
		PlayerRuntime attacker = new PlayerRuntime();
		PlayerRuntime victim = new PlayerRuntime();

		MeleePlan.resolve(juggernaut(), attacker, juggernaut(), () -> victim, 1.0F, 3.0F, 0, 0.5F);

		assertEquals(1.0, attacker.stacks(momentum()), 1e-9);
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

		MeleePlan.resolve(juggernaut(), runtime, legionary(), victim, 1.0F, 0.0F, 0, 0.5F);

		assertFalse(materialised[0]);
	}
}
