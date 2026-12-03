package com.invokerboss.api.ability;

import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * Outcome of {@link Ability#cast}.
 *
 * @param success     whether the ability did something
 * @param chargeCosts whether resource cost and cooldown should be applied
 * @param message     optional feedback shown to the caster (action bar)
 */
public record CastResult(boolean success, boolean chargeCosts, @Nullable Component message) {
	public static final CastResult SUCCESS = new CastResult(true, true, null);
	/** Succeeded, but costs nothing (e.g. re-Invoking an already invoked spell). */
	public static final CastResult FREE = new CastResult(true, false, null);

	public static CastResult fail(Component message) {
		return new CastResult(false, false, message);
	}

	public static CastResult fail(String translationKey) {
		return fail(Component.translatable(translationKey));
	}
}
