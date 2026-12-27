package com.hunter1712.infusedclasses;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Conditional-passive stacks: the transient half of per-player state. Time is passed in rather
 * than read, so the feed, the per-second bleed and the price are asserted without waiting, and
 * the class is passed in rather than looked up, so this module holds no reference to a player's
 * choice. Stacks are addressed by the passive definition, the same way production does. Counts
 * are fractional (ADR-0037): a dealt hit feeds its trigger amount scaled by swing charge.
 */
class ConditionalPassiveStacksTest {

	@Test
	void aFullChargeHitFeedsTheWholeAmount() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;

		runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, base, 1.0F);

		assertEquals(1.0, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void aPartChargeHitFeedsPartOfTheAmount() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;

		runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, base, 0.65F);

		assertEquals(0.65, runtime.stacks(momentum()), 1e-6);
	}

	@Test
	void aZeroChargeHitFeedsNothingAndStampsNothing() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;

		runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, base, 0.0F);

		assertEquals(0.0, runtime.stacks(momentum()), 1e-9);
		assertEquals(0, runtime.bar(momentum(), base).graceStampMs());
	}

	@Test
	void stacksCapAtMaxStacks() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;

		for (int i = 0; i < 70; i++) {
			runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, base, 1.0F);
		}

		assertEquals(Momentum.MAX_STACKS, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void weakHitsFeedSlowlyInsteadOfNothing() {
		PlayerRuntime runtime = new PlayerRuntime();

		runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, 0, 0.5F);

		assertEquals(0.5, runtime.stacks(momentum()), 1e-6);
	}

	@Test
	void aPassiveDoesNotEarnOnATriggerItDoesNotName() {
		// With one trigger value left, the isolation pin is: a passive whose earns do not
		// name the trigger pays nothing even when another passive on the class does.
		ConditionalPassive swift = new ConditionalPassive("Swift",
				List.of(), 4.0,
				List.of(new ConditionalPassive.Tier(2.0, "Quick", 0.5, -0.001, 0.25)), 2);
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.onTrigger(withPassives(swift, momentum()), Trigger.ON_HIT_DEALT, 0, 1.0F);

		assertEquals(0.0, runtime.stacks(swift), 1e-9);
		assertEquals(1.0, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void amountsComeFromThePassiveAndAMissingClassIsInert() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;

		// Swift pays double per dealt hit, on its own shorter clock.
		ConditionalPassive swift = new ConditionalPassive("Swift",
				List.of(new ConditionalPassive.Earn(Trigger.ON_HIT_DEALT, 2.0)), 4.0,
				List.of(new ConditionalPassive.Tier(2.0, "Quick", 0.5, -0.001, 0.25)), 2);
		runtime.onTrigger(withPassives(swift), Trigger.ON_HIT_DEALT, base, 1.0F);

		assertEquals(2.0, runtime.stacks(swift), 1e-9);

		PlayerRuntime noClass = new PlayerRuntime();
		noClass.onTrigger(null, Trigger.ON_HIT_DEALT, base, 1.0F);

		assertEquals(0.0, noClass.stacks(momentum()), 1e-9);
	}

	@Test
	void stacksAreTransientNotPersistedOrCopied() {
		PlayerClasses oldClasses = new PlayerClasses();
		oldClasses.trySetClass(ClassRegistry.JUGGERNAUT);
		PlayerRuntime oldRuntime = new PlayerRuntime();
		oldRuntime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, System.currentTimeMillis(), 1.0F);

		assertEquals(ClassRegistry.JUGGERNAUT.toString(), oldClasses.classId());

		// Stacks live in the transient half and never reach the saved payload: the whole
		// persisted content is still the one choice id, however many stacks have been earned.
		oldRuntime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, System.currentTimeMillis(), 1.0F);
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
		runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, base, 1.0F);

		runtime.decay(juggernaut(), base + 5_000);

		assertEquals(1.0, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void aMillisecondPastTheGraceLosesOneThenOnePerSecond() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;
		for (int i = 0; i < 5; i++) {
			runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, base, 1.0F);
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
			runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, base, 1.0F);
		}

		runtime.decay(juggernaut(), base + 10_000);

		assertEquals(0.0, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void decayStopsAtAFractionalRemainder() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;
		for (int i = 0; i < 7; i++) {
			runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, base, 1.0F);
		}
		runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, base, 0.6F);

		// 7.6 held: two owed seconds take 2.0 and keep the part stack.
		runtime.decay(juggernaut(), base + 7_000);

		assertEquals(5.6, runtime.stacks(momentum()), 1e-6);
	}

	@Test
	void aFeedAtAnyPointRestartsTheBleed() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;
		runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, base, 1.0F);

		runtime.decay(juggernaut(), base + 4_000);
		runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, base + 4_000, 1.0F);
		runtime.decay(juggernaut(), base + 8_000);

		assertEquals(2.0, runtime.stacks(momentum()), 1e-9);

		runtime.decay(juggernaut(), base + 9_001);
		assertEquals(1.0, runtime.stacks(momentum()), 1e-9);
	}

	@Test
	void theFloorIsZeroAndNeverNegative() {
		PlayerRuntime runtime = new PlayerRuntime();
		runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, 0, 1.0F);

		runtime.decay(juggernaut(), 1_000_000);

		assertEquals(0.0, runtime.stacks(momentum()), 1e-9);
		assertEquals(0, runtime.bar(momentum(), 1_000_000).graceRemainingMs());
		assertEquals(0, runtime.bar(momentum(), 1_000_000).graceStampMs());
	}

	@Test
	void spendLeavesTheRemainderAndReportsWhatItTook() {
		PlayerRuntime runtime = new PlayerRuntime();
		for (int i = 0; i < 7; i++) {
			runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, 0, 1.0F);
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
			runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, 0, 1.0F);
		}
		runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, 0, 0.6F);

		// Offload's exact 5.0 spend keeps a 2.6 remainder: part stacks are real currency.
		assertEquals(5.0, runtime.spendStacks(momentum(), 5.0), 1e-9);
		assertEquals(2.6, runtime.stacks(momentum()), 1e-6);
	}

	@Test
	void aSpendDoesNotRestartTheBleed() {
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;
		for (int i = 0; i < 8; i++) {
			runtime.onTrigger(juggernaut(), Trigger.ON_HIT_DEALT, base, 1.0F);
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
			runtime.onTrigger(def, Trigger.ON_HIT_DEALT, base, 1.0F);
		}
		assertEquals(4.0, runtime.stacks(swift), 1e-9);

		runtime.decay(def, base + 2_000);
		assertEquals(4.0, runtime.stacks(swift), 1e-9, "still inside its own two-second grace");

		runtime.decay(def, base + 2_001);
		assertEquals(3.0, runtime.stacks(swift), 1e-9, "past grace, one per second");
	}

	@Test
	void eachPassiveIsCountedSeparatelyByItsOwnAmount() {
		ConditionalPassive swift = new ConditionalPassive("Swift",
				List.of(new ConditionalPassive.Earn(Trigger.ON_HIT_DEALT, 1.0)), 4.0,
				List.of(new ConditionalPassive.Tier(2.0, "Quick", 0.5, -0.001, 0.25)), 2);
		ClassDefinition def = withPassives(momentum(), swift);
		PlayerRuntime runtime = new PlayerRuntime();
		long base = 1_000_000L;

		runtime.onTrigger(def, Trigger.ON_HIT_DEALT, base, 1.0F);
		runtime.onTrigger(def, Trigger.ON_HIT_DEALT, base, 1.0F);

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
