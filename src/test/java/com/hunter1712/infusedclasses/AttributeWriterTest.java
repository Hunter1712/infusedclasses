package com.hunter1712.infusedclasses;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The join sweep's filter: permanent modifiers saved by older builds ride player data,
 * and only this mod's own namespace is swept — another mod's or vanilla's modifiers are
 * never touched.
 */
class AttributeWriterTest {
	private static AttributeModifier modifier(String id) {
		return new AttributeModifier(Identifier.parse(id), 1.0, AttributeModifier.Operation.ADD_VALUE);
	}

	@Test
	void sweepKeepsOnlyThisModsNamespace() {
		List<Identifier> swept = AttributeWriter.ownNamespaceIds(List.of(
				modifier("infusedclasses:burden_swing"),
				modifier("infusedclasses:momentum_armor"),
				modifier("minecraft:generic.armor"),
				modifier("othermod:plate")));
		assertEquals(List.of(
				Identifier.parse("infusedclasses:burden_swing"),
				Identifier.parse("infusedclasses:momentum_armor")), swept);
	}

	@Test
	void sweepOfNothingIsNothing() {
		assertEquals(List.of(), AttributeWriter.ownNamespaceIds(List.of()));
	}
}
