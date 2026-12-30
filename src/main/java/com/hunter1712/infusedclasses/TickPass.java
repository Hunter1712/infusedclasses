package com.hunter1712.infusedclasses;

import net.minecraft.server.level.ServerPlayer;

/**
 * The tick pass: the one steady-state sequence the server tick runs per classed player.
 * A state read for the applier, the applier (which bleeds stacks and Hot Hand), then a
 * fresh state read the snapshot carries, so the bleed shows the same tick. The wiring
 * only loops the players and sends; the order lives here, so the re-read cannot be
 * forgotten or run on a quiet tick.
 */
final class TickPass {
	private TickPass() {
	}

	static PlayerStatusPayload run(ServerPlayer player, ClassDefinition def, PlayerRuntime runtime, long now) {
		PlayerRuntime.State state = runtime.state(now);
		PassiveApplier.apply(player, def, runtime, state, now);
		state = runtime.state(now);
		return PlayerStatusPayload.of(def, runtime, state, now);
	}
}
