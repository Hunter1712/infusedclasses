package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The ability roster: one row per fired ability, carrying the lane, the word, the gating
 * id and the stack's view. Pins that every registered active has a row, that both lane
 * reads derive from the row's lane, and that the class's drawn row is the one the bind
 * fires.
 */
class AbilityRosterTest {
	@Test
	void everyRegisteredActiveHasARow() {
		for (ClassDefinition def : ClassRegistry.all()) {
			for (ClassDefinition.ActiveAbility active : def.actives()) {
				assertTrue(AbilityRoster.byAbility(active.id()) != null, active.id().toString());
			}
		}
	}

	@Test
	void rowsAreTheThreeAbilitiesInLaneOrder() {
		assertEquals(
				List.of(ClassRegistry.CHARGE_ABILITY, ClassRegistry.ROTATE_ABILITY,
						ClassRegistry.ROULETTE_ABILITY),
				AbilityRoster.all().stream().map(AbilityRoster.Row::ability).toList());
		assertEquals(
				List.of("Charge", "Rotate", "Roulette"),
				AbilityRoster.all().stream().map(AbilityRoster.Row::name).toList());
		assertEquals(
				List.of(Lane.CHARGE, Lane.ROTATE, Lane.ROULETTE),
				AbilityRoster.all().stream().map(AbilityRoster.Row::lane).toList());
	}

	@Test
	void aRowFiresTheAbilityItNames() {
		PlayerRuntime runtime = new PlayerRuntime();

		AbilityOutcome rotated = AbilityRoster.ROTATE.fire().fire(legionary(), runtime, 0, 0.5F);
		assertTrue(rotated.fired());
		assertEquals(RotateAbility.Stance.GLADIUS, runtime.state(0).stance());
		assertEquals("Gladius!", rotated.announcement().text());

		// The wheel reads the pressed roll through the same one-argument-shape fire.
		AbilityOutcome spun = AbilityRoster.ROULETTE.fire().fire(gambler(), runtime, 0, 0.5F);
		assertTrue(spun.fired());
		assertEquals(RouletteAbility.Outcome.CASH_OUT, runtime.state(0).rouletteOutcome());
	}

	@Test
	void rowsReadTheirOwnLane() {
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.arm(Lane.CHARGE, 0, ChargeAbility.WINDOW_TICKS * 50L);
		runtime.rotate(0, RotateAbility.Stance.GLADIUS);
		runtime.roulette(0, RouletteAbility.Outcome.HIGH_ROLLER);
		PlayerRuntime.State state = runtime.state(0);

		assertEquals(Lane.CHARGE.cooldownMs(), AbilityRoster.CHARGE.laneRemaining(state));
		assertEquals(Lane.ROTATE.cooldownMs(), AbilityRoster.ROTATE.laneRemaining(state));
		assertEquals(Lane.ROULETTE.cooldownMs(), AbilityRoster.ROULETTE.laneRemaining(state));
	}

	@Test
	void theDrawnRowIsTheRowTheBindFires() {
		assertEquals(AbilityRoster.CHARGE, BindMorph.rowFor(juggernaut()));
		assertEquals(AbilityRoster.ROTATE, BindMorph.rowFor(legionary()));
		assertEquals(AbilityRoster.ROULETTE, BindMorph.rowFor(gambler()));

		// A class carrying no active draws no line and fires nothing.
		ClassDefinition mystery = new ClassDefinition("infusedclasses:mystery",
				"Mystery", List.of(), List.of(), 0, "", List.of(), CritRule.universal());
		assertNull(BindMorph.rowFor(mystery));
		assertNull(BindMorph.rowFor(null));
	}

	@Test
	void unknownIdsFindNoRow() {
		assertNull(AbilityRoster.byAbility(
				"infusedclasses:mystery"));
	}

	@Test
	void laneReadsAgreeWithTheRuntime() {
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.arm(Lane.CHARGE, 0, ChargeAbility.WINDOW_TICKS * 50L);
		runtime.rotate(0, RotateAbility.Stance.GLADIUS);
		runtime.roulette(1_000, RouletteAbility.Outcome.HIGH_ROLLER);
		long now = 1_000;
		PlayerRuntime.State state = runtime.state(now);
		PlayerStatusPayload status = PlayerStatusPayload.of(juggernaut(), runtime, state, now);

		for (AbilityRoster.Row row : AbilityRoster.all()) {
			long fromPayload = row.laneRemaining(status);
			assertTrue(fromPayload > 0, row.name());
			assertEquals(row.laneRemaining(state), fromPayload, row.name());
		}
	}

	@Test
	void ridersReadTheirOwnWindow() {
		PlayerStatusPayload status = windows(21_000, 23_000, 24_000);

		assertRidersRead(AbilityRoster.CHARGE, status, 21_000);
		assertTrue(AbilityRoster.ROTATE.riders().isEmpty());
		assertRidersRead(AbilityRoster.ROULETTE, status, 24_000);
	}

	/** Every rider of the row reads the one window it is keyed to. */
	private static void assertRidersRead(AbilityRoster.Row row, PlayerStatusPayload status, long window) {
		assertFalse(row.riders().isEmpty(), row.name());
		for (AbilityRoster.Rider rider : row.riders()) {
			assertEquals(window, rider.remaining().applyAsLong(status), row.name());
		}
	}

	@Test
	void riderRulesFollowTheirFlags() {
		// Rotate is a pure toggle: it carries no riders at all.
		assertTrue(AbilityRoster.ROTATE.riders().isEmpty());

		// Zero is the dead band and draws nothing; a live band draws its own word.
		PlayerRuntime zero = new PlayerRuntime();
		zero.roulette(0, RouletteAbility.Outcome.ZERO);
		assertFalse(AbilityRoster.ROULETTE.riders().get(0).wanted().test(snapshot(zero)));

		PlayerRuntime highRoller = new PlayerRuntime();
		highRoller.roulette(0, RouletteAbility.Outcome.HIGH_ROLLER);
		PlayerStatusPayload spun = snapshot(highRoller);
		assertTrue(AbilityRoster.ROULETTE.riders().get(0).wanted().test(spun));
		assertEquals("High Roller", AbilityRoster.ROULETTE.riders().get(0).label().apply(spun));

		// The Juggernaut row rides a bare window: it draws whatever the bar did, and reads
		// only its own lane's window.
		PlayerRuntime holding = new PlayerRuntime();
		assertEquals(0, AbilityRoster.CHARGE.riders().get(0).remaining().applyAsLong(snapshot(holding)));
		assertTrue(holding.arm(Lane.CHARGE, 0, ChargeAbility.WINDOW_TICKS * 50L));
		PlayerStatusPayload armed = snapshot(holding);
		assertEquals(ChargeAbility.WINDOW_TICKS * 50L,
				AbilityRoster.CHARGE.riders().get(0).remaining().applyAsLong(armed));
	}

	private static ClassDefinition juggernaut() {
		return ClassRegistry.byId(ClassRegistry.JUGGERNAUT);
	}

	private static ClassDefinition legionary() {
		return ClassRegistry.byId(ClassRegistry.LEGIONARY);
	}

	private static ClassDefinition gambler() {
		return ClassRegistry.byId(ClassRegistry.GAMBLER);
	}

	/** A snapshot with only the three windows set, all distinct, so a rider reading the wrong one fails. */
	private static PlayerStatusPayload windows(long charge, long flip, long roulette) {
		EnumMap<Lane, LaneRead> lanes = new EnumMap<>(Lane.class);
		for (Lane lane : Lane.values()) {
			lanes.put(lane, new LaneRead(0, 0, false));
		}
		lanes.put(Lane.CHARGE, new LaneRead(0, charge, false));
		lanes.put(Lane.ROTATE, new LaneRead(0, flip, false));
		lanes.put(Lane.ROULETTE, new LaneRead(0, roulette, false));
		PlayerRuntime.State state = new PlayerRuntime.State(lanes,
				RouletteAbility.Outcome.HIGH_ROLLER, null, 0, 0);
		return new PlayerStatusPayload("infusedclasses:juggernaut", state, PlayerRuntime.BarRead.NONE);
	}

	/** The snapshot a server would send for this runtime; the class does not matter to what rows read. */
	private static PlayerStatusPayload snapshot(PlayerRuntime runtime) {
		return PlayerStatusPayload.of(juggernaut(), runtime, runtime.state(0), 0);
	}
}
