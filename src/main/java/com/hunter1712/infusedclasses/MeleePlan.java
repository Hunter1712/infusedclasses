package com.hunter1712.infusedclasses;

import java.util.function.Supplier;

/**
 * Melee plan decisions: what one melee hit earns and settles, decided from definitions,
 * transient state and what the hit took. The decision half peeks; {@link #resolve} then
 * settles the runtime movements and hands the entry exactly what to land. The server
 * entry maps, adapters apply; this owns every ability-id check the hook needs, so the
 * entry never compares ability ids to gate rewards. The victim runtime arrives lazily: a
 * victim without a runtime to move costs no transient state.
 */
public final class MeleePlan {
	private MeleePlan() {
	}

	/** Outgoing mult sharing one Impetus peek: the plan peeks once, the spend decision and the mult read the same answer. */
	private static double dealWithImpetus(ClassDefinition atkDef, PlayerRuntime.State state, boolean impetus) {
		if (atkDef == null || state == null || !atkDef.hasAbility(ClassRegistry.ROTATE_ABILITY)) {
			return 1.0;
		}
		double base = RotateAbility.dealMult(state.stance());
		double flip = impetus ? RotateAbility.SWITCH_DEAL_MULT : 1.0;
		return base * flip;
	}

	/** The attacker's always-on chassis deal mult: 1.0 without a class or a row. */
	private static double chassisDeal(ClassDefinition atkDef) {
		return atkDef == null ? 1.0 : atkDef.chassisDealMult();
	}

	/** Incoming melee multiplier for a victim: the stance take mult times the live Testudo flip catch, 1.0 for anyone else. */
	public static double takeFor(ClassDefinition victimDef, Supplier<PlayerRuntime> runtime, long now) {
		if (victimDef == null || !victimDef.hasAbility(ClassRegistry.ROTATE_ABILITY)) {
			return 1.0;
		}
		PlayerRuntime.State state = runtime.get().state(now);
		double base = RotateAbility.takeMult(state.stance());
		double flip = state.flipTarget() == RotateAbility.Stance.SCUTUM ? RotateAbility.SWITCH_TAKE_MULT : 1.0;
		return base * flip;
	}

	/** The attacker's Momentum bar, 0 without an attacker runtime or a bar to read. */
	private static double momentumStacks(ClassDefinition atkDef, PlayerRuntime atkRuntime) {
		ConditionalPassive momentum = atkDef == null ? null : atkDef.passiveForTrigger(Trigger.ON_HIT_DEALT);
		return momentum == null || atkRuntime == null ? 0.0 : atkRuntime.stacks(momentum);
	}

	/**
	 * What one melee hit earns and settles, decided in field order: the stack gain (bars
	 * feed only outside an Onslaught window, by damage dealt), the Onslaught price
	 * (by damage dealt), the Hot Hand bank (by damage dealt), the Impetus spend, then
	 * the chassis, stance, wheel, oath and window mults. The Onslaught mult pays on any
	 * hit inside its window. Resolving applies the movements in the same order and
	 * returns the stamped verdict and combined mult to land. One-shot flags are peeked
	 * here and consumed there, at the same {@code now}. A hit that dealt no damage (a
	 * raised shield ate it, or a kill with no saved pool) earns nothing: it reads no
	 * state, materialises no victim runtime and draws no verdict, so nothing settles.
	 */
	public record HitPlan(boolean bump, double gain, double priceOnslaught, double bank,
			boolean impetusPending, double deal, double take, double combined, CritRoll.Result dice) {
		/** The plan of a hit that earned nothing: no peek, no verdict, neutral mults. */
		static HitPlan none() {
			return new HitPlan(false, 0.0, 0.0, 0.0, false, 1.0, 1.0, 1.0, CritRoll.Result.NONE);
		}
	}

	/** What one resolved hit returns: the verdict to cue and the combined mult to settle. */
	public record Landed(CritRoll.Verdict verdict, double combined) {
	}

	/**
	 * Full hit decision from definitions, transient state and the hit's damage basis, the
	 * caller's roll included. The pure half: peeks only, settles nothing. The basis is
	 * the adapter's landed estimate on a normal hit, or the saved pool on a killing
	 * blow; a basis of zero — a fully blocked hit, or a kill with no saved pool —
	 * returns the empty plan before any read that costs state, so a shield neither
	 * earns nor spends. Victim parts are 1.0 without a victim; a missing class reads
	 * the universal crit rule. Every landed hit rolls for every class, classless
	 * included. The stamped mults price what the settle lands, not this reported basis.
	 */
	static HitPlan planHit(ClassDefinition atkDef, PlayerRuntime atkRuntime, ClassDefinition victimDef,
			Supplier<PlayerRuntime> victimRuntime, double basis, boolean lethal, long now, float roll) {
		if (basis <= 0) {
			return HitPlan.none();
		}
		PlayerRuntime.State state = atkRuntime == null ? null : atkRuntime.state(now);
		double stacks = momentumStacks(atkDef, atkRuntime);
		boolean onslaughtLive = OnslaughtAbility.windowLive(state);
		// No bar feeds while the ultimate is live: the hit pays instead of earning.
		boolean bump = !onslaughtLive;
		boolean impetus = atkDef != null && atkDef.hasAbility(ClassRegistry.ROTATE_ABILITY)
				&& state != null && state.impetusPending();
		double deal = chassisDeal(atkDef) * dealWithImpetus(atkDef, state, impetus)
				* RouletteAbility.dealMult(state) * AequilibriumAbility.dealMult(state)
				* OnslaughtAbility.dealMult(state, stacks);
		double take = victimDef == null || victimRuntime == null ? 1.0 : takeFor(victimDef, victimRuntime, now);
		CritRule rule = atkDef == null ? CritRule.universal() : atkDef.critRule();
		boolean allIn = state != null && state.lane(Lane.ALL_IN).windowRemainingMs() > 0;
		CritRoll.Result dice = CritRoll.roll(rule, state == null ? 0.0 : state.hotHand(), roll, allIn);
		double combined = deal * take * dice.mult();
		// Earnings follow damage dealt: a normal hit scales its landed estimate by the
		// combined mult so bonus damage counts; a killing blow earns by its pool lost.
		double dealt = lethal ? basis : basis * combined;
		double priceOnslaught = OnslaughtAbility.liveFor(state, stacks)
				? dealt / OnslaughtAbility.DAMAGE_PER_STACK : 0.0;
		return new HitPlan(bump, dealt / Momentum.DAMAGE_PER_STACK, priceOnslaught,
				dealt / CritRule.DAMAGE_PER_POINT, impetus, deal, take, combined, dice);
	}

	/**
	 * Decision and settle in one: plans the hit through {@link #planHit} and settles the
	 * runtime movements in the plan's field order — the stack bump, the dice movement,
	 * the Impetus spend, then the Onslaught price — all at the same {@code now} the plan
	 * peeked them. Returns the crit verdict to cue and the combined mult to settle. The
	 * one seam between the plan and the entry, so nothing lands a hit that was not
	 * resolved. A hit that took no damage resolves the empty plan and moves nothing.
	 */
	public static Landed resolve(ClassDefinition atkDef, PlayerRuntime atkRuntime, ClassDefinition victimDef,
			Supplier<PlayerRuntime> victimRuntime, double basis, boolean lethal, long now, float roll) {
		HitPlan plan = planHit(atkDef, atkRuntime, victimDef, victimRuntime, basis, lethal, now, roll);
		settle(atkRuntime, atkDef, plan, now);
		return new Landed(plan.dice().verdict(), plan.combined());
	}

	/** Settles the plan's movements in field order; the entry lands nothing the plan did not stamp. */
	private static void settle(PlayerRuntime runtime, ClassDefinition def, HitPlan plan, long now) {
		if (runtime == null || plan == null) {
			return;
		}
		if (plan.bump()) {
			// Feeds the plan's damage-based gain exactly, so the settle cannot
			// bump what the plan did not earn.
			feedMomentum(runtime, def, plan.gain(), now);
		}
		switch (plan.dice().movement()) {
			// A non-crit banks Hot Hand points by damage dealt; a crit resets.
			case BUMP -> runtime.bumpHotHand(plan.bank(),
					now, def == null ? 0.0 : def.critRule().hotHandCap());
			case RESET -> runtime.resetHotHand();
			case NONE -> {
			}
		}
		if (plan.impetusPending()) {
			runtime.consumeBonus(Lane.ROTATE, now);
		}
		if (plan.priceOnslaught() > 0) {
			spendOnslaught(runtime, def, plan.priceOnslaught());
		}
	}

	/** The bar's gain: the plan's damage-based amount fed exactly to the on-hit-dealt bar. */
	private static void feedMomentum(PlayerRuntime runtime, ClassDefinition def, double gain, long now) {
		ConditionalPassive momentum = def == null ? null : def.passiveForTrigger(Trigger.ON_HIT_DEALT);
		if (momentum != null) {
			runtime.feedStacks(momentum, gain, now);
		}
	}

	/**
	 * The Onslaught price: the plan's damage-based amount per landed hit, and a bar
	 * reaching empty ends the window there — the ultimate lasts the bar and the window,
	 * whichever empties first.
	 */
	private static void spendOnslaught(PlayerRuntime runtime, ClassDefinition def, double price) {
		ConditionalPassive momentum = def == null ? null : def.passiveForTrigger(Trigger.ON_HIT_DEALT);
		if (momentum == null) {
			return;
		}
		runtime.spendStacks(momentum, price);
		OnslaughtAbility.endIfDrained(runtime, momentum);
	}
}
