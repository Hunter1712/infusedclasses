package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The stack's rows decision, asserted without a screen: roster per class, riders at
 * their window boundaries, whole-second rounding, ready versus lit.
 */
class StatusHudTest {
	private static final String JUGGERNAUT = "infusedclasses:juggernaut";
	private static final String LEGIONARY = "infusedclasses:legionary";
	private static final String GAMBLER = "infusedclasses:gambler";
	/** The Momentum word comes from the passive the row reads, not a HUD copy. */
	private static final String MOMENTUM =
			ClassRegistry.byId(ClassRegistry.JUGGERNAUT).passiveForTrigger(Trigger.ON_HIT_DEALT).name();

	/**
	 * A mutable snapshot template: tests set the few reads under test, then build. The
	 * pending flags mirror the runtime's own read — a lane holds its one-shot while its
	 * window lives, Rotate's only when the landing was Gladius — so a snapshot this
	 * builds reads like one the server would send.
	 */
	private static final class Snap {
		String classId = JUGGERNAUT;
		final Map<Lane, Long> lanes = new EnumMap<>(Lane.class);
		final Map<Lane, Long> windows = new EnumMap<>(Lane.class);
		/** Lanes whose one-shot was spent: the only pending flag a test sets by hand. */
		final Set<Lane> spent = EnumSet.noneOf(Lane.class);
		RouletteAbility.Outcome outcome;
		double stacks;
		long grace;
		long graceStamp;
		RotateAbility.Stance stance = RotateAbility.Stance.SCUTUM;
		double hotHand;
		long lastStandRemaining;
		long moraleRemaining;

		Snap lane(Lane lane, long remainingMs) {
			lanes.put(lane, remainingMs);
			return this;
		}

		Snap window(Lane lane, long remainingMs) {
			windows.put(lane, remainingMs);
			return this;
		}

		Snap spend(Lane lane) {
			spent.add(lane);
			return this;
		}

		PlayerStatusPayload build() {
			EnumMap<Lane, LaneRead> reads = new EnumMap<>(Lane.class);
			for (Lane lane : Lane.values()) {
				long windowMs = windows.getOrDefault(lane, 0L);
				boolean pending = windowMs > 0 && !spent.contains(lane);
				reads.put(lane, new LaneRead(lanes.getOrDefault(lane, 0L), windowMs, pending));
			}
			return new PlayerStatusPayload(classId,
					new PlayerRuntime.State(reads, outcome, stance, hotHand, lastStandRemaining, moraleRemaining),
					new PlayerRuntime.BarRead(stacks, grace, graceStamp));
		}
	}

	private static List<StatusHud.Row> rows(PlayerStatusPayload status, long elapsedMs) {
		return StatusHud.rows(status, elapsedMs);
	}

	private static StatusHud.Row row(PlayerStatusPayload status, int index) {
		return rows(status, 0).get(index);
	}

	private static StatusHud.Chip chip(PlayerStatusPayload status, int rowIndex, int chipIndex) {
		return row(status, rowIndex).chips().get(chipIndex);
	}

	private static StatusHud.Chip lane(String label, String value) {
		return new StatusHud.Chip(label, value, true, false);
	}

	private static StatusHud.Chip ready(String label) {
		return new StatusHud.Chip(label, "", false, false);
	}

	private static StatusHud.Chip rider(String label, String value) {
		return new StatusHud.Chip(label, value, true, true);
	}

	@Test
	void classlessAndUnknownRenderNoRows() {
		Snap classless = new Snap();
		classless.classId = "";
		assertEquals(List.of(), rows(classless.build(), 0));

		Snap unknown = new Snap();
		unknown.classId = "infusedclasses:nope";
		assertEquals(List.of(), rows(unknown.build(), 0));
	}

	@Test
	void readyJuggernautShowsOneDimWordLane() {
		assertEquals(List.of(
				new StatusHud.Row(List.of(ready(AbilityRoster.CHARGE.name())))),
				rows(new Snap().build(), 0));
	}

	@Test
	void coolingLanesLightUpWithWholeSecondNumbers() {
		long[] remaining = {10_000, 9_999, 1_000, 999, 1};
		String[] text = {"10s", "10s", "1s", "1s", "1s"};
		for (int i = 0; i < remaining.length; i++) {
			Snap snap = new Snap().lane(Lane.CHARGE, remaining[i]);
			assertEquals(text[i], chip(snap.build(), 0, 0).value(), "charge " + remaining[i] + "ms");
			assertTrue(chip(snap.build(), 0, 0).lit());
			assertEquals(AbilityRoster.CHARGE.name(), chip(snap.build(), 0, 0).label());
		}
	}

	@Test
	void elapsedCountsDownAndReadyLandsAtItsBoundary() {
		PlayerStatusPayload status = new Snap().lane(Lane.CHARGE, 10_000).build();

		assertEquals("5s", rows(status, 5_000).get(0).chips().get(0).value());
		assertEquals("1s", rows(status, 9_001).get(0).chips().get(0).value());
		assertEquals(ready(AbilityRoster.CHARGE.name()), rows(status, 10_000).get(0).chips().get(0));
		assertEquals(ready(AbilityRoster.CHARGE.name()), rows(status, 15_000).get(0).chips().get(0));
	}

	@Test
	void chargeWindowRiderIsABareNumberForItsWholeLife() {
		Snap snap = new Snap().window(Lane.CHARGE, 5_000);
		assertEquals(rider("", "5s"), chip(snap.build(), 0, 1));

		// The price is paid at the press: the countdown is the whole story.
		snap.spend(Lane.CHARGE);
		assertEquals(rider("", "5s"), chip(snap.build(), 0, 1));

		// The rider counts with elapsed; the window expiring drops it.
		assertEquals(rider("", "3s"), rows(snap.build(), 2_000).get(0).chips().get(1));
		assertEquals(1, rows(snap.build(), 5_000).get(0).chips().size());
	}

	@Test
	void rotateCarriesNoRider() {
		Snap snap = new Snap();
		snap.classId = LEGIONARY;
		snap.window(Lane.ROTATE, 5_000);

		// Flipping arms nothing: the Rotate line is its word alone, and the
		// stance row is its word alone.
		assertEquals(1, row(snap.build(), 1).chips().size());
		assertEquals(1, row(snap.build(), 0).chips().size());
	}

	@Test
	void lastStandAndMoraleRowsEachShowTheirOwnCount() {
		Snap snap = new Snap();
		snap.classId = LEGIONARY;
		snap.lastStandRemaining = 42_000;
		snap.moraleRemaining = 4_000;

		// Two passives, two rows: Last Stand with its re-arm seconds, Morale with its own.
		assertEquals(new StatusHud.Chip(LastStand.NAME, "42s", true, false), chip(snap.build(), 2, 0));
		assertEquals(new StatusHud.Chip(Morale.NAME, "4s", true, false), chip(snap.build(), 3, 0));
		// Elapsed counts both down.
		assertEquals("41s", rows(snap.build(), 1_000).get(2).chips().get(0).value());
		assertEquals(new StatusHud.Chip(Morale.NAME, "3s", true, false), rows(snap.build(), 1_000).get(3).chips().get(0));

		// Ready with no Morale: neither row draws (the save is ready, nothing to show).
		snap.lastStandRemaining = 0;
		snap.moraleRemaining = 0;
		assertEquals(2, rows(snap.build(), 0).size());

		// Morale alone draws its own row only.
		snap.moraleRemaining = 3_000;
		assertEquals(3, rows(snap.build(), 0).size());
		assertEquals(new StatusHud.Chip(Morale.NAME, "3s", true, false), chip(snap.build(), 2, 0));
	}

	@Test
	void rouletteOutcomeRiderCarriesTheBandWord() {
		Snap snap = new Snap();
		snap.classId = GAMBLER;
		snap.window(Lane.ROULETTE, 10_000);

		snap.outcome = RouletteAbility.Outcome.HIGH_ROLLER;
		assertEquals(rider("High Roller", "10s"), chip(snap.build(), 0, 1));
		snap.outcome = RouletteAbility.Outcome.BODYGUARD;
		assertEquals(rider("Bodyguard", "10s"), chip(snap.build(), 0, 1));
		snap.outcome = RouletteAbility.Outcome.CASH_OUT;
		assertEquals(rider("Cash Out", "10s"), chip(snap.build(), 0, 1));
		snap.outcome = RouletteAbility.Outcome.IRON_CHIPS;
		assertEquals(rider("Iron Chips", "10s"), chip(snap.build(), 0, 1));
		snap.outcome = RouletteAbility.Outcome.DOUBLE_DOWN;
		assertEquals(rider("Double Down", "10s"), chip(snap.build(), 0, 1));
		snap.outcome = RouletteAbility.Outcome.JACKPOT;
		assertEquals(rider("Jackpot", "10s"), chip(snap.build(), 0, 1));

		snap.outcome = RouletteAbility.Outcome.ZERO;
		assertEquals(1, row(snap.build(), 0).chips().size());
		snap.outcome = null;
		assertEquals(1, row(snap.build(), 0).chips().size());
	}

	@Test
	void momentumRowCarriesStacksAndGraceAndVanishesAtZero() {
		Snap snap = new Snap();
		snap.stacks = 12;
		snap.grace = 4_200;

		assertEquals(new StatusHud.Chip(MOMENTUM, "12.0 \u00b7 5s", true, false), chip(snap.build(), 1, 0));
		assertEquals(new StatusHud.Chip(MOMENTUM, "12.0 \u00b7 4s", true, false),
				rows(snap.build(), 1_000).get(1).chips().get(0));

		// Part stacks show one decimal, so a fractional bar is visible currency.
		snap.stacks = 12.6;
		assertEquals(new StatusHud.Chip(MOMENTUM, "12.6 \u00b7 5s", true, false), chip(snap.build(), 1, 0));

		snap.stacks = 0;
		snap.grace = 0;
		assertEquals(1, rows(snap.build(), 0).size());
	}

	@Test
	void momentumRowCarriesNoCheckpointWord() {
		Snap snap = new Snap();

		// No tiers any more: every count draws the same single chip, name plus stacks.
		for (double stacks : new double[] {1, 15, 30, 45, Momentum.MAX_STACKS}) {
			snap.stacks = stacks;
			assertEquals(1, rows(snap.build(), 0).get(1).chips().size());
			assertEquals(false, rows(snap.build(), 0).get(1).chips().get(0).rider());
		}
	}

	@Test
	void momentumGraceNeverPrintsZero() {
		Snap snap = new Snap();
		snap.stacks = 12;
		snap.grace = 4_200;
		PlayerStatusPayload status = snap.build();

		// The grace spent out while the snapshot still carries stacks: bare stacks, no `0s`.
		assertEquals(new StatusHud.Chip(MOMENTUM, "12.0", true, false), rows(status, 4_200).get(1).chips().get(0));
		assertEquals(new StatusHud.Chip(MOMENTUM, "12.0", true, false), rows(status, 9_000).get(1).chips().get(0));
	}

	@Test
	void hotHandRowOnlyAboveZeroAndOneDecimal() {
		Snap snap = new Snap();
		snap.classId = GAMBLER;
		snap.hotHand = 3.0;

		assertEquals(new StatusHud.Chip(CritRule.HOT_HAND, "3.0", true, false), chip(snap.build(), 1, 0));

		// Part points show one decimal, like the Momentum counts.
		snap.hotHand = 2.5;
		assertEquals(new StatusHud.Chip(CritRule.HOT_HAND, "2.5", true, false), chip(snap.build(), 1, 0));

		snap.hotHand = 0.0;
		assertEquals(1, rows(snap.build(), 0).size());
	}

	@Test
	void legionaryStanceRowLeadsWithItsStanceWord() {
		Snap gladius = new Snap();
		gladius.classId = LEGIONARY;
		gladius.stance = RotateAbility.Stance.GLADIUS;
		assertEquals(new StatusHud.Chip(RotateAbility.Stance.GLADIUS.displayName(), "", true, false), chip(gladius.build(), 0, 0));

		Snap scutum = new Snap();
		scutum.classId = LEGIONARY;
		assertEquals(new StatusHud.Chip(RotateAbility.Stance.SCUTUM.displayName(), "", true, false), chip(scutum.build(), 0, 0));
		// Stance row, skill row: no state rows for a Legionary.
		assertEquals(2, rows(scutum.build(), 0).size());
	}

	@Test
	void theSkillRowDrawsTheRowTheBindFires() {
		// The Gambler's one line is the wheel's row — the same row the bind fires from,
		// so the stack cannot draw another ability.
		Snap gambler = new Snap();
		gambler.classId = GAMBLER;
		gambler.lane(Lane.ROULETTE, 20_000);

		assertEquals(List.of(
				new StatusHud.Row(List.of(lane(RouletteAbility.NAME, "20s")))),
				rows(gambler.build(), 0));
	}
}
