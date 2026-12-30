package com.hunter1712.infusedclasses;

import net.minecraft.server.level.ServerPlayer;

/**
 * The one bind's landing: one walk from the class to its roster row, the row's own fire,
 * and the shared announcement. A further ability adds a row to {@link AbilityRoster},
 * not an arm here.
 */
final class SlotPresses {
	private SlotPresses() {
	}

	/** The class's one skill: Offload for Juggernauts, Rotate for Legionaries, Roulette for Gamblers. */
	static void press(ServerPlayer player) {
		ClassDefinition def = PlayerClassAccess.of(player).currentDefinition();
		// A classless press can only reject, silently, so it costs no state (ADR-0005):
		// the runtime lookup below runs for a classed player only.
		if (def == null) {
			return;
		}
		AbilityRoster.Row row = BindMorph.rowFor(def);
		if (row == null) {
			return;
		}
		// One roll per press: only the wheel reads it, and every press draws it so the
		// row's fire keeps one shape.
		AbilityOutcome result = row.fire().fire(def, InfusedClasses.runtime(player),
				ModIds.now(), player.getRandom().nextFloat());
		// The row decides the fanfare: Rotate announces without one on purpose, every
		// other ability plays the cast sound when it fired.
		AbilityApplier.announceAndCast(player, result.announcement(), result.fired() && row.fans(), true);
	}
}
