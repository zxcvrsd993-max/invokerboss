package com.invokerboss.api;

import com.invokerboss.api.ability.Ability;
import com.invokerboss.api.hero.Hero;
import com.invokerboss.api.item.DotaItem;
import com.invokerboss.api.resource.ResourceType;
import com.invokerboss.util.Ids;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.minecraft.core.DefaultedMappedRegistry;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/**
 * Code registries of the hero framework. All are synced, so client and server must agree on content
 * (mods adding heroes/abilities/items must be installed on both sides).
 */
public final class DotaRegistries {
	public static final ResourceKey<Registry<Ability>> ABILITY_KEY = ResourceKey.createRegistryKey(Ids.of("ability"));
	public static final ResourceKey<Registry<Hero>> HERO_KEY = ResourceKey.createRegistryKey(Ids.of("hero"));
	public static final ResourceKey<Registry<ResourceType>> RESOURCE_TYPE_KEY = ResourceKey.createRegistryKey(Ids.of("resource_type"));
	public static final ResourceKey<Registry<DotaItem>> DOTA_ITEM_KEY = ResourceKey.createRegistryKey(Ids.of("dota_item"));

	public static final MappedRegistry<Ability> ABILITIES = FabricRegistryBuilder.create(ABILITY_KEY)
			.attribute(RegistryAttribute.SYNCED).buildAndRegister();
	public static final MappedRegistry<Hero> HEROES = FabricRegistryBuilder.create(HERO_KEY)
			.attribute(RegistryAttribute.SYNCED).buildAndRegister();
	public static final MappedRegistry<ResourceType> RESOURCE_TYPES = FabricRegistryBuilder.create(RESOURCE_TYPE_KEY)
			.attribute(RegistryAttribute.SYNCED).buildAndRegister();
	/** Defaulted to {@code invokerboss:none} so the registry is valid before any item exists. */
	public static final DefaultedMappedRegistry<DotaItem> DOTA_ITEMS = FabricRegistryBuilder.createDefaulted(DOTA_ITEM_KEY, Ids.of("none"))
			.attribute(RegistryAttribute.SYNCED).buildAndRegister();

	private DotaRegistries() {}

	public static void init() {}
}
