package com.hunter1712.infusedclasses;

import io.netty.buffer.ByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client intent: "I pressed the one skill bind". The server validates class and
 * cooldown. The wire carries no slot word (ADR-0041), and the strict codec accepts
 * only the empty unit stream: anything else (a stale client's slot name, a
 * truncated or padded frame) fails decode instead of firing.
 */
public record SlotPayload() implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<SlotPayload> TYPE =
			new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(ModIds.MOD_ID, "slot"));

	public static final StreamCodec<ByteBuf, SlotPayload> STREAM_CODEC = StreamCodec.of(
			(buf, payload) -> {
			},
			buf -> {
				if (buf.isReadable()) {
					throw new IllegalStateException("slot payload carries no bytes");
				}
				return new SlotPayload();
			});

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
