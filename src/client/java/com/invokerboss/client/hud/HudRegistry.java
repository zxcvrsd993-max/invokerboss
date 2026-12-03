package com.invokerboss.client.hud;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.Identifier;

public final class HudRegistry {
	private static final Map<Identifier, HeroHud> HUDS = new HashMap<>();

	private HudRegistry() {}

	public static void register(Identifier hero, HeroHud hud) {
		HUDS.put(hero, hud);
	}

	public static HeroHud get(Identifier hero) {
		return HUDS.get(hero);
	}
}
