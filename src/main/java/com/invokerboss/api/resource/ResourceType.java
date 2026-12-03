package com.invokerboss.api.resource;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * A spendable hero resource (mana now; rage, energy, etc. later).
 *
 * @param id    registry id, also the balance key prefix ({@code <path>_max}, {@code <path>_regen})
 * @param color ARGB color used by the HUD bar
 */
public record ResourceType(Identifier id, int color) {
	public Component displayName() {
		return Component.translatable("resource." + id.getNamespace() + "." + id.getPath());
	}
}
