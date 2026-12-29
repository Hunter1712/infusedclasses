package com.hunter1712.infusedclasses;

import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Killing-blow pools: each victim's health plus absorption saved just before damage
 * lands, so a killing blow can earn by damage actually lost instead of by the full
 * hit (ADR-0038). Saved at Fabric's ALLOW_DAMAGE for every route — sword, sweep
 * secondaries, spear and mace stab loops; the nested settle bonus hurt never saves
 * or takes one. Consumed on both exits: AFTER_DAMAGE discards it (a normal hit, a
 * blocked hit and a totem save all earn by the landed estimate), AFTER_DEATH spends
 * it as the lethal basis. No saved pool means a basis of zero.
 */
final class DamagePool {
	private static final Map<LivingEntity, Double> POOLS = new WeakHashMap<>();

	private DamagePool() {
	}

	/** Saves the victim's pool: health plus absorption as they stand before the hit. */
	static void save(LivingEntity entity) {
		POOLS.put(entity, (double) entity.getHealth() + entity.getAbsorptionAmount());
	}

	/** Takes and clears the victim's saved pool, 0 when none was saved. */
	static double take(LivingEntity entity) {
		Double pool = POOLS.remove(entity);
		return pool == null ? 0.0 : pool;
	}
}
