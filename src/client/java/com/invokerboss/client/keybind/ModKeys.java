package com.invokerboss.client.keybind;

import com.invokerboss.api.hero.HeroKey;
import com.invokerboss.util.Ids;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

/** Default: Z/X/C = Quas/Wex/Exort, R = Invoke, V/B = cast slot 1/2, K = hero screen. All rebindable. */
public final class ModKeys {
	public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Ids.of("hero"));
	public static final Map<HeroKey, KeyMapping> HERO_KEYS = new EnumMap<>(HeroKey.class);
	public static KeyMapping HERO_SCREEN;

	private ModKeys() {}

	public static void init() {
		hero(HeroKey.ABILITY_1, "ability_1", InputConstants.KEY_Z);
		hero(HeroKey.ABILITY_2, "ability_2", InputConstants.KEY_X);
		hero(HeroKey.ABILITY_3, "ability_3", InputConstants.KEY_C);
		hero(HeroKey.ABILITY_4, "ability_4", InputConstants.KEY_R);
		hero(HeroKey.ABILITY_5, "ability_5", InputConstants.KEY_V);
		hero(HeroKey.ABILITY_6, "ability_6", InputConstants.KEY_B);
		HERO_SCREEN = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.invokerboss.hero_screen", InputConstants.KEY_K, CATEGORY));
	}

	private static void hero(HeroKey key, String name, int code) {
		HERO_KEYS.put(key, KeyMappingHelper.registerKeyMapping(new KeyMapping("key.invokerboss." + name, code, CATEGORY)));
	}
}
