package com.hunter1712.infusedclasses;


import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * All classes. Adding a class = one definition here. Juggernaut carries Bulwark (the
 * always-on armored chassis) plus one Momentum bar, spent by its one active, Charge.
 * Legionary carries Rotate; its stances are transient auras, not passives. Gambler
 * carries the free Roulette wheel, with Crooked Dice and Hot Hand generated from its
 * crit rule and rendering as its passives.
 */
public final class ClassRegistry {
	public static final String JUGGERNAUT = ModIds.MOD_ID + ":juggernaut";
	public static final String CHARGE_ABILITY = ModIds.MOD_ID + ":charge";
	public static final String LEGIONARY = ModIds.MOD_ID + ":legionary";
	public static final String ROTATE_ABILITY = ModIds.MOD_ID + ":rotate";
	public static final String GAMBLER = ModIds.MOD_ID + ":gambler";
	public static final String ROULETTE_ABILITY = ModIds.MOD_ID + ":roulette";
	/** ponytail: attribute ids rather than vanilla holders, so the passive stays bootstrap-free. */
	public static final AttributeRef ARMOR = new AttributeRef("minecraft:armor");
	public static final AttributeRef ATTACK_SPEED = new AttributeRef("minecraft:attack_speed");
	public static final AttributeRef MOVEMENT_SPEED = new AttributeRef("minecraft:movement_speed");
	public static final AttributeRef ARMOR_TOUGHNESS = new AttributeRef("minecraft:armor_toughness");
	public static final AttributeRef KNOCKBACK_RESISTANCE = new AttributeRef("minecraft:knockback_resistance");

	/** Every attribute this mod writes, in one list: the join sweep reads it, so a new written attribute cannot be missed. */
	public static final List<AttributeRef> WRITTEN_ATTRIBUTES =
			List.of(ARMOR, ATTACK_SPEED, MOVEMENT_SPEED, ARMOR_TOUGHNESS, KNOCKBACK_RESISTANCE);

	private static final Map<String, ClassDefinition> BY_ID = new LinkedHashMap<>();

	static {
		register(new ClassDefinition(
				JUGGERNAUT,
				"Juggernaut",
				List.of(Momentum.PASSIVE),
				List.of(Bulwark.chassis()),
				0xFFE74C3C,
				List.of(new ClassDefinition.ActiveAbility(
						CHARGE_ABILITY, ChargeAbility.NAME, ChargeAbility.desc())),
				CritRule.universal()));

		register(new ClassDefinition(
				LEGIONARY,
				"Legionary",
				List.of(),
				List.of(),
				0xFFB87333,
				List.of(new ClassDefinition.ActiveAbility(
						ROTATE_ABILITY, RotateAbility.NAME, RotateAbility.desc())),
				CritRule.universal()));

		register(new ClassDefinition(
				GAMBLER,
				"Gambler",
				List.of(),
				List.of(),
				0xFFD4AF37,
				List.of(new ClassDefinition.ActiveAbility(
						ROULETTE_ABILITY, RouletteAbility.NAME, RouletteAbility.desc())),
				CritRule.crookedDice()));
	}

	private ClassRegistry() {
	}

	private static void register(ClassDefinition d) {
		if (d.actives().isEmpty()) {
			throw new IllegalArgumentException("Playable class " + d.id() + " must carry an ability");
		}
		BY_ID.put(d.id(), d);
	}

	public static Collection<ClassDefinition> all() {
		return Collections.unmodifiableCollection(BY_ID.values());
	}

	public static ClassDefinition byId(String id) {
		if (id == null) {
			return null;
		}
		return BY_ID.get(id);
	}
}
