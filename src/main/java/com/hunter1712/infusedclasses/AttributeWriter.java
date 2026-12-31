package com.hunter1712.infusedclasses;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Attribute writer mechanics: the single place modifiers are written and removed.
 * Writes only what the decision names, and only when it differs from what is applied,
 * so a modifier is created once and left alone while the stacks hold still.
 *
 * <p>Two seams where plain data becomes game objects: {@link #modifierId} turns the
 * decision's id string into the key a modifier is written under, and {@link #key}
 * turns the decision's {@link AttributeRef} into a registry key.
 */
final class AttributeWriter {
	/** Parsed ids, cached: the tick writes the same handful of modifier ids every tick. */
	private static final Map<String, Identifier> IDS = new ConcurrentHashMap<>();
	/** Resolved attribute holders, cached by id: vanilla attribute holders are one static set. */
	private static final Map<String, Optional<Holder.Reference<Attribute>>> HOLDERS = new ConcurrentHashMap<>();

	/** Every attribute this mod writes, for the join sweep: nothing else can carry our modifiers. */
	private static final List<AttributeRef> WRITTEN = List.of(ClassRegistry.ARMOR,
			ClassRegistry.ATTACK_SPEED, ClassRegistry.MOVEMENT_SPEED, ClassRegistry.ARMOR_TOUGHNESS,
			ClassRegistry.KNOCKBACK_RESISTANCE);

	private AttributeWriter() {
	}

	/**
	 * The permanent modifiers in this mod's namespace: permanent writes are saved with
	 * the player, so ids retired by older builds would otherwise stay applied forever.
	 */
	static List<Identifier> ownNamespaceIds(Collection<AttributeModifier> modifiers) {
		return modifiers.stream()
				.map(AttributeModifier::id)
				.filter(id -> id.getNamespace().equals(ModIds.MOD_ID))
				.toList();
	}

	/**
	 * Join cleanup: strip every saved modifier of ours, current or retired. The tick
	 * rewrites what the current class wants within the same tick, so nothing current
	 * is lost and orphans from older builds do not outlive one relog.
	 */
	static void sweepOwnNamespace(ServerPlayer player) {
		for (AttributeRef ref : WRITTEN) {
			AttributeInstance instance = attribute(player, ref);
			if (instance == null) {
				continue;
			}
			for (Identifier id : ownNamespaceIds(instance.getPermanentModifiers())) {
				instance.removeModifier(id);
			}
		}
	}

	/** Writes exactly what the decision names, and only when it differs from what is applied. */
	static void write(ServerPlayer player, PassiveEffect.Modifier wanted) {
		AttributeInstance instance = attribute(player, wanted.attribute());
		if (instance == null) {
			return;
		}
		Identifier id = modifierId(wanted.modifierId());
		AttributeModifier existing = instance.getModifier(id);
		if (existing != null) {
			if (existing.amount() == wanted.amount()) {
				return; // already correct
			}
			instance.removeModifier(id);
		}
		instance.addPermanentModifier(new AttributeModifier(
				id, wanted.amount(), AttributeModifier.Operation.ADD_VALUE));
	}

	/** Takes off a modifier stacks used to earn. A no-op when there is none. */
	static void remove(ServerPlayer player, AttributeRef attribute, String modifierId) {
		AttributeInstance instance = attribute(player, attribute);
		Identifier id = modifierId(modifierId);
		if (instance == null || instance.getModifier(id) == null) {
			return;
		}
		instance.removeModifier(id);
	}

	private static Identifier modifierId(String id) {
		return IDS.computeIfAbsent(id, Identifier::parse);
	}

	private static AttributeInstance attribute(ServerPlayer player, AttributeRef ref) {
		Optional<Holder.Reference<Attribute>> holder = HOLDERS.computeIfAbsent(ref.id(), id ->
				player.registryAccess().lookupOrThrow(Registries.ATTRIBUTE).get(key(ref)));
		return holder.isEmpty() ? null : player.getAttribute(holder.get());
	}

	private static ResourceKey<Attribute> key(AttributeRef ref) {
		return ResourceKey.create(Registries.ATTRIBUTE, modifierId(ref.id()));
	}
}
