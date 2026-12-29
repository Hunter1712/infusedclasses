package com.hunter1712.infusedclasses;


/**
 * The class one player has chosen: validation, and the NBT round-trip that carries it across a
 * relog, with the Legionary's persisted rank points beside it. No clock reads and no transient
 * state, so this half of per-player state is obviously pure. One instance per player, supplied
 * by the mixin.
 *
 * Transient per-player state (passive stacks, cooldowns) lives in {@link PlayerRuntime}, which
 * the server entry holds per player instead.
 */
public final class PlayerClasses {
	public static final String NBT_KEY = "InfusedClass";
	public static final String RANK_POINTS_KEY = "LegionaryRankPoints";

	private String classId;
	private double rankPoints;

	public String classId() {
		return classId;
	}

	public boolean hasClass() {
		return classId != null;
	}

	/** Persisted Legionary rank points (fractional, as earned): they survive logout, never a death or a class change. */
	public double rankPoints() {
		return rankPoints;
	}

	/** Sets the persisted rank points, clamped inside the climb so a stale total can never read past it. */
	public void setRankPoints(double points) {
		rankPoints = LegionaryRank.clamp(points);
	}

	/** Reads the persisted rank total on login; a missing key reads as a fresh Legionary. */
	public void readRankPoints(double points) {
		rankPoints = LegionaryRank.clamp(points);
	}

	/** Rank points reset to Tiro at 0: death and changing away from Legionary both land here. */
	public void resetRank() {
		rankPoints = 0.0;
	}

	public void readId(String id) {
		ClassDefinition def = id == null ? null : ClassRegistry.byId(id);
		classId = def == null ? null : def.id();
	}

	/** Pure current definition, null when no class. No live player needed. */
	public ClassDefinition currentDefinition() {
		return classId == null ? null : ClassRegistry.byId(classId);
	}

	/**
	 * Pure validation: unknown and missing ids yield null. No live player needed.
	 * Any accepted pick resets the rank: changing away from Legionary starts over,
	 * and switching back starts at Tiro like a new Legionary.
	 */
	public ClassDefinition trySetClass(String id) {
		ClassDefinition def = id == null ? null : ClassRegistry.byId(id);
		if (def == null) {
			return null;
		}
		classId = def.id();
		resetRank();
		return def;
	}

	/** Copies the persisted choice to a fresh instance (respawn). The choice is all it copies: death resets the rank. */
	public void copyFrom(PlayerClasses other) {
		classId = other == null ? null : other.classId;
		resetRank();
	}
}
