package com.hunter1712.infusedclasses;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * What a class switch must take off: the sweep set. Every modifier the old class's kit
 * could write — its bars' rows, its always-on rows, and the whole list of every
 * window-aura family it marks — minus every (attribute, modifier id) pair the new class
 * writes. One entry per pair, so a kit naming a pair twice sweeps once; keyed by the
 * pair, so a class that re-earns a modifier keeps it and the next tick rewrites its
 * value, a family both classes mark is left to the family's own sweep, and the same id
 * on another attribute never keeps the old one. Pure: the wiring only removes.
 * Assertable without a player, which is the point — a switch that orphans a modifier
 * is invisible in game until the attribute stays wrong forever.
 */
public final class PassiveSweep {
	private PassiveSweep() {
	}

	/** One written slot: the attribute a modifier lands on with the id it lands under. */
	private record Slot(AttributeRef attribute, String modifierId) {
		static Slot of(PassiveEffect.Modifier modifier) {
			return new Slot(modifier.attribute(), modifier.modifierId());
		}
	}

	/** The sweep set for one switch, empty when the class did not change. */
	public static List<PassiveEffect.Modifier> sweepFor(ClassDefinition oldDef, ClassDefinition newDef) {
		if (oldDef == newDef) {
			return List.of();
		}
		Set<Slot> stillWritten = new HashSet<>();
		for (PassiveEffect.Modifier kept : writtenBy(newDef)) {
			stillWritten.add(Slot.of(kept));
		}
		Set<Slot> sweptSlots = new HashSet<>();
		List<PassiveEffect.Modifier> swept = new ArrayList<>();
		for (PassiveEffect.Modifier written : writtenBy(oldDef)) {
			Slot slot = Slot.of(written);
			if (!stillWritten.contains(slot) && sweptSlots.add(slot)) {
				swept.add(written);
			}
		}
		return swept;
	}

	/**
	 * Every modifier a class's kit can put on the player: its bars' rows, its always-on
	 * rows, and the whole modifier list of each window family whose marker it holds — the
	 * same sets the tick can write, read through the same mapping. Empty for no class.
	 */
	private static List<PassiveEffect.Modifier> writtenBy(ClassDefinition def) {
		if (def == null) {
			return List.of();
		}
		List<PassiveEffect.Modifier> all = new ArrayList<>();
		for (ConditionalPassive passive : def.passives()) {
			all.addAll(passive.allRows());
		}
		for (ClassDefinition.AlwaysOn alwaysOn : def.alwaysOn()) {
			all.addAll(alwaysOn.modifiers());
		}
		for (WindowFamily family : WindowFamily.allFamilies()) {
			if (def.hasAbility(family.marker())) {
				all.addAll(family.all());
			}
		}
		return all;
	}
}
