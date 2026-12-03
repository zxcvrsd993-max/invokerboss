package com.invokerboss.api.item;

import com.invokerboss.api.DotaRegistries;
import com.invokerboss.util.Ids;
import net.minecraft.core.Registry;

/** Registration helper for future Dota items. Only the "none" placeholder exists for now. */
public final class DotaItems {
	public static final DotaItem NONE = register(() -> Ids.of("none"));

	private DotaItems() {}

	public static <T extends DotaItem> T register(T item) {
		return Registry.register(DotaRegistries.DOTA_ITEMS, item.id(), item);
	}

	public static void init() {}
}
