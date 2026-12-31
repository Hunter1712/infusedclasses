package com.hunter1712.infusedclasses;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/**
 * Server event wiring for the entry: intent receivers, first-join and classless-respawn picker,
 * logout drop, hit trigger, and the per-tick decay-plus-apply. Decisions stay in pure
 * modules and application in adapters; this only routes between them. The hit body lives
 * in {@link MeleeHook} and the slot presses in {@link SlotPresses}, so this file keeps
 * the wiring, the lifecycle fan-outs and the one steady-state emission point.
 */
final class ServerEvents {
	/** The floor under client intents: picks and presses queue main-thread work per packet. */
	private static final IntentThrottle INTENT_THROTTLE = new IntentThrottle();

	private ServerEvents() {
	}

	static void register() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayer player = handler.getPlayer();
			// Saved permanent modifiers include ids retired by older builds; strip ours
			// before the tick rewrites what the current class wants.
			AttributeWriter.sweepOwnNamespace(player);
			if (!PlayerClassAccess.of(player).hasClass()) {
				ClassCommands.openPicker(player);
			}
			// One forced snapshot on join, classless included: the client starts from a
			// known state instead of guessing until the first change point.
			StatusSync.sendNow(player, ModIds.now());
		});

		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			PlayerClassAccess.of(newPlayer).copyFrom(PlayerClassAccess.of(oldPlayer));
			// Only the choice crosses. The old player's transient state is dropped, and the new
			// player's starts empty, which is what a respawn has always done to it.
			// Load-bearing ordering lives in the runtime store: both players share one UUID.
			InfusedClasses.runtimes().respawn(newPlayer.getUUID());
			StatusSync.forget(newPlayer.getUUID());
			PickerGrants.clear(newPlayer.getUUID());
			// Dying with the picker open (it never pauses the world) must not strand a
			// classless player: reopen, exactly as first join does.
			if (!PlayerClassAccess.of(newPlayer).hasClass()) {
				ClassCommands.openPicker(newPlayer);
			}
			StatusSync.sendNow(newPlayer, ModIds.now());
		});

		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			InfusedClasses.runtimes().remove(handler.getPlayer().getUUID());
			StatusSync.forget(handler.getPlayer().getUUID());
			PickerGrants.clear(handler.getPlayer().getUUID());
			INTENT_THROTTLE.clear(handler.getPlayer().getUUID());
		});

		// The melee hook: one AFTER_DAMAGE body, routed and settled in MeleeHook, plus
		// the AFTER_DEATH body for a killing blow (AFTER_DAMAGE never fires for one).
		ServerLivingEntityEvents.AFTER_DAMAGE.register(MeleeHook::afterDamage);
		ServerLivingEntityEvents.AFTER_DEATH.register(MeleeHook::afterDeath);

		// The killing-blow pool: saved pre-hit on every route (ADR-0038), ignored for
		// the nested settle bonus, and consumed by the hook on both damage exits.
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (!DamageSettle.isResolving()) {
				DamagePool.save(entity);
			}
			return true;
		});

		// Server tick: the passive pass and the snapshot are one named sequence; this
		// only loops the players and sends.
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			long now = ModIds.now();
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				ClassDefinition def = PlayerClassAccess.of(player).currentDefinition();
				if (def == null) {
					continue;
				}
				PlayerStatusPayload snapshot =
						TickPass.run(player, def, InfusedClasses.runtime(player), now);
				// The one steady-state emission point: a tick that moved a lane, a window
				// or a stack tells the client; a quiet tick compares for free.
				StatusSync.maybeSend(player, snapshot);
			}
		});
	}

	/**
	 * Intent receivers: what a reused bind means per class plus the picker switch path.
	 * The arms and the classless bail live in {@link SlotPresses}; the initializer keeps
	 * payload registration and delegates.
	 */
	static void registerReceivers() {
		// The throttle gate runs here, before execute(): a flood must not even enqueue
		// main-thread work, so the shared stamp is checked on the packet thread.
		ServerPlayNetworking.registerGlobalReceiver(SelectClassPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			if (!INTENT_THROTTLE.allow(player.getUUID(), ModIds.now())) {
				return;
			}
			context.server().execute(() -> {
				if (!PickerGrants.isGranted(player.getUUID())) {
					return;
				}
				ClassDefinition def = ClassSwitch.trySwitch(player, payload.classId());
				if (def == null) {
					return;
				}
				context.responseSender().sendPacket(new ClassConfirmedPayload());
			});
		});

		ServerPlayNetworking.registerGlobalReceiver(SlotPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			if (INTENT_THROTTLE.allow(player.getUUID(), ModIds.now())) {
				context.server().execute(() -> SlotPresses.press(player));
			}
		});
	}
}
