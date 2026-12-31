package com.hunter1712.infusedclasses;

import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/** Adapter for {@link PassiveEffect}: makes the player's attributes agree with the decision. */
public final class PassiveApplier {
	private PassiveApplier() {
	}

	/**
	 * One tick for one player: the single reconcile home. Bleed, then the bars,
	 * then the always-on chassis, then the window-aura families
	 * (the stance, the wheel's live spin, Charge's speed
	 * window), in that order; the switch's cleanup takes off what
	 * {@link PassiveSweep#sweepFor} decides is stale. The tick order and the write-only-on-change discipline are
	 * decided once. The caller owns the tick's one state read and passes it: the stack
	 * bleed touches no window or lane, so the read is the same before or after it;
	 * rank decay can move the stance aura, which reconciles next tick from the
	 * snapshot re-read. Idempotent:
	 * an attribute is only written when what is applied differs from what should be, so
	 * the modifier is created once and left alone while the bar holds still.
	 */
	public static void apply(ServerPlayer player, ClassDefinition def, PlayerRuntime runtime,
			PlayerRuntime.State state, long now) {
		if (def == null) {
			return;
		}
		runtime.decay(def, now);
		// Rank bleeds on the same tick, past its own grace: a decayed total
		// writes back at once, so logging out mid-bleed saves what the HUD showed.
		if (def.hasAbility(ClassRegistry.ROTATE_ABILITY)) {
			runtime.decayRank(now);
		}
		runtime.drainRankPersisted()
				.ifPresent(points -> PlayerClassAccess.of(player).setRankPoints(points));
		for (ConditionalPassive passive : def.passives()) {
			// The bar owns its rows: each passive names what it writes at a stack count,
			// so a second bar adds its own row, not a dispatch here.
			reconcile(player, passive.allRows(),
					passive.barRows().apply(runtime.stacks(passive)));
		}
		for (ClassDefinition.AlwaysOn alwaysOn : def.alwaysOn()) {
			for (PassiveEffect.Modifier modifier : alwaysOn.modifiers()) {
				AttributeWriter.write(player, modifier);
			}
		}
		reconcileWindows(player, def, state);
	}

	/** One reconcile pass over every family: a held marker writes what its state wants, an absent one wants nothing. */
	private static void reconcileWindows(ServerPlayer player, ClassDefinition def, PlayerRuntime.State state) {
		for (WindowFamily family : WindowFamily.allFamilies()) {
			List<PassiveEffect.Modifier> wanted = def.hasAbility(family.marker())
					? family.wanted().apply(state) : List.of();
			reconcile(player, family.all(), wanted);
		}
	}

	/**
	 * The one reconcile pass: write every wanted modifier, then take off every sweep
	 * (attribute, id) pair the wanted set does not name. Keyed by the pair, so two
	 * rows sharing an id on different attributes never keep each other, and a row that
	 * changed its amount overwrites in place instead of remove-then-write.
	 */
	private static void reconcile(ServerPlayer player, List<PassiveEffect.Modifier> all,
			List<PassiveEffect.Modifier> wanted) {
		for (PassiveEffect.Modifier modifier : wanted) {
			AttributeWriter.write(player, modifier);
		}
		for (PassiveEffect.Modifier modifier : all) {
			if (!names(wanted, modifier)) {
				AttributeWriter.remove(player, modifier.attribute(), modifier.modifierId());
			}
		}
	}

	/** Whether any modifier in the list lands on the same attribute under the same id. */
	private static boolean names(List<PassiveEffect.Modifier> modifiers, PassiveEffect.Modifier slot) {
		for (PassiveEffect.Modifier modifier : modifiers) {
			if (modifier.modifierId().equals(slot.modifierId())
					&& modifier.attribute().equals(slot.attribute())) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Class switch: the new class's tick never visits the old passives, so their modifiers
	 * would orphan. Removes every modifier {@link PassiveSweep#sweepFor} says is stale, drops
	 * the old stacks, and resets the runtime: a new class starts empty. The rule is a
	 * decision, so what a switch takes off is assertable without a player.
	 */
	public static void onClassChanged(ServerPlayer player, PlayerRuntime runtime,
			ClassDefinition oldDef, ClassDefinition newDef) {
		// Same-class re-pick sweeps nothing (sweepFor answers empty) and still
		// takes the full reset below: a pick is a fresh start either way.
		for (PassiveEffect.Modifier stale : PassiveSweep.sweepFor(oldDef, newDef)) {
			AttributeWriter.remove(player, stale.attribute(), stale.modifierId());
		}
		runtime.clear(oldDef);
		runtime.resetAll();
		// The persisted choice already zeroed its rank on the accepted pick
		// (PlayerClasses.trySetClass), so the fresh runtime starts at Tiro.
		runtime.resetRank();
	}
}
