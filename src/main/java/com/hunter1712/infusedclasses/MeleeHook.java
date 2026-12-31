package com.hunter1712.infusedclasses;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;

import java.util.function.Supplier;

/**
 * The melee hook: the one AFTER_DAMAGE body mapping a landed hit to the plan and the
 * settle, plus the AFTER_DEATH body for a killing blow (AFTER_DAMAGE does not fire for
 * one). The entry wires the events; this routes the hit — attacker or victim — and lands
 * exactly what {@link MeleePlan} returned. Decisions stay in the plan and the settle;
 * this holds the branch order and the guard read. Earnings follow damage dealt
 * (ADR-0038): a normal hit's basis is the landed estimate computed here, a killing
 * blow's basis is the pool {@link DamagePool} saved before the hit.
 */
final class MeleeHook {
	private MeleeHook() {
	}

	static void afterDamage(LivingEntity entity, DamageSource source, float baseDamageTaken,
			float damageTaken, boolean blocked) {
		long now = ModIds.now();
		// Melee hook, three jobs: stacks, bonuses, stance mults. The plan decides,
		// adapters apply; this only routes. Settled hurts re-enter this hook
		// on the same thread, guarded so they grant nothing twice. `damageTaken`
		// is what the hit took after shield and flat reductions (the damage hook
		// reports it before armor); the settle turns it into what landed. A hit
		// that took none earns nothing, so the branches settle from that value only.
		if (DamageSettle.isResolving()) {
			return;
		}
		// A normal hit spends nothing of the saved pool: its basis is the landed
		// estimate below, so the snapshot is consumed here; its pre-hit absorption
		// rides into the settle so a discount restores shield before health (blocked
		// hits and totem saves land here too, as normal hits).
		float preAbsorption = (float) DamagePool.takeAbsorption(entity);
		// Attacker and victim melee settle below in field order; this only routes.
		ServerPlayer attacker = playerMeleeAttacker(entity, source);
		if (attacker != null) {
			float landed = HitMitigation.landedOn(entity, source, damageTaken);
			resolveAttackerHit(attacker, entity, landed, damageTaken, now, false, victimPaysRank(entity),
					preAbsorption);
		} else if (entity instanceof ServerPlayer victim
				&& source.getEntity() instanceof LivingEntity mobAttacker
				&& !(mobAttacker instanceof ServerPlayer)
				&& source.getDirectEntity() == mobAttacker) {
			// Victim: mob melee on a Legionary still pays the stance take mult
			// (player-vs-player take settles in the attacker branch above).
			// takeFor is 1.0 for non-Legionaries, and the settle is a no-op at 1.0.
			ClassDefinition victimDef = PlayerClassAccess.of(victim).currentDefinition();
			double take = MeleePlan.takeFor(victimDef,
					() -> InfusedClasses.runtime(victim), now);
			DamageSettle.settleTake(victim, damageTaken, take,
					() -> mobAttacker.damageSources().mobAttack(mobAttacker), preAbsorption);
			// Being hit earns no stacks (ADR-0037): only the take mult settles here.
		}
	}

	/**
	 * A killing blow: AFTER_DAMAGE never fires for it, so this is the same attacker-side
	 * plan with the saved pool as its basis and no victim. The state moves and the crit
	 * cue land; the settle does not, because the target is already dead and ADR-0012
	 * keeps the extra damage off a kill. No saved pool means a basis of zero: the kill
	 * gains, pays and banks nothing. The resolve guard covers a bonus settle that
	 * itself kills: the base hit already moved the same state.
	 */
	static void afterDeath(LivingEntity entity, DamageSource source) {
		if (DamageSettle.isResolving()) {
			return;
		}
		double pool = DamagePool.take(entity);
		ServerPlayer attacker = playerMeleeAttacker(entity, source);
		if (attacker != null) {
			resolveAttackerHit(attacker, entity, pool, 0.0F, ModIds.now(), true, victimPaysRank(entity));
		}
	}

	/**
	 * Whether a victim pays rank points at all: players and hostile monsters do;
	 * animals, neutrals and ambient mobs do not. The plan decides whether the
	 * attacker climbs; this only marks the victim. How many points a hit banks
	 * follows the damage it dealt, never the victim's health (ADR-0040).
	 */
	private static boolean victimPaysRank(LivingEntity victim) {
		if (victim instanceof ServerPlayer) {
			return LegionaryRank.PAYING;
		}
		// Enemy covers every hostile monster; NeutralMob cuts the neutrals inside
		// it (Enderman, ZombifiedPiglin) out, so they pay nothing like animals.
		return victim instanceof Enemy && !(victim instanceof NeutralMob)
				? LegionaryRank.PAYING : LegionaryRank.FREE;
	}

	/**
	 * The attacker shape both hooks share: a direct player melee hit on someone else.
	 * Thorns retaliation has the same shape (direct and causing are both the wearer)
	 * but is no swing, so it earns nothing and settles no bonus, on either routing.
	 */
	/** Thorns retaliation: the wearer is direct and causing at once, which is exactly the melee shape. */
	private static boolean isThorns(DamageSource source) {
		return source.is(DamageTypes.THORNS);
	}

	private static ServerPlayer playerMeleeAttacker(LivingEntity entity, DamageSource source) {
		if (source.getEntity() instanceof ServerPlayer attacker
				&& source.getDirectEntity() == attacker
				&& attacker != entity
				&& !isThorns(source)) {
			return attacker;
		}
		return null;
	}

	/**
	 * One attacker melee hit: the plan resolves the whole hit in field order (deciding,
	 * then settling the gain, dice movement and rank bank on the runtime), and this
	 * entry lands exactly what the resolve returned — the verdict's cue and the
	 * combined mult (chassis, stance, wheel and dice). The sequence lives behind the
	 * seam so the hook cannot reorder or half-apply it. A direct melee hit builds
	 * stacks for any class carrying an on-hit-dealt bar, by the damage it dealt
	 * (ADR-0038), and a hit that dealt no damage earns nothing. Classless players settle
	 * the universal crit and nothing else: the entry draws one roll per landed hit for
	 * every player, classless included, and sweeps draw per swept target. Self-damage
	 * excluded by the attacker check, projectiles and spells by the direct check. A
	 * lethal hit skips only the settle.
	 */
	private static void resolveAttackerHit(ServerPlayer attacker, Entity entity, double basis,
			float damageTaken, long now, boolean lethal, boolean victimPaysRank) {
		resolveAttackerHit(attacker, entity, basis, damageTaken, now, lethal, victimPaysRank, 0.0F);
	}

	private static void resolveAttackerHit(ServerPlayer attacker, Entity entity, double basis,
			float damageTaken, long now, boolean lethal, boolean victimPaysRank, float preAbsorption) {
		ClassDefinition atkDef = PlayerClassAccess.of(attacker).currentDefinition();
		// Classless hits settle the universal dice and cost no transient state (ADR-0005):
		// the plan and the settle both read a null runtime as "no abilities to move".
		PlayerRuntime atkRuntime = atkDef == null ? null : InfusedClasses.runtime(attacker);
		// The dice are the mod's, not the class's: every landed hit draws its own roll.
		float roll = attacker.getRandom().nextFloat();
		ClassDefinition victimDef = !lethal && entity instanceof ServerPlayer v
				? PlayerClassAccess.of(v).currentDefinition() : null;
		Supplier<PlayerRuntime> victimRt = !lethal && entity instanceof ServerPlayer v2
				? () -> InfusedClasses.runtime(v2) : null;
		// The plan resolves the whole hit: it decides in field order and settles the
		// runtime movements in the same order, returning exactly what this entry lands.
		MeleePlan.Landed landed = MeleePlan.resolve(atkDef, atkRuntime, victimDef, victimRt, basis, lethal, now, roll, victimPaysRank);
		// The verdict's cue lands once per hit, classless included: a crit replays the
		// vanilla cue, a betrayal gets its own crack.
		CritCue.apply(attacker, entity, landed.verdict());
		// The plan banked damage points: a moved total writes back to the
		// persisted choice at once, so the climb survives logout even mid-session;
		// no announcement or sound rides it. A null runtime banked nothing.
		if (atkRuntime != null) {
			atkRuntime.drainRankPersisted()
					.ifPresent(points -> PlayerClassAccess.of(attacker).setRankPoints(points));
		}
		if (lethal) {
			return;
		}
		// Every attacker-side mult folds into combined: chassis, stance, wheel and
		// dice, times the victim's take; the settle turns what the hook
		// reported into what landed and scales that once. Rank-scaled stance mults
		// and a crit x1.25: see HitPlan.combined. A hit that took no damage lands
		// 0 x mult, which is nothing.
		DamageSettle.settleTake(entity, damageTaken, landed.combined(),
				() -> attacker.damageSources().playerAttack(attacker), preAbsorption);
	}
}
