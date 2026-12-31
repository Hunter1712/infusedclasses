package com.hunter1712.infusedclasses.mixin;

import com.hunter1712.infusedclasses.PlayerClassAccess;
import com.hunter1712.infusedclasses.PlayerClasses;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * One PlayerClasses slot per player, saved with player data so class survives relogs.
 * vanilla jump crit asks the private {@code canCriticalAttack} inside {@code attack};
 * this answers it false (so vanilla's crit sound and particles, gated on that check
 * inside {@code attackVisualEffects}, never fire), zeroes its x1.5 multiplier and
 * cancels both cue methods, so the mod's own crit (rolled in the melee hook, cued by
 * {@code CritCue}) is the only one. The mixin holds zero policy; decisions
 * live in {@code CritRoll} and the settle in {@code DamageSettle}. Mobs are untouched.
 */
@Mixin(Player.class)
public abstract class PlayerMixin implements PlayerClassAccess {
	@Unique
	private final PlayerClasses infusedclasses$classes = new PlayerClasses();

	@Override
	public PlayerClasses classes() {
		return infusedclasses$classes;
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void infusedclasses$read(ValueInput input, CallbackInfo ci) {
		infusedclasses$classes.readId(input.getString(PlayerClasses.NBT_KEY).orElse(null));
		infusedclasses$classes.setRankPoints(input.getDoubleOr(PlayerClasses.RANK_POINTS_KEY, 0.0));
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void infusedclasses$write(ValueOutput output, CallbackInfo ci) {
		String id = infusedclasses$classes.classId();
		if (id != null) {
			output.putString(PlayerClasses.NBT_KEY, id);
		}
		double points = infusedclasses$classes.rankPoints();
		if (points != 0.0) {
			output.putDouble(PlayerClasses.RANK_POINTS_KEY, points);
		}
	}

	/** The vanilla jump crit reads false: its sound and particles are gated on this check, and the mod replays the cue on its own crit. */
	@Inject(method = "canCriticalAttack", at = @At("HEAD"), cancellable = true)
	private void infusedclasses$retireVanillaCritCheck(Entity target, CallbackInfoReturnable<Boolean> ci) {
		ci.setReturnValue(false);
	}

	/** The vanilla jump crit's damage bonus is retired: only the mod's own crit multiplies a hit. */
	@ModifyConstant(method = "attack", constant = @Constant(floatValue = 1.5F))
	private float infusedclasses$retireVanillaCritBonus(float multiplier) {
		return 1.0F;
	}

	@Inject(method = "crit", at = @At("HEAD"), cancellable = true)
	private void infusedclasses$retireVanillaCritCue(Entity target, CallbackInfo ci) {
		ci.cancel();
	}

	@Inject(method = "magicCrit", at = @At("HEAD"), cancellable = true)
	private void infusedclasses$retireVanillaMagicCritCue(Entity target, CallbackInfo ci) {
		ci.cancel();
	}
}
