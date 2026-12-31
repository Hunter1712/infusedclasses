package com.hunter1712.infusedclasses;

import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Killing-blow pools: each victim's health plus absorption saved just before damage
 * lands, so a killing blow can earn by damage actually lost instead of by the full
 * hit (ADR-0038). Saved at Fabric's ALLOW_DAMAGE for every route — sword, sweep
 * secondaries, spear and mace stab loops; the nested settle bonus hurt never saves
 * or takes one. Consumed on both exits: AFTER_DAMAGE takes its absorption half for
 * the settle (a normal hit, a blocked hit and a totem save all earn by the landed
 * estimate), AFTER_DEATH spends the total as the lethal basis. No saved pool means
 * a basis and a shield of zero.
 */
final class DamagePool {
	/** One saved pre-hit snapshot: health plus absorption for a killing blow, the shield alone for the settle. */
	private record Pool(double healthPlusAbsorption, double absorption) {
		static final Pool EMPTY = new Pool(0.0, 0.0);
	}

	private static final Map<LivingEntity, Pool> POOLS = new WeakHashMap<>();

	private DamagePool() {
	}

	/** Saves the victim's pool: health plus absorption, and the absorption alone, as they stand before the hit. */
	static void save(LivingEntity entity) {
		double absorption = entity.getAbsorptionAmount();
		POOLS.put(entity, new Pool(entity.getHealth() + absorption, absorption));
	}

	/** Takes and clears the victim's saved pool, 0 when none was saved. */
	static double take(LivingEntity entity) {
		return takePool(entity).healthPlusAbsorption();
	}

	/** Takes and clears the saved pre-hit absorption, 0 when none was saved. */
	static double takeAbsorption(LivingEntity entity) {
		return takePool(entity).absorption();
	}

	private static Pool takePool(LivingEntity entity) {
		Pool pool = POOLS.remove(entity);
		return pool == null ? Pool.EMPTY : pool;
	}
}
