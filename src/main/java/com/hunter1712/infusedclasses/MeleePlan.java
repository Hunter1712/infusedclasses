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

	/** Outgoing stance mult at the attacker's current rank: 1.0 for anyone who is not a Legionary. */
	private static double stanceDeal(ClassDefinition atkDef, PlayerRuntime.State state) {
		if (atkDef == null || state == null || !atkDef.hasAbility(ClassRegistry.ROTATE_ABILITY)) {
			return 1.0;
		}
		return RotateAbility.dealMult(state.stance(), LegionaryRank.forPoints(state.rankPoints()));
	}

	/** The attacker's always-on chassis deal mult: 1.0 without a class or a row. */
	private static double chassisDeal(ClassDefinition atkDef) {
		return atkDef == null ? 1.0 : atkDef.chassisDealMult();
	}

	/** Incoming melee multiplier for a victim: the stance take mult at the victim's rank, 1.0 for anyone else. */
	public static double takeFor(ClassDefinition victimDef, Supplier<PlayerRuntime> runtime, long now) {
		if (victimDef == null || !victimDef.hasAbility(ClassRegistry.ROTATE_ABILITY)) {
			return 1.0;
		}
		PlayerRuntime.State state = runtime.get().state(now);
		return RotateAbility.takeMult(state.stance(), LegionaryRank.forPoints(state.rankPoints()));
	}

	/** The attacker's one on-hit-dealt bar, null without a class or a bar to read. */
	private static ConditionalPassive momentumBar(ClassDefinition atkDef) {
		return atkDef == null ? null : atkDef.passiveForTrigger(Trigger.ON_HIT_DEALT);
	}

	/** Whether the attacker climbs: only the Legionary carries a rank. */
	private static boolean climbsRank(ClassDefinition atkDef) {
		return atkDef != null && atkDef.hasAbility(ClassRegistry.ROTATE_ABILITY);
	}

	/**
	 * What one melee hit earns and settles, decided in field order: the stack gain (bars
	 * feed only outside an Onslaught window, by damage dealt), the Onslaught price
	 * (by damage dealt), the Hot Hand bank (by damage dealt), then the chassis,
	 * stance, wheel, oath and window mults. The Onslaught mult pays on any
	 * hit inside its window. Resolving applies the movements in the same order and
	 * returns the stamped verdict and combined mult to land. Window flags are peeked
	 * here, at the same {@code now}. A hit that dealt no damage (a
	 * raised shield ate it, or a kill with no saved pool) earns nothing: it reads no
	 * state, materialises no victim runtime and draws no verdict, so nothing settles.
	 */
	public record HitPlan(boolean bump, double gain, double priceOnslaught, double bank,
			double deal, double take, double combined, CritRoll.Result dice,
			ConditionalPassive bar, double rankPoints, boolean rankTouch) {
		/** The plan of a hit that earned nothing: no peek, no verdict, neutral mults. */
		static HitPlan none() {
			return new HitPlan(false, 0.0, 0.0, 0.0, 1.0, 1.0, 1.0, CritRoll.Result.NONE, null, 0.0, false);
		}
	}

	/**
	 * What one resolved hit returns: the verdict to cue, the combined mult to settle,
	 * and the rank points this hit banked — 0 when the plan decided no climb, so the
	 * entry never re-derives the plan's rank gate.
	 */
	public record Landed(CritRoll.Verdict verdict, double combined, double bankedRankPoints) {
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
	 * Earnings follow damage dealt (ADR-0040): a normal hit's dealt damage is its
	 * landed estimate scaled by the combined mult, a killing blow's is its pool lost.
	 */
	/** A normal hit's plan: rank points ride the damage dealt itself. */
	static HitPlan planHit(ClassDefinition atkDef, PlayerRuntime atkRuntime, ClassDefinition victimDef,
			Supplier<PlayerRuntime> victimRuntime, double basis, boolean lethal, long now, float roll) {
		return planHit(atkDef, atkRuntime, victimDef, victimRuntime, basis, lethal, now, roll, LegionaryRank.PAYING);
	}

	/** A hit's plan: the hook marks whether the victim pays rank points at all. */
	static HitPlan planHit(ClassDefinition atkDef, PlayerRuntime atkRuntime, ClassDefinition victimDef,
			Supplier<PlayerRuntime> victimRuntime, double basis, boolean lethal, long now, float roll, boolean victimPaysRank) {
		if (basis <= 0) {
			return HitPlan.none();
		}
		PlayerRuntime.State state = atkRuntime == null ? null : atkRuntime.state(now);
		// The one on-hit-dealt bar, resolved once: the peek, the feed and the price spend share it.
		ConditionalPassive bar = momentumBar(atkDef);
		double stacks = bar == null || atkRuntime == null ? 0.0 : atkRuntime.stacks(bar);
		boolean onslaughtLive = OnslaughtAbility.windowLive(state);
		// No bar feeds while the ultimate is live: the hit pays instead of earning.
		boolean bump = !onslaughtLive;
		double deal = chassisDeal(atkDef) * stanceDeal(atkDef, state)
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
		// The gain reads the bar's own earn rate, so copy and behaviour cannot drift apart.
		double gain = bar == null ? 0.0 : dealt * bar.amountFor(Trigger.ON_HIT_DEALT);
		// Rank follows damage dealt like every other earner (ADR-0040): the Legionary
		// banking on a paying victim only; a free victim banks nothing but still
		// restarts the idle grace, because dealing damage is what decay reads.
		double rankPoints = climbsRank(atkDef) && victimPaysRank
				? LegionaryRank.pointsForDamage(dealt) : 0.0;
		boolean rankTouch = climbsRank(atkDef) && dealt > 0;
		return new HitPlan(bump, gain, priceOnslaught,
				dealt / CritRule.DAMAGE_PER_POINT, deal, take, combined, dice, bar, rankPoints, rankTouch);
	}

	/**
	 * Decision and settle in one: plans the hit through {@link #planHit} and settles the
	 * runtime movements in the plan's field order — the stack bump, the dice movement,
	 * the rank bank, then the Onslaught price — all at the same {@code now} the plan
	 * peeked them. Returns the crit verdict to cue and the combined mult to settle. The
	 * one seam between the plan and the entry, so nothing lands a hit that was not
	 * resolved. A hit that took no damage resolves the empty plan and moves nothing.
	 */
	/** A normal hit: rank points ride the damage dealt itself. */
	public static Landed resolve(ClassDefinition atkDef, PlayerRuntime atkRuntime, ClassDefinition victimDef,
			Supplier<PlayerRuntime> victimRuntime, double basis, boolean lethal, long now, float roll) {
		return resolve(atkDef, atkRuntime, victimDef, victimRuntime, basis, lethal, now, roll, LegionaryRank.PAYING);
	}

	/** A hit: the hook marks whether the victim pays rank points at all. */
	public static Landed resolve(ClassDefinition atkDef, PlayerRuntime atkRuntime, ClassDefinition victimDef,
			Supplier<PlayerRuntime> victimRuntime, double basis, boolean lethal, long now, float roll, boolean victimPaysRank) {
		HitPlan plan = planHit(atkDef, atkRuntime, victimDef, victimRuntime, basis, lethal, now, roll, victimPaysRank);
		settle(atkRuntime, atkDef, plan, now);
		return new Landed(plan.dice().verdict(), plan.combined(), plan.rankPoints());
	}

	/** Settles the plan's movements in field order; the entry lands nothing the plan did not stamp. */
	private static void settle(PlayerRuntime runtime, ClassDefinition def, HitPlan plan, long now) {
		if (runtime == null || plan == null) {
			return;
		}
		if (plan.bump() && plan.bar() != null) {
			// Feeds the plan's damage-based gain exactly to the bar the plan resolved,
			// so the settle cannot bump what the plan did not earn.
			runtime.feedStacks(plan.bar(), plan.gain(), now);
		}
		switch (plan.dice().movement()) {
			// A non-crit banks Hot Hand points by damage dealt; a crit resets.
			case BUMP -> runtime.bumpHotHand(plan.bank(),
					now, def == null ? 0.0 : def.critRule().hotHandCap());
			case RESET -> runtime.resetHotHand();
			case NONE -> {
			}
		}
		if (plan.rankPoints() > 0) {
			runtime.addRankPoints(plan.rankPoints(), now);
		} else if (plan.rankTouch()) {
			runtime.touchRank(now);
		}
		if (plan.priceOnslaught() > 0 && plan.bar() != null) {
			// The Onslaught price: the plan's damage-based amount per landed hit, and a
			// bar reaching empty ends the window there — the ultimate lasts the bar and
			// the window, whichever empties first.
			runtime.spendStacks(plan.bar(), plan.priceOnslaught());
			OnslaughtAbility.endIfDrained(runtime, plan.bar());
		}
	}
}
