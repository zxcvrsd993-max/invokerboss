package com.invokerboss.api.resource;

import com.invokerboss.api.DotaRegistries;
import com.invokerboss.util.Ids;
import net.minecraft.core.Registry;

public final class ResourceTypes {
	public static final ResourceType MANA = register(new ResourceType(Ids.of("mana"), 0xFF2F7BFF));

	private ResourceTypes() {}

	private static ResourceType register(ResourceType type) {
		return Registry.register(DotaRegistries.RESOURCE_TYPES, type.id(), type);
	}

	public static void init() {}
}
