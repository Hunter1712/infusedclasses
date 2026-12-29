package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Conditional-passive stacks: the transient half of per-player state. Time is passed in rather
 * than read, so the feed, the per-second bleed and the price are asserted without waiting, and
 * the class is passed in rather than looked up, so this module holds no reference to a player's
 * choice. Stacks are addressed by the passive definition, the same way production does. Counts
 * are fractional: a dealt hit feeds by the damage it dealt (ADR-0038).
 */
class ConditionalPassiveStacksTest {

	@Test
	void aFeedMovesTheBarByItsExactAmount() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;

		runtime.feedStacks(momentum(), 1.0, base);

		assertEquals(1.0, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void aFractionalFeedMovesPartStacks() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;

		runtime.feedStacks(momentum(), 0.65, base);

		assertEquals(0.65, runtime.stacks(momentum()), 1e-6);
	}

	@Test
	void aZeroFeedMovesNothingAndStampsNothing() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;

		runtime.feedStacks(momentum(), 0.0, base);

		assertEquals(0.0, runtime.stacks(momentum()), 1e-9);
		assertEquals(0, runtime.bar(momentum(), base).graceStampMs());
	}

	@Test
	void stacksCapAtMaxStacks() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;

		for (int i = 0; i < 70; i++) {
			runtime.feedStacks(momentum(), 1.0, base);
		}

		assertEquals(Momentum.MAX_STACKS, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void aSmallFeedStillMovesTheBar() {
		PlayerRuntime runtime = new PlayerRuntime();

		runtime.feedStacks(momentum(), 0.5, 0);

		assertEquals(0.5, runtime.stacks(momentum()), 1e-6);
	}

	@Test
	void aFeedIsAddressedByThePassiveItself() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;

		// Swift's own bar takes the exact amount fed to it, on its own shorter clock.
		ConditionalPassive swift = new ConditionalPassive("Swift",
				List.of(new ConditionalPassive.Earn(Trigger.ON_HIT_DEALT, 2.0)), 4.0,
				List.of(new ConditionalPassive.Tier(2.0, "Quick", 0.5, -0.001, 0.25)), 2);
		runtime.feedStacks(swift, 2.0, base);

		assertEquals(2.0, runtime.stacks(swift), 1e-9);
	}

	@Test
	void stacksAreTransientNotPersistedOrCopied() {
		PlayerClasses oldClasses = new PlayerClasses();
		oldClasses.trySetClass(ClassRegistry.JUGGERNAUT);
		PlayerRuntime oldRuntime = new PlayerRuntime();
		oldRuntime.feedStacks(momentum(), 1.0, System.currentTimeMillis());

		assertEquals(ClassRegistry.JUGGERNAUT.toString(), oldClasses.classId());

		// Stacks live in the transient half and never reach the saved payload: the whole
		// persisted content is still the one choice id, however many stacks have been earned.
		oldRuntime.feedStacks(momentum(), 1.0, System.currentTimeMillis());
		assertEquals(2.0, oldRuntime.stacks(momentum()), 1e-9);
		assertEquals(ClassRegistry.JUGGERNAUT.toString(), oldClasses.classId());

		// The respawn copy carries the choice and nothing else, and reads back as the same id.
		PlayerClasses newClasses = new PlayerClasses();
		newClasses.copyFrom(oldClasses);

		assertEquals(ClassRegistry.JUGGERNAUT.toString(), newClasses.classId());
		assertEquals(ClassRegistry.JUGGERNAUT, newClasses.currentDefinition().id());
	}

	@Test
	void quietFiveSecondsLoseNothing() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;
		runtime.feedStacks(momentum(), 1.0, base);

		runtime.decay(juggernaut(), base + 5_000);

		assertEquals(1.0, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void aMillisecondPastTheGraceLosesOneThenOnePerSecond() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;
		for (int i = 0; i < 5; i++) {
			runtime.feedStacks(momentum(), 1.0, base);
		}

		runtime.decay(juggernaut(), base + 5_001);
		assertEquals(4.0, runtime.stacks(momentum()), 1e-9);

		runtime.decay(juggernaut(), base + 6_000);
		assertEquals(4.0, runtime.stacks(momentum()), 1e-9, "the next loss is not owed until its own second");

		runtime.decay(juggernaut(), base + 6_001);
		assertEquals(3.0, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void aLongQuietBarCatchesUpInOneStep() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;
		for (int i = 0; i < 5; i++) {
			runtime.feedStacks(momentum(), 1.0, base);
		}

		runtime.decay(juggernaut(), base + 10_000);

		assertEquals(0.0, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void decayStopsAtAFractionalRemainder() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;
		for (int i = 0; i < 7; i++) {
			runtime.feedStacks(momentum(), 1.0, base);
		}
		runtime.feedStacks(momentum(), 0.6, base);

		// 7.6 held: two owed seconds take 2.0 and keep the part stack.
		runtime.decay(juggernaut(), base + 7_000);

		assertEquals(5.6, runtime.stacks(momentum()), 1e-6);
	}

	@Test
	void aFeedAtAnyPointRestartsTheBleed() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;
		runtime.feedStacks(momentum(), 1.0, base);

		runtime.decay(juggernaut(), base + 4_000);
		runtime.feedStacks(momentum(), 1.0, base + 4_000);
		runtime.decay(juggernaut(), base + 8_000);

		assertEquals(2.0, runtime.stacks(momentum()), 1e-9);

		runtime.decay(juggernaut(), base + 9_001);
		assertEquals(1.0, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void theFloorIsZeroAndNeverNegative() {
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.feedStacks(momentum(), 1.0, 0);

		runtime.decay(juggernaut(), 1_000_000);

		assertEquals(0.0, runtime.stacks(momentum()), 1e-9);
		assertEquals(0, runtime.bar(momentum(), 1_000_000).graceRemainingMs());
		assertEquals(0, runtime.bar(momentum(), 1_000_000).graceStampMs());
	}

	@Test
	void spendLeavesTheRemainderAndReportsWhatItTook() {
		PlayerRuntime runtime = new PlayerRuntime();
		for (int i = 0; i < 7; i++) {
			runtime.feedStacks(momentum(), 1.0, 0);
		}

		assertEquals(5.0, runtime.spendStacks(momentum(), 5.0), 1e-9);
		assertEquals(2.0, runtime.stacks(momentum()), 1e-9);

		assertEquals(2.0, runtime.spendStacks(momentum(), 5.0), 1e-9);
		assertEquals(0.0, runtime.stacks(momentum()), 1e-9);

		assertEquals(0.0, runtime.spendStacks(momentum(), 5.0), 1e-9);
	}

	@Test
	void aFractionalSpendKeepsTheExactRemainder() {
		PlayerRuntime runtime = new PlayerRuntime();
		for (int i = 0; i < 7; i++) {
			runtime.feedStacks(momentum(), 1.0, 0);
		}
		runtime.feedStacks(momentum(), 0.6, 0);

		// Offload's exact 5.0 spend keeps a 2.6 remainder: part stacks are real currency.
		assertEquals(5.0, runtime.spendStacks(momentum(), 5.0), 1e-9);
		assertEquals(2.6, runtime.stacks(momentum()), 1e-6);
	}

	@Test
	void aSpendDoesNotRestartTheBleed() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;
		for (int i = 0; i < 8; i++) {
			runtime.feedStacks(momentum(), 1.0, base);
		}

		assertEquals(5.0, runtime.spendStacks(momentum(), 5.0), 1e-9);
		assertEquals(3.0, runtime.stacks(momentum()), 1e-9);

		// The feed stamp still runs from the last hit, not from the spend.
		runtime.decay(juggernaut(), base + 5_001);
		assertEquals(2.0, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void theDecayStepIsPureAndCoversWholeSeconds() {
		assertEquals(new PassiveStacks.Decay(3.0, 5_000, 0.0), PassiveStacks.nextDecay(3.0, 5_000, 4_000));
		assertEquals(new PassiveStacks.Decay(3.0, 5_000, 0.0), PassiveStacks.nextDecay(3.0, 5_000, 5_000));
		assertEquals(new PassiveStacks.Decay(2.0, 6_000, 1.0), PassiveStacks.nextDecay(3.0, 5_000, 5_001));
		assertEquals(new PassiveStacks.Decay(2.0, 6_000, 1.0), PassiveStacks.nextDecay(3.0, 5_000, 6_000));
		assertEquals(new PassiveStacks.Decay(1.0, 7_000, 2.0), PassiveStacks.nextDecay(3.0, 5_000, 6_001));
		assertEquals(new PassiveStacks.Decay(0.0, 0, 3.0), PassiveStacks.nextDecay(3.0, 5_000, 7_001));
		assertEquals(new PassiveStacks.Decay(0.0, 0, 0.0), PassiveStacks.nextDecay(0.0, 5_000, 9_000));
		assertEquals(new PassiveStacks.Decay(0.0, 0, 0.6), PassiveStacks.nextDecay(0.6, 5_000, 9_000));
	}

	@Test
	void capAndGraceComeFromThePassiveNotFromThisModule() {
		ConditionalPassive swift = new ConditionalPassive("Swift",
				List.of(new ConditionalPassive.Earn(Trigger.ON_HIT_DEALT, 1.0)), 4.0,
				List.of(new ConditionalPassive.Tier(2.0, "Quick", 0.5, -0.001, 0.25)), 2);
		ClassDefinition def = withPassives(swift);
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;

		for (int i = 0; i < 6; i++) {
			runtime.feedStacks(swift, 1.0, base);
		}
		assertEquals(4.0, runtime.stacks(swift), 1e-9);

		runtime.decay(def, base + 2_000);
		assertEquals(4.0, runtime.stacks(swift), 1e-9, "still inside its own two-second grace");

		runtime.decay(def, base + 2_001);
		assertEquals(3.0, runtime.stacks(swift), 1e-9, "past grace, one per second");
	}

	@Test
	void eachPassiveIsCountedSeparately() {
		ConditionalPassive swift = new ConditionalPassive("Swift",
				List.of(new ConditionalPassive.Earn(Trigger.ON_HIT_DEALT, 1.0)), 4.0,
				List.of(new ConditionalPassive.Tier(2.0, "Quick", 0.5, -0.001, 0.25)), 2);
		ClassDefinition def = withPassives(momentum(), swift);
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;

		runtime.feedStacks(momentum(), 1.0, base);
		runtime.feedStacks(swift, 1.0, base);
		runtime.feedStacks(momentum(), 1.0, base);
		runtime.feedStacks(swift, 1.0, base);

		assertEquals(2.0, runtime.stacks(momentum()), 1e-9);
		assertEquals(2.0, runtime.stacks(swift), 1e-9);
	}

	private static ClassDefinition juggernaut() {
		return ClassRegistry.byId(ClassRegistry.JUGGERNAUT);
	}

	/** The one passive on the juggernaut, addressed the way the entry addresses it. */
	private static ConditionalPassive momentum() {
		return juggernaut().passives().get(0);
	}

	/** A class carrying exactly the given passives, so a rule can be read off a passive of our own. */
	private static ClassDefinition withPassives(ConditionalPassive... passives) {
		return new ClassDefinition("infusedclasses:test", "Test",
				List.of(passives), List.of(), 0, "", List.of(), List.of(), CritRule.universal());
	}
}
