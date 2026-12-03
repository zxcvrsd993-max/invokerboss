package com.invokerboss.core;

import com.invokerboss.api.ability.AbilityContext;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public final class AbilityEvents {
	/** Fired after an ability was successfully cast and charged (progression grants XP here). */
	public static final Event<AfterCast> AFTER_CAST = EventFactory.createArrayBacked(AfterCast.class,
			listeners -> ctx -> { for (AfterCast l : listeners) l.afterCast(ctx); });

	private AbilityEvents() {}

	@FunctionalInterface
	public interface AfterCast {
		void afterCast(AbilityContext ctx);
	}
}
