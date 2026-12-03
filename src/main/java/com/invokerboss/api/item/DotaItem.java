package com.invokerboss.api.item;

import com.invokerboss.api.ability.Ability;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;

/**
 * Extension point for Dota items (Blink Dagger, BKB, Aghanim's…). Not implemented yet: the registry
 * {@code DotaRegistries.DOTA_ITEMS} exists so items can be added without touching hero code.
 *
 * <p>Planned integration: a vanilla {@code Item} carries a data component pointing at a DotaItem id;
 * the hero tick collects equipped DotaItems, applies {@link #attributeBonuses()} and lets
 * {@link #activeAbility()} be cast through the same cast pipeline as hero abilities.
 */
public interface DotaItem {
	Identifier id();

	/** Passive attribute bonuses while held/equipped (amount per attribute, additive). */
	default Map<Holder<Attribute>, Double> attributeBonuses() {
		return Map.of();
	}

	/** Optional active ability (registered in the ability registry, so it shares cooldown/mana handling). */
	default Optional<Ability> activeAbility() {
		return Optional.empty();
	}

	/** Passive per-tick behavior while carried. */
	default void inventoryTick(ServerPlayer player) {}

	/** Gold/ shop cost placeholder for future shops. */
	default int cost() {
		return 0;
	}
}
