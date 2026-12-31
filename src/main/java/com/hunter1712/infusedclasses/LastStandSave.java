package com.hunter1712.infusedclasses;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * Last Stand save adapter: the seam where a lethal hit becomes half a heart.
 * The mixin calls {@link #trySave} from the head of vanilla's
 * {@code checkTotemDeathProtection} — the one place death is decided after
 * damage, knockback and hurt feedback — so the save fires before a totem and
 * after the hit already hurt. Excluded sources (void, {@code /kill}) never
 * save. A settle bonus hurt landing in the same chain as a just-fired save is
 * swallowed when it would kill the left-at-1 holder: the bonus belongs to the
 * hit the save already answered, so instead of a second heal it deals nothing
 * (the attacker keeps the plan's crit/momentum, which already ran).
 */
public final class LastStandSave {
	private LastStandSave() {
	}

	/**
	 * Tries to save {@code player} from a lethal hit. Returns true when the save
	 * fired and totem protection must not run. Order: legionary gate, excluded
	 * sources, then the {@link LastStand#saves} decision (ready, or a same-chain
	 * settle bonus). A consuming save consumes; the settle re-save restores the
	 * half heart without consuming again.
	 */
	public static boolean trySave(ServerPlayer player, LivingEntity self, DamageSource source) {
		ClassDefinition def = PlayerClassAccess.of(player).currentDefinition();
		if (def == null || !def.hasAbility(ClassRegistry.ROTATE_ABILITY)) {
			return false;
		}
		boolean excluded = source.is(DamageTypes.FELL_OUT_OF_WORLD) || source.is(DamageTypes.GENERIC_KILL);
		long now = ModIds.now();
		PlayerRuntime runtime = InfusedClasses.runtime(player);
		boolean ready = runtime.lastStandReady(now);
		boolean settling = DamageSettle.isResolving();
		boolean justSaved = runtime.lastStandJustSaved(now);
		if (!LastStand.saves(ready, excluded, settling, justSaved)) {
			return false;
		}
		if (ready) {
			runtime.consumeLastStand(now);
		}
		self.setHealth(LastStand.SAVE_HEALTH);
		self.level().broadcastEntityEvent(self, (byte) 35);
		self.gameEvent(GameEvent.ENTITY_DIE);
		AbilityApplier.announce(player, LastStand.saveLine(), false);
		AbilityApplier.playCast(player, AbilityApplier.CAST_SOUND);
		return true;
	}

	/**
	 * Whether a settle bonus hurt would kill a holder the save just left at
	 * {@link LastStand#SAVE_HEALTH}: such a bonus is swallowed (see class
	 * doc) instead of finishing them. The mixin asks before vanilla applies
	 * the hurt, inside the settle guard ({@code DamageSettle.isResolving()}).
	 */
	public static boolean wouldKillJustSaved(ServerPlayer player, LivingEntity self, float amount) {
		if (!DamageSettle.isResolving()) {
			return false;
		}
		ClassDefinition def = PlayerClassAccess.of(player).currentDefinition();
		if (def == null || !def.hasAbility(ClassRegistry.ROTATE_ABILITY)) {
			return false;
		}
		long now = ModIds.now();
		if (!InfusedClasses.runtime(player).lastStandJustSaved(now)) {
			return false;
		}
		return self.getHealth() <= LastStand.SAVE_HEALTH && amount >= self.getHealth();
	}
}
