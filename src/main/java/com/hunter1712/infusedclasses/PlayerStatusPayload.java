package com.hunter1712.infusedclasses;

import net.minecraft.resources.Identifier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.EnumMap;

/**
 * One player's whole status stack as a single value: the snapshot decision and the wire
 * payload in one. It composes the two reads the runtime already answers — the lane and
 * discrete-fact {@link PlayerRuntime.State} and the bar's {@link PlayerRuntime.BarRead} —
 * plus the class id, so the schema is not restated field by field between builder, codec
 * and emission guard.
 *
 * <p>{@code of} takes the caller's one runtime state read at a {@code now} (or no state at
 * all for a classless player), so it can be asserted without a player; the S2C codec carries
 * it to the client verbatim. The accessors below keep the flat names the client reads, so a
 * composed snapshot costs consumers nothing.
 *
 * <p>{@link #movedSince} is the emission guard: the class id, the bar's count and feed
 * <em>stamp</em> (never its remainder), then {@link PlayerRuntime.State#movedSince}, which
 * compares lane and window <em>armed flags</em> rather than raw remainders. A quiet second
 * reads as no move; a fire, a spend, a stack move, a switch, a respawn and a join all read
 * as moves.
 *
 * <p>The empty class id is a state, not an absence: a classless join sends one so the
 * client hides the stack by fact. The id is always the resolved definition's own — the
 * registry lookup happens once, before the snapshot, so an unknown stored id has already
 * collapsed to no class.
 */
public record PlayerStatusPayload(
		String classId,
		PlayerRuntime.State state,
		PlayerRuntime.BarRead bar
) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<PlayerStatusPayload> TYPE =
			new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(ModIds.MOD_ID, "player_status"));

	/**
	 * Hand-rolled rather than a composite: the snapshot is wider than the composite
	 * overloads and carries two nullable enums. Enums travel by name, so a reorder
	 * cannot silently re-band a client; an empty name is null.
	 */
	public static final StreamCodec<FriendlyByteBuf, PlayerStatusPayload> STREAM_CODEC =
			StreamCodec.of(PlayerStatusPayload::encode, PlayerStatusPayload::decode);

	/** A fresh runtime's truth: what "no state" reads as. One shared value; nothing mutates it. */
	private static final PlayerRuntime.State NO_STATE = new PlayerRuntime().state(0L);

	/** A lane's whole read: the payload's half of the runtime state's own. */
	public LaneRead lane(Lane lane) {
		return state.lane(lane);
	}

	/** The live spin's band, null when no outcome window is live. */
	public RouletteAbility.Outcome rouletteOutcome() {
		return state.rouletteOutcome();
	}

	/** Millis left until Last Stand re-arms: 0 when ready. */
	public long lastStandRemainingMs() {
		return state.lastStandRemainingMs();
	}

	/** Millis of Morale left: 0 when the window has run out. */
	public long moraleRemainingMs() {
		return state.moraleRemainingMs();
	}

	/**
	 * The snapshot at {@code now}: the caller's one runtime state read behind every lane
	 * read and every discrete fact, plus one bar read. The definition arrives already
	 * resolved — this never touches the registry — and is null only for a classless player,
	 * whose reads all come from {@link #NO_STATE} (a null state is that same empty shape)
	 * and whose class id reads empty. Every classed caller passes the state read it took.
	 */
	public static PlayerStatusPayload of(ClassDefinition def, PlayerRuntime runtime,
			PlayerRuntime.State state, long now) {
		ConditionalPassive bar = def == null ? null : def.passiveForTrigger(Trigger.ON_HIT_DEALT);
		PlayerRuntime.State read = state == null ? NO_STATE : state;
		return new PlayerStatusPayload(
				def == null ? "" : def.id().toString(),
				read,
				bar == null ? PlayerRuntime.BarRead.NONE : runtime.bar(bar, now));
	}

	/** The classless snapshot: empty class id, every lane and window untouched, no state read. */
	public static PlayerStatusPayload classless() {
		return of(null, null, null, 0L);
	}

	/** Whether anything a client cannot derive moved since the given snapshot; a null previous snapshot is always a move. */
	public boolean movedSince(PlayerStatusPayload prev) {
		if (prev == null) {
			return true;
		}
		return !classId.equals(prev.classId())
				|| Double.compare(bar.stacks(), prev.bar().stacks()) != 0
				|| bar.graceStampMs() != prev.bar().graceStampMs()
				|| state.movedSince(prev.state());
	}

	/** Encodes the class id, one read per lane in lane order, then the discrete facts and the bar. */
	private static void encode(FriendlyByteBuf buf, PlayerStatusPayload p) {
		buf.writeUtf(p.classId());
		for (Lane lane : Lane.values()) {
			LaneRead read = p.lane(lane);
			buf.writeLong(read.remainingMs());
			buf.writeLong(read.windowRemainingMs());
			buf.writeBoolean(read.windowPending());
		}
		writeEnumName(buf, p.rouletteOutcome());
		buf.writeDouble(p.bar().stacks());
		buf.writeLong(p.bar().graceRemainingMs());
		buf.writeLong(p.bar().graceStampMs());
		writeEnumName(buf, p.state().stance());
		buf.writeDouble(p.state().hotHand());
		buf.writeLong(p.state().lastStandRemainingMs());
		buf.writeLong(p.state().moraleRemainingMs());
	}

	/** Reads what {@link #encode} writes, in the same order; ProtocolTest's populated round trip pins the two. */
	private static PlayerStatusPayload decode(FriendlyByteBuf buf) {
		String classId = buf.readUtf();
		EnumMap<Lane, LaneRead> lanes = new EnumMap<>(Lane.class);
		for (Lane lane : Lane.values()) {
			lanes.put(lane, new LaneRead(buf.readLong(), buf.readLong(), buf.readBoolean()));
		}
		RouletteAbility.Outcome outcome = readEnumName(buf, RouletteAbility.Outcome.class);
		double momentumStacks = buf.readDouble();
		long graceRemaining = buf.readLong();
		long graceStamp = buf.readLong();
		RotateAbility.Stance stance = readEnumName(buf, RotateAbility.Stance.class);
		double hotHand = buf.readDouble();
		long lastStandRemainingMs = buf.readLong();
		long moraleRemainingMs = buf.readLong();
		PlayerRuntime.State state = new PlayerRuntime.State(lanes, outcome, stance, hotHand,
				lastStandRemainingMs, moraleRemainingMs);
		return new PlayerStatusPayload(classId, state,
				new PlayerRuntime.BarRead(momentumStacks, graceRemaining, graceStamp));
	}

	private static void writeEnumName(FriendlyByteBuf buf, Enum<?> value) {
		buf.writeUtf(value == null ? "" : value.name());
	}

	/** An empty name is null; a name this build lacks (a newer server) reads as null too, never a failed decode. */
	private static <E extends Enum<E>> E readEnumName(FriendlyByteBuf buf, Class<E> type) {
		String name = buf.readUtf();
		if (name.isEmpty()) {
			return null;
		}
		try {
			return Enum.valueOf(type, name);
		} catch (IllegalArgumentException unknown) {
			return null;
		}
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
