package com.hunter1712.infusedclasses;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client intent: "I pressed a slot bind". The slot names which bind; the server validates class and cooldown. */
public record SlotPayload(AbilityRoster.Slot slot) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<SlotPayload> TYPE =
			new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(ModIds.MOD_ID, "slot"));

	public static final StreamCodec<ByteBuf, SlotPayload> STREAM_CODEC =
			StreamCodec.composite(ByteBufCodecs.STRING_UTF8, p -> p.slot().name(),
					name -> new SlotPayload(AbilityRoster.Slot.valueOf(name)));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
