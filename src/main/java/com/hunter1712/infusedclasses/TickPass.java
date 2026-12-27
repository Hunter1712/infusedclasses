package com.hunter1712.infusedclasses;

import net.minecraft.server.level.ServerPlayer;

/**
 * The tick pass: the one steady-state sequence the server tick runs per classed player.
 * A state read for the applier, the applier (which bleeds stacks and Hot Hand), the
 * drained-Onslaught end, then a fresh state read the snapshot carries, so decay and a
 * just-closed window both show the same tick. The wiring only loops the players and
 * sends; the order lives here, so the re-read cannot be forgotten or run on a quiet tick.
 */
final class TickPass {
	private TickPass() {
	}

	static PlayerStatusPayload run(ServerPlayer player, ClassDefinition def, PlayerRuntime runtime, long now) {
		PlayerRuntime.State state = runtime.state(now);
		PassiveApplier.apply(player, def, runtime, state, now);
		// The Onslaught window lasts the bar as well as the clock: an empty bar ends it
		// here, after the bleed. The re-read below picks up both that end and the bleed:
		// without it the tick would draw a stale Hot Hand and a rider for a closed window.
		OnslaughtAbility.endIfDrained(def, runtime, state);
		state = runtime.state(now);
		return PlayerStatusPayload.of(def, runtime, state, now);
	}
}
