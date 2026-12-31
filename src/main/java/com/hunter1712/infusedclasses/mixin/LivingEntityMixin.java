package com.hunter1712.infusedclasses.mixin;

import com.hunter1712.infusedclasses.LastStandSave;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Last Stand's two vanilla seams, zero policy: the lethal-save decision and its
 * application live in {@link LastStandSave}. One at the head of
 * {@code checkTotemDeathProtection} (called only when the hit left the holder
 * dead-or-dying, after damage, knockback and hurt feedback) so the save fires
 * before a totem; one at the head of {@code hurtServer} swallowing a settle
 * bonus hurt that would finish a just-saved holder (see {@link LastStandSave}).
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

	@Inject(method = "checkTotemDeathProtection", at = @At("HEAD"), cancellable = true)
	private void infusedclasses$lastStand(DamageSource source, CallbackInfoReturnable<Boolean> ci) {
		// this is LivingEntity; only server players carry Last Stand.
		if ((Object) this instanceof ServerPlayer player
				&& LastStandSave.trySave(player, (LivingEntity) (Object) this, source)) {
			ci.setReturnValue(true);
		}
	}

	@Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
	private void infusedclasses$swallowSettleBonus(net.minecraft.server.level.ServerLevel level,
			DamageSource source, float amount, CallbackInfoReturnable<Boolean> ci) {
		if ((Object) this instanceof ServerPlayer player
				&& LastStandSave.wouldKillJustSaved(player, (LivingEntity) (Object) this, amount)) {
			ci.setReturnValue(false);
		}
	}
}
