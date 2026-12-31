package com.hunter1712.infusedclasses;

import com.hunter1712.infusedclasses.mixin.LivingEntityAccessor;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Supplier;

/**
 * Damage settle adapter: the single guarded {@code hurt} for the whole mod plus the
 * stance-mult settle every melee branch funnels through. The mults are post-mitigation:
 * the base each one scales is what the hit landed on the victim after armor, resistance
 * and enchantments (see {@link HitMitigation}), and the bonus then bypasses those —
 * the settle type's tag files put it in the four bypass tags — because that price was
 * already paid once. Bonus hurts re-enter the damage hook on the same thread, so one
 * re-entrancy flag guards them all: the entry returns early while it is set, and nested
 * hurts set it around the inner call. Server logic is single-threaded, so a plain flag
 * is enough.
 */
public final class DamageSettle {
	/**
	 * The bonus hurt's damage type: its datapack entry ships with the mod, and its tag
	 * files put it in {@code bypasses_armor}, {@code bypasses_effects},
	 * {@code bypasses_shield} and {@code bypasses_enchantments}, because a mult priced
	 * off what landed must not pay mitigation a second time.
	 */
	private static final ResourceKey<DamageType> SETTLE_KEY = ResourceKey.create(Registries.DAMAGE_TYPE,
			Identifier.fromNamespaceAndPath(ModIds.MOD_ID, "settle"));

	private static boolean resolving;

	private DamageSettle() {
	}

	/** Whether a settled hurt is on the stack: the hook grants nothing twice while true. */
	public static boolean isResolving() {
		return resolving;
	}

	/**
	 * Settles a stance mult on a just-hit entity: over 1.0 lands extra hurt through
	 * the guarded path (dead targets deal nothing); under 1.0 gives the discount
	 * back where the hit took it — the shield's share to absorption, the rest as
	 * healing — so the net hit reads as landed times mult. Exactly 1.0 touches
	 * nothing. {@code damageTaken} arrives as the hit's post-shield amount — the damage
	 * hook reports it before armor — and this adapter converts it to what landed before
	 * scaling, so a blocked hit (nothing taken) settles nothing. The single home for
	 * every melee mult settle: the entry maps, this applies. The source arrives as a
	 * supplier so it is only resolved by this adapter, never by the entry, whichever
	 * side dealt the hit.
	 */
	public static void settleTake(Entity target, float damageTaken, double mult,
			Supplier<DamageSource> source, float preAbsorption) {
		if (target == null || source == null) {
			return;
		}
		settleWithSource(target, damageTaken, mult, source.get(), preAbsorption);
	}

	private static void settleWithSource(Entity target, float damageTaken, double mult, DamageSource source,
			float preAbsorption) {
		if (target == null || !target.isAlive() || source == null) {
			return;
		}
		float landed = target instanceof LivingEntity living
				? HitMitigation.landedOn(living, source, damageTaken)
				: damageTaken;
		float extra = settleMath(landed, mult);
		if (extra == 0) {
			return;
		}
		if (extra > 0) {
			hurtGuarded(target, source, extra);
		} else if (target instanceof LivingEntity living) {
			// The discount goes back where the hit took it: the shield's share
			// restores absorption, only the health share heals — otherwise a
			// fully absorbed hit would mint free health.
			float discount = -extra;
			float shield = shieldRestore(landed, discount, preAbsorption, living.getAbsorptionAmount());
			if (shield > 0) {
				living.setAbsorptionAmount(living.getAbsorptionAmount() + shield);
			}
			if (discount - shield > 0) {
				living.heal(discount - shield);
			}
		}
	}

	/**
	 * Pure settle math: the extra hurt over 1.0, the healed-back discount under it, nothing at
	 * exactly 1.0, computed from the landed amount. Decided here so the curve is pinned without
	 * a player; adapters apply it.
	 */
	static float settleMath(float landedDamage, double mult) {
		if (mult == 1.0) {
			return 0;
		}
		return (float) (landedDamage * (mult - 1.0));
	}

	/**
	 * The shield's share of an under-1.0 discount: the fraction of the landed hit the
	 * absorption shield took (clamped to the hit), times the discount. Zero when the
	 * hit took no shield, landed nothing, or either input is not positive (NaN included).
	 */
	static float shieldRestore(float landed, float discount, float preAbsorption, float currentAbsorption) {
		if (!(landed > 0) || !(discount > 0)) {
			return 0.0F;
		}
		float shieldLost = Math.min(landed, Math.max(0.0F, preAbsorption - currentAbsorption));
		return discount * shieldLost / landed;
	}

	/**
	 * Single guarded hurt: extra damage re-enters the damage hook on the same thread.
	 * Vanilla remembers the biggest hurt of the window in {@code lastHurt} and drops any
	 * same-tick follow-up that does not beat it, so a bonus smaller than the base — a x1.25
	 * crit on a wood sword is a quarter of it — used to land nothing at all. Clearing the
	 * memory for the inner call routes the bonus through the difference branch instead:
	 * absorption, death protection and kill credit still apply, with no second sound,
	 * knockback or hurt flash since the feedback belongs to the base hit. The bonus rides
	 * the settle source, whose tags keep armor, effects, shields and enchantments from pricing it twice,
	 * and the memory is put back by what the bonus actually took off — a rejected or fully
	 * eaten bonus adds nothing — so it reads as a single hit of base plus bonus.
	 */
	private static void hurtGuarded(Entity target, DamageSource source, float amount) {
		if (resolving) {
			return;
		}
		resolving = true;
		try {
			// Server-only by construction: every settle funnels out of the server's
			// damage hook, and the guarded hurt must reach hurtServer, not its
			// client-predicting wrapper.
			ServerLevel level = (ServerLevel) target.level();
			DamageSource settled = settleSource(level, source);
			if (target instanceof LivingEntity living && amount > 0) {
				LivingEntityAccessor access = (LivingEntityAccessor) living;
				float lastHurt = access.infused$lastHurt();
				access.infused$lastHurt(0.0F);
				// The pool is health plus absorption: a bonus the shield eats must
				// still fold into the memory the combined swing leaves behind.
				float before = living.getHealth() + living.getAbsorptionAmount();
				try {
					living.hurtServer(level, settled, amount);
				} finally {
					access.infused$lastHurt(LastHurtMemory.restore(lastHurt, before,
							living.getHealth() + living.getAbsorptionAmount()));
				}
			} else {
				target.hurtServer(level, settled, amount);
			}
		} finally {
			resolving = false;
		}
	}

	/**
	 * The bonus hurt's source: the hit's own direct and causing entities, so kill credit,
	 * death messages and stats stay theirs, under the settle type's bypass tags.
	 */
	private static DamageSource settleSource(ServerLevel level, DamageSource from) {
		Holder<DamageType> type = level.registryAccess()
				.lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(SETTLE_KEY);
		return new DamageSource(type, from.getDirectEntity(), from.getEntity());
	}
}
