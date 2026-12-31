package com.hunter1712.infusedclasses;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProtocolTest {
	@Test
	void fiveDistinctNamespacedChannels() {
		Set<Identifier> ids = new HashSet<>(Set.of(
				SelectClassPayload.TYPE.id(),
				OpenClassScreenPayload.TYPE.id(),
				SlotPayload.TYPE.id(),
				ClassConfirmedPayload.TYPE.id(),
				PlayerStatusPayload.TYPE.id()));

		assertEquals(5, ids.size());
		for (Identifier id : ids) {
			assertEquals(ModIds.MOD_ID, id.getNamespace());
		}
	}

	@Test
	void rushPayloadHasItsOwnChannel() {
		assertEquals("infusedclasses:slot", SlotPayload.TYPE.id().toString());
		assertEquals(ModIds.MOD_ID, SlotPayload.TYPE.id().getNamespace());
	}

	@Test
	void selectClassCodecRoundTrips() {
		String id = "infusedclasses:juggernaut";
		SelectClassPayload original = new SelectClassPayload(id);
		ByteBuf buf = Unpooled.buffer();
		try {
			SelectClassPayload.STREAM_CODEC.encode(buf, original);
			SelectClassPayload decoded = SelectClassPayload.STREAM_CODEC.decode(buf);
			assertEquals(id, decoded.classId());
		} finally {
			buf.release();
		}
	}

	@Test
	void playerStatusCodecRoundTripsPopulatedAndNulls() {
		// Every number is distinct, so a lane order or window order drift inside the read
		// cannot hide behind equal neighbours.
		EnumMap<Lane, LaneRead> lanes = new EnumMap<>(Lane.class);
		lanes.put(Lane.CHARGE, new LaneRead(1_000, 2_000, true));
		lanes.put(Lane.ONSLAUGHT, new LaneRead(3_000, 4_000, false));
		lanes.put(Lane.ROTATE, new LaneRead(5_000, 6_000, true));
		lanes.put(Lane.OATH, new LaneRead(7_000, 8_000, false));
		lanes.put(Lane.ROULETTE, new LaneRead(9_000, 10_000, true));
		lanes.put(Lane.ALL_IN, new LaneRead(11_000, 12_000, false));
		PlayerStatusPayload populated = new PlayerStatusPayload(
				"infusedclasses:gambler",
				new PlayerRuntime.State(lanes,
						RouletteAbility.Outcome.JACKPOT, RotateAbility.Stance.GLADIUS, 2.5, 37_000, 4_250),
				new PlayerRuntime.BarRead(7.6, 3_500, 2_500));
		ByteBuf raw = Unpooled.buffer();
		FriendlyByteBuf buf = new FriendlyByteBuf(raw);
		try {
			PlayerStatusPayload.STREAM_CODEC.encode(buf, populated);
			assertEquals(populated, PlayerStatusPayload.STREAM_CODEC.decode(buf));

			buf.clear();
			PlayerStatusPayload bare = PlayerStatusPayload.classless();
			PlayerStatusPayload.STREAM_CODEC.encode(buf, bare);
			assertEquals(bare, PlayerStatusPayload.STREAM_CODEC.decode(buf));
		} finally {
			raw.release();
		}
	}

	@Test
	void unknownEnumNamesFromANewerServerDecodeAsNull() {
		// A server newer than this client may name a stance or band this client lacks:
		// the snapshot must still land (as no stance, no band), not fail the decode.
		ByteBuf raw = Unpooled.buffer();
		FriendlyByteBuf buf = new FriendlyByteBuf(raw);
		try {
			buf.writeUtf("infusedclasses:gambler");
			for (Lane lane : Lane.values()) {
				buf.writeLong(0);
				buf.writeLong(0);
				buf.writeBoolean(false);
			}
			buf.writeUtf("FROM_THE_FUTURE");
			buf.writeDouble(0.0);
			buf.writeLong(0);
			buf.writeLong(0);
			buf.writeUtf("ALSO_FROM_THE_FUTURE");
			buf.writeDouble(0.0);
			buf.writeLong(0);
			buf.writeLong(0);

			PlayerStatusPayload decoded = PlayerStatusPayload.STREAM_CODEC.decode(buf);
			assertEquals(null, decoded.rouletteOutcome());
			assertEquals(null, decoded.state().stance());
		} finally {
			raw.release();
		}
	}

	@Test
	void staleSlotNameIsRejectedNotFired() {
		// The one-skill wire (ADR-0041) carries no slot word: a stale client's
		// "SIGNATURE" string must fail decode, never fire the skill.
		ByteBuf buf = Unpooled.buffer();
		try {
			buf.writeBytes(new byte[] {0, 9});
			buf.writeCharSequence("SIGNATURE", java.nio.charset.StandardCharsets.UTF_8);
			assertThrows(IllegalStateException.class, () -> SlotPayload.STREAM_CODEC.decode(buf));
		} finally {
			buf.release();
		}
	}

	@Test
	void unitPayloadsCodecRoundTrips() {
		ByteBuf buf = Unpooled.buffer();
		try {
			buf.clear();
			OpenClassScreenPayload.STREAM_CODEC.encode(buf, new OpenClassScreenPayload("infusedclasses:juggernaut"));
			assertEquals(new OpenClassScreenPayload("infusedclasses:juggernaut"),
					OpenClassScreenPayload.STREAM_CODEC.decode(buf));

			buf.clear();
			OpenClassScreenPayload.STREAM_CODEC.encode(buf, new OpenClassScreenPayload(""));
			assertEquals(new OpenClassScreenPayload(""), OpenClassScreenPayload.STREAM_CODEC.decode(buf));

			buf.clear();
			ClassConfirmedPayload.STREAM_CODEC.encode(buf, new ClassConfirmedPayload());
			ClassConfirmedPayload decoded3 = ClassConfirmedPayload.STREAM_CODEC.decode(buf);
			assertEquals(new ClassConfirmedPayload(), decoded3);

			buf.clear();
			SlotPayload.STREAM_CODEC.encode(buf, new SlotPayload());
			assertEquals(new SlotPayload(), SlotPayload.STREAM_CODEC.decode(buf));
		} finally {
			buf.release();
		}
	}
}
