package com.hunter1712.infusedclasses;


import java.util.List;

/**
 * Bulwark, the Juggernaut's chassis: always on while classed, never earned. Armored
 * from the first tick, slower on foot and slower swinging — the class starts tanky
 * and slow, and Momentum plus Charge are how it earns its pace back (ADR-0042). Pure
 * data; the applier writes it every tick while classed and the class-switch cleanup
 * takes it off, the same way as any row. (New meaning: Bulwark was the retired
 * Warrior passive name before ADR-0004; this row is a different kit.)
 */
public final class Bulwark {
	public static final String NAME = "Bulwark";
	/** Armor written from the first tick: the tanky start. */
	public static final double ARMOR_BONUS = 2.0;
	/** Toughness written from the first tick: hits land blunter. */
	public static final double TOUGHNESS_BONUS = 1.0;
	/** Move-speed penalty: half a step slower than Scutum's owner walks, always. */
	public static final double MOVE_PENALTY = -0.01;
	/** Attack-speed penalty: half the old Burden swing tax. */
	public static final double SWING_PENALTY = -0.2;
	/** Armor modifier id, resolved by the applier. */
	public static final String PLATE_ID =
			ModIds.MOD_ID + ":bulwark_plate";
	/** Toughness modifier id, resolved by the applier. */
	public static final String TOUGHNESS_ID =
			ModIds.MOD_ID + ":bulwark_toughness";
	/** Weight modifier id, resolved by the applier. */
	public static final String WEIGHT_ID =
			ModIds.MOD_ID + ":bulwark_weight";
	/** Swing modifier id, resolved by the applier. */
	public static final String SWING_ID =
			ModIds.MOD_ID + ":bulwark_swing";

	private Bulwark() {
	}

	/** Picker copy, generated from the numbers so it cannot drift from behaviour. */
	public static String desc() {
		return "+" + ConditionalPassive.amount(ARMOR_BONUS) + " armor, +"
				+ ConditionalPassive.amount(TOUGHNESS_BONUS) + " toughness, "
				+ ConditionalPassive.signedPercent(MOVE_PENALTY, ConditionalPassive.MOVE_BASE) + " speed, "
				+ ConditionalPassive.signedPercent(SWING_PENALTY, ConditionalPassive.ATTACK_BASE) + " attack speed";
	}

	/** The chassis as the definition's always-on row: the name, the copy and the four written rows. No deal mult. */
	public static ClassDefinition.AlwaysOn chassis() {
		return new ClassDefinition.AlwaysOn(NAME, desc(), List.of(
				new PassiveEffect.Modifier(ClassRegistry.ARMOR, PLATE_ID, ARMOR_BONUS),
				new PassiveEffect.Modifier(ClassRegistry.ARMOR_TOUGHNESS, TOUGHNESS_ID, TOUGHNESS_BONUS),
				new PassiveEffect.Modifier(ClassRegistry.MOVEMENT_SPEED, WEIGHT_ID, MOVE_PENALTY),
				new PassiveEffect.Modifier(ClassRegistry.ATTACK_SPEED, SWING_ID, SWING_PENALTY)));
	}
}
